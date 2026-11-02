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


INSERT INTO ingrediencia (nazov, jednotka, oddelenie) VALUES
('Voda', 'ML', 'NAPOJE'),
('Rasca', 'G', 'KORENIE'),
('Cierne korenie', 'G', 'KORENIE');


INSERT INTO recept (nazov, postup, cas_pripravy_min, pocet_porcii, kategoria_id) VALUES
('Rascová polievka s vajcom',
'1. V hrnci roztopte maslo, pridajte múku a kmin. Smažte na miernom ohni asi 1 minútu a neustále miešajte, aby sa múka jemne zafarbila. 2. Pomaly prilievajte studenú vodu a dôkladne miešajte metličkou, aby nevznikli hrudky. Osolte a okoreňte. 3. Priveďte do varu a varte na slabom ohni 10 minút. 4. V samostatnej miske rozšľahajte vajcia vidličkou. Pridajte ich tenkým prúdom do vriacej polievky a neustále miešajte, aby sa vytvorili vaječné vločky. Odstavte z ohňa. Podávajte s krutónmi.',
20, 5, 1);

-- recept pre Rascovu polievka s vajcom
INSERT INTO recept_ingrediencia (recept_id, ingrediencia_id, mnozstvo) VALUES
(3, 8, 1000),  -- voda
(3, 6, 2),     -- vajcia
(3, 4, 40),    -- maslo
(3, 7, 40),    -- hladká múka
(3, 9, 5),     -- rasca
(3, 5, 5),     -- soľ
(3, 10, 2);    -- čierne korenie
