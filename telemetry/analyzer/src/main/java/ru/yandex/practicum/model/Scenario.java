package ru.yandex.practicum.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Модель данных для описания сценария
 */
@Entity
@Setter
@Getter
@NoArgsConstructor
@Table(name = "scenarios")
public class Scenario {

    /**
     * Уникальный идентификатор сценария
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    /**
     * Идентификатор хаба
     */
    @Column(name = "hub_id", nullable = false)
    private String hubId;

    /**
     * Название сценария
     */
    @Column(name = "name", nullable = false)
    private String name;

}
