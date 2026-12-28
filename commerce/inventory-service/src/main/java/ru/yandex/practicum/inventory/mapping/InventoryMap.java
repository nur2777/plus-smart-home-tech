package ru.yandex.practicum.inventory.mapping;

import ru.yandex.practicum.inventory.dto.InventoryDto;
import ru.yandex.practicum.inventory.entity.Inventory;

public class InventoryMap {

    public static InventoryDto inventoryDtoFromInventory(Inventory inventory) {
        return new InventoryDto(
                inventory.getId(),
                inventory.getProductId(),
                inventory.getQuantity(),
                inventory.getReservedQuantity(),
                inventory.getAvailableQuantity()
        );
    }

    public static Inventory inventoryFromInventoryDto(InventoryDto inventoryDto) {
        Inventory inventory = new Inventory();
        inventory.setProductId(inventoryDto.productId());
        inventory.setQuantity(inventoryDto.quantity());
        inventory.setAvailableQuantity(inventoryDto.availableQuantity());
        inventory.setReservedQuantity(inventoryDto.reservedQuantity());
        return inventory;
    }
}
