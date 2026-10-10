package sk.upjs.ics.kucharka.gui;

import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        Okna.otvorHlavneOkno(stage, new HlavneOknoController());
    }
}
