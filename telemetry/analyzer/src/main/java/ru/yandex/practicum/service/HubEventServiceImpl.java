package ru.yandex.practicum.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.dao.ScenarioRepository;
import ru.yandex.practicum.dao.SensorRepository;
import ru.yandex.practicum.kafka.telemetry.event.*;
import ru.yandex.practicum.mapping.DeviceActionAvroMap;
import ru.yandex.practicum.mapping.ScenarioConditionAvroMap;
import ru.yandex.practicum.model.Scenario;
import ru.yandex.practicum.model.ScenarioAction;
import ru.yandex.practicum.model.ScenarioCondition;
import ru.yandex.practicum.model.Sensor;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class HubEventServiceImpl implements HubEventService{

    private final SensorRepository sensorRepository;
    private final ScenarioRepository scenarioRepository;

    @Override
    @Transactional
    public void saveHubEvent(HubEventAvro hubEventAvro) {
        switch (hubEventAvro.getPayload()) {
            case DeviceAddedEventAvro deviceAddedEventAvro ->
                    deviceAdd(hubEventAvro.getHubId(),deviceAddedEventAvro);
            case DeviceRemovedEventAvro deviceRemovedEventAvro ->
                    deviceRemove(deviceRemovedEventAvro.getId());
            case ScenarioAddedEventAvro scenarioAddedEventAvro ->
                    scenarioAdd(hubEventAvro.getHubId(),scenarioAddedEventAvro);
            case ScenarioRemovedEventAvro scenarioRemovedEventAvro->
                    scenarioRemove(hubEventAvro.getHubId(),scenarioRemovedEventAvro.getName());
            default -> log.debug("Тип события не найден: {}", hubEventAvro.getPayload().getClass().getSimpleName());
        }
    }

    /** Метод добавления устройства
     * @param hubId - идентификатор хаба
     * @param addedEventAvro - информация о добавляемом устройстве в хаб
     */
    private void deviceAdd(String hubId, DeviceAddedEventAvro addedEventAvro) {
        if (addedEventAvro == null) {
            log.error("Ошибка при добавлении устройства. Данные в событии отсутствуют.");
            return;
        }
        if (hubId == null) {
            log.error("Ошибка при добавлении устройства. Не указан идентификатор хаба");
            return;
        }
        if (addedEventAvro.getId() == null) {
            log.error("Ошибка при добавлении устройства. Не указан идентификатор устройства");
            return;
        }
        if (sensorRepository.findByIdAndHubId(addedEventAvro.getId(),hubId).isPresent()) {
            log.error("Устройство уже добавлено в хранилище. Повторное добавление запрещено.");
            return;
        }
        Sensor sensor = Sensor.builder()
                .hubId(hubId)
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

    /** Метод добавления сценария
     * @param hubId - идентификатор хаба
     * @param scenarioAvro - информация о добавляемом сценарии
     */
    private void scenarioAdd(String  hubId, ScenarioAddedEventAvro scenarioAvro) {
        if (scenarioAvro == null) {
            log.error("Ошибка при добавлении сценария. Данные о сценарии отсутствуют.");
            return;
        }
        if (hubId == null) {
            log.error("Ошибка при добавлении сценария. Не указан идентификатор хаба");
            return;
        }
        if (scenarioAvro.getName() == null) {
            log.error("Ошибка при добавлении сценария. Не указано имя сценария");
            return;
        }
        if (scenarioAvro.getConditions().isEmpty() ) {
            log.error("Ошибка при добавлении сценария. Сценарий не содержит условий");
            return;
        }
        if (scenarioAvro.getActions().isEmpty() ) {
            log.error("Ошибка при добавлении сценария. Сценарий не содержит действий");
            return;
        }
        Optional<Scenario> findScenario = scenarioRepository.findByHubIdAndName(hubId,scenarioAvro.getName());
        Scenario scenario;
        if (findScenario.isEmpty()) {
            log.info("Сценария '{}' для хаба {} не существует. Создаем новый.",scenarioAvro.getName(),hubId);
            scenario = Scenario.builder()
                    .hubId(hubId)
                    .name(scenarioAvro.getName())
                    .actions(new ArrayList<>())
                    .conditions(new ArrayList<>())
                    .build();
        } else {
            log.info("Найден существующий сценарий '{}' для хаба {}. Обновляем.",scenarioAvro.getName(),hubId);
            scenario = findScenario.get();
        }

        List<ScenarioCondition> conditions = scenarioAvro.getConditions().stream()
                .map(conditionAvro -> ScenarioCondition.builder()
                        .scenario(scenario)
                        .sensor(sensorRepository.findById(conditionAvro.getSensorId()).orElseThrow(() ->
                                        new RuntimeException("Сенсор не найден: " + conditionAvro.getSensorId())))
                        .condition(ScenarioConditionAvroMap.toCondition(conditionAvro))
                        .build())
                .toList();
        scenario.setConditions(conditions);

        List<ScenarioAction> actions = scenarioAvro.getActions().stream()
                        .map( deviceActionAvro -> ScenarioAction.builder()
                                .scenario(scenario)
                                .sensor(sensorRepository.findById(deviceActionAvro.getSensorId()).orElseThrow(() ->
                                        new RuntimeException("Сенсор не найден: " + deviceActionAvro.getSensorId())))
                                .action(DeviceActionAvroMap.toAction(deviceActionAvro))
                                .build())
                        .toList();
        scenario.setActions(actions);

        scenarioRepository.save(scenario);
        log.info("Сценарий {} успешно добавлен!",scenario.getName());
    }

    /** Метод удаления сценария
     * @param hubId идентификатор хаба
     * @param name имя сценария
     */
    private void scenarioRemove(String hubId, String name) {
        if (name == null) {
            log.error("Ошибка при удалении сценария. Имя сценария пусто.");
        } else {
            if (scenarioRepository.findByHubIdAndName(hubId,name).isEmpty()) {
                log.error("Сценария с именем {} для хаба {} в хранилище не существует. Удаление не выполнено.", name, hubId);
            } else {
                scenarioRepository.deleteByHubIdAndName(hubId,name);
                log.info("Сценарий успешно удален!");
            }
        }
    }
}
