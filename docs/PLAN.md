# Plán projektu Kuchárka

## Dátový model (ER diagram)

GitHub tento diagram vykreslí automaticky. Hodí sa na predstavenie návrhu 4.11.

```mermaid
erDiagram
    KATEGORIA ||--o{ RECEPT : "má"
    RECEPT ||--|{ RECEPT_INGREDIENCIA : "obsahuje"
    INGREDIENCIA ||--o{ RECEPT_INGREDIENCIA : "je v"
    JEDALNICEK ||--o{ JEDALNICEK_POLOZKA : "má"
    RECEPT ||--o{ JEDALNICEK_POLOZKA : "je naplánovaný v"
    INGREDIENCIA ||--o| ZASOBA : "je v špajzi"

    KATEGORIA {
        bigint id PK
        varchar nazov
    }
    RECEPT {
        bigint id PK
        varchar nazov
        text postup
        int cas_pripravy_min
        int pocet_porcii
        bigint kategoria_id FK
    }
    INGREDIENCIA {
        bigint id PK
        varchar nazov
        varchar jednotka
        varchar oddelenie
    }
    RECEPT_INGREDIENCIA {
        bigint recept_id PK, FK
        bigint ingrediencia_id PK, FK
        numeric mnozstvo
    }
    JEDALNICEK {
        bigint id PK
        varchar nazov
        date datum_od
    }
    JEDALNICEK_POLOZKA {
        bigint id PK
        bigint jedalnicek_id FK
        bigint recept_id FK
        smallint den
        int pocet_porcii
    }
    ZASOBA {
        bigint ingrediencia_id PK, FK
        numeric mnozstvo
    }
```

Vzťahy: 1:N (kategória → recepty, jedálniček → položky), M:N s atribútom
(recept ↔ ingrediencia cez `recept_ingrediencia.mnozstvo`), 1:1 (ingrediencia ↔ zásoba).

## Diagram tried (UML)

### Entity a ich vzťahy

`-` = private pole, `+` = public metóda. ◆ = kompozícia (celok sa skladá z častí), → = asociácia (odkaz).

