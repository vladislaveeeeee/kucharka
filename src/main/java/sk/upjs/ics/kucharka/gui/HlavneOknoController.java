package sk.upjs.ics.kucharka.gui;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.stage.Window;
import sk.upjs.ics.kucharka.Factory;
import sk.upjs.ics.kucharka.dao.EntityUndeletableException;
import sk.upjs.ics.kucharka.dao.IngredienciaDao;
import sk.upjs.ics.kucharka.dao.KategoriaDao;
import sk.upjs.ics.kucharka.dao.ReceptDao;
import sk.upjs.ics.kucharka.dao.ReceptFilter;
import sk.upjs.ics.kucharka.entity.Ingrediencia;
import sk.upjs.ics.kucharka.entity.Kategoria;
import sk.upjs.ics.kucharka.entity.Recept;
import sk.upjs.ics.kucharka.entity.ReceptIngrediencia;
import sk.upjs.ics.kucharka.service.ReceptService;

import java.text.MessageFormat;
import java.util.List;
import java.util.Locale;

/**
 * Okno 1 – zoznam receptov s vyhľadávaním a filtrami (komplexné okno).
 *
 *  - vľavo filtre: názov, kategória, max. čas, ingrediencia – pri každej zmene sa tabuľka obnoví
 *  - v strede tabuľka receptov
 *  - vpravo detail vybraného receptu (ingrediencie + postup)
 *  - dole: Nový, Upraviť, Zmazať, "Čo uvarím zo špajze?"
 *  - hore: tlačidlá na ostatné okná a prepínač jazyka SK / EN
 */
public class HlavneOknoController {

    // DAO a služba z Factory – okno ich iba používa, nevytvára
    private final ReceptDao receptDao = Factory.INSTANCE.getReceptDao();                  // recepty do tabuľky
    private final KategoriaDao kategoriaDao = Factory.INSTANCE.getKategoriaDao();          // kategórie do filtra
    private final IngredienciaDao ingredienciaDao = Factory.INSTANCE.getIngredienciaDao(); // ingrediencie do filtra

    private final ReceptService receptService = Factory.INSTANCE.getReceptService();       // tlačidlo "Čo uvarím?"

    @FXML
    private TextField nazovFilterField;
    @FXML
    private ComboBox<Kategoria> kategoriaComboBox;
    @FXML
    private Spinner<Integer> maxCasSpinner;
    @FXML
    private ComboBox<Ingrediencia> ingredienciaComboBox;
    @FXML
    private TableView<Recept> receptyTableView;
    @FXML
    private TableColumn<Recept, String> nazovColumn;
    @FXML
    private TableColumn<Recept, String> kategoriaColumn;
    @FXML
    private TableColumn<Recept, Integer> casColumn;
    @FXML
    private TableColumn<Recept, Integer> porcieColumn;
    @FXML
    private Label detailNazovLabel;
    @FXML
    private ListView<ReceptIngrediencia> detailIngrediencieListView;
    @FXML
    private TextArea detailPostupTextArea;
    @FXML
    private Button upravitButton;
    @FXML
    private Button zmazatButton;
    @FXML
    private Button slovenskyButton;
    @FXML
    private Button anglickyButton;

