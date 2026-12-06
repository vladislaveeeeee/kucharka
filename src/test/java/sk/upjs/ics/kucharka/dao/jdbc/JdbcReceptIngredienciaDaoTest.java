package sk.upjs.ics.kucharka.dao.jdbc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sk.upjs.ics.kucharka.dao.ReceptIngredienciaDao;
import sk.upjs.ics.kucharka.entity.Ingrediencia;
import sk.upjs.ics.kucharka.entity.Jednotka;
import sk.upjs.ics.kucharka.entity.Oddelenie;
import sk.upjs.ics.kucharka.entity.ReceptIngrediencia;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JdbcReceptIngredienciaDaoTest extends AbstractDaoTest {

    private static final long RECEPT_ID = 1;

    private ReceptIngredienciaDao dao;
    private Ingrediencia mrkva;
    private Ingrediencia cibula;

    @BeforeEach
    void setUp() {
        dao = new JdbcReceptIngredienciaDao(jdbcTemplate);
        // recept vložíme priamo cez SQL – testujeme len ReceptIngredienciaDao
        jdbcTemplate.update("INSERT INTO recept (id, nazov, pocet_porcii) VALUES (1, 'Polievka', 2)");

        JdbcIngredienciaDao ingredienciaDao = new JdbcIngredienciaDao(jdbcTemplate);
        mrkva = ingredienciaDao.save(ingrediencia("Mrkva"));
        cibula = ingredienciaDao.save(ingrediencia("Cibuľa"));
    }

    private static Ingrediencia ingrediencia(String nazov) {
        Ingrediencia i = new Ingrediencia();
        i.setNazov(nazov);
        i.setJednotka(Jednotka.G);
        i.setOddelenie(Oddelenie.ZELENINA_OVOCIE);
        return i;
    }

    private static ReceptIngrediencia riadok(Ingrediencia i, double mnozstvo) {
        ReceptIngrediencia ri = new ReceptIngrediencia();
        ri.setReceptId(RECEPT_ID);
        ri.setIngrediencia(i);
        ri.setMnozstvo(mnozstvo);
        return ri;
    }

    @Test
    void getByReceptId_vratiIngrediencieSMnozstvom() {
        dao.save(riadok(mrkva, 200));
        dao.save(riadok(cibula, 50));

        List<ReceptIngrediencia> zoznam = dao.getByReceptId(RECEPT_ID);

        assertEquals(2, zoznam.size());
        assertEquals("Cibuľa", zoznam.get(0).getIngrediencia().getNazov());   // zoradené podľa názvu
        assertEquals(50.0, zoznam.get(0).getMnozstvo(), 0.001);
    }

    @Test
    void save_ingredienciaUzVRecepte_zmeniMnozstvo() {
        dao.save(riadok(mrkva, 200));

        dao.save(riadok(mrkva, 300));

        List<ReceptIngrediencia> zoznam = dao.getByReceptId(RECEPT_ID);
        assertEquals(1, zoznam.size());
        assertEquals(300.0, zoznam.get(0).getMnozstvo(), 0.001);
    }

    @Test
    void delete_odstraniIbaJednuIngredienciu() {
        dao.save(riadok(mrkva, 200));
        dao.save(riadok(cibula, 50));

        dao.delete(RECEPT_ID, mrkva.getId());

        List<ReceptIngrediencia> zoznam = dao.getByReceptId(RECEPT_ID);
        assertEquals(1, zoznam.size());
        assertEquals("Cibuľa", zoznam.get(0).getIngrediencia().getNazov());
    }

    @Test
    void deleteByReceptId_odstraniVsetky() {
        dao.save(riadok(mrkva, 200));
        dao.save(riadok(cibula, 50));

        dao.deleteByReceptId(RECEPT_ID);

        assertTrue(dao.getByReceptId(RECEPT_ID).isEmpty());
    }
}
