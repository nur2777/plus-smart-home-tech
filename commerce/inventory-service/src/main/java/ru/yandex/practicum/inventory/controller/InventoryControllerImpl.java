package ru.yandex.practicum.inventory.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.inventory.dto.InventoryDto;
import ru.yandex.practicum.inventory.dto.ReserveRequest;
import ru.yandex.practicum.inventory.dto.ReserveResponse;
import ru.yandex.practicum.inventory.dto.UpdateInventoryRequest;
import ru.yandex.practicum.inventory.service.InventoryService;

import java.util.Collection;

@RestController
@RequestMapping("/api/inventory")
public class InventoryControllerImpl implements InventoryController {

    private final InventoryService inventoryService;

    @Autowired
    public InventoryControllerImpl(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @Override
    @GetMapping
    public Collection<InventoryDto> getInventories() {
        return inventoryService.getInventories();
    }

    @Override
    @PutMapping
    public InventoryDto updateInventory(@Valid @RequestBody UpdateInventoryRequest request) {
        return inventoryService.updateInventory(request);
    }

    @Override
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InventoryDto createInventory(@Valid @RequestBody UpdateInventoryRequest request) {
        return inventoryService.createInventory(request);
    }

    @Override
    @PostMapping("/reserve")
    public ReserveResponse reserve(@Valid @RequestBody ReserveRequest request) {
        return inventoryService.reserve(request);
    }

    @Override
    @GetMapping("/{productId}")
    public InventoryDto getInventoryByProductId(@Valid @PathVariable Long productId) {
        return inventoryService.getInventoryByProductId(productId);
    }
}
