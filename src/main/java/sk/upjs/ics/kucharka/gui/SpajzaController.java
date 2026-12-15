package sk.upjs.ics.kucharka.gui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import sk.upjs.ics.kucharka.Factory;
import sk.upjs.ics.kucharka.dao.ZasobaDao;
import sk.upjs.ics.kucharka.entity.Ingrediencia;
import sk.upjs.ics.kucharka.entity.Zasoba;

/**
 * Okno 6 – špajza (čo mám doma).
 *
 *  - tabuľka zásob + rýchle vyhľadávanie (FilteredList)
 *  - ingrediencia + množstvo → Uložiť množstvo (nová zásoba alebo zmena), Odobrať
 */
public class SpajzaController {

    private final ZasobaDao zasobaDao = Factory.INSTANCE.getZasobaDao();

    /** Všetky zásoby z DB. */
    private final ObservableList<Zasoba> zasoby = FXCollections.observableArrayList();
    /** Zásoby, ktoré vyhovujú textu vo vyhľadávaní – tie sa zobrazujú v tabuľke. */
    private final FilteredList<Zasoba> filtrovane = new FilteredList<>(zasoby);

    @FXML
    private TextField hladatField;
    @FXML
    private TableView<Zasoba> zasobyTable;
    @FXML
    private TableColumn<Zasoba, String> ingredienciaColumn;
    @FXML
    private TableColumn<Zasoba, String> mnozstvoColumn;
    @FXML
    private TableColumn<Zasoba, String> jednotkaColumn;
    @FXML
    private ComboBox<Ingrediencia> ingredienciaComboBox;
    @FXML
    private TextField mnozstvoField;

    @FXML
    void initialize() {
        ingredienciaColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getIngrediencia().getNazov()));
        mnozstvoColumn.setCellValueFactory(c -> new SimpleStringProperty(Okna.mnozstvo(c.getValue().getMnozstvo())));
        jednotkaColumn.setCellValueFactory(c -> new SimpleStringProperty(Okna.text(c.getValue().getIngrediencia().getJednotka())));
        zasobyTable.setItems(filtrovane);

        ingredienciaComboBox.getItems().setAll(Factory.INSTANCE.getIngredienciaDao().getAll());

        // vyhľadávanie: pri každom písmene zmeníme podmienku filtra
        hladatField.textProperty().addListener((obs, stary, novy) -> {
            String hladane = novy == null ? "" : novy.trim().toLowerCase();
            filtrovane.setPredicate(z -> hladane.isEmpty()
                    || z.getIngrediencia().getNazov().toLowerCase().contains(hladane));
        });

        // kliknutie na riadok → ingrediencia a množstvo do formulára
        zasobyTable.getSelectionModel().selectedItemProperty().addListener((obs, stara, nova) -> {
            if (nova != null) {
                for (Ingrediencia i : ingredienciaComboBox.getItems()) {
                    if (i.getId().equals(nova.getIngrediencia().getId())) {
                        ingredienciaComboBox.setValue(i);
                    }
                }
                mnozstvoField.setText(Okna.mnozstvo(nova.getMnozstvo()));
            }
        });

        obnov();
    }

    private void obnov() {
        zasoby.setAll(zasobaDao.getAll());
    }

    @FXML
    void onUlozit(ActionEvent event) {
        Ingrediencia ingrediencia = ingredienciaComboBox.getValue();
        if (ingrediencia == null) {
            Okna.chyba("chyba.vyberIngredienciu");
            return;
        }
        Double mnozstvo = Okna.kladneCislo(mnozstvoField.getText());
        if (mnozstvo == null) {
            Okna.chyba("chyba.mnozstvo");
            return;
        }
        Zasoba z = new Zasoba();
        z.setIngrediencia(ingrediencia);
        z.setMnozstvo(mnozstvo);
        zasobaDao.save(z);   // upsert: nová zásoba alebo nové množstvo
        mnozstvoField.clear();
        obnov();
    }

    @FXML
    void onOdstranit(ActionEvent event) {
        Zasoba vybrana = zasobyTable.getSelectionModel().getSelectedItem();
        if (vybrana == null) {
            Okna.chyba("chyba.nicVybrane");
            return;
        }
        zasobaDao.delete(vybrana.getIngrediencia().getId());
        mnozstvoField.clear();
        obnov();
    }
}
