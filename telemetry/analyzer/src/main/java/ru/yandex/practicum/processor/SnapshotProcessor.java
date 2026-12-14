package ru.yandex.practicum.processor;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.errors.WakeupException;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.dao.ScenarioRepository;
import ru.yandex.practicum.deserializer.SensorsSnapshotDeserializer;
import ru.yandex.practicum.grpc.telemetry.event.DeviceActionRequest;
import ru.yandex.practicum.kafka.telemetry.event.SensorsSnapshotAvro;
import ru.yandex.practicum.mapping.DeviceActionRequestMap;
import ru.yandex.practicum.model.Scenario;
import ru.yandex.practicum.model.ScenarioAction;
import ru.yandex.practicum.model.ScenarioCondition;
import ru.yandex.practicum.service.HubRouterSender;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

import static ru.yandex.practicum.processor.HubEventProcessor.KAFKA_SERVER;

/**
 * Класс отвечает за цикл опроса брокера и обработки снапшотов от датчиков
 */
@Slf4j
@Component
public class SnapshotProcessor {
    public static final int SNAPSHOT_CONSUME_ATTEMPT_TIMEOUT = 500;
    private final Properties snapshotConsumerProps;
    private final KafkaConsumer<String, SensorsSnapshotAvro> snapshotConsumer;
    private static final List<String> CONSUMER_TOPICS = List.of("telemetry.snapshots.v1");
    private final ScenarioRepository scenarioRepository;
    private final HubRouterSender hubRouterSender;

    public SnapshotProcessor(ScenarioRepository scenarioRepository, HubRouterSender hubRouterSender) {
        this.scenarioRepository = scenarioRepository;
        this.hubRouterSender = hubRouterSender;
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
            snapshotConsumer.subscribe(CONSUMER_TOPICS);
            while (true) {
                ConsumerRecords<String, SensorsSnapshotAvro> records = snapshotConsumer.poll(Duration.ofMillis(SNAPSHOT_CONSUME_ATTEMPT_TIMEOUT));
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
                snapshotConsumer.commitAsync();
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
    private static Properties getSnapshotConsumerProperties() {
        Properties properties = new Properties();
        properties.put(ConsumerConfig.CLIENT_ID_CONFIG, "SnapshotConsumer");
        properties.put(ConsumerConfig.GROUP_ID_CONFIG, "analyzer.snapshot.group.id");
        properties.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, KAFKA_SERVER);
        properties.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getCanonicalName());
        properties.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, SensorsSnapshotDeserializer.class.getCanonicalName());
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
//        for (ScenarioCondition condition : conditions) {
//            null;
//        }

        return false;
    }
}
