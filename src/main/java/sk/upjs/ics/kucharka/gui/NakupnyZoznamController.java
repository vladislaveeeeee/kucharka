package sk.upjs.ics.kucharka.gui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TreeView;

/**
 * Okno 5 – nákupný zoznam vypočítaný z jedálnička.
 *
 * Strom zoskupený podľa oddelenia (TreeView: oddelenie → PolozkaNakupu),
 * zaškrtávanie kúpených položiek, tlačidlá „do špajze“ a „kopírovať ako text“.
 * Logiku (výpočet zoznamu, zaškrtávanie, špajza, clipboard) doplní Vladyslav.
 */
public class NakupnyZoznamController {

    @FXML private TreeView<Object> stromZoznamu;

    private final long jedalnicekId;

    public NakupnyZoznamController(long jedalnicekId) {
        this.jedalnicekId = jedalnicekId;
    }

    @FXML
    void initialize() {
        // TODO (Vladyslav): Factory.INSTANCE.getNakupnyZoznamService().vytvorZoznam(jedalnicekId)
        //  → naplniť stromZoznamu: root (hidden) → deti = Oddelenie → deti položiek = PolozkaNakupu
    }

    @FXML
    void onPridatDoSpajze(ActionEvent event) {
        // TODO (Vladyslav): zaškrtnuté položky → pridať do špajze cez ZasobaDao → obnoviť zoznam
    }

    @FXML
    void onKopirovat(ActionEvent event) {
        // TODO (Vladyslav): poskladať text zoznamu → Clipboard.getSystemClipboard().setContent(...)
    }
}