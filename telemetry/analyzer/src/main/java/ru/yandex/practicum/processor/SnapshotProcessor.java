package ru.yandex.practicum.processor;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.errors.WakeupException;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.deserializer.SensorsSnapshotDeserializer;
import ru.yandex.practicum.grpc.telemetry.event.DeviceActionRequest;
import ru.yandex.practicum.kafka.telemetry.event.SensorsSnapshotAvro;
import ru.yandex.practicum.service.HubRouterSender;

import java.time.Duration;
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

    private final HubRouterSender hubRouterSender;

    public SnapshotProcessor(HubRouterSender hubRouterSender) {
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
//                    DeviceActionRequest actionRequest = snapshotAnalyze(record.value()); // анализ снапшота
//                    hubRouterSender.send(actionRequest); //отправка сообщений в hub-router после анализа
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

    /** Метод анализирует снапшот состояния хаба
     * @param snapshotAvro состояние хаба
     * @return действие для отправки на устройство
     */
    private DeviceActionRequest snapshotAnalyze(SensorsSnapshotAvro snapshotAvro) {

        return DeviceActionRequest.newBuilder()
                .build();
    }
}
