package sk.upjs.ics.kucharka.entity;

import java.time.DayOfWeek;

/**
 * Jeden recept naplánovaný na jeden deň jedálnička, s počtom porcií.
 * Tabuľka: jedalnicek_polozka
 *
 * V DB je deň uložený ako číslo 1–7. Prevod:
 *   DayOfWeek.of(1) == MONDAY,   den.getValue() == 1
 */
public class JedalnicekPolozka {

    private Long id;
    private Long jedalnicekId;
    private DayOfWeek den;
    private Recept recept;
    /** koľko porcií chceme uvariť (môže sa líšiť od recept.pocetPorcii!) */
    private int pocetPorcii;

    // TODO: геттеры и сеттеры.
}
