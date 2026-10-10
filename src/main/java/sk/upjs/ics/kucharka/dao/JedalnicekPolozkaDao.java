package sk.upjs.ics.kucharka.dao;

import sk.upjs.ics.kucharka.entity.JedalnicekPolozka;

import java.util.List;

public interface JedalnicekPolozkaDao {

    /** Položky jedálnička zoradené podľa dňa, každá aj s receptom. */
    List<JedalnicekPolozka> getByJedalnicekId(long jedalnicekId);

    /** INSERT ak id == null, inak UPDATE. */
    JedalnicekPolozka save(JedalnicekPolozka polozka);

    /** @throws EntityNotFoundException */
    void delete(long id);
}
