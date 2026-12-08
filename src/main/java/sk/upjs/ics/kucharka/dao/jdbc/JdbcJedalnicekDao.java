package sk.upjs.ics.kucharka.dao.jdbc;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import sk.upjs.ics.kucharka.dao.EntityNotFoundException;
import sk.upjs.ics.kucharka.dao.JedalnicekDao;
import sk.upjs.ics.kucharka.dao.JedalnicekPolozkaDao;
import sk.upjs.ics.kucharka.entity.Jedalnicek;

import java.time.LocalDate;
import java.util.List;

/**
 * DAO pre tabuľku jedalnicek – implementácia {@link JedalnicekDao} cez JdbcTemplate.
 *
 * Ukladá iba "hlavičku" jedálnička (názov, dátum začiatku týždňa); položky
 * (vzťah 1:N) načítava cez {@link JedalnicekPolozkaDao}.
 */
public class JdbcJedalnicekDao implements JedalnicekDao {

    private final JdbcTemplate jdbcTemplate;
    private final JedalnicekPolozkaDao jedalnicekPolozkaDao;

    /** Prevedie jeden riadok na objekt Jedalnicek – bez položiek. */
    private final RowMapper<Jedalnicek> mapper = (rs, rowNum) -> {
        Jedalnicek j = new Jedalnicek();
        j.setId(rs.getLong("id"));
        j.setNazov(rs.getString("nazov"));
        // dátum z DB rovno ako LocalDate
        j.setDatumOd(rs.getObject("datum_od", LocalDate.class));
        return j;
    };

    /**
     * @param jdbcTemplate         pripojenie k databáze
     * @param jedalnicekPolozkaDao DAO na načítanie položiek jedálnička
     */
    public JdbcJedalnicekDao(JdbcTemplate jdbcTemplate, JedalnicekPolozkaDao jedalnicekPolozkaDao) {
        this.jdbcTemplate = jdbcTemplate;
        this.jedalnicekPolozkaDao = jedalnicekPolozkaDao;
    }

    @Override
    public List<Jedalnicek> getAll() {
        // bez položiek, najnovší jedálniček prvý
        return jdbcTemplate.query("SELECT id, nazov, datum_od FROM jedalnicek ORDER BY datum_od DESC, id DESC", mapper);
    }

    @Override
    public Jedalnicek getById(long id) {
        Jedalnicek j;
        try {
            j = jdbcTemplate.queryForObject("SELECT id, nazov, datum_od FROM jedalnicek WHERE id = ?", mapper, id);
        } catch (EmptyResultDataAccessException e) {
            throw new EntityNotFoundException("Jedálniček s id " + id + " neexistuje");
        }
        // položky načíta JedalnicekPolozkaDao (aj s receptami)
        j.setPolozky(jedalnicekPolozkaDao.getByJedalnicekId(id));
        return j;
    }

    @Override
    public Jedalnicek save(Jedalnicek jedalnicek) {
        // ukladá sa len "hlavička" – názov a dátum. Položky ukladá JedalnicekPolozkaDao.
        if (jedalnicek.getId() == null) {
            Long noveId = jdbcTemplate.queryForObject(
                    "INSERT INTO jedalnicek (nazov, datum_od) VALUES (?, ?) RETURNING id",
                    Long.class, jedalnicek.getNazov(), jedalnicek.getDatumOd());
            jedalnicek.setId(noveId);
        } else {
            int zmenene = jdbcTemplate.update(
                    "UPDATE jedalnicek SET nazov = ?, datum_od = ? WHERE id = ?",
                    jedalnicek.getNazov(), jedalnicek.getDatumOd(), jedalnicek.getId());
            if (zmenene == 0) {
                throw new EntityNotFoundException("Jedálniček s id " + jedalnicek.getId() + " neexistuje");
            }
        }
        return jedalnicek;
    }

    @Override
    public void delete(long id) {
        // položky jedálnička zmaže databáza sama (ON DELETE CASCADE)
        int zmazane = jdbcTemplate.update("DELETE FROM jedalnicek WHERE id = ?", id);
        if (zmazane == 0) {
            throw new EntityNotFoundException("Jedálniček s id " + id + " neexistuje");
        }
    }
}
