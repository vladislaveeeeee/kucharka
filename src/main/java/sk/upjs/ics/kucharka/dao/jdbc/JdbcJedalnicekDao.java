package sk.upjs.ics.kucharka.dao.jdbc;

import org.springframework.jdbc.core.JdbcTemplate;
import sk.upjs.ics.kucharka.dao.JedalnicekDao;
import sk.upjs.ics.kucharka.dao.JedalnicekPolozkaDao;
import sk.upjs.ics.kucharka.entity.Jedalnicek;

import java.util.List;

/*
 * Подсказки:
 *  - дата:  rs.getObject("datum_od", LocalDate.class)  ← сразу LocalDate, без java.sql.Date
 *  - getById: сначала сам jedálniček, потом jedalnicekPolozkaDao.getByJedalnicekId(id)
 *    и setPolozky(...).
 */
public class JdbcJedalnicekDao implements JedalnicekDao {

    private final JdbcTemplate jdbcTemplate;
    private final JedalnicekPolozkaDao jedalnicekPolozkaDao;

    public JdbcJedalnicekDao(JdbcTemplate jdbcTemplate, JedalnicekPolozkaDao jedalnicekPolozkaDao) {
        this.jdbcTemplate = jdbcTemplate;
        this.jedalnicekPolozkaDao = jedalnicekPolozkaDao;
    }

    @Override
    public List<Jedalnicek> getAll() {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public Jedalnicek getById(long id) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public Jedalnicek save(Jedalnicek jedalnicek) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public void delete(long id) {
        throw new UnsupportedOperationException("TODO");
    }
}
