package sk.upjs.ics.kucharka.dao.jdbc;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.MountableFile;

/**
 * Spoločný predok všetkých DAO testov (5. prednáška – Testcontainers).
 *
 * Pred prvým testom sa v Dockeri spustí čistá PostgreSQL so schémou zo sql/schema.sql
 * (BEZ ukážkových dát). Jeden kontajner sa zdieľa medzi všetkými testovacími triedami
 * a po skončení testov ho Testcontainers sám zmaže.
 * Pred KAŽDÝM testom sa všetky tabuľky vyprázdnia, aby testy neboli na sebe závislé.
 *
 * Potrebuješ mať spustený Docker Desktop.
 */
public abstract class AbstractDaoTest {

    // Testcontainers: dočasná PostgreSQL 17 v Dockeri iba pre testy.
    // Pracovná databáza (port 5433, s receptami) sa NEMENÍ – testy majú vlastnú, prázdnu.
    // Pri štarte sa do kontajnera skopíruje schema.sql → vytvoria sa tabuľky (bez data.sql).
    private static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:17")
            .withCopyFileToContainer(
                    MountableFile.forHostPath("sql/schema.sql"),
                    "/docker-entrypoint-initdb.d/01-schema.sql");

    // JdbcTemplate pre testy – každý DAO test ho dá do konštruktora svojho DAO
    protected static final JdbcTemplate jdbcTemplate;

    // static blok sa vykoná iba raz → jeden kontajner pre všetky testy (testy sú rýchlejšie)
    static {
        POSTGRES.start();                          // spustí kontajner s databázou
        // to isté ako vo Factory (Hikari + JdbcTemplate), len adresu, meno a heslo
        // nedávame my, ale dostaneme ich od kontajnera
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(POSTGRES.getJdbcUrl());
        config.setUsername(POSTGRES.getUsername());
        config.setPassword(POSTGRES.getPassword());
        jdbcTemplate = new JdbcTemplate(new HikariDataSource(config));
    }

    // @BeforeEach = spustí sa pred KAŽDÝM testom.
    // TRUNCATE vyprázdni všetky tabuľky, RESTART IDENTITY začne id znova od 1.
    // Každý test teda začína s prázdnou databázou a nezávisí od iných testov.
    @BeforeEach
    void vycistiDatabazu() {
        jdbcTemplate.execute("""
                TRUNCATE kategoria, ingrediencia, recept, recept_ingrediencia,
                         jedalnicek, jedalnicek_polozka, zasoba
                RESTART IDENTITY CASCADE
                """);
    }
}
