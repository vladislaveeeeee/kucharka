package sk.upjs.ics.kucharka.dao;

/**
 * Hádže sa, keď entitu nemožno zmazať, lebo sa na ňu niečo odkazuje
 * (napr. ingrediencia použitá v recepte – v DB je ON DELETE RESTRICT).
 * GUI ju zachytí a ukáže používateľovi zrozumiteľnú hlášku.
 */
public class EntityUndeletableException extends RuntimeException {

    public EntityUndeletableException(String message, Throwable cause) {
        super(message, cause);
    }
}
