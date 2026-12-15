package ru.yandex.practicum.model;

import jakarta.persistence.*;

import lombok.*;

/**
 * Модель описывает действия которые нужно выполнить при выполнении условий сценария
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "scenario_actions")
public class ScenarioAction {

    /**
     * Составной ключ (scenario_id, sensor_id, action_id) для сущности scenario_actions
     */
    @Builder.Default
    @EmbeddedId
    private ScenarioActionId id = new ScenarioActionId();

    /**
     * Сценарий
     */
    @MapsId("scenarioId")
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "scenario_id")
    private Scenario scenario;

    /**
     * Устройство
     */
    @MapsId("sensorId")
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "sensor_id")
    private Sensor sensor;

    /**
     * Действие
     */
    @MapsId("actionId")
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "action_id")
    private Action action;
}
