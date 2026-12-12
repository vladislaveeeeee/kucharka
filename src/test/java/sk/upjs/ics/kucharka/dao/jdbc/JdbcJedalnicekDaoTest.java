package sk.upjs.ics.kucharka.dao.jdbc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import sk.upjs.ics.kucharka.dao.EntityNotFoundException;
import sk.upjs.ics.kucharka.dao.JedalnicekDao;
import sk.upjs.ics.kucharka.dao.JedalnicekPolozkaDao;
import sk.upjs.ics.kucharka.entity.Jedalnicek;
import sk.upjs.ics.kucharka.entity.JedalnicekPolozka;
import sk.upjs.ics.kucharka.entity.Recept;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Testuje JdbcJedalnicekDao aj JdbcJedalnicekPolozkaDao – pracujú spolu. */
class JdbcJedalnicekDaoTest extends AbstractDaoTest {

    private JedalnicekDao dao;
    private JedalnicekPolozkaDao polozkaDao;
    private Recept polievka;

    @BeforeEach
    void setUp() {
        JdbcReceptDao receptDao = new JdbcReceptDao(jdbcTemplate, new JdbcReceptIngredienciaDao(jdbcTemplate));
        polozkaDao = new JdbcJedalnicekPolozkaDao(jdbcTemplate, receptDao);
        dao = new JdbcJedalnicekDao(jdbcTemplate, polozkaDao);

        polievka = new Recept();
        polievka.setNazov("Polievka");
        polievka.setPocetPorcii(4);
        receptDao.save(polievka);
    }

    private Jedalnicek ulozJedalnicek(String nazov, LocalDate datumOd) {
        Jedalnicek j = new Jedalnicek();
        j.setNazov(nazov);
        j.setDatumOd(datumOd);
        return dao.save(j);
    }

    private JedalnicekPolozka ulozPolozku(Jedalnicek j, DayOfWeek den, int porcie) {
        JedalnicekPolozka p = new JedalnicekPolozka();
        p.setJedalnicekId(j.getId());
        p.setRecept(polievka);
        p.setDen(den);
        p.setPocetPorcii(porcie);
        return polozkaDao.save(p);
    }

    @Test
    void save_novyJedalnicek_ulozi() {
        Jedalnicek j = ulozJedalnicek("Týždeň 1", LocalDate.of(2026, 12, 7));

        assertNotNull(j.getId());
        Jedalnicek zDb = dao.getById(j.getId());
        assertEquals("Týždeň 1", zDb.getNazov());
        assertEquals(LocalDate.of(2026, 12, 7), zDb.getDatumOd());
    }

    @Test
    void save_existujuciJedalnicek_zmeniNazov() {
        Jedalnicek j = ulozJedalnicek("Týždeň 1", LocalDate.of(2026, 12, 7));

        j.setNazov("Vianoce");
        dao.save(j);

        assertEquals("Vianoce", dao.getById(j.getId()).getNazov());
        assertEquals(1, dao.getAll().size());
    }

    @Test
    void getAll_najnovsiJePrvy() {
        ulozJedalnicek("Starší", LocalDate.of(2026, 11, 30));
        ulozJedalnicek("Novší", LocalDate.of(2026, 12, 7));

        List<Jedalnicek> vsetky = dao.getAll();

        assertEquals("Novší", vsetky.get(0).getNazov());
    }

    @Test
    void getById_vratiPolozkyAjSReceptom_zoradenePodlaDna() {
        Jedalnicek j = ulozJedalnicek("Týždeň 1", LocalDate.of(2026, 12, 7));
        ulozPolozku(j, DayOfWeek.WEDNESDAY, 2);
        ulozPolozku(j, DayOfWeek.MONDAY, 4);

        List<JedalnicekPolozka> polozky = dao.getById(j.getId()).getPolozky();

        assertEquals(2, polozky.size());
        assertEquals(DayOfWeek.MONDAY, polozky.get(0).getDen());          // pondelok pred stredou
        assertEquals("Polievka", polozky.get(0).getRecept().getNazov());  // aj celý recept
        assertEquals(4, polozky.get(0).getPocetPorcii());
    }

    @Test
    void savePolozky_existujuca_zmeniDenAPorcie() {
        Jedalnicek j = ulozJedalnicek("Týždeň 1", LocalDate.of(2026, 12, 7));
        JedalnicekPolozka p = ulozPolozku(j, DayOfWeek.MONDAY, 4);

        p.setDen(DayOfWeek.FRIDAY);
        p.setPocetPorcii(2);
        polozkaDao.save(p);

        JedalnicekPolozka zDb = polozkaDao.getByJedalnicekId(j.getId()).get(0);
        assertEquals(DayOfWeek.FRIDAY, zDb.getDen());
        assertEquals(2, zDb.getPocetPorcii());
    }

    @Test
    void deletePolozky_odstraniPolozku() {
        Jedalnicek j = ulozJedalnicek("Týždeň 1", LocalDate.of(2026, 12, 7));
        JedalnicekPolozka p = ulozPolozku(j, DayOfWeek.MONDAY, 4);

        polozkaDao.delete(p.getId());

        assertTrue(polozkaDao.getByJedalnicekId(j.getId()).isEmpty());
    }

    @Test
    void delete_jedalnicek_zmazeAjPolozky() {
        Jedalnicek j = ulozJedalnicek("Týždeň 1", LocalDate.of(2026, 12, 7));
        ulozPolozku(j, DayOfWeek.MONDAY, 4);

        dao.delete(j.getId());

        assertThrows(EntityNotFoundException.class, () -> dao.getById(j.getId()));
        assertTrue(polozkaDao.getByJedalnicekId(j.getId()).isEmpty());   // ON DELETE CASCADE
    }

    @Test
    void getById_neexistujuceId_hodiEntityNotFoundException() {
        assertThrows(EntityNotFoundException.class, () -> dao.getById(999));
    }

    @Test
    void delete_neexistujuceId_hodiEntityNotFoundException() {
        assertThrows(EntityNotFoundException.class, () -> dao.delete(999));
        assertThrows(EntityNotFoundException.class, () -> polozkaDao.delete(999));
    }

    @Test
    void save_druhyJedalnicekNaTenIstyTyzden_databazaHoNedovoli() {
        ulozJedalnicek("Týždeň 1", LocalDate.of(2026, 12, 7));

        // UNIQUE na datum_od: na jeden týždeň najviac jeden jedálniček
        assertThrows(DataIntegrityViolationException.class,
                () -> ulozJedalnicek("Iný názov", LocalDate.of(2026, 12, 7)));
    }

    @Test
    void save_datumOdNieJePondelok_databazaHoNedovoli() {
        // CHECK: jedálniček musí začínať pondelkom (2026-12-09 je streda)
        assertThrows(DataIntegrityViolationException.class,
                () -> ulozJedalnicek("Streda", LocalDate.of(2026, 12, 9)));
    }
}
