package ru.yandex.practicum.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.dao.SensorRepository;
import ru.yandex.practicum.kafka.telemetry.event.DeviceAddedEventAvro;
import ru.yandex.practicum.kafka.telemetry.event.DeviceRemovedEventAvro;
import ru.yandex.practicum.kafka.telemetry.event.HubEventAvro;
import ru.yandex.practicum.model.Sensor;

@Service
@Slf4j
@RequiredArgsConstructor
public class HubEventServiceImpl implements HubEventService{

    private final SensorRepository sensorRepository;

    /**
     * @param hubEventAvro - событие
     */
    @Override
    public void saveHubEvent(HubEventAvro hubEventAvro) {
        switch (hubEventAvro.getPayload()) {
            case DeviceAddedEventAvro deviceAddedEventAvro -> deviceAdd(hubEventAvro,deviceAddedEventAvro);
            case DeviceRemovedEventAvro deviceRemovedEventAvro -> deviceRemove(deviceRemovedEventAvro.getId());
            default -> log.debug("Тип события не найден: {}", hubEventAvro.getPayload().getClass().getSimpleName());
        }
    }

    /** Метод добавления устройства
     * @param hubEventAvro - информация о хабе
     * @param addedEventAvro - информация о добавляемом устройстве в хаб
     */
    private void deviceAdd(HubEventAvro hubEventAvro, DeviceAddedEventAvro addedEventAvro) {
        if (addedEventAvro == null) {
            log.error("Ошибка при добавлении устройства. Данные в событии отсутствуют.");
            return;
        }
        if (hubEventAvro.getHubId() == null) {
            log.error("Ошибка при добавлении устройства. Не указан идентификатор хаба");
            return;
        }
        if (addedEventAvro.getId() == null) {
            log.error("Ошибка при добавлении устройства. Не указан идентификатор устройства");
            return;
        }
        if (sensorRepository.findByIdAndHubId(addedEventAvro.getId(),hubEventAvro.getHubId()).isPresent()) {
            log.error("Устройство уже добавлено в хранилище. Повторное добавление запрещено.");
            return;
        }
        Sensor sensor = Sensor.builder()
                .hubId(hubEventAvro.getHubId())
                .id(addedEventAvro.getId())
                .build();
        sensorRepository.save(sensor);
        log.info("Устройство {} успешно добавлено!",addedEventAvro.getId());
    }

    /** Метод удаления устройства
     * @param id идентификатор устройства
     */
    private void deviceRemove(String id) {
        if (id == null) {
            log.error("Ошибка при удалении устройства. Идентификатор пуст.");
        } else {
            if (sensorRepository.findById(id).isEmpty()) {
                log.error("Устройство с идентификатором {} в хранилище не существует.", id);
            } else {
                sensorRepository.deleteById(id);
                log.info("Устройство {} успешно удалено!", id);
            }
        }
    }
}
