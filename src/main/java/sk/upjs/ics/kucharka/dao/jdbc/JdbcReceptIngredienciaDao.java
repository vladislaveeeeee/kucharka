package sk.upjs.ics.kucharka.dao.jdbc;

import org.springframework.jdbc.core.JdbcTemplate;
import sk.upjs.ics.kucharka.dao.ReceptIngredienciaDao;
import sk.upjs.ics.kucharka.entity.ReceptIngrediencia;

import java.util.List;

/*
 * Подсказки:
 *  - getByReceptId: JOIN с ingrediencia, чтобы сразу получить объект Ingrediencia.
 *  - save (upsert одним запросом):
 *        INSERT INTO recept_ingrediencia (recept_id, ingrediencia_id, mnozstvo) VALUES (?, ?, ?)
 *        ON CONFLICT (recept_id, ingrediencia_id) DO UPDATE SET mnozstvo = EXCLUDED.mnozstvo
 */
public class JdbcReceptIngredienciaDao implements ReceptIngredienciaDao {

    private final JdbcTemplate jdbcTemplate;

    public JdbcReceptIngredienciaDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<ReceptIngrediencia> getByReceptId(long receptId) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public void save(ReceptIngrediencia receptIngrediencia) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public void delete(long receptId, long ingredienciaId) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public void deleteByReceptId(long receptId) {
        throw new UnsupportedOperationException("TODO");
    }
}
