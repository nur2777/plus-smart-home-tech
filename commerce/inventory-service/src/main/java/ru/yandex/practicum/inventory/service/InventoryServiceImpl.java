package ru.yandex.practicum.inventory.service;

import ru.yandex.practicum.inventory.dto.InventoryDto;
import ru.yandex.practicum.inventory.dto.ReserveRequest;
import ru.yandex.practicum.inventory.dto.ReserveResponse;
import ru.yandex.practicum.inventory.dto.UpdateInventoryRequest;

import java.util.Collection;
import java.util.List;

public class InventoryServiceImpl implements InventoryService {
    @Override
    public Collection<InventoryDto> getInventories() {
        return List.of();
    }

    @Override
    public InventoryDto updateInventory(UpdateInventoryRequest request) {
        return null;
    }

    @Override
    public InventoryDto createInventory(UpdateInventoryRequest request) {
        return null;
    }

    @Override
    public ReserveResponse reserv(ReserveRequest request) {
        return null;
    }

    @Override
    public InventoryDto getInventoryByProductId(Long productId) {
        return null;
    }
}
