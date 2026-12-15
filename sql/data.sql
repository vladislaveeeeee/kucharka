-- Ukážkové dáta, aby aplikácia nebola po spustení prázdna.
-- Recepty a jedálniček sa spájajú s ingredienciami podľa názvu (JOIN na nazov),
-- takže netreba ručne počítať id.

INSERT INTO kategoria (nazov) VALUES
    ('Raňajky'),
    ('Polievka'),
    ('Hlavné jedlo'),
    ('Dezert');

INSERT INTO ingrediencia (nazov, jednotka, oddelenie) VALUES
    -- zelenina a ovocie
    ('Zemiaky',              'G',      'ZELENINA_OVOCIE'),
    ('Cibuľa',               'KS',     'ZELENINA_OVOCIE'),
    ('Cesnak',               'KS',     'ZELENINA_OVOCIE'),
    ('Mrkva',                'G',      'ZELENINA_OVOCIE'),
    ('Banán',                'KS',     'ZELENINA_OVOCIE'),
    -- pečivo
    ('Rožok',                'KS',     'PECIVO'),
    -- mliečne výrobky a vajcia
    ('Mlieko',               'ML',     'MLIECNE'),
    ('Maslo',                'G',      'MLIECNE'),
    ('Vajcia',               'KS',     'MLIECNE'),
    ('Parmezán',             'G',      'MLIECNE'),
    -- mäso
    ('Kuracie stehná',       'G',      'MASO'),
    ('Kuracie prsia',        'G',      'MASO'),
    ('Slanina',              'G',      'MASO'),
    ('Mleté hovädzie mäso',  'G',      'MASO'),
    -- trvanlivé
    ('Hladká múka',          'G',      'TRVANLIVE'),
    ('Ovsené vločky',        'G',      'TRVANLIVE'),
    ('Vlašské orechy',       'G',      'TRVANLIVE'),
    ('Med',                  'LYZICA', 'TRVANLIVE'),
    ('Špagety',              'G',      'TRVANLIVE'),
    ('Ryža',                 'G',      'TRVANLIVE'),
    ('Paradajková passata',  'ML',     'TRVANLIVE'),
    ('Olivový olej',         'ML',     'TRVANLIVE'),
    -- korenie
    ('Soľ',                  'G',      'KORENIE'),
    ('Čierne korenie',       'G',      'KORENIE'),
    ('Rasca',                'G',      'KORENIE'),
    ('Sladká paprika',       'G',      'KORENIE'),
    ('Škorica',              'STIPKA', 'KORENIE'),
    -- nápoje
    ('Voda',                 'ML',     'NAPOJE');

