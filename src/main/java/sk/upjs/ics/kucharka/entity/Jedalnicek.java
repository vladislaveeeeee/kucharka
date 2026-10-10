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



    public Long getId() {
        return id;
    }

    public String getNazov() {
        return nazov;
    }

    public LocalDate getDatumOd() {
        return datumOd;
    }

    public List<JedalnicekPolozka> getPolozky() {
        return polozky;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setNazov(String nazov) {
        this.nazov = nazov;
    }

    public void setDatumOd(LocalDate datumOd) {
        this.datumOd = datumOd;
    }

    public void setPolozky(List<JedalnicekPolozka> polozky) {
        this.polozky = polozky;
    }



    @Override
    public String toString() {
        return "Jedalnicek{" +
                "nazov='" + nazov + '\'' +
                '}';
    }
}
