package sk.upjs.ics.kucharka.dao.jdbc;

import org.springframework.jdbc.core.JdbcTemplate;
import sk.upjs.ics.kucharka.dao.JedalnicekPolozkaDao;
import sk.upjs.ics.kucharka.dao.ReceptDao;
import sk.upjs.ics.kucharka.entity.JedalnicekPolozka;

import java.util.List;

/*
 * Подсказки:
 *  - день: DayOfWeek.of(rs.getInt("den"))   и обратно   polozka.getDen().getValue()
 *  - для списка покупок каждой položke нужен рецепт ВМЕСТЕ с ингредиентами
 *    (там количества). Проще всего: для каждой строки receptDao.getById(receptId).
 *    Это N+1 запросов — для домашнего меню на неделю нормально, но на обороне
 *    будь готов объяснить, что это такое и как бы ты это оптимизировал.
 */
public class JdbcJedalnicekPolozkaDao implements JedalnicekPolozkaDao {

    private final JdbcTemplate jdbcTemplate;
    private final ReceptDao receptDao;

    public JdbcJedalnicekPolozkaDao(JdbcTemplate jdbcTemplate, ReceptDao receptDao) {
        this.jdbcTemplate = jdbcTemplate;
        this.receptDao = receptDao;
    }

    @Override
    public List<JedalnicekPolozka> getByJedalnicekId(long jedalnicekId) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public JedalnicekPolozka save(JedalnicekPolozka polozka) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public void delete(long id) {
        throw new UnsupportedOperationException("TODO");
    }
}
