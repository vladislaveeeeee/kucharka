package sk.upjs.ics.kucharka.service;

import org.junit.jupiter.api.Test;
import sk.upjs.ics.kucharka.entity.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** Testy čistej logiky ReceptService – bez databázy. */
class ReceptServiceTest {

    private static Ingrediencia ingrediencia(long id, String nazov) {
        Ingrediencia i = new Ingrediencia();
        i.setId(id);
        i.setNazov(nazov);
        i.setJednotka(Jednotka.G);
        i.setOddelenie(Oddelenie.INE);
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
        r.setNazov("Palacinky");
        r.setPocetPorcii(porcie);
        r.setIngrediencie(new ArrayList<>(List.of(ingrediencie)));
        return r;
    }

    private final Ingrediencia mlieko = ingrediencia(1, "Mlieko");
    private final Ingrediencia muka = ingrediencia(2, "Múka");

    // ---------- daSaUvarit ----------

    // Všetky ingrediencie mám doma v dostatočnom množstve → recept sa dá uvariť.
    @Test
    void daSaUvarit_vsetkoJeDomaVDostatku_true() {
        Recept r = recept(2, ri(mlieko, 300), ri(muka, 150));

        assertTrue(ReceptService.daSaUvarit(r, Map.of(1L, 500.0, 2L, 150.0)));   // presne 150 stačí
    }

    // Jedna ingrediencia doma úplne chýba → recept sa uvariť nedá.
    @Test
    void daSaUvarit_ingredienciaChyba_false() {
        Recept r = recept(2, ri(mlieko, 300), ri(muka, 150));

        assertFalse(ReceptService.daSaUvarit(r, Map.of(1L, 500.0)));   // múku doma nemám
    }

    // Ingrediencie mám doma menej, ako recept potrebuje → recept sa uvariť nedá.
    @Test
    void daSaUvarit_maloIngrediencie_false() {
        Recept r = recept(2, ri(mlieko, 300));

        assertFalse(ReceptService.daSaUvarit(r, Map.of(1L, 299.0)));
    }

    // Recept bez ingrediencií neponúkame → false.
    @Test
    void daSaUvarit_receptBezIngrediencii_false() {
        assertFalse(ReceptService.daSaUvarit(recept(2), Map.of(1L, 500.0)));
    }

    // ---------- prepocitajNaPorcie ----------

    // Dvojnásobok porcií → dvojnásobné množstvá ingrediencií.
    @Test
    void prepocitajNaPorcie_dvojnasobokPorcii_dvojnasobokMnozstva() {
        Recept r = recept(2, ri(mlieko, 300), ri(muka, 150));

        Recept novy = ReceptService.prepocitajNaPorcie(r, 4);

        assertEquals(4, novy.getPocetPorcii());
        assertEquals(600, novy.getIngrediencie().get(0).getMnozstvo(), 0.001);
        assertEquals(300, novy.getIngrediencie().get(1).getMnozstvo(), 0.001);
    }

    // Menej porcií → množstvo sa zmenší (300 ml na 4 porcie → 75 ml na 1 porciu).
    @Test
    void prepocitajNaPorcie_menejPorcii_desatinneMnozstvo() {
        Recept r = recept(4, ri(mlieko, 300));

        Recept novy = ReceptService.prepocitajNaPorcie(r, 1);

        assertEquals(75, novy.getIngrediencie().get(0).getMnozstvo(), 0.001);   // 300 / 4
    }

    // Prepočet vráti NOVÝ recept – pôvodný objekt sa nezmení.
    @Test
    void prepocitajNaPorcie_povodnyReceptSaNezmeni() {
        Recept r = recept(2, ri(mlieko, 300));

        ReceptService.prepocitajNaPorcie(r, 6);

        assertEquals(2, r.getPocetPorcii());
        assertEquals(300, r.getIngrediencie().get(0).getMnozstvo(), 0.001);
    }

    // Počet porcií 0 nedáva zmysel → IllegalArgumentException.
    @Test
    void prepocitajNaPorcie_nulaPorcii_hodiVynimku() {
        Recept r = recept(2, ri(mlieko, 300));

        assertThrows(IllegalArgumentException.class, () -> ReceptService.prepocitajNaPorcie(r, 0));
    }
}
