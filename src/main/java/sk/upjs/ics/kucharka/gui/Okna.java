package sk.upjs.ics.kucharka.gui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.StringConverter;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Optional;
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

    /** Aktuálny jazyk. Pri štarte podľa systému; ak ho nepodporujeme, použije sa messages.properties (angličtina). */
    private static Locale jazyk = Locale.getDefault();

    private Okna() {
    }

    public static ResourceBundle texty() {
        return ResourceBundle.getBundle(BUNDLE, jazyk);
    }

    /** Aktuálne zvolený jazyk (napr. kvôli zvýrazneniu tlačidla SK / EN). */
    public static Locale getJazyk() {
        return jazyk;
    }

    /**
     * Prepne jazyk bez reštartu aplikácie.
     * Texty sa do okna dopĺňajú pri načítaní FXML, preto ostatné okná zavrieme
     * a hlavné okno načítame znova s novým jazykom.
     */
    public static void prepniJazyk(Stage hlavneOkno, Locale novyJazyk) {
        jazyk = novyJazyk;
        for (Window okno : new ArrayList<>(Window.getWindows())) {   // kópia – pri zatváraní sa zoznam mení
            if (okno != hlavneOkno && okno instanceof Stage stage) {
                stage.close();
            }
        }
        // zapamätáme si veľkosť okna – nová scéna by ho inak zmenšila na pôvodnú veľkosť
        double sirka = hlavneOkno.getWidth();
        double vyska = hlavneOkno.getHeight();
        boolean maximalizovane = hlavneOkno.isMaximized();

        otvorHlavneOkno(hlavneOkno, new HlavneOknoController());

        hlavneOkno.setWidth(sirka);
        hlavneOkno.setHeight(vyska);
        hlavneOkno.setMaximized(maximalizovane);
    }

    /** Hlavné okno – použije Stage, ktorý dostaneme od JavaFX v App.start(). */
    public static void otvorHlavneOkno(Stage stage, Object controller) {
        stage.setScene(new Scene(nacitaj("HlavneOkno.fxml", controller)));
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

    // ===== Pomocné metódy pre všetky okná =====

    /** Text z messages*.properties podľa kľúča. */
    public static String text(String kluc) {
        return texty().getString(kluc);
    }

    /** Preložený názov hodnoty enumu, napr. Jednotka.G → kľúč "jednotka.G" → "g". */
    public static String text(Enum<?> hodnota) {
        if (hodnota == null) {
            return "";
        }
        return text(hodnota.getClass().getSimpleName().toLowerCase() + "." + hodnota.name());
    }

    /** Prevodník pre ComboBox s enumom, aby sa zobrazoval preložený názov namiesto MLIECNE, G... */
    public static <T extends Enum<T>> StringConverter<T> enumConverter() {
        return new StringConverter<>() {
            @Override
            public String toString(T hodnota) {
                return text(hodnota);
            }

            @Override
            public T fromString(String text) {
                return null;   // ComboBox nie je editovateľný, netreba
            }
        };
    }

    /** Prečíta kladné číslo z textu (desatinná čiarka aj bodka). Vráti null, ak to nie je kladné číslo. */
    public static Double kladneCislo(String text) {
        if (text == null) {
            return null;
        }
        try {
            double cislo = Double.parseDouble(text.trim().replace(',', '.'));
            return cislo > 0 ? cislo : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Množstvo na zobrazenie: 1000.0 → "1000", 0.25 → "0.25", 33.333 → "33.33". */
    public static String mnozstvo(double mnozstvo) {
        return BigDecimal.valueOf(Math.round(mnozstvo * 100) / 100.0).stripTrailingZeros().toPlainString();
    }

    /** Chybové okno s textom z properties. */
    public static void chyba(String kluc) {
        chybaText(text(kluc));
    }

    /** Chybové okno s hotovým textom (napr. správa z výnimky). */
    public static void chybaText(String sprava) {
        Alert alert = new Alert(Alert.AlertType.ERROR, sprava, ButtonType.OK);
        alert.setHeaderText(null);
        alert.setTitle(text("spolocne.chyba"));
        alert.showAndWait();
    }

    /** Informačné okno s textom z properties. */
    public static void info(String kluc) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, text(kluc), ButtonType.OK);
        alert.setHeaderText(null);
        alert.setTitle(text("spolocne.info"));
        alert.showAndWait();
    }

    /** Otázka Áno/Nie. Vráti true, ak používateľ potvrdil. */
    public static boolean potvrd(String otazka) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, otazka, ButtonType.OK, ButtonType.CANCEL);
        alert.setHeaderText(null);
        alert.setTitle(text("spolocne.potvrdenie"));
        Optional<ButtonType> odpoved = alert.showAndWait();
        return odpoved.isPresent() && odpoved.get() == ButtonType.OK;
    }

    private static Parent nacitaj(String fxml, Object controller) {
        try {
            FXMLLoader loader = new FXMLLoader(Okna.class.getResource(fxml), texty());
            loader.setController(controller);
            Parent root = loader.load();
            root.getStylesheets().add(Okna.class.getResource(CSS).toExternalForm());
            return root;
        } catch (IOException e) {
            throw new RuntimeException("Nepodarilo sa načítať " + fxml, e);
        }
    }
}
