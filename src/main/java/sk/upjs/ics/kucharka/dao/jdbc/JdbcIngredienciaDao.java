package sk.upjs.ics.kucharka.dao.jdbc;

import org.springframework.jdbc.core.JdbcTemplate;
import sk.upjs.ics.kucharka.dao.IngredienciaDao;
import sk.upjs.ics.kucharka.entity.Ingrediencia;

import java.util.List;

/*
 * Подсказки:
 *  - enum из БД:  Jednotka.valueOf(rs.getString("jednotka"))
 *    enum в БД:   ingrediencia.getJednotka().name()
 *  - delete: если ингредиент используется в рецепте, PostgreSQL не даст удалить
 *    (ON DELETE RESTRICT) и Spring бросит DataIntegrityViolationException →
 *    поймай её и брось EntityUndeletableException с понятным сообщением.
 *  - RowMapper<Ingrediencia> пригодится и в других DAO (рецепт, запасы) —
 *    можно сделать его static-методом, например
 *        static Ingrediencia mapIngrediencia(ResultSet rs, String prefix)
 *    чтобы читать колонки из JOIN-а с алиасами (i.id AS i_id ...).
 */
public class JdbcIngredienciaDao implements IngredienciaDao {

    private final JdbcTemplate jdbcTemplate;

    public JdbcIngredienciaDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Ingrediencia> getAll() {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public Ingrediencia getById(long id) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public Ingrediencia save(Ingrediencia ingrediencia) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public void delete(long id) {
        throw new UnsupportedOperationException("TODO");
    }
}
