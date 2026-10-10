package sk.upjs.ics.kucharka.dao;

import sk.upjs.ics.kucharka.entity.Recept;

import java.util.List;

public interface ReceptDao {

    /**
     * Všetky recepty aj s kategóriou, ale BEZ ingrediencií (na zoznam to netreba).
     */
    List<Recept> getAll();

    /**
     * Recepty, ktoré vyhovujú filtru. SQL dotaz sa poskladá podľa toho,
     * ktoré polia filtra nie sú null.
     */
    List<Recept> findByFilter(ReceptFilter filter);

    /**
     * Jeden recept aj s kategóriou A so zoznamom ingrediencií.
     * (Naučíš sa na 6. prednáške – ResultSetExtractor.)
     *
     * @throws EntityNotFoundException
     */
    Recept getById(long id);

    /**
     * Uloží recept (INSERT/UPDATE) VRÁTANE jeho ingrediencií:
     * staré riadky v recept_ingrediencia zmaže a vloží aktuálne.
     */
    Recept save(Recept recept);

    /**
     * Ingrediencie receptu sa zmažú automaticky (ON DELETE CASCADE).
     *
     * @throws EntityNotFoundException
     * @throws EntityUndeletableException ak je recept v nejakom jedálničku
     */
    void delete(long id);
}
