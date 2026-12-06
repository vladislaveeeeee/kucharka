package sk.upjs.ics.kucharka.dao.jdbc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sk.upjs.ics.kucharka.dao.EntityNotFoundException;
import sk.upjs.ics.kucharka.dao.EntityUndeletableException;
import sk.upjs.ics.kucharka.dao.IngredienciaDao;
import sk.upjs.ics.kucharka.entity.Ingrediencia;
import sk.upjs.ics.kucharka.entity.Jednotka;
import sk.upjs.ics.kucharka.entity.Oddelenie;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JdbcIngredienciaDaoTest extends AbstractDaoTest {

    private IngredienciaDao dao;

    @BeforeEach
    void setUp() {
        dao = new JdbcIngredienciaDao(jdbcTemplate);
    }

    /** Pomocná metóda: vytvorí a uloží ingredienciu. */
    private Ingrediencia ulozIngredienciu(String nazov) {
        Ingrediencia i = new Ingrediencia();
        i.setNazov(nazov);
        i.setJednotka(Jednotka.G);
        i.setOddelenie(Oddelenie.ZELENINA_OVOCIE);
        return dao.save(i);
    }

    @Test
    void getAll_vratiIngrediencieZoradenePodlaNazvu() {
        ulozIngredienciu("Mrkva");
        ulozIngredienciu("Cibuľa");

        List<Ingrediencia> vsetky = dao.getAll();

        assertEquals(2, vsetky.size());
        assertEquals("Cibuľa", vsetky.get(0).getNazov());
        assertEquals("Mrkva", vsetky.get(1).getNazov());
    }

    @Test
    void save_novaIngrediencia_ulozi() {
        Ingrediencia i = ulozIngredienciu("Mrkva");

        assertNotNull(i.getId());
        Ingrediencia zDb = dao.getById(i.getId());
        assertEquals("Mrkva", zDb.getNazov());
        assertEquals(Jednotka.G, zDb.getJednotka());              // enum sa správne uložil aj načítal
        assertEquals(Oddelenie.ZELENINA_OVOCIE, zDb.getOddelenie());
    }

    @Test
    void save_existujucaIngrediencia_zmeni() {
        Ingrediencia i = ulozIngredienciu("Mlieko");

        i.setJednotka(Jednotka.ML);
        i.setOddelenie(Oddelenie.MLIECNE);
        dao.save(i);

        Ingrediencia zDb = dao.getById(i.getId());
        assertEquals(Jednotka.ML, zDb.getJednotka());
        assertEquals(Oddelenie.MLIECNE, zDb.getOddelenie());
        assertEquals(1, dao.getAll().size());
    }

    @Test
    void getById_neexistujuceId_hodiEntityNotFoundException() {
        assertThrows(EntityNotFoundException.class, () -> dao.getById(999));
    }

    @Test
    void delete_existujucaIngrediencia_zmaze() {
        Ingrediencia i = ulozIngredienciu("Mrkva");

        dao.delete(i.getId());

        assertThrows(EntityNotFoundException.class, () -> dao.getById(i.getId()));
    }

    @Test
    void delete_ingredienciaPouzitaVRecepte_hodiEntityUndeletableException() {
        Ingrediencia i = ulozIngredienciu("Mrkva");
        // recept s touto ingredienciou vložíme priamo cez SQL – testujeme len IngredienciaDao
        jdbcTemplate.update("INSERT INTO recept (id, nazov, pocet_porcii) VALUES (1, 'Polievka', 2)");
        jdbcTemplate.update("INSERT INTO recept_ingrediencia (recept_id, ingrediencia_id, mnozstvo) VALUES (1, ?, 100)",
                i.getId());

        assertThrows(EntityUndeletableException.class, () -> dao.delete(i.getId()));
    }

    @Test
    void delete_neexistujuceId_hodiEntityNotFoundException() {
        assertThrows(EntityNotFoundException.class, () -> dao.delete(999));
    }
}
