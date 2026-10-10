package sk.upjs.ics.kucharka.service;

import sk.upjs.ics.kucharka.dao.JedalnicekDao;
import sk.upjs.ics.kucharka.dao.ZasobaDao;
import sk.upjs.ics.kucharka.entity.JedalnicekPolozka;
import sk.upjs.ics.kucharka.entity.Zasoba;

import java.util.List;

/**
 * HLAVNÁ BIZNIS LOGIKA PROJEKTU: z jedálnička vypočíta nákupný zoznam.
 *
 * Výpočet je zámerne v statickej metóde {@link #vypocitaj(List, List)}, ktorá nepotrebuje
 * databázu – dá sa preto ľahko otestovať obyčajným JUnit testom (bez Dockera).
 */
public class NakupnyZoznamService {

    private final JedalnicekDao jedalnicekDao;
    private final ZasobaDao zasobaDao;

    public NakupnyZoznamService(JedalnicekDao jedalnicekDao, ZasobaDao zasobaDao) {
        this.jedalnicekDao = jedalnicekDao;
        this.zasobaDao = zasobaDao;
    }

    /**
     * Nákupný zoznam pre jedálniček s daným id: načíta jedálniček a zásoby z DB
     * a zavolá {@link #vypocitaj(List, List)}.
     */
    public List<PolozkaNakupu> vytvorZoznam(long jedalnicekId) {
        // TODO: 2 строки — загрузить jedálniček (с položkami) и все запасы, вызвать vypocitaj(...)
        throw new UnsupportedOperationException("TODO");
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
        // TODO: подсказка — Map<Long, Double> (id ингредиента → сколько нужно) + Map<Long, Ingrediencia>,
        //  чтобы потом собрать PolozkaNakupu. Сортировка:
        //  Comparator.comparing((PolozkaNakupu p) -> p.ingrediencia().getOddelenie())
        //            .thenComparing(p -> p.ingrediencia().getNazov())
        //  ОСТОРОЖНО: 2 / 4 в Java для int = 0! Нужно деление в double.
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * Po nákupe: pripočíta kúpené množstvá k zásobám v špajzi
     * (ak ingrediencia v špajzi ešte nie je, vytvorí nový záznam).
     */
    public void pridajKupeneDoSpajze(List<PolozkaNakupu> kupene) {
        // TODO: для каждой позиции zasobaDao.getByIngredienciaId(...) → прибавить → zasobaDao.save(...)
        throw new UnsupportedOperationException("TODO");
    }
}
