package sk.upjs.ics.kucharka.dao;

import sk.upjs.ics.kucharka.entity.Kategoria;

import java.util.List;

public interface KategoriaDao {

    /** Všetky kategórie zoradené podľa názvu. */
    List<Kategoria> getAll();

    /** @throws EntityNotFoundException ak kategória s daným id neexistuje */
    Kategoria getById(long id);

    /**
     * Ak kategoria.getId() == null → INSERT a do objektu nastaví nové id.
     * Inak → UPDATE (ak riadok neexistuje, hodí EntityNotFoundException).
     *
     * @return tá istá kategória, už s id
     */
    Kategoria save(Kategoria kategoria);

    /** @throws EntityNotFoundException ak kategória neexistuje */
    void delete(long id);
}
