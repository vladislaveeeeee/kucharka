package sk.upjs.ics.kucharka.entity;

/**
 * Koľko danej ingrediencie máme doma v špajzi.
 * Tabuľka: zasoba – vzťah 1:1 s ingredienciou (ingrediencia_id je zároveň primárny kľúč).
 */
public class Zasoba {

    private Ingrediencia ingrediencia;
    private double mnozstvo;

    // TODO: геттеры и сеттеры.
}
