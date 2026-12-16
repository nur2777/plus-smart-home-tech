package ru.yandex.practicum.eventHandler;

import org.springframework.stereotype.Component;
import ru.yandex.practicum.grpc.telemetry.event.SensorEventProto;
import ru.yandex.practicum.model.SensorEvent;
import ru.yandex.practicum.model.TemperatureSensorEvent;

import java.time.Instant;

@Component
public class TemperatureSensorEventHandler implements SensorEventHandler{
    @Override
    public SensorEventProto.PayloadCase getMessageType() {
        return SensorEventProto.PayloadCase.TEMPERATURE_SENSOR;
    }

    @Override
    public SensorEvent handle(SensorEventProto event) {
        TemperatureSensorEvent temperatureSensorEvent = new TemperatureSensorEvent();
        temperatureSensorEvent.setId(event.getId());
        temperatureSensorEvent.setHubId(event.getHubId());
        temperatureSensorEvent.setTimestamp(Instant.ofEpochSecond(event.getTimestamp().getSeconds(),event.getTimestamp().getNanos()));
        temperatureSensorEvent.setTemperatureC(event.getTemperatureSensor().getTemperatureC());
        temperatureSensorEvent.setTemperatureF(event.getTemperatureSensor().getTemperatureF());
        return temperatureSensorEvent;
    }
}
