package ru.yandex.practicum.mapping;

import ru.yandex.practicum.kafka.telemetry.event.*;
import ru.yandex.practicum.model.*;

import java.util.List;

/**
 * Класс для маппинга данных события в формат Avro
 */
public class CollectorMapper {

    /** Метод преобразует данные события от датчика в формат Avro
     * @param sensorEvent данные события от датчика
     * @return данные в формате Avro
     */
    public static SensorEventAvro sensorEventToSensorEventAvro(SensorEvent sensorEvent) {
        Object payload = switch (sensorEvent.getType()) {
            case LIGHT_SENSOR_EVENT -> {
                LightSensorEvent event = (LightSensorEvent) sensorEvent;
                yield LightSensorAvro.newBuilder()
                        .setLinkQuality(event.getLinkQuality())
                        .setLuminosity(event.getLuminosity())
                        .build();
            }
            case SWITCH_SENSOR_EVENT -> {
                SwitchSensorEvent event = (SwitchSensorEvent) sensorEvent;
                yield SwitchSensorAvro.newBuilder()
                        .setState(event.isState())
                        .build();
            }
            case MOTION_SENSOR_EVENT -> {
                MotionSensorEvent event = (MotionSensorEvent) sensorEvent;
                yield MotionSensorAvro.newBuilder()
                        .setLinkQuality(event.getLinkQuality())
                        .setMotion(event.isMotion())
                        .setVoltage(event.getVoltage())
                        .build();
            }
            case CLIMATE_SENSOR_EVENT -> {
                ClimateSensorEvent event = (ClimateSensorEvent) sensorEvent;
                yield ClimateSensorAvro.newBuilder()
                        .setCo2Level(event.getCo2Level())
                        .setHumidity(event.getHumidity())
                        .setTemperatureC(event.getTemperatureC())
                        .build();
            }
            case TEMPERATURE_SENSOR_EVENT -> {
                TemperatureSensorEvent event = (TemperatureSensorEvent) sensorEvent;
                yield TemperatureSensorAvro.newBuilder()
                        .setTemperatureC(event.getTemperatureC())
                        .setTemperatureF(event.getTemperatureF())
                        .build();
            }
            default -> null;
        };
        return SensorEventAvro.newBuilder()
                .setId(sensorEvent.getId())
                .setHubId(sensorEvent.getHubId())
                .setTimestamp(sensorEvent.getTimestamp())
                .setPayload(payload)
                .build();
    }

    /** Метод преобразует данные события от хаба в формат Avro
     * @param hubEvent данные события от хаба
     * @return данные в формате Avro
     */
    public static HubEventAvro hubEventToHubEventAvro(HubEvent hubEvent) {
        Object payload = switch (hubEvent.getType()) {
            case DEVICE_ADDED -> {
                DeviceAddedEvent event = (DeviceAddedEvent) hubEvent;
                yield DeviceAddedEventAvro.newBuilder()
                        .setId(event.getId())
                        .setType(DeviceTypeAvro.valueOf(event.getDeviceType().name()))
                        .build();
            }
            case DEVICE_REMOVED -> {
                DeviceRemovedEvent event = (DeviceRemovedEvent) hubEvent;
                yield DeviceRemovedEventAvro.newBuilder()
                        .setId(event.getId())
                        .build();
            }
            case SCENARIO_ADDED -> {
                ScenarioAddedEvent event = (ScenarioAddedEvent) hubEvent;

                List<DeviceActionAvro> actions = event.getActions().stream()
                        .map(deviceAction -> DeviceActionAvro.newBuilder()
                                                            .setValue(deviceAction.getValue())
                                                            .setSensorId(deviceAction.getSensorId())
                                                            .setType(ActionTypeAvro.valueOf(deviceAction.getType().name()))
                                                            .build()
                            )
                        .toList();

                List<ScenarioConditionAvro> conditions  = event.getConditions().stream()
                        .map( scenarioCondition -> ScenarioConditionAvro.newBuilder()
                                                                    .setSensorId(scenarioCondition.getSensorId())
                                                                    .setType(ConditionTypeAvro.valueOf(scenarioCondition.getType().name()))
                                                                    .setOperation(ConditionOperationAvro.valueOf(scenarioCondition.getOperation().name()))
                                                                    .setValue(scenarioCondition.getValue())
                                                                    .build()
                        )
                        .toList();

                yield ScenarioAddedEventAvro.newBuilder()
                        .setName(event.getName())
                        .setActions(actions)
                        .setConditions(conditions)
                        .build();
            }
            case SCENARIO_REMOVED -> {
                ScenarioRemovedEvent event = (ScenarioRemovedEvent) hubEvent;
                yield ScenarioRemovedEventAvro.newBuilder()
                        .setName(event.getName())
                        .build();
            }
            default -> null;
        };
        return HubEventAvro.newBuilder()
                .setHubId(hubEvent.getHubId())
                .setTimestamp(hubEvent.getTimestamp())
                .setPayload(payload)
                .build();
    }

}
