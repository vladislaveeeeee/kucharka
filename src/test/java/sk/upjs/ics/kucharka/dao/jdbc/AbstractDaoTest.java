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

    private static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:17")
            .withCopyFileToContainer(
                    MountableFile.forHostPath("sql/schema.sql"),
                    "/docker-entrypoint-initdb.d/01-schema.sql");

    protected static final JdbcTemplate jdbcTemplate;

    static {
        POSTGRES.start();
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(POSTGRES.getJdbcUrl());
        config.setUsername(POSTGRES.getUsername());
        config.setPassword(POSTGRES.getPassword());
        jdbcTemplate = new JdbcTemplate(new HikariDataSource(config));
    }

    @BeforeEach
    void vycistiDatabazu() {
        jdbcTemplate.execute("""
                TRUNCATE kategoria, ingrediencia, recept, recept_ingrediencia,
                         jedalnicek, jedalnicek_polozka, zasoba
                RESTART IDENTITY CASCADE
                """);
    }
}
