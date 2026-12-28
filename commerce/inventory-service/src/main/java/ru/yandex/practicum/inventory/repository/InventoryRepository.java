package ru.yandex.practicum.inventory.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.yandex.practicum.inventory.entity.Inventory;

public interface InventoryRepository extends JpaRepository<Inventory,Long> {
}
