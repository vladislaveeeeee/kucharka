package sk.upjs.ics.kucharka.entity;

import java.util.ArrayList;
import java.util.List;

/**
 * Recept. Tabuľka: recept
 *
 * Vzťahy:
 *  - N:1 s Kategoria (veľa receptov má jednu kategóriu, kategória môže byť null)
 *  - M:N s Ingrediencia cez zoznam ReceptIngrediencia
 */
public class Recept {

    private Long id;
    private String nazov;
    private String postup;
    /** môže byť null, ak čas nepoznáme */
    private Integer casPripravyMin;
    /** pre koľko porcií sú uvedené množstvá ingrediencií */
    private int pocetPorcii;
    private Kategoria kategoria;
    private List<ReceptIngrediencia> ingrediencie = new ArrayList<>();

    // TODO: геттеры и сеттеры.

    // TODO: toString() → nazov (для ListView/ComboBox).
}