INSERT INTO recept (nazov, postup, cas_pripravy_min, pocet_porcii, kategoria_id) VALUES
    ('Ovsená kaša s orechmi',
     'Vločky zalejeme mliekom a varíme 5 minút za stáleho miešania. Pridáme nakrájaný banán, posekané orechy, med a štipku škorice.',
     10, 2, (SELECT id FROM kategoria WHERE nazov = 'Raňajky')),
    ('Miešané vajcia s rožkom',
     'Na masle rozšľaháme vajcia, osolíme a za stáleho miešania necháme zatuhnúť. Podávame s rožkom.',
     10, 2, (SELECT id FROM kategoria WHERE nazov = 'Raňajky')),
    ('Pečené zemiaky s kuracím mäsom',
     'Zemiaky nakrájame na mesiačiky. Stehná a zemiaky premiešame s olejom, cesnakom, paprikou a soľou. Pečieme na 200 °C asi 50 minút.',
     60, 4, (SELECT id FROM kategoria WHERE nazov = 'Hlavné jedlo')),
    ('Cestoviny carbonara',
     'Špagety uvaríme al dente. Slaninu opražíme. Vajcia rozmiešame s parmezánom a korením. Horúce cestoviny zmiešame so slaninou a vajíčkovou zmesou mimo ohňa.',
     20, 2, (SELECT id FROM kategoria WHERE nazov = 'Hlavné jedlo')),
    ('Špagety bolonské',
     'Na oleji opražíme cibuľu a cesnak, pridáme mleté mäso a opečieme. Zalejeme passatou, osolíme a dusíme 30 minút. Podávame so špagetami.',
     45, 4, (SELECT id FROM kategoria WHERE nazov = 'Hlavné jedlo')),
    ('Kuracie rizoto',
     'Na masle opražíme cibuľu a mrkvu, pridáme kúsky kuracích pŕs a ryžu. Postupne podlievame vodou a varíme 20 minút. Na konci primiešame parmezán.',
     40, 4, (SELECT id FROM kategoria WHERE nazov = 'Hlavné jedlo')),
    ('Zemiaková kaša',
     'Zemiaky ošúpeme, uvaríme v osolenej vode, scedíme, pridáme maslo a teplé mlieko a roztlačíme.',
     30, 4, (SELECT id FROM kategoria WHERE nazov = 'Hlavné jedlo')),
    ('Rascová polievka s vajcom',
     'Na masle opražíme múku s rascou. Zalejeme studenou vodou, osolíme, okoreníme a varíme 10 minút. Rozšľahané vajcia vlejeme tenkým prúdom do vriacej polievky.',
     20, 4, (SELECT id FROM kategoria WHERE nazov = 'Polievka')),
    ('Palacinky',
     'Vymiešame múku, mlieko, vajcia a štipku soli. Pečieme na rozohriatej panvici z oboch strán.',
     40, 4, (SELECT id FROM kategoria WHERE nazov = 'Dezert'));

-- Ingrediencie receptov: (recept, ingrediencia, množstvo v jednotke ingrediencie)
INSERT INTO recept_ingrediencia (recept_id, ingrediencia_id, mnozstvo)
SELECT r.id, i.id, v.mnozstvo
FROM (VALUES
    ('Ovsená kaša s orechmi',          'Ovsené vločky',       100),
    ('Ovsená kaša s orechmi',          'Mlieko',              400),
    ('Ovsená kaša s orechmi',          'Vlašské orechy',       40),
    ('Ovsená kaša s orechmi',          'Banán',                 1),
    ('Ovsená kaša s orechmi',          'Med',                   2),
    ('Ovsená kaša s orechmi',          'Škorica',               1),

    ('Miešané vajcia s rožkom',        'Vajcia',                4),
    ('Miešané vajcia s rožkom',        'Maslo',                10),
    ('Miešané vajcia s rožkom',        'Soľ',                   2),
    ('Miešané vajcia s rožkom',        'Rožok',                 2),

    ('Pečené zemiaky s kuracím mäsom', 'Kuracie stehná',      800),
    ('Pečené zemiaky s kuracím mäsom', 'Zemiaky',            1000),
    ('Pečené zemiaky s kuracím mäsom', 'Cesnak',                3),
    ('Pečené zemiaky s kuracím mäsom', 'Olivový olej',         40),
    ('Pečené zemiaky s kuracím mäsom', 'Sladká paprika',        5),
    ('Pečené zemiaky s kuracím mäsom', 'Soľ',                   5),

    ('Cestoviny carbonara',            'Špagety',             200),
    ('Cestoviny carbonara',            'Slanina',             100),
    ('Cestoviny carbonara',            'Vajcia',                2),
    ('Cestoviny carbonara',            'Parmezán',             50),
    ('Cestoviny carbonara',            'Čierne korenie',        2),
    ('Cestoviny carbonara',            'Soľ',                   5),

    ('Špagety bolonské',               'Špagety',             400),
    ('Špagety bolonské',               'Mleté hovädzie mäso', 500),
    ('Špagety bolonské',               'Cibuľa',                1),
    ('Špagety bolonské',               'Cesnak',                2),
    ('Špagety bolonské',               'Paradajková passata', 500),
    ('Špagety bolonské',               'Olivový olej',         20),
    ('Špagety bolonské',               'Soľ',                   5),

    ('Kuracie rizoto',                 'Ryža',                300),
    ('Kuracie rizoto',                 'Kuracie prsia',       400),
    ('Kuracie rizoto',                 'Cibuľa',                1),
    ('Kuracie rizoto',                 'Mrkva',               150),
    ('Kuracie rizoto',                 'Maslo',                30),
    ('Kuracie rizoto',                 'Parmezán',             40),
    ('Kuracie rizoto',                 'Voda',                900),
    ('Kuracie rizoto',                 'Soľ',                   5),

    ('Zemiaková kaša',                 'Zemiaky',            1000),
    ('Zemiaková kaša',                 'Mlieko',              200),
    ('Zemiaková kaša',                 'Maslo',                50),
    ('Zemiaková kaša',                 'Soľ',                   5),

    ('Rascová polievka s vajcom',      'Voda',               1000),
    ('Rascová polievka s vajcom',      'Vajcia',                2),
    ('Rascová polievka s vajcom',      'Maslo',                40),
    ('Rascová polievka s vajcom',      'Hladká múka',          40),
    ('Rascová polievka s vajcom',      'Rasca',                 5),
    ('Rascová polievka s vajcom',      'Soľ',                   5),
    ('Rascová polievka s vajcom',      'Čierne korenie',        2),

    ('Palacinky',                      'Hladká múka',         250),
    ('Palacinky',                      'Mlieko',              500),
    ('Palacinky',                      'Vajcia',                2),
    ('Palacinky',                      'Soľ',                   2)
) AS v (recept, ingrediencia, mnozstvo)
JOIN recept r       ON r.nazov = v.recept
JOIN ingrediencia i ON i.nazov = v.ingrediencia;

