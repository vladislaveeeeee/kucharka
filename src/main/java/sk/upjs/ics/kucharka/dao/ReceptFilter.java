package sk.upjs.ics.kucharka.dao;

/**
 * Kritériá vyhľadávania receptov v hlavnom okne.
 * Každé pole môže byť null = podľa neho nefiltrujeme.
 *
 * @param nazovObsahuje   časť názvu (bez ohľadu na veľké/malé písmená)
 * @param kategoriaId     iba recepty z tejto kategórie
 * @param maxCasMin       iba recepty, ktoré sa dajú pripraviť do toľkých minút
 * @param ingredienciaId  iba recepty, ktoré obsahujú túto ingredienciu
 */
public record ReceptFilter(String nazovObsahuje,
                           Long kategoriaId,
                           Integer maxCasMin,
                           Long ingredienciaId) {

    /** Filter, ktorý nič neobmedzuje. */
    public static ReceptFilter prazdny() {
        return new ReceptFilter(null, null, null, null);
    }
}
