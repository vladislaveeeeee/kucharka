package sk.upjs.ics.kucharka.dao.jdbc;


import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import sk.upjs.ics.kucharka.dao.EntityNotFoundException;
import sk.upjs.ics.kucharka.dao.KategoriaDao;
import sk.upjs.ics.kucharka.entity.Kategoria;
import org.springframework.jdbc.core.RowMapper;

import java.util.List;

/*
 * С этого класса начинай DAO-часть — он самый простой (2 колонки, без связей).
 * Когда он заработает и пройдут тесты, остальные DAO делаются по тому же образцу.
 *
 * Подсказки:
 *  - RowMapper<Kategoria> заведи один раз как поле:
 *        private final RowMapper<Kategoria> mapper = (rs, rowNum) -> { ... };
 *  - getAll:   jdbcTemplate.query("SELECT ... ORDER BY nazov", mapper)
 *  - getById:  jdbcTemplate.queryForObject(...) бросает EmptyResultDataAccessException,
 *              если строки нет → поймай её и брось нашу EntityNotFoundException.
 *  - save (INSERT): нужен сгенерированный id → SimpleJdbcInsert
 *              .withTableName("kategoria").usingGeneratedKeyColumns("id")
 *              и executeAndReturnKey(...) — или KeyHolder (как на лекции).
 *  - save (UPDATE) и delete: jdbcTemplate.update(...) возвращает количество изменённых строк;
 *              если 0 → EntityNotFoundException.
 */
public class JdbcKategoriaDao implements KategoriaDao {

    private final JdbcTemplate jdbcTemplate;

    public JdbcKategoriaDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Kategoria> mapper = (rs, rowNum) -> {
        Kategoria k = new Kategoria();
        k.setId(rs.getLong("id"));
        k.setNazov(rs.getString("nazov"));
        return k;
    };


    @Override
    public List<Kategoria> getAll() {
        return jdbcTemplate.query("SELECT id, nazov FROM kategoria ORDER BY nazov", mapper);
    }

    @Override
    public Kategoria getById(long id) {
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT id, nazov FROM kategoria WHERE id = ?", mapper, id);
        } catch (EmptyResultDataAccessException e) {
            throw new EntityNotFoundException("Kategória s id " + id + " neexistuje");
        }
    }

    @Override
    public Kategoria save(Kategoria kategoria) {
        if (kategoria.getId() == null) {
            // nová kategória → INSERT; RETURNING id vráti id, ktoré vygenerovala databáza
            Long noveId = jdbcTemplate.queryForObject(
                    "INSERT INTO kategoria (nazov) VALUES (?) RETURNING id",
                    Long.class, kategoria.getNazov());
            kategoria.setId(noveId);
        } else {
            // existujúca kategória → UPDATE; update() vráti počet zmenených riadkov
            int zmenene = jdbcTemplate.update(
                    "UPDATE kategoria SET nazov = ? WHERE id = ?",
                    kategoria.getNazov(), kategoria.getId());
            if (zmenene == 0) {
                throw new EntityNotFoundException("Kategória s id " + kategoria.getId() + " neexistuje");
            }
        }
        return kategoria;
    }

    @Override
    public void delete(long id) {
        // recepty s touto kategóriou sa nezmažú – databáza im nastaví kategoria_id = NULL (ON DELETE SET NULL)
        int zmazane = jdbcTemplate.update("DELETE FROM kategoria WHERE id = ?", id);
        if (zmazane == 0) {
            throw new EntityNotFoundException("Kategória s id " + id + " neexistuje");
        }
    }
}
