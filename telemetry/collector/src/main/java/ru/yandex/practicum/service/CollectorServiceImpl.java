package ru.yandex.practicum.service;

import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.avro.specific.SpecificRecordBase;
import org.apache.kafka.clients.producer.*;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.kafka.telemetry.event.HubEventAvro;
import ru.yandex.practicum.kafka.telemetry.event.SensorEventAvro;
import ru.yandex.practicum.mapping.CollectorMapper;
import ru.yandex.practicum.model.HubEvent;
import ru.yandex.practicum.model.SensorEvent;
import ru.yandex.practicum.serializer.CollectorAvroSerializer;

import java.time.Duration;
import java.util.Properties;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

@Service
@Slf4j
@RequiredArgsConstructor
public class CollectorServiceImpl implements CollectorService{
    public static final String KAFKA_SERVER = "localhost:9092";
    public static final String SENSOR_TOPIC_NAME = "telemetry.sensors.v1";
    public static final String HUB_TOPIC_NAME = "telemetry.hubs.v1";

    private final Producer<String, SpecificRecordBase> producer;

    /**
     * Указание настроек продюсера и его инициализация
     */
    public CollectorServiceImpl() {
        Properties config = new Properties();
        config.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, KAFKA_SERVER);
        config.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        config.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, CollectorAvroSerializer.class);
        this.producer =  new KafkaProducer<>(config);
    }

    @Override
    public void AddSensorEvent(SensorEvent newSensorEvent) {
        log.info("Получено новое событие от датчика: {}", newSensorEvent.toString());
        SensorEventAvro sensorEventAvro = CollectorMapper.sensorEventToSensorEventAvro(newSensorEvent);
        sendEventInKafka(SENSOR_TOPIC_NAME, sensorEventAvro.getTimestamp().toEpochMilli(),
                sensorEventAvro.getHubId(), sensorEventAvro);
    }

    @Override
    public void AddHubEvent(HubEvent newHubEvent) {
        log.info("Получено новое событие от хаба: {}", newHubEvent.toString());
        HubEventAvro hubEventAvro = CollectorMapper.hubEventToHubEventAvro(newHubEvent);
        sendEventInKafka(HUB_TOPIC_NAME,hubEventAvro.getTimestamp().toEpochMilli(),hubEventAvro.getHubId(),hubEventAvro);
    }

    /**
     * Метод выполняется перед уничтожением сервиса.
     * Закрывает продюсер.
     */
    @PreDestroy
    public void preDestroy() {
        producer.flush();
        producer.close(Duration.ofSeconds(5)); //закрываем продюсер в течение 5 секунд
    }

    private void sendEventInKafka(String topicName, Long timestamp, String key, SpecificRecordBase value) {
        ProducerRecord<String, SpecificRecordBase> record = new ProducerRecord<>(topicName, null, timestamp,
                key, value);
        Future<RecordMetadata> result = producer.send(record);
        try {
            RecordMetadata recordMetadata = result.get();
            log.info("Событие успешно отправлено в брокер. Партиция: " + recordMetadata.partition());
        } catch (InterruptedException | ExecutionException e) {
            log.error("Ошибка в процессе отправки события в брокер: " + e.getLocalizedMessage());
            throw new RuntimeException(e);
        }
    }
}
