package ru.yandex.practicum.model;

import jakarta.persistence.*;
import lombok.*;

/**
 * Модель описывает условия которые должны совпасть для сценария
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "scenario_conditions")
public class ScenarioCondition {

    /**
     * Составной ключ (scenario_id, sensor_id, condition_id) для сущности scenario_conditions
     */
    @Builder.Default
    @EmbeddedId
    private ScenarioConditionId id = new ScenarioConditionId();

    /**
     * Сценарий
     */
    @MapsId("scenarioId")
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "scenario_id")
    private Scenario scenario;

    /**
     * Сенсор
     */
    @MapsId("sensorId")
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "sensor_id")
    private Sensor sensor;

    /**
     * Условие
     */
    @MapsId("conditionId")
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "condition_id")
    private Condition condition;
}
