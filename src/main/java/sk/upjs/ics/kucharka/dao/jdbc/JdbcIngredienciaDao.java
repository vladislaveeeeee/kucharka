package sk.upjs.ics.kucharka.dao.jdbc;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import sk.upjs.ics.kucharka.dao.EntityNotFoundException;
import sk.upjs.ics.kucharka.dao.EntityUndeletableException;
import sk.upjs.ics.kucharka.dao.IngredienciaDao;
import sk.upjs.ics.kucharka.entity.Ingrediencia;
import sk.upjs.ics.kucharka.entity.Jednotka;
import sk.upjs.ics.kucharka.entity.Oddelenie;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * DAO pre tabuľku ingrediencia – implementácia {@link IngredienciaDao} cez JdbcTemplate.
 *
 * Enumy Jednotka a Oddelenie sú v databáze uložené ako text (napr. "G", "MLIECNE").
 * Ingredienciu použitú v recepte databáza nedovolí zmazať → EntityUndeletableException.
 */
public class JdbcIngredienciaDao implements IngredienciaDao {

    private final JdbcTemplate jdbcTemplate;

    /** @param jdbcTemplate pripojenie k databáze (dostane ho z Factory, v testoch z AbstractDaoTest) */
    public JdbcIngredienciaDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Prečíta ingredienciu z jedného riadku výsledku.
     * Používajú ju aj iné DAO (zásoby, ingrediencie receptu), preto je static.
     *
     * @param prefix "" ak sa stĺpce volajú id, nazov, ...;
     *               "i_" ak prišli z JOIN-u s aliasmi i_id, i_nazov, ...
     */
    static Ingrediencia mapIngrediencia(ResultSet rs, String prefix) throws SQLException {
        Ingrediencia i = new Ingrediencia();
        i.setId(rs.getLong(prefix + "id"));
        i.setNazov(rs.getString(prefix + "nazov"));
        // v DB je enum uložený ako text, napr. "G" → Jednotka.G
        i.setJednotka(Jednotka.valueOf(rs.getString(prefix + "jednotka")));
        i.setOddelenie(Oddelenie.valueOf(rs.getString(prefix + "oddelenie")));
        return i;
    }

    @Override
    public List<Ingrediencia> getAll() {
        return jdbcTemplate.query(
                "SELECT id, nazov, jednotka, oddelenie FROM ingrediencia ORDER BY nazov",
                (rs, rowNum) -> mapIngrediencia(rs, ""));
    }

    @Override
    public Ingrediencia getById(long id) {
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT id, nazov, jednotka, oddelenie FROM ingrediencia WHERE id = ?",
                    (rs, rowNum) -> mapIngrediencia(rs, ""), id);
        } catch (EmptyResultDataAccessException e) {
            throw new EntityNotFoundException("Ingrediencia s id " + id + " neexistuje");
        }
    }

    @Override
    public Ingrediencia save(Ingrediencia ingrediencia) {
        if (ingrediencia.getId() == null) {
            // INSERT; enum do DB ukladáme ako text cez name(), napr. Jednotka.G → "G"
            Long noveId = jdbcTemplate.queryForObject(
                    "INSERT INTO ingrediencia (nazov, jednotka, oddelenie) VALUES (?, ?, ?) RETURNING id",
                    Long.class,
                    ingrediencia.getNazov(),
                    ingrediencia.getJednotka().name(),
                    ingrediencia.getOddelenie().name());
            ingrediencia.setId(noveId);
        } else {
            int zmenene = jdbcTemplate.update(
                    "UPDATE ingrediencia SET nazov = ?, jednotka = ?, oddelenie = ? WHERE id = ?",
                    ingrediencia.getNazov(),
                    ingrediencia.getJednotka().name(),
                    ingrediencia.getOddelenie().name(),
                    ingrediencia.getId());
            if (zmenene == 0) {
                throw new EntityNotFoundException("Ingrediencia s id " + ingrediencia.getId() + " neexistuje");
            }
        }
        return ingrediencia;
    }

    @Override
    public void delete(long id) {
        try {
            int zmazane = jdbcTemplate.update("DELETE FROM ingrediencia WHERE id = ?", id);
            if (zmazane == 0) {
                throw new EntityNotFoundException("Ingrediencia s id " + id + " neexistuje");
            }
        } catch (DataIntegrityViolationException e) {
            // v DB je ON DELETE RESTRICT: ingredienciu použitú v recepte databáza nedovolí zmazať
            throw new EntityUndeletableException("Ingredienciu nemožno zmazať, lebo je použitá v recepte.", e);
        }
    }
}
