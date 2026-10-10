package sk.upjs.ics.kucharka.entity;

import java.time.DayOfWeek;

/**
 * Jeden recept naplánovaný na jeden deň jedálnička, s počtom porcií.
 * Tabuľka: jedalnicek_polozka
 * <p>
 * V DB je deň uložený ako číslo 1–7. Prevod:
 * DayOfWeek.of(1) == MONDAY,   den.getValue() == 1
 */
public class JedalnicekPolozka {

    private Long id;
    private Long jedalnicekId;
    private DayOfWeek den;
    private Recept recept;
    /**
     * koľko porcií chceme uvariť (môže sa líšiť od recept.pocetPorcii!)
     */
    private int pocetPorcii;



    public int getPocetPorcii() {
        return pocetPorcii;
    }

    public Recept getRecept() {
        return recept;
    }

    public DayOfWeek getDen() {
        return den;
    }

    public Long getJedalnicekId() {
        return jedalnicekId;
    }

    public Long getId() {
        return id;
    }

    public void setPocetPorcii(int pocetPorcii) {
        this.pocetPorcii = pocetPorcii;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setJedalnicekId(Long jedalnicekId) {
        this.jedalnicekId = jedalnicekId;
    }

    public void setDen(DayOfWeek den) {
        this.den = den;
    }

    public void setRecept(Recept recept) {
        this.recept = recept;
    }
}
