-- Ukážkové dáta, aby aplikácia nebola po spustení prázdna.
-- TODO (ты): добавь ещё 3–5 рецептов, чтобы на обороне было что показать.

INSERT INTO kategoria (nazov) VALUES
    ('Polievka'),
    ('Hlavné jedlo'),
    ('Dezert');

INSERT INTO ingrediencia (nazov, jednotka, oddelenie) VALUES
    ('Zemiaky',     'G',  'ZELENINA_OVOCIE'),
    ('Cibuľa',      'KS', 'ZELENINA_OVOCIE'),
    ('Mlieko',      'ML', 'MLIECNE'),
    ('Maslo',       'G',  'MLIECNE'),
    ('Soľ',         'G',  'KORENIE'),
    ('Vajcia',      'KS', 'MLIECNE'),
    ('Hladká múka', 'G',  'TRVANLIVE');

-- Zemiaková kaša (4 porcie)
INSERT INTO recept (nazov, postup, cas_pripravy_min, pocet_porcii, kategoria_id) VALUES
    ('Zemiaková kaša',
     'Zemiaky ošúpeme, uvaríme v osolenej vode, scedíme, pridáme maslo a teplé mlieko a roztlačíme.',
     30, 4, 2);

INSERT INTO recept_ingrediencia (recept_id, ingrediencia_id, mnozstvo) VALUES
    (1, 1, 1000),
    (1, 3, 200),
    (1, 4, 50),
    (1, 5, 5);

-- Palacinky (4 porcie)
INSERT INTO recept (nazov, postup, cas_pripravy_min, pocet_porcii, kategoria_id) VALUES
    ('Palacinky',
     'Vymiešame múku, mlieko, vajcia a štipku soli. Pečieme na rozohriatej panvici z oboch strán.',
     40, 4, 3);

INSERT INTO recept_ingrediencia (recept_id, ingrediencia_id, mnozstvo) VALUES
    (2, 7, 250),
    (2, 3, 500),
    (2, 6, 2),
    (2, 5, 2);

INSERT INTO jedalnicek (nazov, datum_od) VALUES
    ('Prvý týždeň', CURRENT_DATE);

INSERT INTO jedalnicek_polozka (jedalnicek_id, recept_id, den, pocet_porcii) VALUES
    (1, 1, 1, 2),
    (1, 2, 3, 4);

INSERT INTO zasoba (ingrediencia_id, mnozstvo) VALUES
    (5, 500),   -- soli máme dosť
    (3, 300);   -- trochu mlieka
