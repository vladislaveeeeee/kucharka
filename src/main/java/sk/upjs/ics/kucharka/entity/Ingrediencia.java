package sk.upjs.ics.kucharka.entity;

/**
 * Surovina, ktorú možno použiť v receptoch, napr. "Mlieko" v ml.
 * Tabuľka: ingrediencia
 */
public class Ingrediencia {

    private Long id;
    private String nazov;
    private Jednotka jednotka;
    private Oddelenie oddelenie;

    // TODO: геттеры и сеттеры для всех полей.

    // TODO: toString() → например "Mlieko (ML)", пригодится в ComboBox.

    // TODO (подумай): нужны ли equals() и hashCode()? Подсказка: в сервисе списка покупок
    //  ты будешь складывать количества одинаковых ингредиентов. Если сравнивать по id —
    //  сгенерируй их в IntelliJ только по полю id.
}
