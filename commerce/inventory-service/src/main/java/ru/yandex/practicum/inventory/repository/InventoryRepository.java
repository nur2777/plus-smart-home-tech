package ru.yandex.practicum.inventory.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.yandex.practicum.inventory.entity.Inventory;

import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory,Long> {

    /** Поиск данных о товаре в запасе
     * @param productId идентификатор товара
     * @return данные о количестве товара в запасах
     */
    Optional<Inventory> findByProductId(Long productId);
}
