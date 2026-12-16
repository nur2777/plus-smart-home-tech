package ru.yandex.practicum.eventHandler;

import org.springframework.stereotype.Component;
import ru.yandex.practicum.grpc.telemetry.event.SensorEventProto;
import ru.yandex.practicum.model.SensorEvent;
import ru.yandex.practicum.model.SwitchSensorEvent;

import java.time.Instant;

@Component
public class SwitchSensorEventHandler implements SensorEventHandler {

    @Override
    public SensorEventProto.PayloadCase getMessageType() {
        return SensorEventProto.PayloadCase.SWITCH_SENSOR;
    }

    @Override
    public SensorEvent handle(SensorEventProto event) {
        SwitchSensorEvent switchSensorEvent = new SwitchSensorEvent();
        switchSensorEvent.setId(event.getId());
        switchSensorEvent.setHubId(event.getHubId());
        switchSensorEvent.setTimestamp(Instant.ofEpochSecond(event.getTimestamp().getSeconds(),event.getTimestamp().getNanos()));
        switchSensorEvent.setState(event.getSwitchSensor().getState());
        return switchSensorEvent;
    }
}