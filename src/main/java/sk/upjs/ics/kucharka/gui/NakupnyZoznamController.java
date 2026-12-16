package sk.upjs.ics.kucharka.gui;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.cell.CheckBoxListCell;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.util.StringConverter;
import sk.upjs.ics.kucharka.Factory;
import sk.upjs.ics.kucharka.service.NakupnyZoznamService;
import sk.upjs.ics.kucharka.service.PolozkaNakupu;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Okno 5 – nákupný zoznam vypočítaný z jedálnička (obsah sa vypočíta z DB).
 *
 *  - zoznam s CheckBox-om pri každej položke, zoradený podľa oddelenia v obchode
 *  - "Pridať označené do špajze" – kúpené množstvá sa pripočítajú k zásobám
 *  - "Kopírovať ako text" – zoznam do schránky
 */
public class NakupnyZoznamController {

    private final long jedalnicekId;

    private final NakupnyZoznamService nakupnyZoznamService = Factory.INSTANCE.getNakupnyZoznamService();   // servis z Factory (počíta zoznam, sám volá DAO)

    /** Pre každú položku: je zaškrtnutá (kúpená)? */
    private final Map<PolozkaNakupu, BooleanProperty> kupene = new HashMap<>();

    @FXML
    private ListView<PolozkaNakupu> zoznamList;

    public NakupnyZoznamController(long jedalnicekId) {
        this.jedalnicekId = jedalnicekId;
    }

    @FXML
    void initialize() {
        zoznamList.setPlaceholder(new Label(Okna.text("nakup.prazdny")));
        // každý riadok = CheckBox + text položky
        zoznamList.setCellFactory(CheckBoxListCell.forListView(kupene::get, new StringConverter<>() {
            @Override
            public String toString(PolozkaNakupu p) {
                return popis(p);
            }

            @Override
            public PolozkaNakupu fromString(String text) {
                return null;
            }
        }));
        obnov();
    }

    private void obnov() {
        List<PolozkaNakupu> zoznam = nakupnyZoznamService.vytvorZoznam(jedalnicekId);   // servis: vypočíta nákupný zoznam
        kupene.clear();
        for (PolozkaNakupu p : zoznam) {
            kupene.put(p, new SimpleBooleanProperty(false));
        }
        zoznamList.getItems().setAll(zoznam);
    }

    /** "Mliečne výrobky: Mlieko – 180 ml" */
    private static String popis(PolozkaNakupu p) {
        return Okna.text(p.ingrediencia().getOddelenie()) + ": " + p.ingrediencia().getNazov()
                + " – " + Okna.mnozstvo(p.mnozstvo()) + " " + Okna.text(p.ingrediencia().getJednotka());
    }

    @FXML
    void onPridatDoSpajze(ActionEvent event) {
        List<PolozkaNakupu> oznacene = new ArrayList<>();
        for (PolozkaNakupu p : zoznamList.getItems()) {
            if (kupene.get(p).get()) {
                oznacene.add(p);
            }
        }
        if (oznacene.isEmpty()) {
            Okna.info("nakup.nicOznacene");
            return;
        }
        nakupnyZoznamService.pridajKupeneDoSpajze(oznacene);   // servis: kúpené pripočíta do špajze
        obnov();   // kúpené už máme doma → zo zoznamu zmiznú
    }

    @FXML
    void onKopirovat(ActionEvent event) {
        StringBuilder text = new StringBuilder();
        for (PolozkaNakupu p : zoznamList.getItems()) {
            text.append("- ").append(popis(p)).append("\n");
        }
        ClipboardContent obsah = new ClipboardContent();
        obsah.putString(text.toString());
        Clipboard.getSystemClipboard().setContent(obsah);
        Okna.info("nakup.skopirovane");
    }
}
