package ru.yandex.practicum.order.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Модель описывает данные заказа из интернет-магазина
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "orders")
public class Order {

    /**
     * Идентификатор заказа
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    /**
     * Имя покупателя
     */
    @Column(name = "customer_name", nullable = false)
    private String customerName;

    /**
     * Электронная почта покупателя
     */
    @Column(name = "customer_email", nullable = false)
    private String customerEmail;

    /**
     * Статус заказа
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private OrderStatus status;

    /**
     * Общая стоимость заказа
     */
    @Column(name = "total_price",nullable = false)
    private BigDecimal totalPrice;

    /**
     * Дополнительная информация о статусе
     */
    @Column(name = "status_details")
    private String statusDetails;

    /**
     * Дата и время создания заказа
     */
    @Column(name = "creation_date")
    private LocalDateTime createdAt = LocalDateTime.now();

    /**
     * Список позиций заказа
     */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Item> items = new ArrayList<>();
}
