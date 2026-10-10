package sk.upjs.ics.kucharka.gui;

import javafx.fxml.FXML;

/**
 * Okno 3 – správa ingrediencií a kategórií (číselníky).
 *
 * Plán okna (TabPane s 2 záložkami):
 *  - Ingrediencie: TableView (názov, jednotka, oddelenie) + formulár
 *    (TextField názov, ComboBox<Jednotka>, ComboBox<Oddelenie>) + Pridať / Uložiť / Zmazať
 *  - Kategórie: ListView<Kategoria> + TextField + Pridať / Premenovať / Zmazať
 *
 * Pozor na mazanie ingrediencie použitej v recepte → EntityUndeletableException → Alert.
 */
public class IngrediencieController {

    @FXML
    void initialize() {
        // TODO
    }

    // TODO: @FXML metódy pre tlačidlá (onPridatIngredienciu, onZmazatIngredienciu, onPridatKategoriu, ...)
}
