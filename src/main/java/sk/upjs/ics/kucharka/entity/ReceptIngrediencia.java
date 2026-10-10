package sk.upjs.ics.kucharka.entity;

/**
 * Ingrediencia v konkrétnom recepte aj s množstvom (napr. 200 ml mlieka).
 * Je to "spojovacia" entita vzťahu M:N medzi Recept a Ingrediencia.
 * Tabuľka: recept_ingrediencia (primárny kľúč = recept_id + ingrediencia_id)
 */
public class ReceptIngrediencia {

    private Long receptId;
    private Ingrediencia ingrediencia;
    /** množstvo v jednotke ingrediencie, pre počet porcií receptu */
    private double mnozstvo;

    // TODO: геттеры и сеттеры.

    public Long getReceptId() {
        return receptId;
    }

    public Ingrediencia getIngrediencia() {
        return ingrediencia;
    }

    public double getMnozstvo() {
        return mnozstvo;
    }

    public void setReceptId(Long receptId) {
        this.receptId = receptId;
    }

    public void setIngrediencia(Ingrediencia ingrediencia) {
        this.ingrediencia = ingrediencia;
    }

    public void setMnozstvo(double mnozstvo) {
        this.mnozstvo = mnozstvo;
    }



    @Override
    public String toString() {
        return "ReceptIngrediencia{" +
                "mnozstvo=" + mnozstvo +
                ", ingrediencia=" + ingrediencia +
                ", receptId=" + receptId +
                '}';
    }
}
