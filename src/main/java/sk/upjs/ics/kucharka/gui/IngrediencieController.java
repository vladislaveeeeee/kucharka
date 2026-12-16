package sk.upjs.ics.kucharka.gui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import sk.upjs.ics.kucharka.Factory;
import sk.upjs.ics.kucharka.dao.EntityUndeletableException;
import sk.upjs.ics.kucharka.dao.IngredienciaDao;
import sk.upjs.ics.kucharka.dao.KategoriaDao;
import sk.upjs.ics.kucharka.entity.Ingrediencia;
import sk.upjs.ics.kucharka.entity.Jednotka;
import sk.upjs.ics.kucharka.entity.Kategoria;
import sk.upjs.ics.kucharka.entity.Oddelenie;

public class IngrediencieController {

    @FXML private TableView<Ingrediencia> tabulkaIngrediencie;
    @FXML private TableColumn<Ingrediencia, String> stlpecNazov;
    @FXML private TableColumn<Ingrediencia, String> stlpecJednotka;
    @FXML private TableColumn<Ingrediencia, String> stlpecOddelenie;
    @FXML private TextField poleNazov;
    @FXML private ComboBox<Jednotka> comboJednotka;
    @FXML private ComboBox<Oddelenie> comboOddelenie;
    @FXML private ListView<Kategoria> zoznamKategorii;
    @FXML private TextField poleKategoria;

    private final ObservableList<Ingrediencia> ingrediencie = FXCollections.observableArrayList();
    private final ObservableList<Kategoria> kategorie = FXCollections.observableArrayList();

    @FXML
    void initialize() {
        tabulkaIngrediencie.getStylesheets().add(getClass().getResource("/sk/upjs/ics/kucharka/css/spajza-okno.css").toExternalForm());

        IngredienciaDao ingredienciaDao = Factory.INSTANCE.getIngredienciaDao();   // DAO z Factory
        KategoriaDao kategoriaDao = Factory.INSTANCE.getKategoriaDao();   // DAO z Factory

        ingrediencie.setAll(ingredienciaDao.getAll());   // DAO: všetky ingrediencie do tabuľky
        stlpecNazov.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNazov()));
        stlpecJednotka.setCellValueFactory(c -> new SimpleStringProperty(Okna.text(c.getValue().getJednotka())));
        stlpecOddelenie.setCellValueFactory(c -> new SimpleStringProperty(Okna.text(c.getValue().getOddelenie())));
        tabulkaIngrediencie.setItems(ingrediencie);

        comboJednotka.setItems(FXCollections.observableArrayList(Jednotka.values()));
        comboJednotka.setConverter(Okna.enumConverter());
        comboOddelenie.setItems(FXCollections.observableArrayList(Oddelenie.values()));
        comboOddelenie.setConverter(Okna.enumConverter());
        // kliknutie na riadok naplní formulár → režim "upraviť"
        tabulkaIngrediencie.getSelectionModel().selectedItemProperty().addListener((obs, stary, novy) -> {
            if (novy != null) {
                poleNazov.setText(novy.getNazov());
                comboJednotka.setValue(novy.getJednotka());
                comboOddelenie.setValue(novy.getOddelenie());
            }
        });

        comboJednotka.setItems(FXCollections.observableArrayList(Jednotka.values()));
        comboOddelenie.setItems(FXCollections.observableArrayList(Oddelenie.values()));

        kategorie.setAll(kategoriaDao.getAll());   // DAO: všetky kategórie do zoznamu
        zoznamKategorii.setItems(kategorie);

        zoznamKategorii.getSelectionModel().selectedItemProperty().addListener((obs, stary, novy) -> {
            if (novy != null) poleKategoria.setText(novy.getNazov());
        });
    }

    @FXML
    void pridatIngredienciu() {
        Ingrediencia i = new Ingrediencia(); // id == null → INSERT
        if (!vyplnFormular(i)) return;
        Factory.INSTANCE.getIngredienciaDao().save(i);   // DAO: nová ingrediencia (INSERT)
        nacitajIngrediencie();
        vycierFormular();
    }

    @FXML
    void ulozitIngredienciu() {
        Ingrediencia vybrata = tabulkaIngrediencie.getSelectionModel().getSelectedItem();
        if (vybrata == null) return; // nie je vybraný riadok → režim pridať
        if (!vyplnFormular(vybrata)) return;
        Factory.INSTANCE.getIngredienciaDao().save(vybrata); // id != null → UPDATE
        nacitajIngrediencie();
    }

    @FXML
    void zmazatIngredienciu() {
        Ingrediencia vybrata = tabulkaIngrediencie.getSelectionModel().getSelectedItem();
        if (vybrata == null) return;
        try {
            Factory.INSTANCE.getIngredienciaDao().delete(vybrata.getId());   // DAO: zmazanie (ak je v recepte → EntityUndeletableException)
            ingrediencie.remove(vybrata);
            vycierFormular();
        } catch (EntityUndeletableException e) {
            new Alert(Alert.AlertType.WARNING, Okna.texty().getString("ingrediencie.nedaZmazat")).showAndWait();
        }
    }

    @FXML
    void pridatKategoriu() {
        String nazov = poleKategoria.getText().trim();
        if (nazov.isEmpty()) return;
        Kategoria k = new Kategoria();
        k.setNazov(nazov);
        Factory.INSTANCE.getKategoriaDao().save(k);   // DAO: nová kategória (INSERT)
        kategorie.setAll(Factory.INSTANCE.getKategoriaDao().getAll());
        poleKategoria.clear();
    }

    @FXML
    void premenovatKategoriu() {
        Kategoria vybrata = zoznamKategorii.getSelectionModel().getSelectedItem();
        String nazov = poleKategoria.getText().trim();
        if (vybrata == null || nazov.isEmpty()) return;
        vybrata.setNazov(nazov);
        Factory.INSTANCE.getKategoriaDao().save(vybrata);   // DAO: premenovanie (UPDATE)
        kategorie.setAll(Factory.INSTANCE.getKategoriaDao().getAll());
    }

    @FXML
    void zmazatKategoriu() {
        Kategoria vybrata = zoznamKategorii.getSelectionModel().getSelectedItem();
        if (vybrata == null) return;
        try {
            Factory.INSTANCE.getKategoriaDao().delete(vybrata.getId());   // DAO: zmazanie kategórie (recepty ostanú bez kategórie)
            kategorie.remove(vybrata);
            poleKategoria.clear();
        } catch (EntityUndeletableException e) {
            new Alert(Alert.AlertType.WARNING, Okna.texty().getString("kategoria.nedaZmazat")).showAndWait();
        }
    }

    /** Naplní ingredienciu z formulára. Vráti false, ak názov chýba. */
    private boolean vyplnFormular(Ingrediencia i) {
        String nazov = poleNazov.getText().trim();
        if (nazov.isEmpty() || comboJednotka.getValue() == null || comboOddelenie.getValue() == null) {
            new Alert(Alert.AlertType.WARNING, Okna.texty().getString("ingrediencie.neuplne")).showAndWait();
            return false;
        }
        i.setNazov(nazov);
        i.setJednotka(comboJednotka.getValue());
        i.setOddelenie(comboOddelenie.getValue());
        return true;
    }

    private void nacitajIngrediencie() {
        ingrediencie.setAll(Factory.INSTANCE.getIngredienciaDao().getAll());   // DAO: znova načítať tabuľku
    }

    private void vycierFormular() {
        poleNazov.clear();
        comboJednotka.setValue(null);
        comboOddelenie.setValue(null);
        tabulkaIngrediencie.getSelectionModel().clearSelection();
    }
}