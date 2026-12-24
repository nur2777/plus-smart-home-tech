package ru.yandex.practicum.processor;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.errors.WakeupException;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.config.KafkaProperties;
import ru.yandex.practicum.dao.ScenarioRepository;
import ru.yandex.practicum.deserializer.SensorsSnapshotDeserializer;
import ru.yandex.practicum.grpc.telemetry.event.DeviceActionRequest;
import ru.yandex.practicum.kafka.telemetry.event.*;
import ru.yandex.practicum.mapping.DeviceActionRequestMap;
import ru.yandex.practicum.model.*;
import ru.yandex.practicum.service.HubRouterSender;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * Класс отвечает за цикл опроса брокера и обработки снапшотов от датчиков
 */
@Slf4j
@Component
public class SnapshotProcessor {
    private final Properties snapshotConsumerProps;
    private final KafkaConsumer<String, SensorsSnapshotAvro> snapshotConsumer;
    private final ScenarioRepository scenarioRepository;
    private final HubRouterSender hubRouterSender;
    private final KafkaProperties kafkaProperties;

    public SnapshotProcessor(ScenarioRepository scenarioRepository, HubRouterSender hubRouterSender, KafkaProperties kafkaProperties) {
        this.scenarioRepository = scenarioRepository;
        this.hubRouterSender = hubRouterSender;
        this.kafkaProperties = kafkaProperties;
        snapshotConsumerProps = getSnapshotConsumerProperties();
        snapshotConsumer = new KafkaConsumer<>(snapshotConsumerProps);
        Runtime.getRuntime().addShutdownHook(new Thread(snapshotConsumer::wakeup));
    }
    /**
     * Метод для начала процесса получения и анализа данных.
     * Подписывается на топики для получения снапшотов
     */
    public void start() {
        try {
            snapshotConsumer.subscribe(List.of(kafkaProperties.getTopics().getSnapshots()));
            while (true) {
                ConsumerRecords<String, SensorsSnapshotAvro> records = snapshotConsumer
                        .poll(Duration.ofMillis(kafkaProperties.getConsumer().getPollTimeoutMs()));
                for (ConsumerRecord<String, SensorsSnapshotAvro> record : records) {
                    log.info("Новый снапшот. Топик = {}, партиция = {}, смещение = {}, ключ: {}, значение: {}\n",
                            record.topic(), record.partition(), record.offset(), record.key(), record.value());
                    List<DeviceActionRequest> actionRequests = snapshotAnalyze(record.value()); // анализ снапшота
                    if (!actionRequests.isEmpty()) {
                        for (DeviceActionRequest action : actionRequests) {
                            hubRouterSender.send(action); //отправка сообщений в hub-router после анализа
                        }
                    } else {
                        log.info("Анализ состояния датчиков в снапшоте и существующих сценариев не выявил возможных действий.");
                    }
                }
                snapshotConsumer.commitSync();
            }
        } catch (WakeupException ignored) {
        } catch (Exception e) {
            log.error("Ошибка во время обработки снапшота", e);
        } finally {
            try {
                snapshotConsumer.commitSync();
            } finally {
                log.info("Закрываем консьюмер");
                snapshotConsumer.close();
            }
        }
    }

