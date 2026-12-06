package sk.upjs.ics.kucharka.dao.jdbc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sk.upjs.ics.kucharka.dao.ZasobaDao;
import sk.upjs.ics.kucharka.entity.Ingrediencia;
import sk.upjs.ics.kucharka.entity.Jednotka;
import sk.upjs.ics.kucharka.entity.Oddelenie;
import sk.upjs.ics.kucharka.entity.Zasoba;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class JdbcZasobaDaoTest extends AbstractDaoTest {

    private ZasobaDao dao;
    private Ingrediencia mlieko;

    @BeforeEach
    void setUp() {
        dao = new JdbcZasobaDao(jdbcTemplate);

        mlieko = new Ingrediencia();
        mlieko.setNazov("Mlieko");
        mlieko.setJednotka(Jednotka.ML);
        mlieko.setOddelenie(Oddelenie.MLIECNE);
        new JdbcIngredienciaDao(jdbcTemplate).save(mlieko);
    }

    private Zasoba novaZasoba(double mnozstvo) {
        Zasoba z = new Zasoba();
        z.setIngrediencia(mlieko);
        z.setMnozstvo(mnozstvo);
        return z;
    }

    @Test
    void getByIngredienciaId_nieJeVSpajzi_vratiPrazdnyOptional() {
        Optional<Zasoba> z = dao.getByIngredienciaId(mlieko.getId());

        assertTrue(z.isEmpty());
    }

    @Test
    void save_novaZasoba_ulozi() {
        dao.save(novaZasoba(500));

        Zasoba zDb = dao.getByIngredienciaId(mlieko.getId()).orElseThrow();
        assertEquals(500.0, zDb.getMnozstvo(), 0.001);
        assertEquals("Mlieko", zDb.getIngrediencia().getNazov());
    }

    @Test
    void save_existujucaZasoba_zmeniMnozstvo() {
        dao.save(novaZasoba(500));

        dao.save(novaZasoba(200));

        List<Zasoba> vsetky = dao.getAll();
        assertEquals(1, vsetky.size());                     // nevznikol druhý záznam
        assertEquals(200.0, vsetky.get(0).getMnozstvo(), 0.001);
    }

    @Test
    void delete_odstraniZoSpajze() {
        dao.save(novaZasoba(500));

        dao.delete(mlieko.getId());

        assertTrue(dao.getByIngredienciaId(mlieko.getId()).isEmpty());
    }
}
