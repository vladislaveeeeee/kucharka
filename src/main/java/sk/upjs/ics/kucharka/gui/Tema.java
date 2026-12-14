package sk.upjs.ics.kucharka.gui;

import javafx.scene.Scene;
import javafx.stage.Window;

/**
 * Prepínanie svetlej/tmavej témy.
 *
 * Tmavá téma je jeden extra CSS súbor (css/tmava.css), ktorý sa pridá
 * ku každému otvorenému oknu. Okna, čo sa otvoria neskôr, ho dostanú cez Okna.
 */
public final class Tema {

    private static final String TMAVA = "/sk/upjs/ics/kucharka/css/tmava.css";

    private static boolean tmavy = false;

    private Tema() {
    }

    public static boolean jeTmavy() {
        return tmavy;
    }

    /** Prepne režim na všetkých práve otvorených oknách. */
    public static void prepni() {
        tmavy = !tmavy;
        String url = Tema.class.getResource(TMAVA).toExternalForm();
        for (Window w : Window.getWindows()) {
            if (w.getScene() != null) {
                aplikuj(w.getScene(), url);
            }
        }
    }

    /** Aplikuje aktuálny režim na scénu – volá Okna pri otváraní nového okna. */
    public static void aplikuj(Scene scene) {
        if (tmavy) {
            aplikuj(scene, Tema.class.getResource(TMAVA).toExternalForm());
        }
    }

    private static void aplikuj(Scene scene, String url) {
        if (tmavy) {
            if (!scene.getStylesheets().contains(url)) {
                scene.getStylesheets().add(url);
            }
        } else {
            scene.getStylesheets().remove(url);
        }
    }
}