    /**  Метод формирует настройки консьюмера для снапшота
     * @return настройки коньсюмера
     */
    private Properties getSnapshotConsumerProperties() {
        Properties properties = new Properties();
        properties.put(ConsumerConfig.CLIENT_ID_CONFIG, kafkaProperties.getConsumer().getSnapshotClientId());
        properties.put(ConsumerConfig.GROUP_ID_CONFIG, kafkaProperties.getConsumer().getSnapshotGroupId());
        properties.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaProperties.getServers());
        properties.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getCanonicalName());
        properties.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, SensorsSnapshotDeserializer.class.getCanonicalName());
        properties.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);
        properties.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        return properties;
    }

    /** Метод анализирует снапшот состояния хаба и формирует список необходимых действий
     * @param snapshotAvro состояние хаба
     * @return список действий для отправки на устройство
     */
    private List<DeviceActionRequest> snapshotAnalyze(SensorsSnapshotAvro snapshotAvro) {
        log.info("Начат анализ снапшота ....");
        List<DeviceActionRequest> actions = new ArrayList<>();
        // Загружаем из БД сценарии, связанные с хабом через hubId
        List<Scenario> scenarios = scenarioRepository.findByHubId(snapshotAvro.getHubId());
        if (scenarios.isEmpty()) {
            log.info("Список сценариев пуст");
        }
        log.info("Получили список сценариев: {} шт.",scenarios.size());
        // для каждого сценария анализируем условия
        for (Scenario scenario : scenarios ) {
            log.info("Для анализа получен сценарий: {}",scenario.getName());
            boolean sendActions = analyzeConditionForScenario(snapshotAvro,scenario.getConditions());
            if (sendActions) {
                log.info("Условия выполнены. Начинаем подготовку списка действий.");
                for (ScenarioAction action : scenario.getActions()) {
                    DeviceActionRequest actionRequest =
                            DeviceActionRequestMap.fromScenarioAction(snapshotAvro.getHubId(),scenario.getName(),action);
                    actions.add(actionRequest);
                    log.info("Добавлено действие для устройства {}", actionRequest.getAction().getSensorId());
                }
            } else {
                log.info("Условия НЕ выполнены!");
            }
        }
        log.info("Всего добавленных действий: {}",actions.size());
        return actions;
    }

    /** Метод сравнивает состояния датчиков с условиями
     * @param snapshotAvro состояние датчиков
     * @param conditions список условий
     * @return результат сравнения
     */
    private boolean analyzeConditionForScenario(SensorsSnapshotAvro snapshotAvro,  List<ScenarioCondition> conditions) {
        if (conditions == null || conditions.isEmpty()) {
            log.info("Список условий пуст. Анализ не выполнен.");
            return false;
        }
        if (snapshotAvro == null) {
            log.info("Снапшот пуст. Анализ не выполнен.");
            return false;
        }
        Map<String, SensorStateAvro> sensorsState = snapshotAvro.getSensorsState();
        if (sensorsState == null || sensorsState.isEmpty()) {
            log.info("В снапшоте нет состояний датчиков. Анализ не выполнен.");
            return false;
        }
        // проходимся по каждому условию и сравниваем значения
        for (ScenarioCondition scenarioCondition : conditions) {
            String sensorId = scenarioCondition.getId().getSensorId();
            Condition condition = scenarioCondition.getCondition();
            if (condition == null) {
                log.warn("Условие для датчика {} отсутствует", sensorId);
                return false;
            }
            SensorStateAvro sensorState = sensorsState.get(sensorId);
            if (sensorState == null) {
                log.info("Датчик {} отсутствует в снапшоте — условие не выполнено", sensorId);
                return false;
            }
            Integer sensorValue = getSensorValue(sensorState.getData(), condition.getType());
            if (sensorValue == null) {
                log.info("Не удалось извлечь значение для датчика {} типа {}",sensorId, condition.getType());
                return false;
            }
            Integer conditionValue = condition.getValue();
            if (conditionValue == null) {
                log.error("Значение в условии для датчика {} не задано", sensorId);
                return false;
            }
            boolean compareResult = compare(sensorValue, conditionValue, condition.getOperation());
            log.info("Датчик {}: значение={}, операция={}, значение условия={} -> {}",
                    sensorId, sensorValue, condition.getOperation(), conditionValue, compareResult);
            if (!compareResult) {
                return false; // хотя бы одно условие не выполнено
            }
        }
        return true; // все условия выполнены
    }

    /** Получает числовое значение из состояния датчика
     * @param data состояние датчика
     * @param type тип условия
     * @return числовое значение
     */
    private Integer getSensorValue(Object data, ConditionType type) {
        if (data == null || type == null) {
            return null;
        }
        switch (type) {
            case TEMPERATURE:
                if (data.getClass() == ClimateSensorAvro.class) {
                    return ((ClimateSensorAvro) data).getTemperatureC();
                }
                if (data.getClass() == TemperatureSensorAvro.class) {
                    return ((TemperatureSensorAvro) data).getTemperatureC();
                }
                return null;
            case HUMIDITY:
                if (data.getClass() == ClimateSensorAvro.class) {
                    return ((ClimateSensorAvro) data).getHumidity();
                }
                return null;

            case CO2LEVEL:
                if (data.getClass() == ClimateSensorAvro.class) {
                    return ((ClimateSensorAvro) data).getCo2Level();
                }
                return null;
            case LUMINOSITY:
                if (data.getClass() == LightSensorAvro.class) {
                    return ((LightSensorAvro) data).getLuminosity();
                }
                return null;
            case MOTION:
                if (data.getClass() == MotionSensorAvro.class) {
                    return ((MotionSensorAvro) data).getMotion() ? 1 : 0;
                }
                return null;
            case SWITCH:
                if (data.getClass() == SwitchSensorAvro.class) {
                    return ((SwitchSensorAvro) data).getState() ? 1 : 0;
                }
                return null;
            default:
                return null;
        }
    }


    /**
     * Сравнивает значение из снапшота с заданным согласно операции.
     * @param sensorValue значение из сенсора
     * @param conditionValue значение в условии
     * @return результат сравнения
     */
    private boolean compare(int sensorValue, int conditionValue, ConditionOperation operation) {
        if (operation == null) {
            return false;
        }
        return switch (operation) {
            case EQUALS -> sensorValue == conditionValue;
            case GREATER_THAN -> sensorValue > conditionValue;
            case LOWER_THAN -> sensorValue < conditionValue;
        };
    }

}
