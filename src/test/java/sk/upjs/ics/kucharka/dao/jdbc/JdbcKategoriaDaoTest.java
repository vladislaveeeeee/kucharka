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

    @BeforeEach
    void setUp() {
        dao = new JdbcKategoriaDao(jdbcTemplate);
    }

    @Test
    void getAll_prazdnaDatabaza_vratiPrazdnyZoznam() {
        // Act
        var kategorie = dao.getAll();
        // Assert
        assertTrue(kategorie.isEmpty());
    }

    @Test
    void save_novaKategoria_nastaviIdAUlozi() {
        Kategoria k = new Kategoria();
        k.setNazov("Polievka");

        dao.save(k);

        assertNotNull(k.getId());
        assertEquals("Polievka", dao.getById(k.getId()).getNazov());
    }

    @Test
    void save_existujucaKategoria_zmeniNazov() {
        Kategoria k = new Kategoria();
        k.setNazov("Polievka");
        dao.save(k);

        k.setNazov("Dezert");
        dao.save(k);

        assertEquals("Dezert", dao.getById(k.getId()).getNazov());
        assertEquals(1, dao.getAll().size()); // UPDATE nevytvoril novú kategóriu
    }

    @Test
    void getById_neexistujuceId_hodiEntityNotFoundException() {
        assertThrows(EntityNotFoundException.class, () -> dao.getById(999));
    }

    @Test
    void delete_existujucaKategoria_zmaze() {
        Kategoria k = new Kategoria();
        k.setNazov("Polievka");
        dao.save(k);

        dao.delete(k.getId());

        assertThrows(EntityNotFoundException.class, () -> dao.getById(k.getId()));
    }

    @Test
    void delete_neexistujuceId_hodiEntityNotFoundException() {
        assertThrows(EntityNotFoundException.class, () -> dao.delete(999));
    }
}
