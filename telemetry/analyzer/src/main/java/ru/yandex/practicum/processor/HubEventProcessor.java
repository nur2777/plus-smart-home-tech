package ru.yandex.practicum.processor;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.errors.WakeupException;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.deserializer.HubEventDeserializer;
import ru.yandex.practicum.kafka.telemetry.event.HubEventAvro;
import ru.yandex.practicum.service.HubEventService;
import ru.yandex.practicum.service.HubEventServiceImpl;

import java.time.Duration;
import java.util.List;
import java.util.Properties;


/**
 * Класс отвечает за запуск цикла опроса и обработки событий добавления/удаления устройств и сценариев.
 */
@Slf4j
@Component
public class HubEventProcessor implements Runnable {
    public static final String KAFKA_SERVER = "localhost:9092";

    public static final int HUB_CONSUMER_ATTEMPT_TIMEOUT = 500;
    private final Properties hubConsumerProps;
    private final KafkaConsumer<String, HubEventAvro> hubEventConsumer;
    private static final List<String> CONSUMER_TOPICS = List.of("telemetry.hubs.v1");

    private final HubEventService hubEventService;

    public HubEventProcessor(HubEventService hubEventService) {
        this.hubEventService = hubEventService;
        hubConsumerProps = getHubConsumerProperties();
        hubEventConsumer = new KafkaConsumer<>(hubConsumerProps);
        Runtime.getRuntime().addShutdownHook(new Thread(hubEventConsumer::wakeup));
    }


    @Override
    public void run() {
        try {
            hubEventConsumer.subscribe(CONSUMER_TOPICS);
            while (true) {
                ConsumerRecords<String, HubEventAvro> records = hubEventConsumer.poll(Duration.ofMillis(HUB_CONSUMER_ATTEMPT_TIMEOUT));
                for (ConsumerRecord<String, HubEventAvro> record : records) {
                    log.info("=".repeat(20));
                    log.info("Новое событие от хаба. Топик = {}, партиция = {}, смещение = {}, ключ: {}, значение: {}\n",
                            record.topic(), record.partition(), record.offset(), record.key(), record.value());
                    hubEventService.saveHubEvent(record.value());
                }
                hubEventConsumer.commitAsync();
            }
        } catch (WakeupException ignored) {
        } catch (Exception e) {
            log.error("Ошибка во время обработки событий от хаба", e);
        } finally {
            try {
                hubEventConsumer.commitSync();
            } finally {
                log.info("Закрываем консьюмер для хаба");
                hubEventConsumer.close();
            }
        }
    }

    /**  Метод формирует настройки консьюмера для хаба
     * @return настройки коньсюмера
     */
    private static Properties getHubConsumerProperties() {
        Properties properties = new Properties();
        properties.put(ConsumerConfig.CLIENT_ID_CONFIG, "HubEventConsumer");
        properties.put(ConsumerConfig.GROUP_ID_CONFIG, "analyzer.hub.event.group.id");
        properties.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, KAFKA_SERVER);
        properties.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getCanonicalName());
        properties.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, HubEventDeserializer.class.getCanonicalName());
        return properties;
    }

    // ...детали реализации...
}