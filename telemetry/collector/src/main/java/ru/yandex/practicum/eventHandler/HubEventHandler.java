package ru.yandex.practicum.eventHandler;


import ru.yandex.practicum.grpc.telemetry.event.HubEventProto;
import ru.yandex.practicum.model.HubEvent;

/**
 * Интерфейс, объединяющий все хендлеры для SensorEventProto-событий.
 */
public interface HubEventHandler {
    HubEventProto.PayloadCase getMessageType();

    HubEvent handle(HubEventProto event);
}