package sk.upjs.ics.kucharka.entity;

/**
 * Merná jednotka ingrediencie. V databáze sa ukladá ako text, napr. "G".
 * Prevod: Jednotka.valueOf("G") a jednotka.name()
 */
public enum Jednotka {
    G,      // gramy
    ML,     // mililitre
    KS,     // kusy
    LYZICA, // polievková lyžica
    STIPKA  // štipka
}
