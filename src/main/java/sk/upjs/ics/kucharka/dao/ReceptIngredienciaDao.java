package sk.upjs.ics.kucharka.dao;

import sk.upjs.ics.kucharka.entity.ReceptIngrediencia;

import java.util.List;

/**
 * Práca s riadkami tabuľky recept_ingrediencia (M:N s množstvom).
 */
public interface ReceptIngredienciaDao {

    /** Všetky ingrediencie daného receptu (aj s objektom Ingrediencia). */
    List<ReceptIngrediencia> getByReceptId(long receptId);

    /**
     * Pridá ingredienciu do receptu, alebo zmení jej množstvo, ak tam už je.
     * (V PostgreSQL: INSERT ... ON CONFLICT (recept_id, ingrediencia_id) DO UPDATE ...)
     */
    void save(ReceptIngrediencia receptIngrediencia);

    /** Odstráni ingredienciu z receptu. */
    void delete(long receptId, long ingredienciaId);

    /** Zmaže všetky ingrediencie receptu (použije ReceptDao.save pred vložením nových). */
    void deleteByReceptId(long receptId);
}
