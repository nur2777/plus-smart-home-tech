package ru.yandex.practicum.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Модель данных сенсора
 */
@Getter
@Setter
@Entity
@NoArgsConstructor
@Table(name = "sensor")
public class Sensor {
    /**
     * Идентификатор сенсора
     */
    @Id
    private String id;

    /**
     * Идентификатор хаба к которому подключен сенсор
     */
    @Column(name = "hub_id", nullable = false)
    private String hubId;
}
