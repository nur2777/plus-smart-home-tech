package ru.yandex.practicum.inventory.service;

import ru.yandex.practicum.inventory.dto.InventoryDto;
import ru.yandex.practicum.inventory.dto.ReserveRequest;
import ru.yandex.practicum.inventory.dto.ReserveResponse;
import ru.yandex.practicum.inventory.dto.UpdateInventoryRequest;

import java.util.Collection;

/**
 * Интерфейс реализует логику действий товарными запасами на складе
 */
public interface InventoryService {

    /** Метод позволяет получить все остатки
     * @return список записей с товарными запасами на складе
     */
    Collection<InventoryDto> getInventories();

    /** Метод обновляет количество товара на складе.
     * @param request Запрос на установку количества товара на складе
     * @return обновленная запись
     */
    InventoryDto updateInventory(UpdateInventoryRequest request);

    /** Метод создает запись о товаре на складе.
     * @param request Данные об остатках для нового товара
     * @return созданная запись
     */
    InventoryDto createInventory(UpdateInventoryRequest request);

    /** Метод резервирует указанное количество товара
     * @param request данные о резервируемом количестве
     * @return Результат резервирования
     */
    ReserveResponse reserve(ReserveRequest request);

    /** Метод возвращает остатки для конкретного товара
     * @param productId указанный товар
     * @return Информация об остатках товара на складе
     */
    InventoryDto getInventoryByProductId (Long productId);
}
