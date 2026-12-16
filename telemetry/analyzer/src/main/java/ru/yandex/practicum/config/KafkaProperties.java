package ru.yandex.practicum.config;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "analyzer.kafka")
@Getter
@Setter
@Validated
public class KafkaProperties {
    @NotBlank
    private String servers;
    private Topics topics = new Topics();
    private Consumer consumer = new Consumer();
    @Getter
    @Setter
    public static class Topics {
        @NotBlank
        private String snapshots;
        @NotBlank
        private String hubEvents;
    }

    @Getter
    @Setter
    public static class Consumer {
        private String snapshotGroupId;
        private String hubGroupId;
        private String snapshotClientId;
        private String hubClientId;
        private long pollTimeoutMs;
    }
}
