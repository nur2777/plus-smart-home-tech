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
import ru.yandex.practicum.inventory.exception.NotFoundException;
import ru.yandex.practicum.inventory.exception.ValidationException;
import ru.yandex.practicum.inventory.mapping.InventoryMap;
import ru.yandex.practicum.inventory.repository.InventoryRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class InventoryServiceImpl implements InventoryService {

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
    public InventoryDto updateInventory(UpdateInventoryRequest request) {
        Inventory inventory = inventoryCheck(request.productId());
        if (request.quantity() == null) {
            throw new ValidationException("При обновлении количества не указано необходимое количество quantity");
        }
        inventory.setQuantity(request.quantity());
        Inventory result = inventoryRepository.save(inventory);
        return InventoryMap.inventoryDtoFromInventory(result);
    }

    @Override
    public InventoryDto createInventory(UpdateInventoryRequest request) {
        Utils.idIsNullCheck(request.productId(),"Идентификатор товара productId");
        if (request.quantity() == null) {
            throw new ValidationException("При создании записи о товаре не указано количество quantity");
        }
        Optional<Inventory> inventory = inventoryRepository.findByProductId(request.productId());
        if (inventory.isPresent()) {
            throw new ValidationException("Запись с productId в товарных запасах уже существует! Повторное создание запрещено.");
        }
        //TODO продолжить тут
        return null;
    }

    @Override
    public ReserveResponse reserve(ReserveRequest request) {
        return null;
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
