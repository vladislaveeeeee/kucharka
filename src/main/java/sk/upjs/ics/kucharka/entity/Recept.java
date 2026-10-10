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

    public Long getId() {
        return id;
    }

    public String getNazov() {
        return nazov;
    }

    public String getPostup() {
        return postup;
    }

    public Integer getCasPripravyMin() {
        return casPripravyMin;
    }

    public int getPocetPorcii() {
        return pocetPorcii;
    }

    public Kategoria getKategoria() {
        return kategoria;
    }

    public List<ReceptIngrediencia> getIngrediencie() {
        return ingrediencie;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setNazov(String nazov) {
        this.nazov = nazov;
    }

    public void setPostup(String postup) {
        this.postup = postup;
    }

    public void setCasPripravyMin(Integer casPripravyMin) {
        this.casPripravyMin = casPripravyMin;
    }

    public void setPocetPorcii(int pocetPorcii) {
        this.pocetPorcii = pocetPorcii;
    }

    public void setKategoria(Kategoria kategoria) {
        this.kategoria = kategoria;
    }

    public void setIngrediencie(List<ReceptIngrediencia> ingrediencie) {
        this.ingrediencie = ingrediencie;
    }




    @Override
    public String toString() {
        return "Recept{" +
                "nazov='" + nazov + '\'' +
                '}';
    }
}
