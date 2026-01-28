package com.technonext.ridesharing.driverservice.config.properties;


import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component("kafkaProperties")
@ConfigurationProperties(prefix = "kafka")
public class KafkaProperties {

    private Topics topics;  // must be private for correct binding

    @Data
    public static class Topics {
        private String driverCreated;
        private String tripEndEvent;
    }
}

