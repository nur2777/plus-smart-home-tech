package ru.yandex.practicum.processor;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.common.errors.WakeupException;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.kafka.telemetry.event.SensorEventAvro;
import ru.yandex.practicum.kafka.telemetry.event.SensorsSnapshotAvro;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.Properties;

/**
 * Класс отвечает за цикл опроса брокера и обработки снапшотов от датчиков
 */
@Slf4j
@Component
public class SnapshotProcessor {
    public static final int CONSUME_ATTEMPT_TIMEOUT = 500;
    private final Properties consumerProps;
    private final KafkaConsumer<String, SensorsSnapshotAvro> consumer;
    private static final List<String> CONSUMER_TOPICS = List.of("telemetry.snapshots.v1.");
    public static final String KAFKA_SERVER = "localhost:9092";


    public SnapshotProcessor() {
        consumerProps = getConsumerProperties();
        consumer = new KafkaConsumer<>(consumerProps);
        Runtime.getRuntime().addShutdownHook(new Thread(consumer::wakeup));
    }
    /**
     * Метод для начала процесса получения и анализа данных.
     * Подписывается на топики для получения снапшотов
     */
    public void start() {
        try {
            consumer.subscribe(CONSUMER_TOPICS);
            while (true) {
                ConsumerRecords<String, SensorsSnapshotAvro> records = consumer.poll(Duration.ofMillis(CONSUME_ATTEMPT_TIMEOUT));
                for (ConsumerRecord<String, SensorsSnapshotAvro> record : records) {
                    log.info("Получена новая запись. Топик = {}, партиция = {}, смещение = {}, ключ: {}, значение: {}\n",
                            record.topic(), record.partition(), record.offset(), record.key(), record.value());
                }
                consumer.commitAsync();
            }
        } catch (WakeupException ignored) {
        } catch (Exception e) {
            log.error("Ошибка во время обработки снапшота", e);
        } finally {
            try {
                consumer.commitSync();
            } finally {
                log.info("Закрываем консьюмер");
                consumer.close();
            }
        }
    }

    /**  Метод формирует настройки консьюмера
     * @return настройки коньсюмера
     */
    private static Properties getConsumerProperties() {
        Properties properties = new Properties();
        properties.put(ConsumerConfig.CLIENT_ID_CONFIG, "SnapshotConsumer");
        properties.put(ConsumerConfig.GROUP_ID_CONFIG, "analyzer.snapshot.group.id");
        properties.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, KAFKA_SERVER);
        properties.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getCanonicalName());
        //properties.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, SensorEventDeserializer.class.getCanonicalName());
        return properties;
    }
}
