package ru.yandex.practicum.eventHandler;

import org.springframework.stereotype.Component;
import ru.yandex.practicum.grpc.telemetry.event.SensorEventProto;
import ru.yandex.practicum.model.MotionSensorEvent;
import ru.yandex.practicum.model.SensorEvent;

import java.time.Instant;

@Component
public class MotionSensorEventHandler implements SensorEventHandler {
    @Override
    public SensorEventProto.PayloadCase getMessageType() {
        return SensorEventProto.PayloadCase.MOTION_SENSOR;
    }

    @Override
    public SensorEvent handle(SensorEventProto event) {
        MotionSensorEvent motionSensorEvent = new MotionSensorEvent();
        motionSensorEvent.setId(event.getId());
        motionSensorEvent.setHubId(event.getHubId());
        motionSensorEvent.setTimestamp(Instant.ofEpochSecond(event.getTimestamp().getSeconds(),event.getTimestamp().getNanos()));
        motionSensorEvent.setMotion(event.getMotionSensor().getMotion());
        motionSensorEvent.setLinkQuality(event.getMotionSensor().getLinkQuality());
        motionSensorEvent.setVoltage(event.getMotionSensor().getVoltage());
        return motionSensorEvent;
    }
}
