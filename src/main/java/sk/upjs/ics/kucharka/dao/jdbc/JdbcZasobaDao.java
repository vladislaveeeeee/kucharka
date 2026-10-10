package sk.upjs.ics.kucharka.dao.jdbc;

import org.springframework.jdbc.core.JdbcTemplate;
import sk.upjs.ics.kucharka.dao.ZasobaDao;
import sk.upjs.ics.kucharka.entity.Zasoba;

import java.util.List;
import java.util.Optional;

/*
 * Подсказки:
 *  - getAll / getByIngredienciaId: JOIN с ingrediencia.
 *  - getByIngredienciaId: если строки нет — это НЕ ошибка, верни Optional.empty().
 *  - save: INSERT ... ON CONFLICT (ingrediencia_id) DO UPDATE SET mnozstvo = EXCLUDED.mnozstvo
 */
public class JdbcZasobaDao implements ZasobaDao {

    private final JdbcTemplate jdbcTemplate;

    public JdbcZasobaDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Zasoba> getAll() {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public Optional<Zasoba> getByIngredienciaId(long ingredienciaId) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public void save(Zasoba zasoba) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public void delete(long ingredienciaId) {
        throw new UnsupportedOperationException("TODO");
    }
}
