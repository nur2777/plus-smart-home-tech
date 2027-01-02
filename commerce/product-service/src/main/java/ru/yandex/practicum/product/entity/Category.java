package ru.yandex.practicum.product.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Модель данных категории товаров
 */
@Getter
@Setter
@Entity
@NoArgsConstructor
@Table(name = "categories")
public class Category {

    /**
     * Идентификатор категории товаров
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    /**
     * Название категории
     */
    @Column(name = "name", nullable = false)
    private String name;

    /**
     * Описание категории
     */
    @Column(name = "description", nullable = false)
    private String description;
}
