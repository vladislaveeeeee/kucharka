package sk.upjs.ics.kucharka.gui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;

/**
 * Okno 5 – nákupný zoznam vypočítaný z jedálnička (obsah sa "vypočíta z DB" → netriviálne okno).
 *
 * Plán okna:
 *  - zoznam zoskupený podľa oddelenia: TreeView (oddelenie → položky) alebo ListView s CheckBox-mi
 *  - každá položka: CheckBox "kúpené", názov, množstvo, jednotka
 *  - tlačidlá: "Pridať kúpené do špajze", "Kopírovať ako text" (do schránky – Clipboard)
 */
public class NakupnyZoznamController {

    private final long jedalnicekId;

    public NakupnyZoznamController(long jedalnicekId) {
        this.jedalnicekId = jedalnicekId;
    }

    @FXML
    void initialize() {
        // TODO: nakupnyZoznamService.vytvorZoznam(jedalnicekId) → zobraziť
    }

    @FXML
    void onPridatDoSpajze(ActionEvent event) {
        // TODO: vyber zaškrtnuté položky → nakupnyZoznamService.pridajKupeneDoSpajze(...) → obnov zoznam
    }

    @FXML
    void onKopirovat(ActionEvent event) {
        // TODO: poskladať text a vložiť do Clipboard.getSystemClipboard()
    }
}
