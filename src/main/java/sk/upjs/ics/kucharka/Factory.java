package sk.upjs.ics.kucharka;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import sk.upjs.ics.kucharka.dao.IngredienciaDao;
import sk.upjs.ics.kucharka.dao.JedalnicekDao;
import sk.upjs.ics.kucharka.dao.JedalnicekPolozkaDao;
import sk.upjs.ics.kucharka.dao.KategoriaDao;
import sk.upjs.ics.kucharka.dao.ReceptDao;
import sk.upjs.ics.kucharka.dao.ReceptIngredienciaDao;
import sk.upjs.ics.kucharka.dao.ZasobaDao;
import sk.upjs.ics.kucharka.dao.jdbc.JdbcKategoriaDao;
import sk.upjs.ics.kucharka.service.NakupnyZoznamService;
import sk.upjs.ics.kucharka.service.ReceptService;

/**
 * Návrhový vzor Továreň (Factory) + Singleton cez enum.
 * Jediné miesto v aplikácii, ktoré vie, AKÉ implementácie DAO a služieb používame.
 * Zvyšok aplikácie pracuje iba s rozhraniami:
 *
 *     KategoriaDao dao = Factory.INSTANCE.getKategoriaDao();
 *
 * Každý objekt sa vytvorí až pri prvom použití (lazy) a potom sa už iba vracia ten istý.
 */
public enum Factory {

    INSTANCE;

    private JdbcTemplate jdbcTemplate;

    private KategoriaDao kategoriaDao;
    private IngredienciaDao ingredienciaDao;
    private ReceptIngredienciaDao receptIngredienciaDao;
    private ReceptDao receptDao;
    private JedalnicekPolozkaDao jedalnicekPolozkaDao;
    private JedalnicekDao jedalnicekDao;
    private ZasobaDao zasobaDao;

    private ReceptService receptService;
    private NakupnyZoznamService nakupnyZoznamService;

    /**
     * Pripojenie k databáze s connection poolom (HikariCP).
     * Údaje sa dajú zmeniť premennými prostredia, inak sa použijú hodnoty z docker-compose.yml.
     */
    public JdbcTemplate getJdbcTemplate() {
        if (jdbcTemplate == null) {
            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(env("KUCHARKA_DB_URL", "jdbc:postgresql://localhost:5433/kucharka"));
            config.setUsername(env("KUCHARKA_DB_USER", "kucharka"));
            config.setPassword(env("KUCHARKA_DB_PASSWORD", "kucharka"));
            jdbcTemplate = new JdbcTemplate(new HikariDataSource(config));
        }
        return jdbcTemplate;
    }

    /** Toto je vzor – ostatné gettery napíš rovnako. */
    public KategoriaDao getKategoriaDao() {
        if (kategoriaDao == null) {
            kategoriaDao = new JdbcKategoriaDao(getJdbcTemplate());
        }
        return kategoriaDao;
    }

    public IngredienciaDao getIngredienciaDao() {
        // TODO: по образцу getKategoriaDao()
        throw new UnsupportedOperationException("TODO");
    }

    public ReceptIngredienciaDao getReceptIngredienciaDao() {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    public ReceptDao getReceptDao() {
        // TODO: JdbcReceptDao нужен ещё и ReceptIngredienciaDao → передай getReceptIngredienciaDao()
        throw new UnsupportedOperationException("TODO");
    }

    public JedalnicekPolozkaDao getJedalnicekPolozkaDao() {
        // TODO: нужен getReceptDao()
        throw new UnsupportedOperationException("TODO");
    }

    public JedalnicekDao getJedalnicekDao() {
        // TODO: нужен getJedalnicekPolozkaDao()
        throw new UnsupportedOperationException("TODO");
    }

    public ZasobaDao getZasobaDao() {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    public ReceptService getReceptService() {
        // TODO: new ReceptService(getReceptDao(), getZasobaDao())
        throw new UnsupportedOperationException("TODO");
    }

    public NakupnyZoznamService getNakupnyZoznamService() {
        // TODO: new NakupnyZoznamService(getJedalnicekDao(), getZasobaDao())
        throw new UnsupportedOperationException("TODO");
    }

    private static String env(String name, String defaultValue) {
        String value = System.getenv(name);
        return value != null ? value : defaultValue;
    }
}
