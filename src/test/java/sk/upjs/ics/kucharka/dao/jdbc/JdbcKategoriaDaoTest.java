package sk.upjs.ics.kucharka.dao.jdbc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sk.upjs.ics.kucharka.dao.EntityNotFoundException;
import sk.upjs.ics.kucharka.dao.KategoriaDao;
import sk.upjs.ics.kucharka.entity.Kategoria;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testy JdbcKategoriaDao nad testovacou databázou z Testcontainers (pozri AbstractDaoTest).
 * Každý test: pripraviť dáta (Arrange) → zavolať metódu (Act) → overiť výsledok (Assert).
 */
class JdbcKategoriaDaoTest extends AbstractDaoTest {

    private KategoriaDao dao;

    // pred každým testom: nové DAO napojené na testovaciu databázu (databázu vyčistí AbstractDaoTest)
    @BeforeEach
    void setUp() {
        dao = new JdbcKategoriaDao(jdbcTemplate);
    }

    // V prázdnej databáze getAll vráti prázdny zoznam (nie null a nie chybu).
    @Test
    void getAll_prazdnaDatabaza_vratiPrazdnyZoznam() {
        // Act
        var kategorie = dao.getAll();
        // Assert
        assertTrue(kategorie.isEmpty());
    }

    // save novej kategórie (id == null) → INSERT: objekt dostane id a dá sa znova načítať.
    @Test
    void save_novaKategoria_nastaviIdAUlozi() {
        // Arrange – nová kategória bez id
        Kategoria k = new Kategoria();
        k.setNazov("Polievka");

        // Act
        dao.save(k);

        // Assert – id sa nastavilo a v databáze je správny názov
        assertNotNull(k.getId());
        assertEquals("Polievka", dao.getById(k.getId()).getNazov());
    }

    // save existujúcej kategórie (id už má) → UPDATE: zmení názov, nevytvorí druhú kategóriu.
    @Test
    void save_existujucaKategoria_zmeniNazov() {
        // Arrange – uložená kategória "Polievka"
        Kategoria k = new Kategoria();
        k.setNazov("Polievka");
        dao.save(k);

        // Act – zmeníme názov a uložíme znova
        k.setNazov("Dezert");
        dao.save(k);

        // Assert

        assertEquals("Dezert", dao.getById(k.getId()).getNazov());
        assertEquals(1, dao.getAll().size()); // UPDATE nevytvoril novú kategóriu
    }

    // getById s id, ktoré v databáze nie je → EntityNotFoundException.
    @Test
    void getById_neexistujuceId_hodiEntityNotFoundException() {
        assertThrows(EntityNotFoundException.class, () -> dao.getById(999));
    }

    // delete existujúcej kategórie: potom ju už getById nenájde.
    @Test
    void delete_existujucaKategoria_zmaze() {
        // Arrange
        Kategoria k = new Kategoria();
        k.setNazov("Polievka");
        dao.save(k);

        // Act
        dao.delete(k.getId());

        // Assert – kategória už neexistuje

        assertThrows(EntityNotFoundException.class, () -> dao.getById(k.getId()));
    }

    // delete s id, ktoré v databáze nie je → DELETE zmaže 0 riadkov → EntityNotFoundException.
    @Test
    void delete_neexistujuceId_hodiEntityNotFoundException() {
        assertThrows(EntityNotFoundException.class, () -> dao.delete(999));
    }
}
