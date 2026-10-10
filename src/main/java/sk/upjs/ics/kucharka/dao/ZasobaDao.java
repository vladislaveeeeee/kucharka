package sk.upjs.ics.kucharka.dao;

import sk.upjs.ics.kucharka.entity.Zasoba;

import java.util.List;
import java.util.Optional;

public interface ZasobaDao {

    /** Celá špajza: všetky zásoby aj s ingredienciou, zoradené podľa názvu ingrediencie. */
    List<Zasoba> getAll();

    /** Zásoba danej ingrediencie, alebo Optional.empty(), ak ju doma nemáme. */
    Optional<Zasoba> getByIngredienciaId(long ingredienciaId);

    /**
     * Nastaví množstvo v špajzi (ak záznam nie je → INSERT, inak UPDATE).
     * (V PostgreSQL: INSERT ... ON CONFLICT (ingrediencia_id) DO UPDATE ...)
     */
    void save(Zasoba zasoba);

    /** Odstráni ingredienciu zo špajze. */
    void delete(long ingredienciaId);
}
