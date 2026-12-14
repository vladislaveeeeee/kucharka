package sk.upjs.ics.kucharka.gui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.stage.Window;
import sk.upjs.ics.kucharka.entity.Ingrediencia;
import sk.upjs.ics.kucharka.entity.Kategoria;
import sk.upjs.ics.kucharka.entity.Recept;
import sk.upjs.ics.kucharka.entity.ReceptIngrediencia;

/**
 * Okno 1 – zoznam receptov s vyhľadávaním a filtrami (kandidát na "komplexné okno" +1 bod).
 *
 * Plán okna:
 *  - vľavo filtre: TextField názov, ComboBox<Kategoria>, Slider/Spinner max. čas, ComboBox<Ingrediencia>
 *  - v strede TableView<Recept> (názov, kategória, čas, porcie)
 *  - vpravo náhľad vybraného receptu (ingrediencie + postup)
 *  - tlačidlá: Nový, Upraviť, Zmazať, "Čo uvarím zo špajze?"
 *  - hore: tlačidlá na ostatné okná (už hotové ako vzor)
 */
public class HlavneOknoController {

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
    void initialize() {
        // TODO: naplniť ComboBox-y kategóriami a ingredienciami,
        //  načítať recepty do tabuľky,
        //  pri zmene ktoréhokoľvek filtra zavolať obnovRecepty() (listener na textProperty / valueProperty).
    }

    /** Poskladá ReceptFilter z ovládacích prvkov a načíta recepty cez ReceptDao.findByFilter. */
    private void obnovRecepty() {
        // TODO
    }

    @FXML
    void onNovyRecept(ActionEvent event) {
        // TODO: Okna.otvor("ReceptEditOkno.fxml", new ReceptEditController(null), "recept.titulok", okno(event), true);
        //  potom obnovRecepty()
    }

    @FXML
    void onUpravitRecept(ActionEvent event) {
        // TODO: rovnako, ale s vybraným receptom (načítaj ho cez getById, aby mal ingrediencie)
    }

    @FXML
    void onZmazatRecept(ActionEvent event) {
        // TODO: Alert s potvrdením → receptDao.delete(...) → obnovRecepty()
        //  zachyť EntityUndeletableException a ukáž chybu v Alerte
    }

    @FXML
    void onCoUvarim(ActionEvent event) {
        // TODO: ukáž v tabuľke iba recepty z ReceptService.coMozemUvarit()
    }

    @FXML
    void onZrusitFiltre(ActionEvent event) {
        // TODO: vymazať všetky filtre (textové pole, ComboBox-y, Spinner) a znovu načítať recepty
    }

    // ===== Navigácia na ostatné okná (hotové ako vzor) =====

    @FXML
    void onIngrediencie(ActionEvent event) {
        Okna.otvor("IngrediencieOkno.fxml", new IngrediencieController(), "ingrediencie.titulok", okno(event), true);
        obnovRecepty(); // mohli pribudnúť kategórie/ingrediencie
    }

    @FXML
    void onJedalnicky(ActionEvent event) {
        Okna.otvor("JedalnicekOkno.fxml", new JedalnicekController(), "jedalnicek.titulok", okno(event), false);
    }

    @FXML
    void onSpajza(ActionEvent event) {
        Okna.otvor("SpajzaOkno.fxml", new SpajzaController(), "spajza.titulok", okno(event), false);
    }

    @FXML
    void onPrepniTemu(ActionEvent event) {
        Tema.prepni();
    }

    private static Window okno(ActionEvent event) {
        return ((Node) event.getSource()).getScene().getWindow();
    }
}
