package sk.upjs.ics.kucharka.service;

import sk.upjs.ics.kucharka.dao.ReceptDao;
import sk.upjs.ics.kucharka.dao.ZasobaDao;
import sk.upjs.ics.kucharka.entity.Recept;
import sk.upjs.ics.kucharka.entity.ReceptIngrediencia;
import sk.upjs.ics.kucharka.entity.Zasoba;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Logika okolo receptov, ktorá je viac než len CRUD.
 */
public class ReceptService {

    private final ReceptDao receptDao;
    private final ZasobaDao zasobaDao;

    /**
     * @param receptDao odkiaľ berieme recepty
     * @param zasobaDao odkiaľ berieme zásoby v špajzi
     */
    public ReceptService(ReceptDao receptDao, ZasobaDao zasobaDao) {
        this.receptDao = receptDao;
        this.zasobaDao = zasobaDao;
    }

    /**
     * "Čo uvarím z toho, čo mám doma?"
     * Vráti recepty, na ktoré sú v špajzi všetky ingrediencie v dostatočnom množstve.
     */
    public List<Recept> coMozemUvarit() {
        // špajza ako mapa: id ingrediencie → koľko jej mám
        Map<Long, Double> zasoby = new HashMap<>();
        for (Zasoba z : zasobaDao.getAll()) {
            zasoby.put(z.getIngrediencia().getId(), z.getMnozstvo());
        }

        List<Recept> vysledok = new ArrayList<>();
        for (Recept r : receptDao.getAll()) {
            // getAll vracia recepty BEZ ingrediencií → celý recept načítame cez getById
            Recept cely = receptDao.getById(r.getId());
            if (daSaUvarit(cely, zasoby)) {
                vysledok.add(cely);
            }
        }
        return vysledok;
    }

    /**
     * Dá sa recept uvariť (v pôvodnom počte porcií) zo zásob?
     * Statická a bez DB → jednoduché unit testy.
     *
     * @param zasoby ingrediencia id → množstvo v špajzi
     */
    public static boolean daSaUvarit(Recept recept, Map<Long, Double> zasoby) {
        // recept bez zadaných ingrediencií neponúkame – nevieme, či ho naozaj uvaríme
        if (recept.getIngrediencie().isEmpty()) {
            return false;
        }
        for (ReceptIngrediencia ri : recept.getIngrediencie()) {
            double mamDoma = zasoby.getOrDefault(ri.getIngrediencia().getId(), 0.0);
            if (mamDoma < ri.getMnozstvo()) {
                return false;   // stačí, že chýba jedna ingrediencia
            }
        }
        return true;
    }

    /**
     * Prepočíta množstvá ingrediencií na iný počet porcií.
     * Vráti NOVÝ objekt Recept – pôvodný sa nemení (inak by sa zmenil aj v zozname v GUI).
     * Metóda je pripravená a otestovaná, v GUI ju zatiaľ nepoužívame.
     * Dala by sa použiť v okne receptu na zobrazenie receptu pre iný počet porcií.
     */
    public static Recept prepocitajNaPorcie(Recept recept, int novyPocetPorcii) {
        if (novyPocetPorcii <= 0) {
            throw new IllegalArgumentException("Počet porcií musí byť väčší ako 0");
        }
        double pomer = (double) novyPocetPorcii / recept.getPocetPorcii();

        // kópia receptu – pôvodný objekt NEMENÍME
        Recept novy = new Recept();
        novy.setId(recept.getId());
        novy.setNazov(recept.getNazov());
        novy.setPostup(recept.getPostup());
        novy.setCasPripravyMin(recept.getCasPripravyMin());
        novy.setKategoria(recept.getKategoria());
        novy.setPocetPorcii(novyPocetPorcii);

        // nové riadky ingrediencií s prepočítaným množstvom
        List<ReceptIngrediencia> noveIngrediencie = new ArrayList<>();
        for (ReceptIngrediencia ri : recept.getIngrediencie()) {
            ReceptIngrediencia kopia = new ReceptIngrediencia();
            kopia.setReceptId(ri.getReceptId());
            kopia.setIngrediencia(ri.getIngrediencia());
            kopia.setMnozstvo(ri.getMnozstvo() * pomer);
            noveIngrediencie.add(kopia);
        }
        novy.setIngrediencie(noveIngrediencie);
        return novy;
    }
}
