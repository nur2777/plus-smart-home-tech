package ru.yandex.practicum.service;

import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.avro.specific.SpecificRecordBase;
import org.apache.kafka.clients.consumer.*;
import org.apache.kafka.clients.producer.*;
import org.apache.kafka.common.errors.WakeupException;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.deserializer.AggregatorAvroSerializer;
import ru.yandex.practicum.deserializer.SensorEventDeserializer;
import ru.yandex.practicum.kafka.telemetry.event.SensorEventAvro;
import ru.yandex.practicum.kafka.telemetry.event.SensorStateAvro;
import ru.yandex.practicum.kafka.telemetry.event.SensorsSnapshotAvro;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

/**
 * Класс AggregationStarter, ответственный за запуск агрегации данных.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AggregationStarter {

    public static final int CONSUME_ATTEMPT_TIMEOUT = 500;
    private final Properties consumerProps;
    private final KafkaConsumer<String, SensorEventAvro> consumer;
    private static final List<String> CONSUMER_TOPICS = List.of("telemetry.sensors.v1");

    private final Properties producerProps;
    private final Producer<String, SpecificRecordBase> producer;
    private static final String PRODUCER_TOPIC_NAME = "telemetry.snapshots.v1";

    public static final String KAFKA_SERVER = "localhost:9092";
    private Map<String,SensorsSnapshotAvro> snapshotMap;


    public AggregationStarter() {
        consumerProps = getConsumerProperties();
        consumer = new KafkaConsumer<>(consumerProps);
        Runtime.getRuntime().addShutdownHook(new Thread(consumer::wakeup));

        producerProps = getProducerProperties();
        producer = new KafkaProducer<>(producerProps);
        snapshotMap = new HashMap<>();
    }

    /**
     * Метод для начала процесса агрегации данных.
     * Подписывается на топики для получения событий от датчиков,
     * формирует снимок их состояния и записывает в кафку.
     */
    public void start() {
        try {
            consumer.subscribe(CONSUMER_TOPICS);
            while (true) {
                ConsumerRecords<String, SensorEventAvro> records = consumer.poll(Duration.ofMillis(CONSUME_ATTEMPT_TIMEOUT));
                for (ConsumerRecord<String, SensorEventAvro> record : records) {
                    log.info("Получена новая запись. Топик = {}, партиция = {}, смещение = {}, ключ: {}, значение: {}\n",
                            record.topic(), record.partition(), record.offset(), record.key(), record.value());
                    Optional<SensorsSnapshotAvro> sensorSnapshot = updateState(record.value());
                    log.debug("Выполнена агрегация события.");
                    if (sensorSnapshot.isPresent()) {
                        log.debug("Состояние снапшота обновилось.");
                        SensorsSnapshotAvro snapshot = sensorSnapshot.get();
                        sendSnapshotInKafka(PRODUCER_TOPIC_NAME, snapshot.getTimestamp().toEpochMilli(),snapshot.getHubId(), snapshot);
                    } else {
                        log.debug("Cнапшот не был обновлён. Запись в Kafka не отправлена.");
                    }
                }
                consumer.commitAsync();
            }
        } catch (WakeupException ignored) {
        } catch (Exception e) {
            log.error("Ошибка во время обработки событий от датчиков", e);
        } finally {
            try {
                producer.flush();
                consumer.commitSync();
            } finally {
                log.info("Закрываем консьюмер");
                consumer.close();
                log.info("Закрываем продюсер");
                producer.close();
            }
        }
    }

    /**  Метод формирует настройки консьюмера
     * @return настройки коньсюмера
     */
    private static Properties getConsumerProperties() {
        Properties properties = new Properties();
        properties.put(ConsumerConfig.CLIENT_ID_CONFIG, "AggregatorConsumer");
        properties.put(ConsumerConfig.GROUP_ID_CONFIG, "aggregator.group.id");
        properties.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, KAFKA_SERVER);
        properties.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getCanonicalName());
        properties.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, SensorEventDeserializer.class.getCanonicalName());
        return properties;
    }

    /**  Метод формирует настройки продюсера
     * @return настройки продюсера
     */
    private static Properties getProducerProperties() {
        Properties properties = new Properties();
        properties.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, KAFKA_SERVER);
        properties.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        properties.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, AggregatorAvroSerializer.class);
        return properties;
    }

    /** Метод отправляет снапшот в Кафку
     * @param topicName имя топика
     * @param timestamp момент отправки
     * @param key ключ записи
     * @param value снапшот
     */
    private void sendSnapshotInKafka(String topicName, Long timestamp, String key, SpecificRecordBase value) {
        ProducerRecord<String, SpecificRecordBase> record = new ProducerRecord<>(topicName, null, timestamp,
                key, value);
        Future<RecordMetadata> result = producer.send(record);
        try {
            RecordMetadata recordMetadata = result.get();
            log.debug("Cнапшот успешно отправлено в брокер. Партиция: " + recordMetadata.partition());
        } catch (InterruptedException | ExecutionException e) {
            log.error("Ошибка в процессе отправки снапшота в брокер: " + e.getLocalizedMessage());
            throw new RuntimeException(e);
        }
    }

    /**
     * Метод агрегации событий в снапшоты
     * @param event событие
     * @return  снапшот
     */
    private Optional<SensorsSnapshotAvro> updateState(SensorEventAvro event) {
        log.debug("Выполняется агрегация события: {}",event.toString());
        SensorsSnapshotAvro snapshot;
        if (snapshotMap.containsKey(event.getHubId())) {
            snapshot = snapshotMap.get(event.getHubId());
            log.debug("Снапшот существует. ключ: {}",event.getHubId());
        } else {
            snapshot = SensorsSnapshotAvro.newBuilder()
                    .setHubId(event.getHubId())
                    .setTimestamp(event.getTimestamp())
                    .setSensorsState( new HashMap<>())
                    .build();
            log.debug("Снапшот создан. ключ: {}",event.getHubId());
        }
        if (snapshot.getSensorsState().containsKey(event.getId())) {
            SensorStateAvro oldState = snapshot.getSensorsState().get(event.getId());
            log.debug("Состояние датчика {} существует : {}",event.getId(),oldState.toString());
            if (oldState.getTimestamp().isAfter(event.getTimestamp()) || oldState.getData().equals(event.getPayload()) ) {
                return Optional.empty();
            }
        }
        SensorStateAvro newState = SensorStateAvro.newBuilder()
                .setTimestamp(event.getTimestamp())
                .setData(event.getPayload())
                .build();
        snapshot.getSensorsState().put(event.getId(),newState);
        log.debug("Новое состояние :{}",newState.toString());
        snapshot.setTimestamp(event.getTimestamp());
        snapshotMap.put(event.getHubId(),snapshot);
        return Optional.of(snapshot);
    }

    /**
     * Метод выполняется перед уничтожением сервиса.
     * Закрывает продюсер.
     */
    @PreDestroy
    public void preDestroy() {
        producer.flush();
        producer.close(Duration.ofSeconds(5)); //закрываем продюсер в течение 5 секунд
        consumer.close();
    }
}