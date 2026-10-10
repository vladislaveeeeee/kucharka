package sk.upjs.ics.kucharka.dao;

import sk.upjs.ics.kucharka.entity.Ingrediencia;

import java.util.List;

public interface IngredienciaDao {

    /** Všetky ingrediencie zoradené podľa názvu. */
    List<Ingrediencia> getAll();

    /** @throws EntityNotFoundException */
    Ingrediencia getById(long id);

    /** INSERT ak id == null, inak UPDATE. Vráti ingredienciu s nastaveným id. */
    Ingrediencia save(Ingrediencia ingrediencia);

    /**
     * @throws EntityNotFoundException    ak neexistuje
     * @throws EntityUndeletableException ak je použitá v nejakom recepte
     */
    void delete(long id);
}
