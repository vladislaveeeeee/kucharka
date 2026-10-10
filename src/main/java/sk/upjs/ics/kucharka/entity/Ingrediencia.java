package sk.upjs.ics.kucharka.entity;

import java.util.Objects;

/**
 * Surovina, ktorú možno použiť v receptoch, napr. "Mlieko" v ml.
 * Tabuľka: ingrediencia
 */
public class Ingrediencia {

    private Long id;
    private String nazov;
    private Jednotka jednotka;
    private Oddelenie oddelenie;

    public Long getId() {
        return id;
    }

    public String getNazov() {
        return nazov;
    }

    public Jednotka getJednotka() {
        return jednotka;
    }

    public Oddelenie getOddelenie() {
        return oddelenie;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setNazov(String nazov) {
        this.nazov = nazov;
    }

    public void setJednotka(Jednotka jednotka) {
        this.jednotka = jednotka;
    }

    public void setOddelenie(Oddelenie oddelenie) {
        this.oddelenie = oddelenie;
    }

    @Override
    public String toString() {
        return nazov + " (" + jednotka + ")";
    }



    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Ingrediencia that = (Ingrediencia) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
