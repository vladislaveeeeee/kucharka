package sk.upjs.ics.kucharka.service;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/*
 * Тесты чистой логики — БЕЗ базы и Docker-а: объекты создаёшь прямо в тесте через new.
 * Каждый тест, который выходит за рамки DAO, = +0.5 балла (тест "dodatočnej triedy").
 *
 * Совет: сделай в этом классе private-методы-помощники, например
 *     private Ingrediencia ingrediencia(long id, String nazov, Oddelenie oddelenie)
 *     private Recept recept(int porcie, ReceptIngrediencia... ingrediencie)
 * тогда сами тесты будут короткими и читаемыми.
 */
class NakupnyZoznamServiceTest {

    @Test
    @Disabled("TODO")
    void vypocitaj_prazdnyJedalnicek_prazdnyZoznam() {
    }

    @Test
    @Disabled("TODO")
    void vypocitaj_rovnakaIngredienciaVDvochReceptoch_mnozstvaSaScitaju() {
    }

    @Test
    @Disabled("TODO")
    void vypocitaj_inyPocetPorcii_mnozstvoSaPrepocita() {
        // recept na 4 porcie s 200 ml mlieka, v jedálničku 2 porcie → 100 ml
    }

    @Test
    @Disabled("TODO")
    void vypocitaj_castZasobDoma_odpocitaSa() {
    }

    @Test
    @Disabled("TODO")
    void vypocitaj_zasobyStacia_ingredienciaNieJeVZozname() {
    }

    @Test
    @Disabled("TODO")
    void vypocitaj_vysledokJeZoradenyPodlaOddelenia() {
    }
}
