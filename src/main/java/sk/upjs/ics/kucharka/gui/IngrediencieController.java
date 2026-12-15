package sk.upjs.ics.kucharka.gui;

import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.springframework.dao.DataIntegrityViolationException;
import sk.upjs.ics.kucharka.Factory;
import sk.upjs.ics.kucharka.dao.EntityUndeletableException;
import sk.upjs.ics.kucharka.dao.IngredienciaDao;
import sk.upjs.ics.kucharka.dao.KategoriaDao;
import sk.upjs.ics.kucharka.entity.Ingrediencia;
import sk.upjs.ics.kucharka.entity.Jednotka;
import sk.upjs.ics.kucharka.entity.Kategoria;
import sk.upjs.ics.kucharka.entity.Oddelenie;

import java.text.MessageFormat;

/**
 * Okno 3 – správa ingrediencií a kategórií (číselníky), dve záložky.
 *
 *  - Ingrediencie: tabuľka + formulár (názov, jednotka, oddelenie); Nový / Uložiť / Zmazať
 *  - Kategórie: zoznam + textové pole; Pridať / Premenovať / Zmazať
 *
 * Ingredienciu použitú v recepte databáza nedovolí zmazať → EntityUndeletableException → Alert.
 * Názov ingrediencie aj kategórie je v DB UNIQUE → pri duplicite Spring hodí DataIntegrityViolationException.
 */
public class IngrediencieController {

    private final IngredienciaDao ingredienciaDao = Factory.INSTANCE.getIngredienciaDao();
    private final KategoriaDao kategoriaDao = Factory.INSTANCE.getKategoriaDao();

    @FXML
    private TableView<Ingrediencia> ingrediencieTable;
    @FXML
    private TableColumn<Ingrediencia, String> nazovColumn;
    @FXML
    private TableColumn<Ingrediencia, String> jednotkaColumn;
    @FXML
    private TableColumn<Ingrediencia, String> oddelenieColumn;
    @FXML
    private TextField nazovField;
    @FXML
    private ComboBox<Jednotka> jednotkaComboBox;
    @FXML
    private ComboBox<Oddelenie> oddelenieComboBox;
    @FXML
    private ListView<Kategoria> kategorieList;
    @FXML
    private TextField kategoriaField;

