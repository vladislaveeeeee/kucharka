package sk.upjs.ics.kucharka.gui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import sk.upjs.ics.kucharka.entity.Ingrediencia;
import sk.upjs.ics.kucharka.entity.Kategoria;
import sk.upjs.ics.kucharka.entity.Recept;
import sk.upjs.ics.kucharka.entity.ReceptIngrediencia;

/**
 * Okno 2 – vytvorenie / úprava receptu.
 *
 * Plán okna:
 *  - TextField názov, ComboBox<Kategoria>, Spinner čas, Spinner porcie, TextArea postup
 *  - TableView<ReceptIngrediencia> (ingrediencia, množstvo, jednotka)
 *    + pod ňou ComboBox<Ingrediencia>, TextField množstvo, tlačidlo Pridať, tlačidlo Odobrať
 *  - Uložiť / Zrušiť
 *
 * Tip (3. prednáška – MVC, Property): môžeš si urobiť ReceptFxModel s StringProperty/IntegerProperty
 * a ovládacie prvky naň nabindovať (bindBidirectional). Pri uložení z modelu poskladáš Recept.
 */
public class ReceptEditController {
    @FXML private TextField poleNazov;
    @FXML private ComboBox<Kategoria> comboKategoria;
    @FXML private Spinner<Integer> spinnerCas;
    @FXML private Spinner<Integer> spinnerPorcie;
    @FXML private TextArea areaPostup;
    @FXML private TableView<ReceptIngrediencia> tabulkaIngrediencie;
    @FXML private TableColumn<ReceptIngrediencia, String> stlpecIngrediencia;
    @FXML private TableColumn<ReceptIngrediencia, Double> stlpecMnozstvo;
    @FXML private TableColumn<ReceptIngrediencia, String> stlpecJednotka;
    @FXML private ComboBox<Ingrediencia> comboIngrediencia;
    @FXML private TextField poleMnozstvo;

    private final long jedalnicekId;
    /** null = vytvárame nový recept */
    private final Recept recept;

    public ReceptEditController(long jedalnicekId, Recept recept) {
        this.jedalnicekId = jedalnicekId;
        this.recept = recept;
    }

    @FXML
    void initialize() {
        // TODO: ak recept != null, predvyplniť polia
    }

    @FXML
    void onPridatIngredienciu(ActionEvent event) {
        // TODO: skontroluj, že množstvo je kladné číslo (inak Alert), pridaj riadok do tabuľky
    }

    @FXML
    void onOdobratIngredienciu(ActionEvent event) {
        // TODO
    }

    @FXML
    void onUlozit(ActionEvent event) {
        // TODO: validácia (názov nesmie byť prázdny, aspoň 1 ingrediencia) → receptDao.save(...) → zavrieť okno
        //  zavretie: ((Stage) ((Node) event.getSource()).getScene().getWindow()).close();
    }

    @FXML
    void onZrusit(ActionEvent event) {
        // TODO: zavrieť okno bez uloženia
    }
}
