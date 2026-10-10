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

    // TODO: toString() → например "200.0 ML Mlieko".
}
