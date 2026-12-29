package ru.yandex.practicum.order.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * Модель описывает данные в позиции заказа
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "order_items")
public class Item {

    /**
     * Идентификатор позиции
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    /**
     * ID товара
     */
    @Column(name = "product_id",nullable = false)
    private Long productId;

    /**
     * Название товара
     */
    @Column(name = "product_name", nullable = false)
    private String productName;

    /**
     * Заказ к которому принадлежит позиция
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "order_id", nullable = false)
    @ToString.Exclude
    private Order order;

    /**
     * Количество
     */
    @Column(name = "quantity",nullable = false)
    private Integer quantity;

    /**
     * Цена за единицу
     */
    @Column(name = "price",nullable = false)
    private BigDecimal price;
}
