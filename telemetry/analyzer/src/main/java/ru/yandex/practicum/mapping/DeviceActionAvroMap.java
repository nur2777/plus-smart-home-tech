package ru.yandex.practicum.mapping;

import ru.yandex.practicum.kafka.telemetry.event.DeviceActionAvro;
import ru.yandex.practicum.model.Action;
import ru.yandex.practicum.model.ActionType;
import ru.yandex.practicum.model.Sensor;

public class DeviceActionAvroMap {

    public static Sensor toSensor(DeviceActionAvro deviceActionAvro, String hubId) {
        return Sensor.builder()
                .id(deviceActionAvro.getSensorId())
                .build();
    }

    public static Action toAction(DeviceActionAvro deviceActionAvro) {
        return Action.builder()
                .type(ActionType.valueOf(deviceActionAvro.getType().name()))
                .value(deviceActionAvro.getValue())
                .build();
    }
}
