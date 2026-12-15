package sk.upjs.ics.kucharka.gui;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.util.StringConverter;
import org.springframework.dao.DataIntegrityViolationException;
import sk.upjs.ics.kucharka.Factory;
import sk.upjs.ics.kucharka.dao.JedalnicekDao;
import sk.upjs.ics.kucharka.dao.JedalnicekPolozkaDao;
import sk.upjs.ics.kucharka.entity.Jedalnicek;
import sk.upjs.ics.kucharka.entity.JedalnicekPolozka;
import sk.upjs.ics.kucharka.entity.Recept;

import java.text.MessageFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.HashSet;
import java.util.Set;

/**
 * Okno 4 – týždenný jedálniček.
 *
 * Jedálniček = plán jedál na JEDEN týždeň (od pondelka do nedele). Na každý týždeň
 * môže byť najviac jeden jedálniček – v kalendári sú obsadené týždne sivé
 * a v databáze je na datum_od obmedzenie UNIQUE.
 *
 *  - hore: výber jedálnička, Zmazať, Nákupný zoznam; vytvorenie nového (týždeň + nepovinný názov)
 *  - v strede: položky vybraného jedálnička (deň s dátumom, recept, porcie)
 *  - dole: pridanie položky (deň, recept, porcie) a odobratie
 */
public class JedalnicekController {

    private static final DateTimeFormatter DEN_MESIAC = DateTimeFormatter.ofPattern("d. M.");
    private static final DateTimeFormatter DEN_MESIAC_ROK = DateTimeFormatter.ofPattern("d. M. yyyy");

    private final JedalnicekDao jedalnicekDao = Factory.INSTANCE.getJedalnicekDao();
    private final JedalnicekPolozkaDao polozkaDao = Factory.INSTANCE.getJedalnicekPolozkaDao();

    /** Pondelky týždňov, na ktoré už jedálniček existuje. */
    private final Set<LocalDate> obsadeneTyzdne = new HashSet<>();

    @FXML
    private ComboBox<Jedalnicek> jedalnicekComboBox;
    @FXML
    private TextField novyNazovField;
    @FXML
    private DatePicker datumPicker;
    @FXML
    private TableView<JedalnicekPolozka> polozkyTable;
    @FXML
    private TableColumn<JedalnicekPolozka, String> denColumn;
    @FXML
    private TableColumn<JedalnicekPolozka, String> receptColumn;
    @FXML
    private TableColumn<JedalnicekPolozka, Integer> porcieColumn;
    @FXML
    private ComboBox<DayOfWeek> denComboBox;
    @FXML
    private ComboBox<Recept> receptComboBox;
    @FXML
    private Spinner<Integer> porcieSpinner;

