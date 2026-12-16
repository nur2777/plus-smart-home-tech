package ru.yandex.practicum.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Составной ключ (scenario_id, sensor_id, action_id) для сущности scenario_actions
 */
@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ScenarioActionId implements Serializable {

    /**
     * Идентификатор сценария
     */
    @Column(name = "scenario_id")
    private Long scenarioId;

    /**
     * Идентификатор устройства
     */
    @Column(name = "sensor_id")
    private String sensorId;

    /**
     * Идентификатор действия
     */
    @Column(name = "action_id")
    private Long actionId;
}