```mermaid
%%{init: {'theme':'base','themeVariables':{'primaryColor':'#d6e4f5','primaryBorderColor':'#333333','lineColor':'#333333','fontSize':'16px'}}}%%
classDiagram
    direction LR
    class Kategoria {
        -id: Long
        -nazov: String
        +getId() Long
        +setId(id: Long) void
        +getNazov() String
        +setNazov(nazov: String) void
        +toString() String
    }
    class Ingrediencia {
        -id: Long
        -nazov: String
        -jednotka: Jednotka
        -oddelenie: Oddelenie
        +getId() Long
        +setId(id: Long) void
        +getNazov() String
        +setNazov(nazov: String) void
        +getJednotka() Jednotka
        +setJednotka(jednotka: Jednotka) void
        +getOddelenie() Oddelenie
        +setOddelenie(oddelenie: Oddelenie) void
        +toString() String
        +equals(Object o) boolean
        +hashCode() int
    }
    class Recept {
        -id: Long
        -nazov: String
        -postup: String
        -casPripravyMin: Integer
        -pocetPorcii: int
        -kategoria: Kategoria
        -ingrediencie: List~ReceptIngrediencia~
        +getId() Long
        +setId(id: Long) void
        +getNazov() String
        +setNazov(nazov: String) void
        +getPostup() String
        +setPostup(postup: String) void
        +getCasPripravyMin() Integer
        +setCasPripravyMin(casPripravyMin: Integer) void
        +getPocetPorcii() int
        +setPocetPorcii(pocetPorcii: int) void
        +getKategoria() Kategoria
        +setKategoria(kategoria: Kategoria) void
        +getIngrediencie() List~ReceptIngrediencia~
        +setIngrediencie(ingrediencie: List~ReceptIngrediencia~) void
        +toString() String
    }
    class ReceptIngrediencia {
        -receptId: Long
        -ingrediencia: Ingrediencia
        -mnozstvo: double
        +getReceptId() Long
        +setReceptId(receptId: Long) void
        +getIngrediencia() Ingrediencia
        +setIngrediencia(ingrediencia: Ingrediencia) void
        +getMnozstvo() double
        +setMnozstvo(mnozstvo: double) void
        +toString() String
    }
    class Jedalnicek {
        -id: Long
        -nazov: String
        -datumOd: LocalDate
        -polozky: List~JedalnicekPolozka~
        +getId() Long
        +setId(id: Long) void
        +getNazov() String
        +setNazov(nazov: String) void
        +getDatumOd() LocalDate
        +setDatumOd(datumOd: LocalDate) void
        +getPolozky() List~JedalnicekPolozka~
        +setPolozky(polozky: List~JedalnicekPolozka~) void
        +toString() String
    }
    class JedalnicekPolozka {
        -id: Long
        -jedalnicekId: Long
        -den: DayOfWeek
        -recept: Recept
        -pocetPorcii: int
        +getId() Long
        +setId(id: Long) void
        +getJedalnicekId() Long
        +setJedalnicekId(jedalnicekId: Long) void
        +getDen() DayOfWeek
        +setDen(den: DayOfWeek) void
        +getRecept() Recept
        +setRecept(recept: Recept) void
        +getPocetPorcii() int
        +setPocetPorcii(pocetPorcii: int) void
        +toString() String
    }
    class Zasoba {
        -ingrediencia: Ingrediencia
        -mnozstvo: double
        +getIngrediencia() Ingrediencia
        +setIngrediencia(ingrediencia: Ingrediencia) void
        +getMnozstvo() double
        +setMnozstvo(mnozstvo: double) void
        +toString() String
    }
    class Jednotka {
        <<enumeration>>
        G
        ML
        KS
        LYZICA
        STIPKA
    }
    class Oddelenie {
        <<enumeration>>
        ZELENINA_OVOCIE
        PECIVO
        MLIECNE
        MASO
        TRVANLIVE
        KORENIE
        MRAZENE
        NAPOJE
        INE
    }
    Recept "*" --> "0..1" Kategoria
    Recept "1" *-- "*" ReceptIngrediencia
    ReceptIngrediencia "*" --> "1" Ingrediencia
    Jedalnicek "1" *-- "*" JedalnicekPolozka
    JedalnicekPolozka "*" --> "1" Recept
    Zasoba "0..1" --> "1" Ingrediencia
    Ingrediencia --> Jednotka
    Ingrediencia --> Oddelenie
```

### Vrstvy aplikácie (GUI → služby → DAO → databáza)

```mermaid
classDiagram
    direction TB
    class Kontrolery {
        <<GUI – JavaFX>>
        HlavneOknoController
        ReceptEditController
        IngrediencieController
        JedalnicekController
        NakupnyZoznamController
        SpajzaController
    }
    class Factory {
        <<enumeration>>
        INSTANCE
        +getJdbcTemplate() JdbcTemplate
        +getXxxDao() XxxDao
        +getReceptService() ReceptService
        +getNakupnyZoznamService() NakupnyZoznamService
    }
    class ReceptService {
        +coMozemUvarit() List~Recept~
        +daSaUvarit(Recept, Map)$ boolean
        +prepocitajNaPorcie(Recept, int)$ Recept
    }
    class NakupnyZoznamService {
        +vytvorZoznam(long jedalnicekId) List~PolozkaNakupu~
        +vypocitaj(List, List)$ List~PolozkaNakupu~
        +pridajKupeneDoSpajze(List)
    }
    class XxxDao {
        <<interface>>
        +getAll() List
        +getById(long)
        +save(entita)
        +delete(long)
    }
    class JdbcXxxDao {
        -JdbcTemplate jdbcTemplate
    }
    class PostgreSQL {
        <<databáza v Dockeri>>
    }

    Kontrolery ..> Factory : získava DAO a služby
    Kontrolery ..> ReceptService : volá
    Kontrolery ..> NakupnyZoznamService : volá
    Kontrolery ..> XxxDao : volá
    Factory ..> JdbcXxxDao : vytvára
    Factory ..> ReceptService : vytvára
    Factory ..> NakupnyZoznamService : vytvára
    ReceptService --> XxxDao
    NakupnyZoznamService --> XxxDao
    XxxDao <|.. JdbcXxxDao : implementuje
    JdbcXxxDao --> PostgreSQL : SQL cez JdbcTemplate
```

