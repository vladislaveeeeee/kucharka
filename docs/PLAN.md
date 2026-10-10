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
