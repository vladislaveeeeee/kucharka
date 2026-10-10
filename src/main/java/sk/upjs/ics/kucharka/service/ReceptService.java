package sk.upjs.ics.kucharka.service;

import sk.upjs.ics.kucharka.dao.ReceptDao;
import sk.upjs.ics.kucharka.dao.ZasobaDao;
import sk.upjs.ics.kucharka.entity.Recept;

import java.util.List;
import java.util.Map;

/**
 * Logika okolo receptov, ktorá je viac než len CRUD.
 */
public class ReceptService {

    private final ReceptDao receptDao;
    private final ZasobaDao zasobaDao;

    public ReceptService(ReceptDao receptDao, ZasobaDao zasobaDao) {
        this.receptDao = receptDao;
        this.zasobaDao = zasobaDao;
    }

    /**
     * "Čo uvarím z toho, čo mám doma?"
     * Vráti recepty, na ktoré sú v špajzi všetky ingrediencie v dostatočnom množstve.
     */
    public List<Recept> coMozemUvarit() {
        // TODO: загрузить все рецепты С ингредиентами (getAll их не грузит — подумай, как быть),
        //  собрать Map ingredienciaId → mnozstvo из zasobaDao.getAll(),
        //  отфильтровать через daSaUvarit(...)
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * Dá sa recept uvariť (v pôvodnom počte porcií) zo zásob?
     * Statická a bez DB → jednoduché unit testy.
     *
     * @param zasoby ingrediencia id → množstvo v špajzi
     */
    public static boolean daSaUvarit(Recept recept, Map<Long, Double> zasoby) {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * Prepočíta množstvá ingrediencií na iný počet porcií.
     * Vráti NOVÝ objekt Recept – pôvodný sa nemení (inak by sa zmenil aj v zozname v GUI).
     * Používa sa v okne receptu ("Zobraziť pre [ 6 ] porcií").
     */
    public static Recept prepocitajNaPorcie(Recept recept, int novyPocetPorcii) {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }
}
