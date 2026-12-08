package sk.upjs.ics.kucharka.dao.jdbc;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import sk.upjs.ics.kucharka.dao.ZasobaDao;
import sk.upjs.ics.kucharka.entity.Zasoba;

import java.util.List;
import java.util.Optional;

/**
 * DAO pre tabuľku zasoba (špajza) – implementácia {@link ZasobaDao} cez JdbcTemplate.
 *
 * Vzťah 1:1 s ingredienciou: pre každú ingredienciu najviac jeden záznam,
 * preto save robí "upsert" (INSERT ... ON CONFLICT DO UPDATE).
 */
public class JdbcZasobaDao implements ZasobaDao {

    /** Zásoba + jej ingrediencia v jednom dotaze (JOIN). Stĺpce ingrediencie majú prefix i_. */
    private static final String SELECT = """
            SELECT z.mnozstvo,
                   i.id AS i_id, i.nazov AS i_nazov, i.jednotka AS i_jednotka, i.oddelenie AS i_oddelenie
            FROM zasoba z
            JOIN ingrediencia i ON i.id = z.ingrediencia_id
            """;

    private final JdbcTemplate jdbcTemplate;

    /** Prevedie riadok (zásoba + ingrediencia z JOIN-u) na objekt Zasoba. */
    private final RowMapper<Zasoba> mapper = (rs, rowNum) -> {
        Zasoba z = new Zasoba();
        z.setIngrediencia(JdbcIngredienciaDao.mapIngrediencia(rs, "i_"));
        z.setMnozstvo(rs.getDouble("mnozstvo"));
        return z;
    };

    /** @param jdbcTemplate pripojenie k databáze (dostane ho z Factory, v testoch z AbstractDaoTest) */
    public JdbcZasobaDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Zasoba> getAll() {
        return jdbcTemplate.query(SELECT + "ORDER BY i.nazov", mapper);
    }

    @Override
    public Optional<Zasoba> getByIngredienciaId(long ingredienciaId) {
        // ak ingredienciu doma nemáme, zoznam je prázdny → Optional.empty() (to nie je chyba)
        List<Zasoba> vysledok = jdbcTemplate.query(SELECT + "WHERE z.ingrediencia_id = ?", mapper, ingredienciaId);
        return vysledok.stream().findFirst();
    }

    @Override
    public void save(Zasoba zasoba) {
        // "upsert": ak záznam pre ingredienciu ešte nie je → INSERT,
        // ak už je (ON CONFLICT) → iba zmení množstvo. EXCLUDED = hodnoty, ktoré sme chceli vložiť.
        jdbcTemplate.update("""
                        INSERT INTO zasoba (ingrediencia_id, mnozstvo) VALUES (?, ?)
                        ON CONFLICT (ingrediencia_id) DO UPDATE SET mnozstvo = EXCLUDED.mnozstvo
                        """,
                zasoba.getIngrediencia().getId(), zasoba.getMnozstvo());
    }

    @Override
    public void delete(long ingredienciaId) {
        jdbcTemplate.update("DELETE FROM zasoba WHERE ingrediencia_id = ?", ingredienciaId);
    }
}
