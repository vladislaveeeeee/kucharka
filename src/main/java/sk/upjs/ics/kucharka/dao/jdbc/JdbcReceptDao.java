package sk.upjs.ics.kucharka.dao.jdbc;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import sk.upjs.ics.kucharka.dao.EntityNotFoundException;
import sk.upjs.ics.kucharka.dao.EntityUndeletableException;
import sk.upjs.ics.kucharka.dao.ReceptDao;
import sk.upjs.ics.kucharka.dao.ReceptFilter;
import sk.upjs.ics.kucharka.dao.ReceptIngredienciaDao;
import sk.upjs.ics.kucharka.entity.Kategoria;
import sk.upjs.ics.kucharka.entity.Recept;
import sk.upjs.ics.kucharka.entity.ReceptIngrediencia;

import java.util.ArrayList;
import java.util.List;

/**
 * DAO pre tabuľku recept – implementácia {@link ReceptDao} cez JdbcTemplate.
 *
 * Recept má kategóriu (1:N, LEFT JOIN) a zoznam ingrediencií (M:N), ktoré načítava
 * a ukladá cez {@link ReceptIngredienciaDao}. findByFilter skladá SQL podľa vyplnených
 * polí filtra (hodnoty vždy cez "?", nikdy priamo v texte SQL).
 */
public class JdbcReceptDao implements ReceptDao {

    /**
     * Recept + jeho kategória. LEFT JOIN preto, lebo recept nemusí mať kategóriu
     * (pri obyčajnom JOIN by sa recept bez kategórie vôbec nevrátil).
     */
    private static final String SELECT = """
            SELECT r.id, r.nazov, r.postup, r.cas_pripravy_min, r.pocet_porcii,
                   k.id AS k_id, k.nazov AS k_nazov
            FROM recept r
            LEFT JOIN kategoria k ON k.id = r.kategoria_id
            """;

    private final JdbcTemplate jdbcTemplate;
    private final ReceptIngredienciaDao receptIngredienciaDao;

    /** Prevedie riadok (recept + kategória z LEFT JOIN-u) na objekt Recept – bez ingrediencií. */
    private final RowMapper<Recept> mapper = (rs, rowNum) -> {
        Recept r = new Recept();
        r.setId(rs.getLong("id"));
        r.setNazov(rs.getString("nazov"));
        r.setPostup(rs.getString("postup"));
        // getInt by pre NULL vrátil 0 – getObject(..., Integer.class) vráti null
        r.setCasPripravyMin(rs.getObject("cas_pripravy_min", Integer.class));
        r.setPocetPorcii(rs.getInt("pocet_porcii"));

        Long kategoriaId = rs.getObject("k_id", Long.class);
        if (kategoriaId != null) {
            Kategoria k = new Kategoria();
            k.setId(kategoriaId);
            k.setNazov(rs.getString("k_nazov"));
            r.setKategoria(k);
        }
        return r;
    };

    /**
     * @param jdbcTemplate          pripojenie k databáze
     * @param receptIngredienciaDao DAO na načítanie a uloženie ingrediencií receptu
     */
    public JdbcReceptDao(JdbcTemplate jdbcTemplate, ReceptIngredienciaDao receptIngredienciaDao) {
        this.jdbcTemplate = jdbcTemplate;
        this.receptIngredienciaDao = receptIngredienciaDao;
    }

    @Override
    public List<Recept> getAll() {
        // bez ingrediencií – na zoznam receptov ich netreba
        return jdbcTemplate.query(SELECT + "ORDER BY r.nazov", mapper);
    }

