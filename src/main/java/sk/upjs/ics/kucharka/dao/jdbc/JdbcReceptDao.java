package sk.upjs.ics.kucharka.dao.jdbc;

import org.springframework.jdbc.core.JdbcTemplate;
import sk.upjs.ics.kucharka.dao.ReceptDao;
import sk.upjs.ics.kucharka.dao.ReceptFilter;
import sk.upjs.ics.kucharka.dao.ReceptIngredienciaDao;
import sk.upjs.ics.kucharka.entity.Recept;

import java.util.List;

/*
 * Самый интересный DAO. Делай его ПОСЛЕ Kategoria и Ingrediencia.
 *
 * Подсказки:
 *  - getAll: SELECT r.*, k.id AS k_id, k.nazov AS k_nazov
 *            FROM recept r LEFT JOIN kategoria k ON r.kategoria_id = k.id
 *    LEFT JOIN — потому что категория может быть null.
 *    rs.getInt(...) для NULL вернёт 0 → для casPripravyMin используй rs.getObject("...", Integer.class).
 *
 *  - findByFilter: строй SQL по частям:
 *        StringBuilder sql = new StringBuilder("SELECT ... WHERE 1=1");
 *        List<Object> params = new ArrayList<>();
 *        if (filter.nazovObsahuje() != null) { sql.append(" AND r.nazov ILIKE ?"); params.add("%" + ... + "%"); }
 *        ...
 *        jdbcTemplate.query(sql.toString(), mapper, params.toArray());
 *    Для фильтра по ингредиенту: AND EXISTS (SELECT 1 FROM recept_ingrediencia ri WHERE ri.recept_id = r.id AND ri.ingrediencia_id = ?)
 *    НИКОГДА не склеивай значения прямо в строку SQL — только через "?" (SQL injection!).
 *
 *  - getById: рецепт + его ингредиенты. Два варианта:
 *      а) два запроса: рецепт, потом receptIngredienciaDao.getByReceptId(id) — просто;
 *      б) один JOIN + ResultSetExtractor (6. лекция) — за это можно получить вопрос на обороне, зато красиво.
 *
 *  - save: рецепт + ингредиенты должны сохраниться вместе. Порядок:
 *      1) INSERT/UPDATE в recept
 *      2) receptIngredienciaDao.deleteByReceptId(id)
 *      3) для каждой ReceptIngrediencia: setReceptId(id) и receptIngredienciaDao.save(...)
 */
public class JdbcReceptDao implements ReceptDao {

    private final JdbcTemplate jdbcTemplate;
    private final ReceptIngredienciaDao receptIngredienciaDao;

    public JdbcReceptDao(JdbcTemplate jdbcTemplate, ReceptIngredienciaDao receptIngredienciaDao) {
        this.jdbcTemplate = jdbcTemplate;
        this.receptIngredienciaDao = receptIngredienciaDao;
    }

    @Override
    public List<Recept> getAll() {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public List<Recept> findByFilter(ReceptFilter filter) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public Recept getById(long id) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public Recept save(Recept recept) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public void delete(long id) {
        throw new UnsupportedOperationException("TODO");
    }
}