`Xxx` = každá entita: pre všetkých 7 entít existuje rozhranie
(`KategoriaDao`, `IngredienciaDao`, `ReceptDao`, `ReceptIngredienciaDao`, `JedalnicekDao`,
`JedalnicekPolozkaDao`, `ZasobaDao`) a jeho implementácia `Jdbc…Dao`.
Kontroléry a služby poznajú iba rozhrania – konkrétnu implementáciu vyberá `Factory`.

## Okná

| # | Okno | Kontrolér | Čo robí |
|---|------|-----------|---------|
| 1 | Recepty (hlavné) | `HlavneOknoController` | tabuľka receptov, filtre, náhľad, „Čo uvarím?“ – **komplexné okno** |
| 2 | Úprava receptu | `ReceptEditController` | formulár + tabuľka ingrediencií s množstvom |
| 3 | Ingrediencie a kategórie | `IngrediencieController` | číselníky |
| 4 | Jedálniček | `JedalnicekController` | recepty po dňoch, porcie |
| 5 | Nákupný zoznam | `NakupnyZoznamController` | vypočítaný z DB, odškrtávanie, „do špajze“ |
| 6 | Špajza | `SpajzaController` | zásoby doma |

## Plán prác (každý krok = vlastná vetva → PR → merge)

| # | Vetva | Úloha | Kedy |
|---|-------|-------|------|
| 0 | `skeleton` | kostra projektu (hotové) | teraz |
| 1 | `entity` | gettery/settery/toString vo všetkých entitách | hneď |
| 2 | `gui-hlavne-okno` | navrhnúť okná v Scene Builderi (zatiaľ bez DB) | po 2.–3. prednáške |
| 3 | `dao-kategoria` | `JdbcKategoriaDao` + test | po 5. prednáške (14.10.) |
| 4 | `dao-ingrediencia` | `JdbcIngredienciaDao`, `JdbcZasobaDao` + testy | |
| 5 | `dao-recept` | `JdbcReceptIngredienciaDao`, `JdbcReceptDao` (filter!) + testy | po 6. prednáške (21.10.) |
| 6 | `dao-jedalnicek` | `JdbcJedalnicekPolozkaDao`, `JdbcJedalnicekDao` + testy | |
| 7 | `factory` | dopísať gettery vo `Factory` | priebežne |
| 8 | `nakupny-zoznam` | `NakupnyZoznamService` + testy | |
| 9 | `recept-service` | `ReceptService` + testy | |
| 10 | `gui-*` | prepojiť každé okno s DAO/službami | |
| 11 | `i18n` | preložiť všetky texty, prepínanie jazyka bez reštartu | |
| 12 | `dizajn` | CSS, tmavý režim, prispôsobivý layout | |

## Očakávané body

| črta | body | zdôvodnenie |
|------|------|-------------|
| entity | 6 | 7 entít – Kategoria, Recept, Ingrediencia, ReceptIngrediencia, Jedalnicek, JedalnicekPolozka, Zasoba |
| okná | 5 | 6 okien (2 za prvé 4 + 2 za ďalšie) + 1 za komplexné hlavné okno s filtrami |
| SQL | 4 | 2 + 2 za PostgreSQL (iná DB než MySQL/MariaDB) |
| DAO | 2 | DAO pre každú entitu |
| Factory | 1 | `Factory` |
| unit testy | 4 | 3 za všetky DAO (Testcontainers) + 0,5 NakupnyZoznamService + 0,5 ReceptService |
| prispôsobivý layout | 1 | |
| dizajn | 2 | vlastný CSS + svetlý/tmavý režim |
| viacjazyčnosť | 1 | SK + EN |
| kreativita | 1 | výpočet nákupného zoznamu so zásobami, „Čo uvarím?“ |
| **spolu** | **27** | minimum je 16 – je tu veľká rezerva |
