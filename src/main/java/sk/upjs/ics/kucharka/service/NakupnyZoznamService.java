package sk.upjs.ics.kucharka.service;

import sk.upjs.ics.kucharka.dao.JedalnicekDao;
import sk.upjs.ics.kucharka.dao.ZasobaDao;
import sk.upjs.ics.kucharka.entity.Ingrediencia;
import sk.upjs.ics.kucharka.entity.Jedalnicek;
import sk.upjs.ics.kucharka.entity.JedalnicekPolozka;
import sk.upjs.ics.kucharka.entity.Recept;
import sk.upjs.ics.kucharka.entity.ReceptIngrediencia;
import sk.upjs.ics.kucharka.entity.Zasoba;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * HLAVNÁ BIZNIS LOGIKA PROJEKTU: z jedálnička vypočíta nákupný zoznam.
 *
 * Výpočet je zámerne v statickej metóde {@link #vypocitaj(List, List)}, ktorá nepotrebuje
 * databázu – dá sa preto ľahko otestovať obyčajným JUnit testom (bez Dockera).
 */
public class NakupnyZoznamService {

    private final JedalnicekDao jedalnicekDao;
    private final ZasobaDao zasobaDao;

    /**
     * @param jedalnicekDao odkiaľ berieme jedálniček (s položkami a receptami)
     * @param zasobaDao     odkiaľ berieme a kam ukladáme zásoby v špajzi
     */
    public NakupnyZoznamService(JedalnicekDao jedalnicekDao, ZasobaDao zasobaDao) {
        this.jedalnicekDao = jedalnicekDao;
        this.zasobaDao = zasobaDao;
    }

    /**
     * Nákupný zoznam pre jedálniček s daným id: načíta jedálniček a zásoby z DB
     * a zavolá {@link #vypocitaj(List, List)}.
     */
    public List<PolozkaNakupu> vytvorZoznam(long jedalnicekId) {
        Jedalnicek jedalnicek = jedalnicekDao.getById(jedalnicekId);   // aj s položkami a receptami
        return vypocitaj(jedalnicek.getPolozky(), zasobaDao.getAll());
    }

    /**
     * Čistý výpočet nákupného zoznamu.
     *
     * Pre každú položku jedálnička a každú ingredienciu jej receptu:
     *     potrebne = mnozstvo_v_recepte * (polozka.pocetPorcii / recept.pocetPorcii)
     * Rovnaké ingrediencie sa sčítajú. Potom sa od súčtu odpočíta zásoba v špajzi.
     * Do výsledku idú iba ingrediencie, ktorých treba kúpiť viac ako 0.
     * Výsledok je zoradený podľa oddelenia (poradie v enume Oddelenie) a potom podľa názvu.
     *
     * Príklad: kaša je na 4 porcie a obsahuje 200 ml mlieka. V jedálničku je 2× (pondelok 2 porcie,
     * streda 4 porcie) → 100 + 200 = 300 ml. Doma máme 120 ml → kúpiť 180 ml.
     */
    public static List<PolozkaNakupu> vypocitaj(List<JedalnicekPolozka> polozky, List<Zasoba> zasoby) {
        // id ingrediencie → koľko jej treba spolu za celý jedálniček
        Map<Long, Double> potrebne = new HashMap<>();
        // id ingrediencie → samotná ingrediencia (aby sme na konci vedeli jej názov, jednotku...)
        Map<Long, Ingrediencia> ingrediencie = new HashMap<>();

        // 1) sčítame, koľko čoho treba
        for (JedalnicekPolozka polozka : polozky) {
            Recept recept = polozka.getRecept();
            // (double) je dôležitý: 2 / 4 pre int je 0, pre double 0.5
            double pomer = (double) polozka.getPocetPorcii() / recept.getPocetPorcii();

            for (ReceptIngrediencia ri : recept.getIngrediencie()) {
                Long id = ri.getIngrediencia().getId();
                double mnozstvo = ri.getMnozstvo() * pomer;
                potrebne.put(id, potrebne.getOrDefault(id, 0.0) + mnozstvo);
                ingrediencie.put(id, ri.getIngrediencia());
            }
        }

        // 2) odpočítame, čo už máme doma
        for (Zasoba zasoba : zasoby) {
            Long id = zasoba.getIngrediencia().getId();
            if (potrebne.containsKey(id)) {
                potrebne.put(id, potrebne.get(id) - zasoba.getMnozstvo());
            }
        }

        // 3) do zoznamu dáme len to, čoho treba kúpiť viac ako 0
        List<PolozkaNakupu> vysledok = new ArrayList<>();
        for (Long id : potrebne.keySet()) {
            double kupit = potrebne.get(id);
            if (kupit > 0.0001) {   // malá tolerancia kvôli zaokrúhľovaniu desatinných čísel
                vysledok.add(new PolozkaNakupu(ingrediencie.get(id), kupit));
            }
        }

        // 4) zoradíme podľa oddelenia v obchode a potom podľa názvu
        vysledok.sort(Comparator.comparing((PolozkaNakupu p) -> p.ingrediencia().getOddelenie())
                .thenComparing(p -> p.ingrediencia().getNazov()));
        return vysledok;
    }

    /**
     * Po nákupe: pripočíta kúpené množstvá k zásobám v špajzi
     * (ak ingrediencia v špajzi ešte nie je, vytvorí nový záznam).
     */
    public void pridajKupeneDoSpajze(List<PolozkaNakupu> kupene) {
        for (PolozkaNakupu polozka : kupene) {
            // Optional = "krabička", v ktorej hodnota môže byť, ale nemusí:
            // ak ingrediencia v špajzi nie je, DAO vráti prázdny Optional (namiesto null)
            Optional<Zasoba> doma = zasobaDao.getByIngredienciaId(polozka.ingrediencia().getId());
            double uzMam = doma.isPresent() ? doma.get().getMnozstvo() : 0;

            Zasoba zasoba = new Zasoba();
            zasoba.setIngrediencia(polozka.ingrediencia());
            zasoba.setMnozstvo(uzMam + polozka.mnozstvo());
            zasobaDao.save(zasoba);   // upsert: nový záznam alebo zmena množstva
        }
    }
}
