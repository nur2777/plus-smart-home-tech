package ru.yandex.practicum.inventory.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.inventory.dto.InventoryDto;
import ru.yandex.practicum.inventory.dto.ReserveRequest;
import ru.yandex.practicum.inventory.dto.ReserveResponse;
import ru.yandex.practicum.inventory.dto.UpdateInventoryRequest;
import ru.yandex.practicum.inventory.entity.Inventory;
import ru.yandex.practicum.inventory.exception.InsufficientStockException;
import ru.yandex.practicum.inventory.exception.NotFoundException;
import ru.yandex.practicum.inventory.exception.ValidationException;
import ru.yandex.practicum.inventory.mapping.InventoryMap;
import ru.yandex.practicum.inventory.repository.InventoryRepository;

import java.util.Collection;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class InventoryServiceImpl implements InventoryService {

    public static final int START_RESERVED_QUANTITY = 0;
    private final InventoryRepository inventoryRepository;

    @Override
    public Collection<InventoryDto> getInventories() {
        List<Inventory> inventories  = inventoryRepository.findAll();
        if (inventories.isEmpty()) {
            throw new NotFoundException("Товарные запасы на складе отсутствуют!");
        }
        return inventories.stream()
                .map(InventoryMap::inventoryDtoFromInventory)
                .toList();
    }

    @Override
    @Transactional
    public InventoryDto updateInventory(UpdateInventoryRequest request) {
        log.info("Обновление товара на складе: {}",request);
        Inventory inventory = inventoryCheck(request.productId());
        if (request.quantity() == null) {
            throw new ValidationException("При обновлении количества не указано необходимое количество quantity");
        }
        if (request.quantity() < inventory.getReservedQuantity()) {
            throw new ValidationException("При обновлении количества указано количество (" + request.quantity() + ") " +
                    "меньшее чем зарезервированное (" + inventory.getReservedQuantity() + ") .");
        }
        inventory.setQuantity(request.quantity());
        inventory.setAvailableQuantity(request.quantity() - inventory.getReservedQuantity());
        Inventory result = inventoryRepository.save(inventory);
        log.info("Обновление остатков успешно выполнено: {}",result.toString());
        return InventoryMap.inventoryDtoFromInventory(result);
    }

    @Override
    @Transactional
    public InventoryDto createInventory(UpdateInventoryRequest request) {
        log.info("Создание новой записи на складе");
        Utils.idIsNullCheck(request.productId(),"Идентификатор товара productId");
        if (request.quantity() == null) {
            throw new ValidationException("При создании записи о товаре не указано количество quantity");
        }
        if (inventoryRepository.findByProductId(request.productId()).isPresent()) {
            throw new ValidationException("Запись с productId=" + request.productId() + " в товарных запасах уже существует! Повторное создание запрещено.");
        }
        Inventory newInventory = new Inventory();
        newInventory.setProductId(request.productId());
        newInventory.setQuantity(request.quantity());
        newInventory.setReservedQuantity(START_RESERVED_QUANTITY); //устанавливаем начальное значение
        newInventory.setAvailableQuantity(request.quantity() - START_RESERVED_QUANTITY);
        Inventory result = inventoryRepository.save(newInventory);
        log.info("Запись на складе успешно создана: {}",result.toString());
        return InventoryMap.inventoryDtoFromInventory(result);
    }

    @Override
    @Transactional
    public ReserveResponse reserve(ReserveRequest request) {
        log.info("Резервирование товара на складе: {}",request);
        Inventory inventory = inventoryCheck(request.productId());
        if (request.quantity() == null) {
            throw new ValidationException("При резервировании товара не указано количество quantity");
        }
        log.info("Запрошено на резервирование: {}. Доступно: {}", request.quantity(), inventory.getAvailableQuantity());
        if (inventory.getAvailableQuantity() < request.quantity()) {
            throw new InsufficientStockException("На складе недостаточно товаров для резервирования. Доступно " + inventory.getAvailableQuantity() + " шт.");
        } else {
            inventory.setReservedQuantity(inventory.getReservedQuantity()+request.quantity());
            inventory.setAvailableQuantity(inventory.getAvailableQuantity()-request.quantity());
            inventoryRepository.save(inventory);
            return new ReserveResponse(true,inventory.getAvailableQuantity(),"Товар успешно зарезервирован.");
        }
    }

    @Override
    public InventoryDto getInventoryByProductId(Long productId) {
        Inventory inventory = inventoryCheck(productId);
        return InventoryMap.inventoryDtoFromInventory(inventory);
    }

    /** Метод проверяет идентификатор и существование товара в товарных запасах
     * @param productId - идентификатор товара
     * @return данные о количестве товара
     */
    private Inventory inventoryCheck(Long productId) {
        Utils.idIsNullCheck(productId,"Идентификатор товара productId");
        return inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new NotFoundException("Товар с идентификатором " + productId + " на складе не найден"));
    }
}
