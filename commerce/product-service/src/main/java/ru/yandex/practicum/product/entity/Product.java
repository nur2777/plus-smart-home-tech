package ru.yandex.practicum.product.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * Описание модели данных для товара в каталоге
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "products")
public class Product {
    /**
     * Идентификатор товара
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    /**
     * Название товара
     */
    @Column(name = "name", nullable = false)
    private String name;

    /**
     * Описание товара
     */
    @Column(name = "description")
    private String description;

    /**
     * Цена в рублях
     */
    @Column(name = "price",nullable = false)
    private BigDecimal price;

    /**
     * Категория товара
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    @ToString.Exclude
    private Category category;

    /**
     * URL изображения товара
     */
    @Column(name = "imageUrl")
    private String imageUrl;

    /**
     * Активность товара
     */
    @Column(name = "active", nullable = false)
    private Boolean active;

}
