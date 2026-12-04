# Kuchárka – popis projektu pre AI asistenta

## Ako tento súbor použiť

1. Na začiatku **každej novej konverzácie** s AI (Claude, ChatGPT, Copilot…) vlož celý tento súbor
   alebo ho pripoj ako prílohu a napíš: *„Toto je popis môjho projektu, drž sa ho.“*
2. Potom pripoj **súbory, na ktorých práve robíš**, napr. pri Špajzi:
   - `src/main/resources/sk/upjs/ics/kucharka/gui/SpajzaOkno.fxml`
   - `src/main/java/sk/upjs/ics/kucharka/gui/SpajzaController.java`
   - entity, ktoré okno zobrazuje (`entity/Zasoba.java`, `entity/Ingrediencia.java`)
   - rozhranie DAO, ktoré okno používa (`dao/ZasobaDao.java`)
   - `gui/Okna.java` (ako sa otvárajú okná)
   - pri prekladoch aj `i18n/messages.properties` a `i18n/messages_sk.properties`

   AI potom vidí skutočné názvy tried a metód a nevymýšľa vlastné.
3. Ak AI navrhne niečo, čo je v rozpore s pravidlami nižšie (napr. SQL v kontroléri, `fx:controller`
   v FXML, zmenu v `dao/`), povedz mu: *„Toto je v rozpore s popisom projektu, oprav to.“*
4. Pred commitom vždy spusti aplikáciu a over, že okno funguje.

---

## Projekt

**Kuchárka** – záverečný projekt z predmetu PAZ1c (UPJŠ Košice), dvojčlenný tím.

### Čo aplikácia robí

Desktopová aplikácia na recepty: správa receptov s ingredienciami, týždenný jedálniček
a automatický nákupný zoznam. Nákupný zoznam sčíta ingrediencie zo všetkých receptov
v jedálničku, prepočíta ich podľa počtu porcií, odpočíta zásoby, ktoré už mám doma (špajza),
a zoskupí ich podľa oddelení v obchode.

### Technológie

Java 21, Maven, JavaFX (FXML + Scene Builder), PostgreSQL v Dockeri (`docker compose up -d`),
Spring JdbcTemplate, JUnit 5 + Testcontainers, i18n SK/EN cez ResourceBundle.
Používame len to, čo bolo na prednáškach PAZ1c.

### Štruktúra (balík `sk.upjs.ics.kucharka`)

| Kde | Čo |
|---|---|
| `entity/` | entity a enumy |
| `dao/` | rozhrania DAO, výnimky |
| `dao/jdbc/` | implementácie DAO cez JdbcTemplate |
| `service/` | biznis logika (`ReceptService`, `NakupnyZoznamService`) |
| `Factory.java` | `enum Factory.INSTANCE` – vytvára DAO a služby: `getKategoriaDao()`, `getIngredienciaDao()`, `getZasobaDao()`, `getJedalnicekDao()`, `getJedalnicekPolozkaDao()`, `getReceptDao()`, `getReceptIngredienciaDao()`, `getReceptService()`, `getNakupnyZoznamService()` |
| `gui/` | kontroléry okien + `Okna.java` (pomocník na otváranie okien) |
| `resources/sk/upjs/ics/kucharka/gui/*.fxml` | okná |
| `resources/.../i18n/messages.properties` (EN), `messages_sk.properties` (SK) | preklady |
| `resources/.../css/aplikacia.css` | štýly |
| `sql/schema.sql`, `sql/data.sql` | tabuľky a ukážkové dáta |
| `docs/PLAN.md` | ER diagram, UML, zoznam okien |

### Entity

| Entita | Polia |
|---|---|
| `Kategoria` | `Long id`, `String nazov` |
| `Ingrediencia` | `Long id`, `String nazov`, `Jednotka jednotka`, `Oddelenie oddelenie` |
| `Jednotka` (enum) | `G`, `ML`, `KS`, `LYZICA`, `STIPKA` |
| `Oddelenie` (enum) | `ZELENINA_OVOCIE`, `PECIVO`, `MLIECNE`, `MASO`, `TRVANLIVE`, `KORENIE`, `MRAZENE`, `NAPOJE`, `INE` |
| `Recept` | `Long id`, `String nazov`, `String postup`, `Integer casPripravyMin`, `int pocetPorcii`, `Kategoria kategoria`, `List<ReceptIngrediencia> ingrediencie` |
| `ReceptIngrediencia` | `Long receptId`, `Ingrediencia ingrediencia`, `double mnozstvo` |
| `Jedalnicek` | `Long id`, `String nazov`, `LocalDate datumOd`, `List<JedalnicekPolozka> polozky` |
| `JedalnicekPolozka` | `Long id`, `Long jedalnicekId`, `DayOfWeek den`, `Recept recept`, `int pocetPorcii` |
| `Zasoba` (špajza) | `Ingrediencia ingrediencia`, `double mnozstvo` (1:1 s ingredienciou) |

