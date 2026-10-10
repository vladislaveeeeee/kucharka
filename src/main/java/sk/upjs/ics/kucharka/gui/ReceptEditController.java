package sk.upjs.ics.kucharka.gui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import sk.upjs.ics.kucharka.entity.Recept;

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

    /** null = vytvárame nový recept */
    private final Recept recept;

    public ReceptEditController(Recept recept) {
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
