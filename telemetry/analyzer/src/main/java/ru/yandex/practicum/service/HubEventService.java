package ru.yandex.practicum.service;

import ru.yandex.practicum.kafka.telemetry.event.HubEventAvro;

/**
 * Интерфейс реализует логику обработки событий от хаба
 */
public interface HubEventService {

    /** Метод реализует сохранение в БД события от хаба
     * @param hubEventAvro - событие
     */
    void saveHubEvent(HubEventAvro hubEventAvro);
}
