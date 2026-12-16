package sk.upjs.ics.kucharka.service;

import org.junit.jupiter.api.Test;
import sk.upjs.ics.kucharka.entity.*;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/*
 * Testy čistej logiky – BEZ databázy a Dockera: objekty vytvárame priamo v teste cez new.
 */
class NakupnyZoznamServiceTest {

    // ---------- pomocné metódy, aby testy boli krátke ----------

    private static Ingrediencia ingrediencia(long id, String nazov, Oddelenie oddelenie) {
        Ingrediencia i = new Ingrediencia();
        i.setId(id);
        i.setNazov(nazov);
        i.setJednotka(Jednotka.G);
        i.setOddelenie(oddelenie);
        return i;
    }

    private static ReceptIngrediencia ri(Ingrediencia i, double mnozstvo) {
        ReceptIngrediencia ri = new ReceptIngrediencia();
        ri.setIngrediencia(i);
        ri.setMnozstvo(mnozstvo);
        return ri;
    }

    private static Recept recept(int porcie, ReceptIngrediencia... ingrediencie) {
        Recept r = new Recept();
        r.setNazov("Recept");
        r.setPocetPorcii(porcie);
        r.setIngrediencie(new ArrayList<>(List.of(ingrediencie)));
        return r;
    }

    private static JedalnicekPolozka polozka(Recept r, int porcie) {
        JedalnicekPolozka p = new JedalnicekPolozka();
        p.setRecept(r);
        p.setPocetPorcii(porcie);
        return p;
    }

    private static Zasoba zasoba(Ingrediencia i, double mnozstvo) {
        Zasoba z = new Zasoba();
        z.setIngrediencia(i);
        z.setMnozstvo(mnozstvo);
        return z;
    }

    private final Ingrediencia mlieko = ingrediencia(1, "Mlieko", Oddelenie.MLIECNE);
    private final Ingrediencia mrkva = ingrediencia(2, "Mrkva", Oddelenie.ZELENINA_OVOCIE);
    private final Ingrediencia muka = ingrediencia(3, "Múka", Oddelenie.TRVANLIVE);

    // ---------- testy ----------

    // Prázdny jedálniček → nič netreba kúpiť, zoznam je prázdny.
    @Test
    void vypocitaj_prazdnyJedalnicek_prazdnyZoznam() {
        List<PolozkaNakupu> zoznam = NakupnyZoznamService.vypocitaj(List.of(), List.of());

        assertTrue(zoznam.isEmpty());
    }

    // Tá istá ingrediencia v dvoch receptoch sa v zozname objaví raz a množstvá sa sčítajú.
    @Test
    void vypocitaj_rovnakaIngredienciaVDvochReceptoch_mnozstvaSaScitaju() {
        Recept kasa = recept(2, ri(mlieko, 200));
        Recept palacinky = recept(2, ri(mlieko, 300), ri(muka, 150));

        List<PolozkaNakupu> zoznam = NakupnyZoznamService.vypocitaj(
                List.of(polozka(kasa, 2), polozka(palacinky, 2)), List.of());

        assertEquals(2, zoznam.size());   // mlieko je v zozname len raz
        PolozkaNakupu mliekoVZozname = zoznam.stream()
                .filter(p -> p.ingrediencia().getNazov().equals("Mlieko")).findFirst().orElseThrow();
        assertEquals(500, mliekoVZozname.mnozstvo(), 0.001);   // 200 + 300
    }

    // Iný počet porcií ako v recepte → množstvo sa prepočíta (2 porcie z receptu na 4 = polovica).
    @Test
    void vypocitaj_inyPocetPorcii_mnozstvoSaPrepocita() {
        // recept na 4 porcie s 200 ml mlieka, v jedálničku 2 porcie → 100 ml
        Recept kasa = recept(4, ri(mlieko, 200));

        List<PolozkaNakupu> zoznam = NakupnyZoznamService.vypocitaj(List.of(polozka(kasa, 2)), List.of());

        assertEquals(100, zoznam.get(0).mnozstvo(), 0.001);
    }

    // Časť ingrediencie mám doma → od potrebného množstva sa odpočíta to, čo je v špajzi.
    @Test
    void vypocitaj_castZasobDoma_odpocitaSa() {
        // príklad z dokumentácie: pondelok 2 porcie + streda 4 porcie = 100 + 200 = 300 ml, doma 120 → kúpiť 180
        Recept kasa = recept(4, ri(mlieko, 200));

        List<PolozkaNakupu> zoznam = NakupnyZoznamService.vypocitaj(
                List.of(polozka(kasa, 2), polozka(kasa, 4)),
                List.of(zasoba(mlieko, 120)));

        assertEquals(1, zoznam.size());
        assertEquals(180, zoznam.get(0).mnozstvo(), 0.001);
    }

    // Doma mám dosť → ingrediencia sa v nákupnom zozname vôbec neobjaví.
    @Test
    void vypocitaj_zasobyStacia_ingredienciaNieJeVZozname() {
        Recept kasa = recept(2, ri(mlieko, 200), ri(muka, 50));

        List<PolozkaNakupu> zoznam = NakupnyZoznamService.vypocitaj(
                List.of(polozka(kasa, 2)),
                List.of(zasoba(mlieko, 1000)));   // mlieka mám dosť, múku nie

        assertEquals(1, zoznam.size());
        assertEquals("Múka", zoznam.get(0).ingrediencia().getNazov());
    }

    // Zoznam je zoradený podľa oddelení v obchode (poradie v enume Oddelenie).
    @Test
    void vypocitaj_vysledokJeZoradenyPodlaOddelenia() {
        // poradie v enume Oddelenie: ZELENINA_OVOCIE, ..., MLIECNE, ..., TRVANLIVE
        Recept r = recept(1, ri(muka, 100), ri(mlieko, 100), ri(mrkva, 100));

        List<PolozkaNakupu> zoznam = NakupnyZoznamService.vypocitaj(List.of(polozka(r, 1)), List.of());

        assertEquals("Mrkva", zoznam.get(0).ingrediencia().getNazov());
        assertEquals("Mlieko", zoznam.get(1).ingrediencia().getNazov());
        assertEquals("Múka", zoznam.get(2).ingrediencia().getNazov());
    }
}