-- Jedálniček na aktuálny týždeň (date_trunc('week', ...) = pondelok)
INSERT INTO jedalnicek (nazov, datum_od) VALUES
    ('Prvý týždeň', date_trunc('week', CURRENT_DATE)::date);

-- Položky jedálnička: (deň 1 = pondelok ... 7 = nedeľa, recept, počet porcií)
INSERT INTO jedalnicek_polozka (jedalnicek_id, recept_id, den, pocet_porcii)
SELECT j.id, r.id, v.den, v.porcie
FROM (VALUES
    (1, 'Ovsená kaša s orechmi',          2),
    (1, 'Pečené zemiaky s kuracím mäsom', 4),
    (1, 'Cestoviny carbonara',            2),
    (2, 'Miešané vajcia s rožkom',        2),
    (2, 'Špagety bolonské',               4),
    (3, 'Ovsená kaša s orechmi',          2),
    (3, 'Kuracie rizoto',                 4),
    (4, 'Rascová polievka s vajcom',      4),
    (4, 'Zemiaková kaša',                 2),
    (5, 'Miešané vajcia s rožkom',        2),
    (5, 'Cestoviny carbonara',            2),
    (6, 'Palacinky',                      4),
    (7, 'Pečené zemiaky s kuracím mäsom', 4)
) AS v (den, recept, porcie)
JOIN jedalnicek j ON j.nazov = 'Prvý týždeň'
JOIN recept r     ON r.nazov = v.recept;

-- Čo už máme doma v špajzi
INSERT INTO zasoba (ingrediencia_id, mnozstvo)
SELECT i.id, v.mnozstvo
FROM (VALUES
    ('Soľ',             500),
    ('Čierne korenie',   50),
    ('Sladká paprika',   30),
    ('Olivový olej',    500),
    ('Hladká múka',    1000),
    ('Ryža',            500),
    ('Mlieko',          500),
    ('Vajcia',            6),
    ('Voda',          10000)
) AS v (ingrediencia, mnozstvo)
JOIN ingrediencia i ON i.nazov = v.ingrediencia;
