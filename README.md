# Kuchárka – recepty a nákupný zoznam

Záverečný projekt z predmetu PAZ1c (UPJŠ). Desktopová aplikácia v JavaFX na správu receptov,
plánovanie týždenného jedálnička a automatické generovanie nákupného zoznamu.

## Funkcionalita

- recepty s kategóriou, postupom, časom prípravy a ingredienciami s množstvom
- vyhľadávanie a filtrovanie receptov (názov, kategória, čas, ingrediencia)
- týždenný jedálniček – ku každému dňu recepty s počtom porcií
- **nákupný zoznam** vypočítaný z jedálnička: sčíta a prepočíta množstvá podľa porcií,
  odpočíta zásoby zo špajze, zoskupí podľa oddelenia v obchode
- špajza – čo mám doma; „Čo uvarím zo špajze?“

## Spustenie

Potrebné: OpenJDK 21+, Maven, Docker (Docker Compose).

```bash
docker compose up -d        # spustí PostgreSQL a pri prvom štarte vytvorí tabuľky + ukážkové dáta
mvn clean javafx:run        # spustí aplikáciu
```

Testy (potrebujú bežiaci Docker, databázu si spustia samy cez Testcontainers):

```bash
mvn test
```

Pripojenie k DB sa dá zmeniť premennými prostredia `KUCHARKA_DB_URL`, `KUCHARKA_DB_USER`,
`KUCHARKA_DB_PASSWORD` (predvolené hodnoty zodpovedajú `docker-compose.yml`).

## Štruktúra projektu

```
sql/                      schema.sql (tabuľky), data.sql (ukážkové dáta)
src/main/java/sk/upjs/ics/kucharka/
├── Launcher.java         vstupný bod (main)
├── Factory.java          návrhový vzor Továreň – vytvára DAO a služby
├── entity/               entity (Recept, Ingrediencia, ...) a enumy
├── dao/                  rozhrania DAO, ReceptFilter, výnimky
│   └── jdbc/             implementácie DAO cez JdbcTemplate
├── service/              biznis logika (nákupný zoznam, "čo uvarím")
└── gui/                  App, kontroléry okien, Okna (pomocník na otváranie okien)
src/main/resources/sk/upjs/ics/kucharka/
├── gui/                  FXML súbory okien
├── i18n/                 preklady (messages.properties = EN, messages_sk.properties)
└── css/                  štýly
docs/PLAN.md              dátový model (ER diagram), okná, plán prác a bodov
```