`id == null` znamená, že entita ešte nie je uložená v databáze.

### DAO (rozhrania – implementuje ich Vladyslav)

| DAO | Metódy |
|---|---|
| `KategoriaDao`, `IngredienciaDao`, `JedalnicekDao` | `getAll()`, `getById(id)`, `save(x)` – ak `id == null` INSERT, inak UPDATE, vráti objekt s id –, `delete(id)` |
| `ZasobaDao` | `getAll()`, `Optional<Zasoba> getByIngredienciaId(id)`, `save(zasoba)`, `delete(ingredienciaId)` |
| `JedalnicekPolozkaDao` | `getByJedalnicekId(id)`, `save(polozka)`, `delete(id)` |
| `ReceptDao` | `getAll()`, `findByFilter(filter)`, `getById(id)`, `save(recept)`, `delete(id)` |

- Entita neexistuje → `EntityNotFoundException`.
- Entita sa nedá zmazať, lebo sa na ňu niečo odkazuje (napr. ingrediencia použitá v recepte)
  → `EntityUndeletableException`. V GUI ju zachytiť a ukázať `Alert` so zrozumiteľnou hláškou.

---

## Pravidlá pre GUI

- V FXML **nepoužívať `fx:controller`**. Kontrolér vytvoríme sami a okno otvoríme cez
  `Okna.otvor("SpajzaOkno.fxml", new SpajzaController(), "spajza.titulok", owner, modalne)`.
  Vďaka tomu môže kontrolér dostať dáta cez konštruktor.
- Ovládacie prvky ako `@FXML` polia s rovnakým `fx:id` v FXML, logika v `@FXML void initialize()`.
- Kontrolér **nikdy nepíše SQL** – dáta berie len cez `Factory.INSTANCE.getXxxDao()`.
- Všetky texty cez `%kľúč` v FXML (v Jave `Okna.texty().getString("kľúč")`).
  Nové kľúče pridávať **na koniec** oboch súborov `messages.properties` a `messages_sk.properties`.
- Layout má byť prispôsobivý (BorderPane, VBox/HBox, GridPane; tabuľky sa pri zväčšení okna naťahujú).

---

## Úlohy Mateja

### 1. Do 8.12. – návrh 5 okien v Scene Builderi + `@FXML` polia v kontroléroch

| FXML / kontrolér | Čo okno obsahuje |
|---|---|
| `IngrediencieOkno.fxml` / `IngrediencieController` | tabuľka ingrediencií (názov, jednotka, oddelenie) a kategórií, pridať / upraviť / zmazať |
| `JedalnicekOkno.fxml` / `JedalnicekController` | recepty po dňoch týždňa, počet porcií |
| `SpajzaOkno.fxml` / `SpajzaController` | `TableView<Zasoba>` (ingrediencia, množstvo, jednotka), `ComboBox<Ingrediencia>` + `TextField` množstvo + Pridať, Odstrániť, vyhľadávanie (`FilteredList`) |
| `ReceptEditOkno.fxml` / `ReceptEditController` | formulár receptu + tabuľka ingrediencií s množstvom (**len návrh**, logiku robí Vladyslav) |
| `NakupnyZoznamOkno.fxml` / `NakupnyZoznamController` | zoznam zoskupený podľa oddelení, odškrtávanie, tlačidlo „do špajze“ (**len návrh**, logiku robí Vladyslav) |

### 2. Od 9.12. do 12.12. – prepojiť s DAO

Okná **Ingrediencie a kategórie**, **Jedálniček** a **Špajza**.

### Nemeniť

`dao/`, `service/`, `Factory.java`, `sql/`, `HlavneOkno.fxml`, `HlavneOknoController.java` – to robí Vladyslav.

### Git

Každé okno vo vlastnej vetve z `main`:

```bash
git switch main
git pull
git switch -c gui-spajza
# ... práca ...
git add .
git commit -m "Špajza: návrh okna"
git push -u origin gui-spajza
```

Potom na GitHube pull request → merge.

---

## Ako mi má AI pomáhať

Veď ma krok za krokom a vysvetľuj, čo kód robí – na obhajobe musím vedieť vysvetliť každý riadok.
Nepíš za mňa celé súbory naraz.