    @Override
    public List<Recept> findByFilter(ReceptFilter filter) {
        // SQL skladáme po častiach: pre každé vyplnené pole filtra pridáme jednu podmienku.
        // "WHERE 1=1" je vždy pravda – vďaka nemu môže každá podmienka začínať slovom AND.
        StringBuilder sql = new StringBuilder(SELECT + "WHERE 1=1");
        List<Object> parametre = new ArrayList<>();

        if (filter.nazovObsahuje() != null && !filter.nazovObsahuje().isBlank()) {
            // ILIKE = LIKE bez ohľadu na veľké/malé písmená; % = "čokoľvek pred/za"
            sql.append(" AND r.nazov ILIKE ?");
            parametre.add("%" + filter.nazovObsahuje().trim() + "%");
        }
        if (filter.kategoriaId() != null) {
            sql.append(" AND r.kategoria_id = ?");
            parametre.add(filter.kategoriaId());
        }
        if (filter.maxCasMin() != null) {
            sql.append(" AND r.cas_pripravy_min <= ?");
            parametre.add(filter.maxCasMin());
        }
        if (filter.ingredienciaId() != null) {
            // recept, ku ktorému existuje riadok s touto ingredienciou
            sql.append(" AND EXISTS (SELECT 1 FROM recept_ingrediencia ri"
                    + " WHERE ri.recept_id = r.id AND ri.ingrediencia_id = ?)");
            parametre.add(filter.ingredienciaId());
        }
        sql.append(" ORDER BY r.nazov");

        // hodnoty NIKDY nelepíme priamo do SQL – iba cez "?" (ochrana pred SQL injection)
        return jdbcTemplate.query(sql.toString(), mapper, parametre.toArray());
    }

    @Override
    public Recept getById(long id) {
        Recept recept;
        try {
            recept = jdbcTemplate.queryForObject(SELECT + "WHERE r.id = ?", mapper, id);
        } catch (EmptyResultDataAccessException e) {
            throw new EntityNotFoundException("Recept s id " + id + " neexistuje");
        }
        // druhý dotaz: ingrediencie receptu (robí to ReceptIngredienciaDao)
        recept.setIngrediencie(receptIngredienciaDao.getByReceptId(id));
        return recept;
    }

    @Override
    public Recept save(Recept recept) {
        Long kategoriaId = recept.getKategoria() == null ? null : recept.getKategoria().getId();

        // 1) samotný recept: INSERT alebo UPDATE
        if (recept.getId() == null) {
            Long noveId = jdbcTemplate.queryForObject("""
                            INSERT INTO recept (nazov, postup, cas_pripravy_min, pocet_porcii, kategoria_id)
                            VALUES (?, ?, ?, ?, ?) RETURNING id
                            """,
                    Long.class,
                    recept.getNazov(), recept.getPostup(), recept.getCasPripravyMin(),
                    recept.getPocetPorcii(), kategoriaId);
            recept.setId(noveId);
        } else {
            int zmenene = jdbcTemplate.update("""
                            UPDATE recept
                            SET nazov = ?, postup = ?, cas_pripravy_min = ?, pocet_porcii = ?, kategoria_id = ?
                            WHERE id = ?
                            """,
                    recept.getNazov(), recept.getPostup(), recept.getCasPripravyMin(),
                    recept.getPocetPorcii(), kategoriaId, recept.getId());
            if (zmenene == 0) {
                throw new EntityNotFoundException("Recept s id " + recept.getId() + " neexistuje");
            }
        }

        // 2) ingrediencie: staré zmažeme a vložíme aktuálne zo zoznamu
        //    (najjednoduchší spôsob, ako zachytiť pridané, zmenené aj odobraté ingrediencie)
        receptIngredienciaDao.deleteByReceptId(recept.getId());
        for (ReceptIngrediencia ri : recept.getIngrediencie()) {
            ri.setReceptId(recept.getId());
            receptIngredienciaDao.save(ri);
        }
        return recept;
    }

    @Override
    public void delete(long id) {
        try {
            // ingrediencie receptu zmaže databáza sama (ON DELETE CASCADE)
            int zmazane = jdbcTemplate.update("DELETE FROM recept WHERE id = ?", id);
            if (zmazane == 0) {
                throw new EntityNotFoundException("Recept s id " + id + " neexistuje");
            }
        } catch (DataIntegrityViolationException e) {
            // recept naplánovaný v jedálničku (ON DELETE RESTRICT)
            throw new EntityUndeletableException("Recept nemožno zmazať, lebo je v jedálničku.", e);
        }
    }
}
