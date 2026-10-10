package sk.upjs.ics.kucharka.entity;

/**
 * Kategória receptu, napr. "Polievka", "Hlavné jedlo", "Dezert".
 * Tabuľka: kategoria
 */
public class Kategoria {

    /**
     * null = entita ešte nie je uložená v databáze
     */
    private Long id;
    private String nazov;


    public Long getId() {
        return id;
    }

    public String getNazov() {
        return nazov;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setNazov(String nazov) {
        this.nazov = nazov;
    }


    @Override
    public String toString() {
        return nazov;
    }
}
