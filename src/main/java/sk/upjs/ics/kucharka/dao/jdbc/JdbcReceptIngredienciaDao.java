package sk.upjs.ics.kucharka.dao.jdbc;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import sk.upjs.ics.kucharka.dao.ReceptIngredienciaDao;
import sk.upjs.ics.kucharka.entity.ReceptIngrediencia;

import java.util.List;

/**
 * DAO pre tabuľku recept_ingrediencia – väzba M:N medzi receptom a ingredienciou
 * s atribútom mnozstvo (ktorá ingrediencia je v ktorom recepte a koľko jej treba).
 * Používa ho najmä JdbcReceptDao pri načítaní a ukladaní receptu.
 */
public class JdbcReceptIngredienciaDao implements ReceptIngredienciaDao {

    private final JdbcTemplate jdbcTemplate;

    /** Prevedie riadok (väzba + ingrediencia z JOIN-u) na objekt ReceptIngrediencia. */
    private final RowMapper<ReceptIngrediencia> mapper = (rs, rowNum) -> {
        ReceptIngrediencia ri = new ReceptIngrediencia();
        ri.setReceptId(rs.getLong("recept_id"));
        ri.setIngrediencia(JdbcIngredienciaDao.mapIngrediencia(rs, "i_"));
        ri.setMnozstvo(rs.getDouble("mnozstvo"));
        return ri;
    };

    /** @param jdbcTemplate pripojenie k databáze (dostane ho z Factory, v testoch z AbstractDaoTest) */
    public JdbcReceptIngredienciaDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<ReceptIngrediencia> getByReceptId(long receptId) {
        // JOIN, aby sme hneď mali celý objekt Ingrediencia (názov, jednotku...), nielen jej id
        return jdbcTemplate.query("""
                        SELECT ri.recept_id, ri.mnozstvo,
                               i.id AS i_id, i.nazov AS i_nazov, i.jednotka AS i_jednotka, i.oddelenie AS i_oddelenie
                        FROM recept_ingrediencia ri
                        JOIN ingrediencia i ON i.id = ri.ingrediencia_id
                        WHERE ri.recept_id = ?
                        ORDER BY i.nazov
                        """,
                mapper, receptId);
    }

    @Override
    public void save(ReceptIngrediencia ri) {
        // upsert: nová ingrediencia v recepte → INSERT, už tam je → zmení sa množstvo
        jdbcTemplate.update("""
                        INSERT INTO recept_ingrediencia (recept_id, ingrediencia_id, mnozstvo) VALUES (?, ?, ?)
                        ON CONFLICT (recept_id, ingrediencia_id) DO UPDATE SET mnozstvo = EXCLUDED.mnozstvo
                        """,
                ri.getReceptId(), ri.getIngrediencia().getId(), ri.getMnozstvo());
    }

    @Override
    public void delete(long receptId, long ingredienciaId) {
        jdbcTemplate.update("DELETE FROM recept_ingrediencia WHERE recept_id = ? AND ingrediencia_id = ?",
                receptId, ingredienciaId);
    }

    @Override
    public void deleteByReceptId(long receptId) {
        jdbcTemplate.update("DELETE FROM recept_ingrediencia WHERE recept_id = ?", receptId);
    }
}
