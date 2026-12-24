package ru.yandex.practicum.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Составной ключ (scenario_id, sensor_id, condition_id) для сущности scenario_conditions
 */
@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ScenarioConditionId implements Serializable {

    /**
     * Идентификатор сценария
     */
    @Column(name = "scenario_id")
    private Long scenarioId;

    /**
     * Идентификатор сенсора
     */
    @Column(name = "sensor_id")
    private String sensorId;

    /**
     * Идентификатор условия
     */
    @Column(name = "condition_id")
    private Long conditionId;
}
