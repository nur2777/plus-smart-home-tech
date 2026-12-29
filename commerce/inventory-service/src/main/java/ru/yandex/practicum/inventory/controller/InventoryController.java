package ru.yandex.practicum.inventory.controller;

import ru.yandex.practicum.inventory.dto.InventoryDto;
import ru.yandex.practicum.inventory.dto.ReserveRequest;
import ru.yandex.practicum.inventory.dto.ReserveResponse;
import ru.yandex.practicum.inventory.dto.UpdateInventoryRequest;

import java.util.Collection;

/**
 * Интерфейс для контроллера по работе с запасами товаров
 */
public interface InventoryController {
    /** Эндпоинт для получения остатков
     * @return список записей с товарными запасами на складе
     */
    Collection<InventoryDto> getInventories();

    /** Эндпоинт для обновления количества товара на складе.
     * @param request Запрос на установку количества товара на складе
     * @return обновленная запись
     */
    InventoryDto updateInventory(UpdateInventoryRequest request);

    /** Эндпоинт для создания записи о товаре на складе.
     * @param request Данные о количестве нового товара
     * @return созданная запись
     */
    InventoryDto createInventory(UpdateInventoryRequest request);

    /** Эндпоинт для резервирования товара
     * @param request данные о резервируемом количестве
     * @return Результат резервирования
     */
    ReserveResponse reserve(ReserveRequest request);

    /** Эндпоинт для получения остатков конкретного товара
     * @param productId указанный товар
     * @return Информация об остатках товара на складе
     */
    InventoryDto getInventoryByProductId (Long productId);
}
