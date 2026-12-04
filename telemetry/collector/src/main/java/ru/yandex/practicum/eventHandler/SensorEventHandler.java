package ru.yandex.practicum.eventHandler;


import ru.yandex.practicum.grpc.telemetry.event.SensorEventProto;
import ru.yandex.practicum.model.SensorEvent;

/**
 * Интерфейс, объединяющий все хендлеры для SensorEventProto-событий.
 */
public interface SensorEventHandler {
    SensorEventProto.PayloadCase getMessageType();

    SensorEvent handle(SensorEventProto event);
}