-- Schéma databázy Kuchárky (PostgreSQL)
-- Poradie tabuliek je dôležité: najprv tie, na ktoré sa ostatné odkazujú.

CREATE TABLE kategoria (
    id    BIGSERIAL PRIMARY KEY,
    nazov VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE ingrediencia (
    id        BIGSERIAL PRIMARY KEY,
    nazov     VARCHAR(100) NOT NULL UNIQUE,
    jednotka  VARCHAR(10)  NOT NULL,              -- hodnota z enumu Jednotka (G, ML, KS, ...)
    oddelenie VARCHAR(30)  NOT NULL DEFAULT 'INE'  -- hodnota z enumu Oddelenie
);

CREATE TABLE recept (
    id               BIGSERIAL PRIMARY KEY,
    nazov            VARCHAR(200) NOT NULL,
    postup           TEXT,
    cas_pripravy_min INT CHECK (cas_pripravy_min > 0),
    pocet_porcii     INT NOT NULL CHECK (pocet_porcii > 0),
    -- 1:N – jedna kategória má veľa receptov. Ak kategóriu zmažeme, recept ostane bez kategórie.
    kategoria_id     BIGINT REFERENCES kategoria (id) ON DELETE SET NULL
);

-- M:N medzi receptom a ingredienciou + atribút "mnozstvo"
CREATE TABLE recept_ingrediencia (
    recept_id       BIGINT NOT NULL REFERENCES recept (id) ON DELETE CASCADE,
    ingrediencia_id BIGINT NOT NULL REFERENCES ingrediencia (id) ON DELETE RESTRICT,
    mnozstvo        NUMERIC(10, 2) NOT NULL CHECK (mnozstvo > 0),
    PRIMARY KEY (recept_id, ingrediencia_id)
);

-- Jedálniček = plán na jeden týždeň. datum_od je vždy pondelok (ISODOW 1)
-- a na každý týždeň môže byť najviac jeden jedálniček (UNIQUE).
CREATE TABLE jedalnicek (
    id       BIGSERIAL PRIMARY KEY,
    nazov    VARCHAR(100) NOT NULL,
    datum_od DATE NOT NULL UNIQUE CHECK (EXTRACT(ISODOW FROM datum_od) = 1)
);

-- Jeden riadok = jeden recept v jeden deň jedálnička
CREATE TABLE jedalnicek_polozka (
    id            BIGSERIAL PRIMARY KEY,
    jedalnicek_id BIGINT   NOT NULL REFERENCES jedalnicek (id) ON DELETE CASCADE,
    recept_id     BIGINT   NOT NULL REFERENCES recept (id) ON DELETE RESTRICT,
    den           SMALLINT NOT NULL CHECK (den BETWEEN 1 AND 7),  -- 1 = pondelok ... 7 = nedeľa
    pocet_porcii  INT      NOT NULL CHECK (pocet_porcii > 0)
);

-- 1:1 s ingredienciou – pre každú ingredienciu najviac jeden záznam o zásobe v špajzi
CREATE TABLE zasoba (
    ingrediencia_id BIGINT PRIMARY KEY REFERENCES ingrediencia (id) ON DELETE CASCADE,
    mnozstvo        NUMERIC(10, 2) NOT NULL CHECK (mnozstvo >= 0)
);
