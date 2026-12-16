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
import sk.upjs.ics.kucharka.dao.jdbc.*;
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
// enum s jedinou hodnotou INSTANCE zaručí,
// že Factory existuje v celej aplikácii iba raz (návrhový vzor Singleton).
// Všade ju voláme cez Factory.INSTANCE, napr. Factory.INSTANCE.getReceptDao().
public enum Factory {

    INSTANCE;   // jediná inštancia Factory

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

    /** DAO pre kategórie receptov. */
    public KategoriaDao getKategoriaDao() {
        if (kategoriaDao == null) {
            kategoriaDao = new JdbcKategoriaDao(getJdbcTemplate());
        }
        return kategoriaDao;
    }

    /** DAO pre ingrediencie. */
    public IngredienciaDao getIngredienciaDao() {
        if (ingredienciaDao == null) {
            ingredienciaDao = new JdbcIngredienciaDao(getJdbcTemplate());
        }
        return ingredienciaDao;
    }

    /** DAO pre ingrediencie v receptoch (väzba M:N s množstvom). */
    public ReceptIngredienciaDao getReceptIngredienciaDao() {
        if (receptIngredienciaDao == null) {
            receptIngredienciaDao = new JdbcReceptIngredienciaDao(getJdbcTemplate());
        }
        return receptIngredienciaDao;
    }

    /** DAO pre recepty. */
    public ReceptDao getReceptDao() {
        if (receptDao == null) {
            // recept ukladá aj svoje ingrediencie → potrebuje ReceptIngredienciaDao
            receptDao = new JdbcReceptDao(getJdbcTemplate(), getReceptIngredienciaDao());
        }
        return receptDao;
    }

    /** DAO pre položky jedálnička. */
    public JedalnicekPolozkaDao getJedalnicekPolozkaDao() {
        if (jedalnicekPolozkaDao == null) {
            // položka načítava celý recept → potrebuje ReceptDao
            jedalnicekPolozkaDao = new JdbcJedalnicekPolozkaDao(getJdbcTemplate(), getReceptDao());
        }
        return jedalnicekPolozkaDao;
    }

    /** DAO pre jedálničky. */
    public JedalnicekDao getJedalnicekDao() {
        if (jedalnicekDao == null) {
            // jedálniček načítava svoje položky → potrebuje JedalnicekPolozkaDao
            jedalnicekDao = new JdbcJedalnicekDao(getJdbcTemplate(), getJedalnicekPolozkaDao());
        }
        return jedalnicekDao;
    }

    /** DAO pre zásoby v špajzi. */
    public ZasobaDao getZasobaDao() {
        if (zasobaDao == null) {
            zasobaDao = new JdbcZasobaDao(getJdbcTemplate());
        }
        return zasobaDao;
    }

    /** Služba „Čo uvarím?“ a prepočet receptu na iný počet porcií. */
    public ReceptService getReceptService() {
        if (receptService == null) {
            receptService = new ReceptService(getReceptDao(), getZasobaDao());
        }
        return receptService;
    }

    /** Služba na výpočet nákupného zoznamu z jedálnička. */
    public NakupnyZoznamService getNakupnyZoznamService() {
        if (nakupnyZoznamService == null) {
            nakupnyZoznamService = new NakupnyZoznamService(getJedalnicekDao(), getZasobaDao());
        }
        return nakupnyZoznamService;
    }

    private static String env(String name, String defaultValue) {
        String value = System.getenv(name);
        return value != null ? value : defaultValue;
    }
}
