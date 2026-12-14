package sk.upjs.ics.kucharka.gui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.util.Locale;
import java.util.ResourceBundle;

/**
 * Pomocná trieda na otváranie okien, aby sa ten istý kód neopakoval v každom kontroléri.
 *
 * Kontrolér sa NEuvádza v FXML (fx:controller), ale vytvoríme ho sami a nastavíme cez
 * loader.setController(...). Výhoda: môžeme mu cez konštruktor poslať dáta,
 * napr. new ReceptEditController(recept).
 *
 * Texty v FXML píš ako text="%kluc" – hodnota sa doplní z i18n/messages*.properties.
 */
public final class Okna {

    private static final String BUNDLE = "sk.upjs.ics.kucharka.i18n.messages";
    private static final String CSS = "/sk/upjs/ics/kucharka/css/aplikacia.css";
    private static final String OKNA_CSS = "/sk/upjs/ics/kucharka/css/okna.css";

    /** Aktuálny jazyk. Pri štarte podľa systému; ak ho nepodporujeme, použije sa messages.properties (angličtina). */
    private static Locale jazyk = Locale.getDefault();

    private Okna() {
    }

    public static ResourceBundle texty() {
        return ResourceBundle.getBundle(BUNDLE, jazyk);
    }

    public static void setJazyk(Locale novyJazyk) {
        jazyk = novyJazyk;
        // TODO (viacjazyčnosť): znovu načítať otvorené okná, aby sa jazyk zmenil bez reštartu aplikácie.
    }

    /** Hlavné okno – použije Stage, ktorý dostaneme od JavaFX v App.start(). */
    public static void otvorHlavneOkno(Stage stage, Object controller) {
        stage.setScene(new Scene(nacitaj("HlavneOkno.fxml", controller)));
        Tema.aplikuj(stage.getScene());
        stage.setTitle(texty().getString("hlavne.titulok"));
        stage.show();
    }

    /**
     * Otvorí nové okno.
     *
     * @param fxml       názov súboru v resources/.../gui, napr. "SpajzaOkno.fxml"
     * @param controller inštancia kontroléra
     * @param titulokKey kľúč titulku v messages.properties
     * @param owner      okno, z ktorého otvárame (napr. tlacidlo.getScene().getWindow())
     * @param modalne    true = kým sa okno nezavrie, nedá sa klikať do pôvodného okna
     *                   a metóda počká (showAndWait) – vhodné pre editačné okná
     */
    public static Stage otvor(String fxml, Object controller, String titulokKey, Window owner, boolean modalne) {
        Stage stage = new Stage();
        stage.setScene(new Scene(nacitaj(fxml, controller)));
        Tema.aplikuj(stage.getScene());
        stage.setTitle(texty().getString(titulokKey));
        stage.initOwner(owner);
        if (modalne) {
            stage.initModality(Modality.WINDOW_MODAL);
            stage.showAndWait();
        } else {
            stage.show();
        }
        return stage;
    }

    private static Parent nacitaj(String fxml, Object controller) {
        try {
            FXMLLoader loader = new FXMLLoader(Okna.class.getResource(fxml), texty());
            loader.setController(controller);
            Parent root = loader.load();
            root.getStylesheets().add(Okna.class.getResource(CSS).toExternalForm());
            root.getStylesheets().add(Okna.class.getResource(OKNA_CSS).toExternalForm());
            return root;
        } catch (IOException e) {
            throw new RuntimeException("Nepodarilo sa načítať " + fxml, e);
        }
    }
}
