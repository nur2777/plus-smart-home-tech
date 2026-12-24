package ru.yandex.practicum.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@Table(name = "conditions")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Condition {

    /**
     * Уникальный идентификатор условия
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    /**
     * Тип условия
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private ConditionType type;

    /**
     * Тип операции
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "operation", nullable = false)
    private ConditionOperation operation;

    /**
     * Значение
     */
    @Column(name = "value")
    private Integer value;
}