    @FXML
    void initialize() {
        // deň aj s dátumom: "pondelok 14. 12."
        denColumn.setCellValueFactory(c -> new SimpleStringProperty(denSDatumom(c.getValue().getDen())));
        receptColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRecept().getNazov()));
        porcieColumn.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getPocetPorcii()));

        denComboBox.getItems().setAll(DayOfWeek.values());
        denComboBox.setConverter(Okna.enumConverter());
        receptComboBox.getItems().setAll(Factory.INSTANCE.getReceptDao().getAll());
        porcieSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 50, 2));

        // v zozname jedálničkov ukážeme aj týždeň: "Prvý týždeň (14. 12. – 20. 12. 2026)"
        jedalnicekComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Jedalnicek j) {
                return j == null ? "" : j.getNazov() + " (" + tyzden(j.getDatumOd()) + ")";
            }

            @Override
            public Jedalnicek fromString(String text) {
                return null;
            }
        });

        // kalendár: dni v týždňoch, na ktoré už jedálniček existuje, sú sivé a nedajú sa vybrať
        datumPicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate datum, boolean empty) {
                super.updateItem(datum, empty);
                if (!empty && datum != null && obsadeneTyzdne.contains(pondelok(datum))) {
                    setDisable(true);
                    setStyle("-fx-background-color: #dddddd;");
                }
            }
        });

        // pri výbere iného jedálnička načítame jeho položky
        jedalnicekComboBox.valueProperty().addListener((obs, stary, novy) -> nacitajPolozky());

        obnovJedalnicky(null);
    }

    /** Pondelok týždňa, do ktorého patrí daný dátum. */
    private static LocalDate pondelok(LocalDate datum) {
        return datum.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    /** "14. 12. – 20. 12. 2026" */
    private static String tyzden(LocalDate pondelok) {
        return pondelok.format(DEN_MESIAC) + " – " + pondelok.plusDays(6).format(DEN_MESIAC_ROK);
    }

    /** "pondelok 14. 12." – dátum dňa podľa týždňa vybraného jedálnička. */
    private String denSDatumom(DayOfWeek den) {
        Jedalnicek vybrany = jedalnicekComboBox.getValue();
        if (vybrany == null) {
            return Okna.text(den);
        }
        LocalDate datum = vybrany.getDatumOd().plusDays(den.getValue() - 1);
        return Okna.text(den) + " " + datum.format(DEN_MESIAC);
    }

    /** Znovu načíta zoznam jedálničkov a vyberie ten s daným id (alebo prvý). */
    private void obnovJedalnicky(Long vybratId) {
        jedalnicekComboBox.getItems().setAll(jedalnicekDao.getAll());

        obsadeneTyzdne.clear();
        for (Jedalnicek j : jedalnicekComboBox.getItems()) {
            obsadeneTyzdne.add(j.getDatumOd());
        }
        // predvolený týždeň pre nový jedálniček = prvý voľný týždeň od tohto týždňa
        LocalDate volny = pondelok(LocalDate.now());
        while (obsadeneTyzdne.contains(volny)) {
            volny = volny.plusWeeks(1);
        }
        datumPicker.setValue(volny);

        Jedalnicek naVyber = jedalnicekComboBox.getItems().isEmpty() ? null : jedalnicekComboBox.getItems().get(0);
        for (Jedalnicek j : jedalnicekComboBox.getItems()) {
            if (j.getId().equals(vybratId)) {
                naVyber = j;
            }
        }
        jedalnicekComboBox.setValue(naVyber);
        nacitajPolozky();
    }

    private void nacitajPolozky() {
        Jedalnicek vybrany = jedalnicekComboBox.getValue();
        if (vybrany == null) {
            polozkyTable.getItems().clear();
            return;
        }
        // getById vráti jedálniček aj s položkami (zoradené podľa dňa)
        polozkyTable.getItems().setAll(jedalnicekDao.getById(vybrany.getId()).getPolozky());
    }

    @FXML
    void onVytvoritJedalnicek(ActionEvent event) {
        if (datumPicker.getValue() == null) {
            Okna.chyba("chyba.datum");
            return;
        }
        // jedálniček vždy začína pondelkom týždňa, ktorý si používateľ vybral
        LocalDate od = pondelok(datumPicker.getValue());
        if (obsadeneTyzdne.contains(od)) {
            Okna.chyba("chyba.tyzdenObsadeny");
            return;
        }
        // názov je nepovinný – ak chýba, použijeme "Týždeň 14. 12. – 20. 12. 2026"
        String nazov = novyNazovField.getText() == null ? "" : novyNazovField.getText().trim();
        if (nazov.isEmpty()) {
            nazov = Okna.text("jedalnicek.tyzden") + " " + tyzden(od);
        }

        Jedalnicek j = new Jedalnicek();
        j.setNazov(nazov);
        j.setDatumOd(od);
        try {
            jedalnicekDao.save(j);
        } catch (DataIntegrityViolationException e) {
            // poistka: databáza má na datum_od UNIQUE
            Okna.chyba("chyba.tyzdenObsadeny");
            return;
        }
        novyNazovField.clear();
        obnovJedalnicky(j.getId());
    }

    @FXML
    void onZmazatJedalnicek(ActionEvent event) {
        Jedalnicek vybrany = jedalnicekComboBox.getValue();
        if (vybrany == null) {
            Okna.chyba("chyba.vyberJedalnicek");
            return;
        }
        if (Okna.potvrd(MessageFormat.format(Okna.text("jedalnicek.zmazatOtazka"), vybrany.getNazov()))) {
            jedalnicekDao.delete(vybrany.getId());   // položky zmaže DB (ON DELETE CASCADE)
            obnovJedalnicky(null);
        }
    }

    @FXML
    void onPridatPolozku(ActionEvent event) {
        Jedalnicek vybrany = jedalnicekComboBox.getValue();
        if (vybrany == null) {
            Okna.chyba("chyba.vyberJedalnicek");
            return;
        }
        if (denComboBox.getValue() == null || receptComboBox.getValue() == null) {
            Okna.chyba("chyba.vyberDenARecept");
            return;
        }
        JedalnicekPolozka p = new JedalnicekPolozka();
        p.setJedalnicekId(vybrany.getId());
        p.setDen(denComboBox.getValue());
        p.setRecept(receptComboBox.getValue());
        p.setPocetPorcii(porcieSpinner.getValue());
        polozkaDao.save(p);
        nacitajPolozky();
    }

    @FXML
    void onOdobratPolozku(ActionEvent event) {
        JedalnicekPolozka vybrana = polozkyTable.getSelectionModel().getSelectedItem();
        if (vybrana == null) {
            Okna.chyba("chyba.nicVybrane");
            return;
        }
        polozkaDao.delete(vybrana.getId());
        nacitajPolozky();
    }

    @FXML
    void onNakupnyZoznam(ActionEvent event) {
        Jedalnicek vybrany = jedalnicekComboBox.getValue();
        if (vybrany == null) {
            Okna.chyba("chyba.vyberJedalnicek");
            return;
        }
        Okna.otvor("NakupnyZoznamOkno.fxml", new NakupnyZoznamController(vybrany.getId()), "nakup.titulok",
                ((Node) event.getSource()).getScene().getWindow(), false);
    }
}
