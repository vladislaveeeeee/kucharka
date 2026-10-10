package sk.upjs.ics.kucharka.dao;

import sk.upjs.ics.kucharka.entity.Jedalnicek;

import java.util.List;

public interface JedalnicekDao {

    /** Všetky jedálničky BEZ položiek, od najnovšieho (podľa datum_od). */
    List<Jedalnicek> getAll();

    /**
     * Jedálniček aj s položkami (každá položka aj s receptom).
     *
     * @throws EntityNotFoundException
     */
    Jedalnicek getById(long id);

    /** Uloží iba hlavičku jedálnička (nazov, datumOd). Položky ukladá JedalnicekPolozkaDao. */
    Jedalnicek save(Jedalnicek jedalnicek);

    /** Položky sa zmažú automaticky (ON DELETE CASCADE). */
    void delete(long id);
}