    @FXML
    void initialize() {
        // tlačidlo práve zvoleného jazyka je vypnuté – je jasné, ktorý jazyk je aktívny
        boolean slovencina = "sk".equals(Okna.getJazyk().getLanguage());
        slovenskyButton.setDisable(slovencina);
        anglickyButton.setDisable(!slovencina);

        // stĺpce tabuľky: čo sa má zobraziť v ktorom stĺpci
        nazovColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNazov()));
        kategoriaColumn.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getKategoria() == null ? "" : c.getValue().getKategoria().getNazov()));
        casColumn.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getCasPripravyMin()));
        porcieColumn.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getPocetPorcii()));

        // max. čas: 0 = bez obmedzenia
        maxCasSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 300, 0, 10));

        // ingrediencie v detaile: "Mlieko – 200 ml"
        detailIngrediencieListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(ReceptIngrediencia ri, boolean empty) {
                super.updateItem(ri, empty);
                setText(empty || ri == null ? null
                        : ri.getIngrediencia().getNazov() + " – " + Okna.mnozstvo(ri.getMnozstvo())
                        + " " + Okna.text(ri.getIngrediencia().getJednotka()));
            }
        });

        naplnComboBoxy();

        // pri každej zmene filtra znovu načítame recepty
        nazovFilterField.textProperty().addListener((obs, stara, nova) -> obnovRecepty());
        kategoriaComboBox.valueProperty().addListener((obs, stara, nova) -> obnovRecepty());
        maxCasSpinner.valueProperty().addListener((obs, stara, nova) -> obnovRecepty());
        ingredienciaComboBox.valueProperty().addListener((obs, stara, nova) -> obnovRecepty());

        // po kliknutí na recept ukážeme detail
        receptyTableView.getSelectionModel().selectedItemProperty()
                .addListener((obs, stary, novy) -> zobrazDetail(novy));

        // Upraviť a Zmazať sú aktívne, len keď je vybraný recept
        upravitButton.disableProperty().bind(receptyTableView.getSelectionModel().selectedItemProperty().isNull());
        zmazatButton.disableProperty().bind(receptyTableView.getSelectionModel().selectedItemProperty().isNull());

        obnovRecepty();
    }

    /**
     * Naplní rozbaľovacie zoznamy vo filtri: kategórie a ingrediencie z databázy.
     * Volá sa pri otvorení okna a po zatvorení okna Ingrediencie (mohli pribudnúť nové).
     */
    private void naplnComboBoxy() {
        kategoriaComboBox.getItems().setAll(kategoriaDao.getAll());   // DAO: všetky kategórie do filtra
        ingredienciaComboBox.getItems().setAll(ingredienciaDao.getAll());   // DAO: všetky ingrediencie do filtra
    }

    /** Poskladá ReceptFilter z ovládacích prvkov a načíta recepty cez ReceptDao.findByFilter. */
    private void obnovRecepty() {
        Integer maxCas = maxCasSpinner.getValue();
        Kategoria kategoria = kategoriaComboBox.getValue();
        Ingrediencia ingrediencia = ingredienciaComboBox.getValue();

        ReceptFilter filter = new ReceptFilter(
                nazovFilterField.getText(),
                kategoria == null ? null : kategoria.getId(),
                maxCas == null || maxCas == 0 ? null : maxCas,
                ingrediencia == null ? null : ingrediencia.getId());
        receptyTableView.getItems().setAll(receptDao.findByFilter(filter));   // DAO: recepty podľa filtra (SQL WHERE)
    }

    /** Detail vybraného receptu vpravo. Celý recept (s ingredienciami) načítame cez getById. */
    private void zobrazDetail(Recept vybrany) {
        if (vybrany == null) {
            detailNazovLabel.setText("");
            detailIngrediencieListView.getItems().clear();
            detailPostupTextArea.clear();
            return;
        }
        Recept cely = receptDao.getById(vybrany.getId());   // DAO: celý recept aj s ingredienciami
        detailNazovLabel.setText(cely.getNazov());
        detailIngrediencieListView.getItems().setAll(cely.getIngrediencie());
        detailPostupTextArea.setText(cely.getPostup() == null ? "" : cely.getPostup());
    }

    @FXML
    void onNovyRecept(ActionEvent event) {
        Okna.otvor("ReceptEditOkno.fxml", new ReceptEditController(null), "recept.titulok", okno(event), true);
        obnovRecepty();
    }

    @FXML
    void onUpravitRecept(ActionEvent event) {
        Recept vybrany = receptyTableView.getSelectionModel().getSelectedItem();
        if (vybrany == null) {
            return;
        }
        // na úpravu potrebujeme recept aj s ingredienciami
        Recept cely = receptDao.getById(vybrany.getId());   // DAO: celý recept aj s ingredienciami
        Okna.otvor("ReceptEditOkno.fxml", new ReceptEditController(cely), "recept.titulok", okno(event), true);
        obnovRecepty();
    }

    @FXML
    void onZmazatRecept(ActionEvent event) {
        Recept vybrany = receptyTableView.getSelectionModel().getSelectedItem();
        if (vybrany == null) {
            return;
        }
        String otazka = MessageFormat.format(Okna.text("hlavne.zmazatOtazka"), vybrany.getNazov());
        if (!Okna.potvrd(otazka)) {
            return;
        }
        try {
            receptDao.delete(vybrany.getId());   // DAO: zmazanie receptu
        } catch (EntityUndeletableException e) {
            // recept je v nejakom jedálničku
            Okna.chyba("chyba.receptVJedalnicku");
        }
        obnovRecepty();
    }

    @FXML
    void onCoUvarim(ActionEvent event) {
        List<Recept> recepty = receptService.coMozemUvarit();   // servis: recepty, ktoré uvarím zo špajze
        receptyTableView.getItems().setAll(recepty);
        if (recepty.isEmpty()) {
            Okna.info("hlavne.coUvarimNic");
        }
    }

    @FXML
    void onZrusitFiltre(ActionEvent event) {
        nazovFilterField.clear();
        kategoriaComboBox.setValue(null);
        ingredienciaComboBox.setValue(null);
        maxCasSpinner.getValueFactory().setValue(0);
        obnovRecepty();
    }

    // ===== Navigácia na ostatné okná =====

    @FXML
    void onIngrediencie(ActionEvent event) {
        Okna.otvor("IngrediencieOkno.fxml", new IngrediencieController(), "ingrediencie.titulok", okno(event), true);
        naplnComboBoxy();   // mohli pribudnúť kategórie/ingrediencie
        obnovRecepty();
    }

    @FXML
    void onJedalnicky(ActionEvent event) {
        Okna.otvor("JedalnicekOkno.fxml", new JedalnicekController(), "jedalnicek.titulok", okno(event), false);
    }

    @FXML
    void onSpajza(ActionEvent event) {
        Okna.otvor("SpajzaOkno.fxml", new SpajzaController(), "spajza.titulok", okno(event), false);
    }

    // ===== Jazyk =====

    @FXML
    void onSlovencina(ActionEvent event) {
        Okna.prepniJazyk((Stage) okno(event), Locale.forLanguageTag("sk"));
    }

    @FXML
    void onAnglictina(ActionEvent event) {
        Okna.prepniJazyk((Stage) okno(event), Locale.ENGLISH);
    }

    private static Window okno(ActionEvent event) {
        return ((Node) event.getSource()).getScene().getWindow();
    }
}
