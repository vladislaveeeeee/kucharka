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
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.Set;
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

        JedalnicekDao jedalnicekDao = Factory.INSTANCE.getJedalnicekDao();   // DAO z Factory

        // hlavičky jedálničkov do comboboxu (toString → názov)
        comboJedalnicek.setItems(FXCollections.observableArrayList(jedalnicekDao.getAll()));   // DAO: všetky jedálničky do ComboBoxu
        // pri názve ukážeme aj dátumy týždňa, napr. "Prvý týždeň (14. 12. – 20. 12. 2026)"
        comboJedalnicek.setConverter(new StringConverter<>() {
            @Override public String toString(Jedalnicek j) { return j == null ? "" : popisTyzdna(j); }
            @Override public Jedalnicek fromString(String s) { return null; }
        });
        // výber jedálnička → načítaj jeho položky
        comboJedalnicek.getSelectionModel().selectedItemProperty().addListener((obs, stary, novy) -> nacitajPolozky());

        // stĺpce tabuľky
        stlpecDen.setCellValueFactory(c -> new SimpleStringProperty(denSDatumom(c.getValue().getDen())));
        stlpecRecept.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRecept().getNazov()));
        stlpecPorcie.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getPocetPorcii()).asObject());
        tabulkaPolozky.setItems(polozky);
        // klik na položku v tabuľke → deň, recept a porcie sa prenesú dole, aby sa dali upraviť
        tabulkaPolozky.getSelectionModel().selectedItemProperty().addListener((obs, stara, nova) -> {
            if (nova != null) {
                comboDen.setValue(nova.getDen());
                for (Recept r : comboRecept.getItems()) {        // v ComboBoxe nájdeme ten istý recept podľa id
                    if (r.getId().equals(nova.getRecept().getId())) {
                        comboRecept.setValue(r);
                    }
                }
                spinnerPorcie.getValueFactory().setValue(nova.getPocetPorcii());
            }
        });

        // combo dňa: slovenské názvy cez getDisplayName
        comboDen.setItems(FXCollections.observableArrayList(DayOfWeek.values()));
        comboDen.setConverter(new StringConverter<>() {
            @Override public String toString(DayOfWeek d) { return d == null ? "" : denSDatumom(d); }
            @Override public DayOfWeek fromString(String s) { return null; }
        });
        // recepty (toString → názov)
        comboRecept.setItems(FXCollections.observableArrayList(Factory.INSTANCE.getReceptDao().getAll()));   // DAO: recepty do ComboBoxu
        // spinner porcií: 1–100, default 4
        spinnerPorcie.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, 4));

        // kalendár: týždne, ktoré už majú jedálniček, sú sivé (nedajú sa vybrať)
        dateDatumOd.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate datum, boolean empty) {
                super.updateItem(datum, empty);
                setDisable(empty || obsadenePondelky().contains(datum.with(DayOfWeek.MONDAY)));
            }
        });
        dateDatumOd.setValue(prvyVolnyPondelok());

        // po otvorení okna rovno vyberieme jedálniček na tento týždeň (ak existuje)
        LocalDate tentoPondelok = LocalDate.now().with(DayOfWeek.MONDAY);
        for (Jedalnicek j : comboJedalnicek.getItems()) {
            if (tentoPondelok.equals(j.getDatumOd())) {
                comboJedalnicek.getSelectionModel().select(j);
            }
        }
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
            j = Factory.INSTANCE.getJedalnicekDao().save(j);   // DAO: nový jedálniček (INSERT)
        } catch (DataIntegrityViolationException e) {
            // UNIQUE na datum_od → tento týždeň už má jedálniček
            Okna.chyba("chyba.tyzdenObsadeny");
            return;
        }
        comboJedalnicek.setItems(FXCollections.observableArrayList(Factory.INSTANCE.getJedalnicekDao().getAll()));
        comboJedalnicek.getSelectionModel().select(j);
        poleNazovJedalnicka.clear();
        dateDatumOd.setValue(prvyVolnyPondelok());
    }

    @FXML
    void zmazatJedalnicek() {
        Jedalnicek vybrany = comboJedalnicek.getValue();
        if (vybrany == null) return;
        Factory.INSTANCE.getJedalnicekDao().delete(vybrany.getId()); // položky sa zmažú CASCADE
        comboJedalnicek.setItems(FXCollections.observableArrayList(Factory.INSTANCE.getJedalnicekDao().getAll()));
        polozky.clear();
        dateDatumOd.setValue(prvyVolnyPondelok());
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
        Factory.INSTANCE.getJedalnicekPolozkaDao().save(p);   // DAO: nová položka (jedlo v daný deň)
        nacitajPolozky();
    }

    /** Upraví vybranú položku: nový deň, recept alebo počet porcií. */
    @FXML
    void upravitPolozku() {
        JedalnicekPolozka vybrana = tabulkaPolozky.getSelectionModel().getSelectedItem();
        if (vybrana == null || comboDen.getValue() == null || comboRecept.getValue() == null) {
            new Alert(Alert.AlertType.WARNING, Okna.texty().getString("jedalnicek.vyberPolozku")).showAndWait();
            return;
        }
        vybrana.setDen(comboDen.getValue());
        vybrana.setRecept(comboRecept.getValue());
        vybrana.setPocetPorcii(spinnerPorcie.getValue());
        Factory.INSTANCE.getJedalnicekPolozkaDao().save(vybrana);   // DAO: id != null → UPDATE
        nacitajPolozky();
    }

    @FXML
    void zmazatPolozku() {
        JedalnicekPolozka vybrana = tabulkaPolozky.getSelectionModel().getSelectedItem();
        if (vybrana == null) return;
        Factory.INSTANCE.getJedalnicekPolozkaDao().delete(vybrana.getId());   // DAO: zmazanie položky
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
        // znova nastavíme dni, aby sa v ComboBoxe prepočítali dátumy pre vybraný týždeň
        comboDen.setItems(FXCollections.observableArrayList(DayOfWeek.values()));
        if (vybrany == null) { polozky.clear(); return; }
        polozky.setAll(Factory.INSTANCE.getJedalnicekPolozkaDao().getByJedalnicekId(vybrany.getId()));   // DAO: položky vybraného týždňa
    }

    // ===== dátumy týždňa =====

    private static final DateTimeFormatter DEN_MESIAC = DateTimeFormatter.ofPattern("d. M.");
    private static final DateTimeFormatter DEN_MESIAC_ROK = DateTimeFormatter.ofPattern("d. M. yyyy");

    /** "Prvý týždeň (14. 12. – 20. 12. 2026)" */
    private String popisTyzdna(Jedalnicek j) {
        LocalDate od = j.getDatumOd();
        return j.getNazov() + " (" + od.format(DEN_MESIAC) + " – " + od.plusDays(6).format(DEN_MESIAC_ROK) + ")";
    }

    /** "pondelok 14. 12." – dátum sa počíta z pondelka vybraného jedálnička */
    private String denSDatumom(DayOfWeek den) {
        Jedalnicek vybrany = comboJedalnicek.getValue();
        if (vybrany == null) {
            return nazovDna(den);
        }
        LocalDate datum = vybrany.getDatumOd().plusDays(den.getValue() - 1);   // pondelok + 0..6 dní
        return nazovDna(den) + " " + datum.format(DEN_MESIAC);
    }

    /** Pondelky týždňov, ktoré už majú jedálniček. */
    private Set<LocalDate> obsadenePondelky() {
        Set<LocalDate> obsadene = new HashSet<>();
        for (Jedalnicek j : comboJedalnicek.getItems()) {
            obsadene.add(j.getDatumOd());
        }
        return obsadene;
    }

    /** Najbližší pondelok (od tohto týždňa), na ktorý ešte nie je jedálniček. */
    private LocalDate prvyVolnyPondelok() {
        Set<LocalDate> obsadene = obsadenePondelky();
        LocalDate pondelok = LocalDate.now().with(DayOfWeek.MONDAY);
        while (obsadene.contains(pondelok)) {
            pondelok = pondelok.plusWeeks(1);
        }
        return pondelok;
    }

    private String nazovDna(DayOfWeek den) {
        return den.getDisplayName(TextStyle.FULL, Okna.texty().getLocale()); // Monday, Tuesday, ... / pondelok, utorok, ...
    }
}