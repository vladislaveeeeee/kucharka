package sk.upjs.ics.kucharka.gui;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import sk.upjs.ics.kucharka.Factory;
import sk.upjs.ics.kucharka.dao.ZasobaDao;
import sk.upjs.ics.kucharka.entity.Ingrediencia;
import sk.upjs.ics.kucharka.entity.Zasoba;

/**
 * Okno 6 – špajza (čo mám doma).
 *
 * TableView<Zasoba> (ingrediencia, množstvo, jednotka),
 * ComboBox<Ingrediencia> + TextField množstvo + Pridať, tlačidlo Odstrániť,
 * vyhľadávanie cez FilteredList.
 */
public class SpajzaController {

    @FXML private TableView<Zasoba> tabulka;
    @FXML private TableColumn<Zasoba, String> stlpecIngrediencia;
    @FXML private TableColumn<Zasoba, Double> stlpecMnozstvo;
    @FXML private TableColumn<Zasoba, String> stlpecJednotka;
    @FXML private TextField poleHladaj;
    @FXML private ComboBox<Ingrediencia> comboIngrediencia;
    @FXML private TextField poleMnozstvo;
    @FXML private Button btnPridat;
    @FXML private Button btnZmazat;

    /** Všetky zásoby načítané z DB – nad ňou beží FilteredList pre vyhľadávanie. */
    private final ObservableList<Zasoba> zasoby = FXCollections.observableArrayList();

    @FXML
    void initialize() {
        tabulka.getStylesheets().add(getClass().getResource("/sk/upjs/ics/kucharka/css/spajza-okno.css").toExternalForm());
        ZasobaDao zasobaDao = Factory.INSTANCE.getZasobaDao();   // DAO z Factory

        // načítaj špajzu z databázy
        zasoby.setAll(zasobaDao.getAll());   // DAO: všetky zásoby do tabuľky

        // každému stĺpcu povedz, ktorú hodnotu z riadku Zasoba zobraziť
        stlpecIngrediencia.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getIngrediencia().getNazov()));
        stlpecMnozstvo.setCellValueFactory(c ->
                new SimpleDoubleProperty(c.getValue().getMnozstvo()).asObject());
        stlpecJednotka.setCellValueFactory(c ->
                new SimpleStringProperty(Okna.text(c.getValue().getIngrediencia().getJednotka())));

        // vyhľadávanie: FilteredList automaticky filtruje podľa textu v poleHladaj
        FilteredList<Zasoba> filtrovane = new FilteredList<>(zasoby, z -> true);
        tabulka.setItems(filtrovane);
        poleHladaj.textProperty().addListener((obs, stary, novy) ->
                filtrovane.setPredicate(z -> z.getIngrediencia().getNazov()
                        .toLowerCase().contains(novy.toLowerCase())));

        // do comboboxu načítaj všetky ingrediencie
        comboIngrediencia.setItems(FXCollections.observableArrayList(
                Factory.INSTANCE.getIngredienciaDao().getAll()));
    }

    @FXML
    void pridat() {
        Ingrediencia vybrata = comboIngrediencia.getValue();
        if (vybrata == null) {
            return; // užívateľ nič nevybral v comboboxe
        }

        double mnozstvo;
        try {
            // replace(",", ".") – aby fungovala aj čiarka ako desatinný oddeľovač
            mnozstvo = Double.parseDouble(poleMnozstvo.getText().trim().replace(",", "."));
        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.WARNING,
                    Okna.texty().getString("spajza.zleMnozstvo")).showAndWait();
            return;
        }

        Zasoba z = new Zasoba();
        z.setIngrediencia(vybrata);
        z.setMnozstvo(mnozstvo);

        // save() je upsert: ak ingredienciu už máme, aktualizuje množstvo, inak pridá novú
        Factory.INSTANCE.getZasobaDao().save(z);   // DAO: pridať alebo zmeniť zásobu (upsert)

        // znovu načítaj tabuľku z DB, aby sa zobrazila zmena
        zasoby.setAll(Factory.INSTANCE.getZasobaDao().getAll());   // DAO: znova načítať tabuľku
        poleMnozstvo.clear();
    }

    @FXML
    void zmazat() {
        Zasoba vybrata = tabulka.getSelectionModel().getSelectedItem();
        if (vybrata == null) {
            return; // nie je vybraný žiadny riadok
        }

        Factory.INSTANCE.getZasobaDao().delete(vybrata.getIngrediencia().getId());   // DAO: odobrať zo špajze
        zasoby.remove(vybrata);
    }
}