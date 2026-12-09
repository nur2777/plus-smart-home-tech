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
import java.time.Instant;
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
            // ... подготовка к обработке данных ...
            // ... например, подписка на топик ...
            consumer.subscribe(CONSUMER_TOPICS);

            // Цикл обработки событий
            while (true) {
                ConsumerRecords<String, SensorEventAvro> records = consumer.poll(Duration.ofSeconds(1));
                // ... и обработка полученных данных ...
                for (ConsumerRecord<String, SensorEventAvro> record : records) {
                    log.info("топик = {}, партиция = {}, смещение = {}, ключ: {}, значение: {}\n",
                            record.topic(), record.partition(), record.offset(), record.key(), record.value());

                }
                consumer.commitAsync();
            }

        } catch (WakeupException ignored) {
            // игнорируем - закрываем консьюмер и продюсер в блоке finally
        } catch (Exception e) {
            log.error("Ошибка во время обработки событий от датчиков", e);
        } finally {

            try {
                // Перед тем, как закрыть продюсер и консьюмер, нужно убедиться,
                // что все сообщения, лежащие в буффере, отправлены и
                // все оффсеты обработанных сообщений зафиксированы

                // здесь нужно вызвать метод продюсера для сброса данных в буффере
                producer.flush();
                // здесь нужно вызвать метод консьюмера для фиксации смещений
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
            log.info("Cнапшот успешно отправлено в брокер. Партиция: " + recordMetadata.partition());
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
        SensorsSnapshotAvro snapshot;

        // Проверяем, есть ли снапшот для event.getHubId()
        if (snapshotMap.containsKey(event.getHubId())) {
            //Если снапшот есть, то достаём его
            snapshot = snapshotMap.get(event.getHubId());
        } else {
            //Если нет, то создаём новый
            snapshot = SensorsSnapshotAvro.newBuilder()
                    .setHubId(event.getHubId())
                    .setSensorsState( new HashMap<>())
                    .build();
        }
        //        Проверяем, есть ли в снапшоте данные для event.getId()
        if (snapshot.getSensorsState().containsKey(event.getId())) {
            //        Если данные есть, то достаём их в переменную oldState
            SensorStateAvro oldState = snapshot.getSensorsState().get(event.getId());
            //        Проверка, если oldState.getTimestamp() произошёл позже, чем
            //        event.getTimestamp() или oldState.getData() равен
            //        event.getPayload(), то ничего обнавлять не нужно, выходим из метода вернув Optional.empty()
            if (oldState.getTimestamp().isAfter(event.getTimestamp()) || oldState.getData().equals(event.getPayload()) ) {
                return Optional.empty();
            }
        }
        //        если дошли до сюда, значит, пришли новые данные и снапшот нужно обновить
        //        Создаём экземпляр SensorStateAvro на основе данных события
        //        Добавляем полученный экземпляр в снапшот
        SensorStateAvro newState = SensorStateAvro.newBuilder()
                .setTimestamp(event.getTimestamp())
                .setData(event.getPayload())
                .build();
        snapshot.getSensorsState().put(event.getId(),newState);

        //        Обновляем таймстемп снапшота таймстемпом из события
        snapshot.setTimestamp(event.getTimestamp());
        //        Возвращаем снапшот - Optional.of(snapshot)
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