package sk.upjs.ics.kucharka.gui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.stage.Stage;
import sk.upjs.ics.kucharka.Factory;
import sk.upjs.ics.kucharka.dao.ReceptDao;
import sk.upjs.ics.kucharka.entity.Ingrediencia;
import sk.upjs.ics.kucharka.entity.Kategoria;
import sk.upjs.ics.kucharka.entity.Recept;
import sk.upjs.ics.kucharka.entity.ReceptIngrediencia;

import java.util.ArrayList;

/**
 * Okno 2 – vytvorenie / úprava receptu.
 *
 *  - názov, kategória, čas, porcie, postup
 *  - tabuľka ingrediencií s množstvom + pridať / odobrať
 *  - Uložiť uloží recept AJ s ingredienciami (ReceptDao.save)
 */
public class ReceptEditController {

    /** null = vytvárame nový recept */
    private final Recept recept;

    private final ReceptDao receptDao = Factory.INSTANCE.getReceptDao();   // DAO z Factory – na uloženie receptu

    /** Ingrediencie, ktoré sú práve v tabuľke (uložia sa až po kliknutí na Uložiť). */
    private final ObservableList<ReceptIngrediencia> ingrediencie = FXCollections.observableArrayList();

    @FXML
    private TextField nazovField;
    @FXML
    private ComboBox<Kategoria> kategoriaComboBox;
    @FXML
    private Spinner<Integer> casSpinner;
    @FXML
    private Spinner<Integer> porcieSpinner;
    @FXML
    private TextArea postupArea;
    @FXML
    private TableView<ReceptIngrediencia> ingrediencieTable;
    @FXML
    private TableColumn<ReceptIngrediencia, String> ingredienciaColumn;
    @FXML
    private TableColumn<ReceptIngrediencia, String> mnozstvoColumn;
    @FXML
    private TableColumn<ReceptIngrediencia, String> jednotkaColumn;
    @FXML
    private ComboBox<Ingrediencia> novaIngredienciaComboBox;
    @FXML
    private TextField mnozstvoField;

    public ReceptEditController(Recept recept) {
        this.recept = recept;
    }

    @FXML
    void initialize() {
        kategoriaComboBox.getItems().setAll(Factory.INSTANCE.getKategoriaDao().getAll());   // DAO: kategórie do ComboBoxu
        novaIngredienciaComboBox.getItems().setAll(Factory.INSTANCE.getIngredienciaDao().getAll());   // DAO: ingrediencie do ComboBoxu

        casSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 600, 30, 5));
        porcieSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 50, 4));

        ingredienciaColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getIngrediencia().getNazov()));
        mnozstvoColumn.setCellValueFactory(c -> new SimpleStringProperty(Okna.mnozstvo(c.getValue().getMnozstvo())));
        jednotkaColumn.setCellValueFactory(c -> new SimpleStringProperty(Okna.text(c.getValue().getIngrediencia().getJednotka())));
        ingrediencieTable.setItems(ingrediencie);

        // úprava existujúceho receptu → predvyplníme polia
        if (recept != null) {
            nazovField.setText(recept.getNazov());
            if (recept.getKategoria() != null) {
                // v ComboBox-e vyberieme tú istú kategóriu (porovnávame podľa id)
                for (Kategoria k : kategoriaComboBox.getItems()) {
                    if (k.getId().equals(recept.getKategoria().getId())) {
                        kategoriaComboBox.setValue(k);
                    }
                }
            }
            casSpinner.getValueFactory().setValue(recept.getCasPripravyMin() == null ? 0 : recept.getCasPripravyMin());
            porcieSpinner.getValueFactory().setValue(recept.getPocetPorcii());
            postupArea.setText(recept.getPostup());
            ingrediencie.setAll(recept.getIngrediencie());
        }
    }

    @FXML
    void onPridatIngredienciu(ActionEvent event) {
        Ingrediencia vybrana = novaIngredienciaComboBox.getValue();
        if (vybrana == null) {
            Okna.chyba("chyba.vyberIngredienciu");
            return;
        }
        Double mnozstvo = Okna.kladneCislo(mnozstvoField.getText());
        if (mnozstvo == null) {
            Okna.chyba("chyba.mnozstvo");
            return;
        }
        // ak už ingrediencia v recepte je, iba zmeníme jej množstvo
        for (ReceptIngrediencia ri : ingrediencie) {
            if (ri.getIngrediencia().getId().equals(vybrana.getId())) {
                ri.setMnozstvo(mnozstvo);
                ingrediencieTable.refresh();
                mnozstvoField.clear();
                return;
            }
        }
        ReceptIngrediencia nova = new ReceptIngrediencia();
        nova.setIngrediencia(vybrana);
        nova.setMnozstvo(mnozstvo);
        ingrediencie.add(nova);
        mnozstvoField.clear();
    }

    @FXML
    void onOdobratIngredienciu(ActionEvent event) {
        ReceptIngrediencia vybrana = ingrediencieTable.getSelectionModel().getSelectedItem();
        if (vybrana != null) {
            ingrediencie.remove(vybrana);
        }
    }

    @FXML
    void onUlozit(ActionEvent event) {
        String nazov = nazovField.getText() == null ? "" : nazovField.getText().trim();
        if (nazov.isEmpty()) {
            Okna.chyba("chyba.nazovPrazdny");
            return;
        }
        if (ingrediencie.isEmpty()) {
            Okna.chyba("chyba.receptBezIngrediencii");
            return;
        }

        Recept r = recept != null ? recept : new Recept();
        r.setNazov(nazov);
        r.setKategoria(kategoriaComboBox.getValue());
        int cas = casSpinner.getValue();
        r.setCasPripravyMin(cas == 0 ? null : cas);   // 0 = čas neuvedený (v DB NULL)
        r.setPocetPorcii(porcieSpinner.getValue());
        r.setPostup(postupArea.getText());
        r.setIngrediencie(new ArrayList<>(ingrediencie));

        receptDao.save(r);   // DAO: INSERT alebo UPDATE receptu aj s ingredienciami
        zavriet(event);
    }

    @FXML
    void onZrusit(ActionEvent event) {
        zavriet(event);
    }

    private static void zavriet(ActionEvent event) {
        ((Stage) ((Node) event.getSource()).getScene().getWindow()).close();
    }
}
