package sk.upjs.ics.kucharka.gui;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;
import sk.upjs.ics.kucharka.Factory;
import sk.upjs.ics.kucharka.dao.JedalnicekDao;
import sk.upjs.ics.kucharka.dao.JedalnicekPolozkaDao;
import sk.upjs.ics.kucharka.entity.Jedalnicek;
import sk.upjs.ics.kucharka.entity.JedalnicekPolozka;
import sk.upjs.ics.kucharka.entity.Recept;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.DayOfWeek;
import java.time.format.TextStyle;

public class JedalnicekController {

    @FXML private ComboBox<Jedalnicek> comboJedalnicek;
    @FXML private TextField poleNazovJedalnicka;
    @FXML private DatePicker dateDatumOd;
    @FXML private TableView<JedalnicekPolozka> tabulkaPolozky;
    @FXML private TableColumn<JedalnicekPolozka, String> stlpecDen;
    @FXML private TableColumn<JedalnicekPolozka, String> stlpecRecept;
    @FXML private TableColumn<JedalnicekPolozka, Integer> stlpecPorcie;
    @FXML private ComboBox<DayOfWeek> comboDen;
    @FXML private ComboBox<Recept> comboRecept;
    @FXML private Spinner<Integer> spinnerPorcie;

    private final ObservableList<JedalnicekPolozka> polozky = FXCollections.observableArrayList();

    @FXML
    void initialize() {
        tabulkaPolozky.getStylesheets().add(getClass().getResource("/sk/upjs/ics/kucharka/css/spajza-okno.css").toExternalForm());

        JedalnicekDao jedalnicekDao = Factory.INSTANCE.getJedalnicekDao();

        // hlavičky jedálničkov do comboboxu (toString → názov)
        comboJedalnicek.setItems(FXCollections.observableArrayList(jedalnicekDao.getAll()));
        // výber jedálnička → načítaj jeho položky
        comboJedalnicek.getSelectionModel().selectedItemProperty().addListener((obs, stary, novy) -> nacitajPolozky());

        // stĺpce tabuľky
        stlpecDen.setCellValueFactory(c -> new SimpleStringProperty(nazovDna(c.getValue().getDen())));
        stlpecRecept.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRecept().getNazov()));
        stlpecPorcie.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getPocetPorcii()).asObject());
        tabulkaPolozky.setItems(polozky);

        // combo dňa: slovenské názvy cez getDisplayName
        comboDen.setItems(FXCollections.observableArrayList(DayOfWeek.values()));
        comboDen.setConverter(new StringConverter<>() {
            @Override public String toString(DayOfWeek d) { return d == null ? "" : nazovDna(d); }
            @Override public DayOfWeek fromString(String s) { return null; }
        });
        // recepty (toString → názov)
        comboRecept.setItems(FXCollections.observableArrayList(Factory.INSTANCE.getReceptDao().getAll()));
        // spinner porcií: 1–100, default 4
        spinnerPorcie.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, 4));
    }

    @FXML
    void novyJedalnicek() {
        String nazov = poleNazovJedalnicka.getText().trim();
        if (nazov.isEmpty() || dateDatumOd.getValue() == null) {
            new Alert(Alert.AlertType.WARNING, Okna.texty().getString("jedalnicek.neuplneJedalnicek")).showAndWait();
            return;
        }
        Jedalnicek j = new Jedalnicek(); // id == null → INSERT
        j.setNazov(nazov);
        // DB vyžaduje začiatok v pondelok → posunieme vybraný deň na pondelok toho týždňa
        j.setDatumOd(dateDatumOd.getValue().with(DayOfWeek.MONDAY));
        try {
            j = Factory.INSTANCE.getJedalnicekDao().save(j);
        } catch (DataIntegrityViolationException e) {
            // UNIQUE na datum_od → tento týždeň už má jedálniček
            Okna.chyba("chyba.tyzdenObsadeny");
            return;
        }
        comboJedalnicek.setItems(FXCollections.observableArrayList(Factory.INSTANCE.getJedalnicekDao().getAll()));
        comboJedalnicek.getSelectionModel().select(j);
        poleNazovJedalnicka.clear();
        dateDatumOd.setValue(null);
    }

    @FXML
    void zmazatJedalnicek() {
        Jedalnicek vybrany = comboJedalnicek.getValue();
        if (vybrany == null) return;
        Factory.INSTANCE.getJedalnicekDao().delete(vybrany.getId()); // položky sa zmažú CASCADE
        comboJedalnicek.setItems(FXCollections.observableArrayList(Factory.INSTANCE.getJedalnicekDao().getAll()));
        polozky.clear();
    }

    @FXML
    void pridatPolozku() {
        Jedalnicek vybrany = comboJedalnicek.getValue();
        if (vybrany == null || comboDen.getValue() == null || comboRecept.getValue() == null) {
            new Alert(Alert.AlertType.WARNING, Okna.texty().getString("jedalnicek.neuplnePolozka")).showAndWait();
            return;
        }
        JedalnicekPolozka p = new JedalnicekPolozka(); // id == null → INSERT
        p.setJedalnicekId(vybrany.getId());
        p.setDen(comboDen.getValue());
        p.setRecept(comboRecept.getValue());
        p.setPocetPorcii(spinnerPorcie.getValue());
        Factory.INSTANCE.getJedalnicekPolozkaDao().save(p);
        nacitajPolozky();
    }

    @FXML
    void zmazatPolozku() {
        JedalnicekPolozka vybrana = tabulkaPolozky.getSelectionModel().getSelectedItem();
        if (vybrana == null) return;
        Factory.INSTANCE.getJedalnicekPolozkaDao().delete(vybrana.getId());
        polozky.remove(vybrana);
    }

    @FXML
    void onNakupnyZoznam(ActionEvent event) {
        Jedalnicek vybrany = comboJedalnicek.getValue();
        if (vybrany == null) {
            new Alert(Alert.AlertType.WARNING, Okna.texty().getString("jedalnicek.bezVybraneho")).showAndWait();
            return;
        }
        Okna.otvor("NakupnyZoznamOkno.fxml", new NakupnyZoznamController(vybrany.getId()),
                "nakupnyZoznam.titulok", ((Button) event.getSource()).getScene().getWindow(), false);
    }

    private void nacitajPolozky() {
        Jedalnicek vybrany = comboJedalnicek.getValue();
        if (vybrany == null) { polozky.clear(); return; }
        polozky.setAll(Factory.INSTANCE.getJedalnicekPolozkaDao().getByJedalnicekId(vybrany.getId()));
    }

    private String nazovDna(DayOfWeek den) {
        return den.getDisplayName(TextStyle.FULL, Okna.texty().getLocale()); // Monday, Tuesday, ... / pondelok, utorok, ...
    }
}