package sk.upjs.ics.kucharka.service;

import sk.upjs.ics.kucharka.entity.Ingrediencia;

/**
 * Jeden riadok nákupného zoznamu. NIE JE to entita – neukladá sa do DB,
 * vždy sa vypočíta z jedálnička a zásob (preto je to record).
 *
 * @param ingrediencia čo kúpiť
 * @param mnozstvo     koľko kúpiť (už po odpočítaní zásob, vždy > 0)
 */
public record PolozkaNakupu(Ingrediencia ingrediencia, double mnozstvo) {
}
