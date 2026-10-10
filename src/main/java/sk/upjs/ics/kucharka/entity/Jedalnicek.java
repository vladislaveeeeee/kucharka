package sk.upjs.ics.kucharka.entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Týždenný jedálniček, napr. "Týždeň 12.10. – 18.10.".
 * Tabuľka: jedalnicek
 * Vzťah 1:N s JedalnicekPolozka.
 */
public class Jedalnicek {

    private Long id;
    private String nazov;
    private LocalDate datumOd;
    private List<JedalnicekPolozka> polozky = new ArrayList<>();

    // TODO: геттеры и сеттеры.

    // TODO: toString() → nazov.
}
