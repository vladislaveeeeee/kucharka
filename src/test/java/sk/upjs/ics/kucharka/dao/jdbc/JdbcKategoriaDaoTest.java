package sk.upjs.ics.kucharka.dao.jdbc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import sk.upjs.ics.kucharka.dao.EntityNotFoundException;
import sk.upjs.ics.kucharka.dao.KategoriaDao;

import static org.junit.jupiter.api.Assertions.*;

/*
 * Образец теста DAO. Когда реализуешь метод — убери @Disabled у его теста и напиши тело.
 * Схема каждого теста: Arrange (подготовь данные) → Act (вызови метод) → Assert (проверь).
 *
 * Для остальных DAO создай такие же классы: JdbcIngredienciaDaoTest, JdbcReceptDaoTest, ...
 * (в IntelliJ: курсор на имени класса DAO → Cmd+Shift+T → Create New Test).
 * Требование курса: протестированы ВСЕ DAO.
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
    @Disabled("TODO")
    void save_novaKategoria_nastaviIdAUlozi() {
        // TODO: new Kategoria() s názvom, id == null → save → assertNotNull(k.getId()) → getById → rovnaký názov
    }

    @Test
    @Disabled("TODO")
    void save_existujucaKategoria_zmeniNazov() {
    }

    @Test
    void getById_neexistujuceId_hodiEntityNotFoundException() {
        assertThrows(EntityNotFoundException.class, () -> dao.getById(999));
    }

    @Test
    @Disabled("TODO")
    void delete_existujucaKategoria_zmaze() {
    }

    @Test
    @Disabled("TODO")
    void delete_neexistujuceId_hodiEntityNotFoundException() {
    }
}
