package sk.upjs.ics.kucharka.gui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;

/**
 * Okno 4 – týždenný jedálniček.
 *
 * Plán okna:
 *  - hore: ComboBox<Jedalnicek> + tlačidlá Nový / Zmazať jedálniček, DatePicker datumOd
 *  - stred: 7 stĺpcov (Po–Ne), v každom ListView s receptami toho dňa
 *    (alebo jednoduchšie: TableView<JedalnicekPolozka> so stĺpcami deň, recept, porcie)
 *  - pridanie: ComboBox<DayOfWeek>, ComboBox<Recept>, Spinner porcie, Pridať
 *  - tlačidlo "Nákupný zoznam" → otvorí NakupnyZoznamOkno pre vybraný jedálniček
 */
public class JedalnicekController {

    @FXML
    void initialize() {
        // TODO
    }

    @FXML
    void onNakupnyZoznam(ActionEvent event) {
        // TODO: Okna.otvor("NakupnyZoznamOkno.fxml", new NakupnyZoznamController(vybranyJedalnicekId), ...)
    }

    // TODO: ďalšie @FXML metódy
}
