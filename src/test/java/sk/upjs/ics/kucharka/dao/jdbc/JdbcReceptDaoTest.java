package sk.upjs.ics.kucharka.dao.jdbc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sk.upjs.ics.kucharka.dao.EntityNotFoundException;
import sk.upjs.ics.kucharka.dao.EntityUndeletableException;
import sk.upjs.ics.kucharka.dao.ReceptDao;
import sk.upjs.ics.kucharka.dao.ReceptIngredienciaDao;
import sk.upjs.ics.kucharka.entity.*;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JdbcReceptDaoTest extends AbstractDaoTest {

    private ReceptDao dao;
    private ReceptIngredienciaDao receptIngredienciaDao;
    private Kategoria polievky;
    private Ingrediencia mrkva;
    private Ingrediencia cibula;

    @BeforeEach
    void setUp() {
        receptIngredienciaDao = new JdbcReceptIngredienciaDao(jdbcTemplate);
        dao = new JdbcReceptDao(jdbcTemplate, receptIngredienciaDao);

        polievky = new Kategoria();
        polievky.setNazov("Polievky");
        new JdbcKategoriaDao(jdbcTemplate).save(polievky);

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
        ri.setIngrediencia(i);
        ri.setMnozstvo(mnozstvo);
        return ri;
    }

    /** Recept "Mrkvová polievka" s kategóriou a dvoma ingredienciami (ešte neuložený). */
    private Recept novyRecept() {
        Recept r = new Recept();
        r.setNazov("Mrkvová polievka");
        r.setPostup("Uvar mrkvu a cibuľu.");
        r.setCasPripravyMin(30);
        r.setPocetPorcii(4);
        r.setKategoria(polievky);
        List<ReceptIngrediencia> ingrediencie = new ArrayList<>();
        ingrediencie.add(riadok(mrkva, 300));
        ingrediencie.add(riadok(cibula, 50));
        r.setIngrediencie(ingrediencie);
        return r;
    }

    @Test
    void save_novyRecept_ulozi_AjSIngredienciami() {
        Recept r = dao.save(novyRecept());

        assertNotNull(r.getId());
        Recept zDb = dao.getById(r.getId());
        assertEquals("Mrkvová polievka", zDb.getNazov());
        assertEquals(Integer.valueOf(30), zDb.getCasPripravyMin());
        assertEquals(4, zDb.getPocetPorcii());
        assertEquals("Polievky", zDb.getKategoria().getNazov());
        assertEquals(2, zDb.getIngrediencie().size());
    }

    @Test
    void save_receptBezKategorieACasu_ulozi() {
        Recept r = novyRecept();
        r.setKategoria(null);
        r.setCasPripravyMin(null);
        dao.save(r);

        Recept zDb = dao.getById(r.getId());
        assertNull(zDb.getKategoria());
        assertNull(zDb.getCasPripravyMin());
    }

    @Test
    void save_existujuciRecept_zmeniUdajeAIngrediencie() {
        Recept r = dao.save(novyRecept());

        r.setNazov("Cibuľová polievka");
        r.getIngrediencie().remove(0);           // odoberieme mrkvu
        dao.save(r);

        Recept zDb = dao.getById(r.getId());
        assertEquals("Cibuľová polievka", zDb.getNazov());
        assertEquals(1, zDb.getIngrediencie().size());
        assertEquals("Cibuľa", zDb.getIngrediencie().get(0).getIngrediencia().getNazov());
        assertEquals(1, dao.getAll().size());
    }

    @Test
    void getAll_vratiReceptyBezIngredienciiAleSKategoriou() {
        dao.save(novyRecept());

        List<Recept> vsetky = dao.getAll();

        assertEquals(1, vsetky.size());
        assertEquals("Polievky", vsetky.get(0).getKategoria().getNazov());
        assertTrue(vsetky.get(0).getIngrediencie().isEmpty());
    }

    @Test
    void getById_neexistujuceId_hodiEntityNotFoundException() {
        assertThrows(EntityNotFoundException.class, () -> dao.getById(999));
    }

    @Test
    void delete_existujuciRecept_zmazeAjJehoIngrediencie() {
        Recept r = dao.save(novyRecept());

        dao.delete(r.getId());

        assertThrows(EntityNotFoundException.class, () -> dao.getById(r.getId()));
        assertTrue(receptIngredienciaDao.getByReceptId(r.getId()).isEmpty());  // ON DELETE CASCADE
    }

    @Test
    void delete_receptVJedalnicku_hodiEntityUndeletableException() {
        Recept r = dao.save(novyRecept());
        // jedálniček vložíme priamo cez SQL
        jdbcTemplate.update("INSERT INTO jedalnicek (id, nazov, datum_od) VALUES (1, 'Týždeň', DATE '2026-12-07')");
        jdbcTemplate.update("INSERT INTO jedalnicek_polozka (jedalnicek_id, recept_id, den, pocet_porcii) VALUES (1, ?, 1, 2)",
                r.getId());

        assertThrows(EntityUndeletableException.class, () -> dao.delete(r.getId()));
    }

    @Test
    void delete_neexistujuceId_hodiEntityNotFoundException() {
        assertThrows(EntityNotFoundException.class, () -> dao.delete(999));
    }
}
