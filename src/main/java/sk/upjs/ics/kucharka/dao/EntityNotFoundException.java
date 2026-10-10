package sk.upjs.ics.kucharka.dao;

/**
 * Hádže sa, keď hľadaná entita v databáze neexistuje (napr. getById so zlým id).
 */
public class EntityNotFoundException extends RuntimeException {

    public EntityNotFoundException(String message) {
        super(message);
    }
}
