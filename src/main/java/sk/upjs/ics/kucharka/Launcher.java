package sk.upjs.ics.kucharka;

import javafx.application.Application;
import sk.upjs.ics.kucharka.entity.Kategoria;
import sk.upjs.ics.kucharka.gui.App;

/**
 * Spúšťacia trieda. Existuje preto, lebo ak sa spustí priamo trieda,
 * ktorá dedí od Application, bez modulov, Java hlási
 * "JavaFX runtime components are missing". Cez túto triedu to funguje
 * aj v IntelliJ (zelená šípka), aj cez "mvn clean javafx:run".
 */
public class Launcher {

    public static void main(String[] args) {

        Application.launch(App.class, args);

    }
}
