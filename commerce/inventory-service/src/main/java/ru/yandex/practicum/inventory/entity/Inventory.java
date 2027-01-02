package ru.yandex.practicum.inventory.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Описание модели данных о товарных запасах
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "product_inventories")
public class Inventory {

    /**
     * Идентификатор записи о запасе товара
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    /**
     * Внешний идентификатор товара
     */
    @Column(name = "product_id", nullable = false)
    private Long productId;

    /**
     * Общее количество товара на складе
     */
    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    /**
     * Зарезервированное количество
     */
    @Column(name = "reserved_quantity", nullable = false)
    private Integer reservedQuantity;

    /**
     * Доступное количество
     */
    @Column(name = "available_quantity", nullable = false)
    private Integer availableQuantity;

    /**
     * Для использования optimistic locking
     */
    @Version
    private Long version;

}
