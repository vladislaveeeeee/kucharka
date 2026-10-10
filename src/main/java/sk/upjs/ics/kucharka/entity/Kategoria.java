package sk.upjs.ics.kucharka.entity;

/**
 * Kategória receptu, napr. "Polievka", "Hlavné jedlo", "Dezert".
 * Tabuľka: kategoria
 */
public class Kategoria {

    /** null = entita ešte nie je uložená v databáze */
    private Long id;
    private String nazov;

    // TODO: сгенерируй в IntelliJ (Cmd+N → Getter and Setter) геттеры и сеттеры для всех полей.

    // TODO: переопредели toString() так, чтобы он возвращал nazov —
    //  тогда ComboBox<Kategoria> в GUI будет сразу показывать название.
}