    @FXML
    void initialize() {
        nazovColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNazov()));
        jednotkaColumn.setCellValueFactory(c -> new SimpleStringProperty(Okna.text(c.getValue().getJednotka())));
        oddelenieColumn.setCellValueFactory(c -> new SimpleStringProperty(Okna.text(c.getValue().getOddelenie())));

        jednotkaComboBox.getItems().setAll(Jednotka.values());
        jednotkaComboBox.setConverter(Okna.enumConverter());
        oddelenieComboBox.getItems().setAll(Oddelenie.values());
        oddelenieComboBox.setConverter(Okna.enumConverter());

        // po kliknutí na ingredienciu ju zobrazíme vo formulári
        ingrediencieTable.getSelectionModel().selectedItemProperty().addListener((obs, stara, nova) -> {
            if (nova != null) {
                nazovField.setText(nova.getNazov());
                jednotkaComboBox.setValue(nova.getJednotka());
                oddelenieComboBox.setValue(nova.getOddelenie());
            }
        });
        // po kliknutí na kategóriu jej názov do textového poľa (na premenovanie)
        kategorieList.getSelectionModel().selectedItemProperty().addListener((obs, stara, nova) -> {
            if (nova != null) {
                kategoriaField.setText(nova.getNazov());
            }
        });

        obnovIngrediencie();
        obnovKategorie();
    }

    private void obnovIngrediencie() {
        ingrediencieTable.getItems().setAll(ingredienciaDao.getAll());
    }

    private void obnovKategorie() {
        kategorieList.getItems().setAll(kategoriaDao.getAll());
    }

    // ===== Ingrediencie =====

    @FXML
    void onNovaIngrediencia(ActionEvent event) {
        ingrediencieTable.getSelectionModel().clearSelection();
        nazovField.clear();
        jednotkaComboBox.setValue(null);
        oddelenieComboBox.setValue(null);
        nazovField.requestFocus();
    }

    @FXML
    void onUlozitIngredienciu(ActionEvent event) {
        String nazov = nazovField.getText() == null ? "" : nazovField.getText().trim();
        if (nazov.isEmpty()) {
            Okna.chyba("chyba.nazovPrazdny");
            return;
        }
        if (jednotkaComboBox.getValue() == null || oddelenieComboBox.getValue() == null) {
            Okna.chyba("chyba.jednotkaOddelenie");
            return;
        }
        Ingrediencia vybrana = ingrediencieTable.getSelectionModel().getSelectedItem();
        Ingrediencia i = new Ingrediencia();
        i.setId(vybrana == null ? null : vybrana.getId());   // null = nová (INSERT), inak UPDATE
        i.setNazov(nazov);
        i.setJednotka(jednotkaComboBox.getValue());
        i.setOddelenie(oddelenieComboBox.getValue());
        try {
            ingredienciaDao.save(i);
        } catch (DataIntegrityViolationException e) {
            Okna.chyba("chyba.duplicitnyNazov");
            return;
        }
        obnovIngrediencie();
        onNovaIngrediencia(event);
    }

    @FXML
    void onZmazatIngredienciu(ActionEvent event) {
        Ingrediencia vybrana = ingrediencieTable.getSelectionModel().getSelectedItem();
        if (vybrana == null) {
            Okna.chyba("chyba.nicVybrane");
            return;
        }
        if (!Okna.potvrd(MessageFormat.format(Okna.text("ingrediencie.zmazatOtazka"), vybrana.getNazov()))) {
            return;
        }
        try {
            ingredienciaDao.delete(vybrana.getId());
        } catch (EntityUndeletableException e) {
            Okna.chyba("chyba.ingredienciaVRecepte");
        }
        obnovIngrediencie();
        onNovaIngrediencia(event);
    }

    // ===== Kategórie =====

    @FXML
    void onPridatKategoriu(ActionEvent event) {
        String nazov = kategoriaField.getText() == null ? "" : kategoriaField.getText().trim();
        if (nazov.isEmpty()) {
            Okna.chyba("chyba.nazovPrazdny");
            return;
        }
        Kategoria k = new Kategoria();
        k.setNazov(nazov);
        ulozKategoriu(k);
    }

    @FXML
    void onPremenovatKategoriu(ActionEvent event) {
        Kategoria vybrana = kategorieList.getSelectionModel().getSelectedItem();
        String nazov = kategoriaField.getText() == null ? "" : kategoriaField.getText().trim();
        if (vybrana == null) {
            Okna.chyba("chyba.nicVybrane");
            return;
        }
        if (nazov.isEmpty()) {
            Okna.chyba("chyba.nazovPrazdny");
            return;
        }
        Kategoria k = new Kategoria();
        k.setId(vybrana.getId());
        k.setNazov(nazov);
        ulozKategoriu(k);
    }

    private void ulozKategoriu(Kategoria k) {
        try {
            kategoriaDao.save(k);
        } catch (DataIntegrityViolationException e) {
            Okna.chyba("chyba.duplicitnyNazov");
            return;
        }
        kategoriaField.clear();
        obnovKategorie();
    }

    @FXML
    void onZmazatKategoriu(ActionEvent event) {
        Kategoria vybrana = kategorieList.getSelectionModel().getSelectedItem();
        if (vybrana == null) {
            Okna.chyba("chyba.nicVybrane");
            return;
        }
        // recepty z tejto kategórie sa nezmažú – ostanú bez kategórie (ON DELETE SET NULL)
        if (Okna.potvrd(MessageFormat.format(Okna.text("kategorie.zmazatOtazka"), vybrana.getNazov()))) {
            kategoriaDao.delete(vybrana.getId());
            kategoriaField.clear();
            obnovKategorie();
        }
    }
}
