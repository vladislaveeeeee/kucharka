package sk.upjs.ics.kucharka.dao.jdbc;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import sk.upjs.ics.kucharka.dao.EntityNotFoundException;
import sk.upjs.ics.kucharka.dao.JedalnicekPolozkaDao;
import sk.upjs.ics.kucharka.dao.ReceptDao;
import sk.upjs.ics.kucharka.entity.JedalnicekPolozka;
import sk.upjs.ics.kucharka.entity.Recept;

import java.time.DayOfWeek;
import java.util.List;

/**
 * DAO pre tabuľku jedalnicek_polozka: ktorý recept v ktorý deň týždňa a pre koľko porcií.
 * Deň je v databáze číslo 1–7, v Jave {@link java.time.DayOfWeek}.
 */
public class JdbcJedalnicekPolozkaDao implements JedalnicekPolozkaDao {

    private final JdbcTemplate jdbcTemplate;
    private final ReceptDao receptDao;

    /** Prevedie jeden riadok na JedalnicekPolozka; recept má zatiaľ vyplnené iba id. */
    private final RowMapper<JedalnicekPolozka> mapper = (rs, rowNum) -> {
        JedalnicekPolozka p = new JedalnicekPolozka();
        p.setId(rs.getLong("id"));
        p.setJedalnicekId(rs.getLong("jedalnicek_id"));
        // v DB je deň číslo 1–7, v Jave DayOfWeek (1 = MONDAY ... 7 = SUNDAY)
        p.setDen(DayOfWeek.of(rs.getInt("den")));
        p.setPocetPorcii(rs.getInt("pocet_porcii"));
        // zatiaľ len recept s id – celý recept doplníme v getByJedalnicekId
        Recept r = new Recept();
        r.setId(rs.getLong("recept_id"));
        p.setRecept(r);
        return p;
    };

    /**
     * @param jdbcTemplate pripojenie k databáze
     * @param receptDao    DAO na načítanie celého receptu (aj s ingredienciami) ku každej položke
     */
    public JdbcJedalnicekPolozkaDao(JdbcTemplate jdbcTemplate, ReceptDao receptDao) {
        this.jdbcTemplate = jdbcTemplate;
        this.receptDao = receptDao;
    }

    @Override
    public List<JedalnicekPolozka> getByJedalnicekId(long jedalnicekId) {
        List<JedalnicekPolozka> polozky = jdbcTemplate.query(
                "SELECT id, jedalnicek_id, recept_id, den, pocet_porcii FROM jedalnicek_polozka"
                        + " WHERE jedalnicek_id = ? ORDER BY den, id",
                mapper, jedalnicekId);
        // nákupný zoznam potrebuje recept AJ s ingredienciami → načítame celý cez ReceptDao.
        // Je to "N+1 dotazov" (1 na položky + 1 na každý recept) – na týždenný jedálniček stačí.
        for (JedalnicekPolozka p : polozky) {
            p.setRecept(receptDao.getById(p.getRecept().getId()));
        }
        return polozky;
    }

    @Override
    public JedalnicekPolozka save(JedalnicekPolozka polozka) {
        if (polozka.getId() == null) {
            Long noveId = jdbcTemplate.queryForObject("""
                            INSERT INTO jedalnicek_polozka (jedalnicek_id, recept_id, den, pocet_porcii)
                            VALUES (?, ?, ?, ?) RETURNING id
                            """,
                    Long.class,
                    polozka.getJedalnicekId(), polozka.getRecept().getId(),
                    polozka.getDen().getValue(), polozka.getPocetPorcii());
            polozka.setId(noveId);
        } else {
            int zmenene = jdbcTemplate.update("""
                            UPDATE jedalnicek_polozka
                            SET jedalnicek_id = ?, recept_id = ?, den = ?, pocet_porcii = ?
                            WHERE id = ?
                            """,
                    polozka.getJedalnicekId(), polozka.getRecept().getId(),
                    polozka.getDen().getValue(), polozka.getPocetPorcii(), polozka.getId());
            if (zmenene == 0) {
                throw new EntityNotFoundException("Položka jedálnička s id " + polozka.getId() + " neexistuje");
            }
        }
        return polozka;
    }

    @Override
    public void delete(long id) {
        int zmazane = jdbcTemplate.update("DELETE FROM jedalnicek_polozka WHERE id = ?", id);
        if (zmazane == 0) {
            throw new EntityNotFoundException("Položka jedálnička s id " + id + " neexistuje");
        }
    }
}
