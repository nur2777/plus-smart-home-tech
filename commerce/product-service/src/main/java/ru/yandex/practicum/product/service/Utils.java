package ru.yandex.practicum.product.service;


import lombok.experimental.UtilityClass;
import ru.yandex.practicum.product.exception.ValidationException;

/**
 * Класс для вспомогательных методов
 */
@UtilityClass
public final class Utils {

    /** Метод проверки идентификатора на null
     * @param id идентификатор
     * @param msgPrefix  префикс для сообщения об ошибке
     */
    public static void idIsNullCheck(Long id, String msgPrefix) {
        if (id == null) {
            throw new ValidationException(msgPrefix + " должен быть заполнен!");
        }
    }
}
