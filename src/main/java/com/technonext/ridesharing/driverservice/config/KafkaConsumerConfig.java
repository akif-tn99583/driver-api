package com.technonext.ridesharing.driverservice.config;

import com.technonext.ridesharing.driverservice.model.dto.event.TripEndEvent;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JsonDeserializer;

import java.util.Map;

@Configuration
@RequiredArgsConstructor
public class KafkaConsumerConfig {

    private final KafkaProperties kafkaProperties;

    @Bean
    public ConsumerFactory<String, TripEndEvent> tripEndEventConsumerFactory() {
        JsonDeserializer<TripEndEvent> deserializer = new JsonDeserializer<>(TripEndEvent.class, false);
        deserializer.addTrustedPackages("*");
        deserializer.ignoreTypeHeaders();

        Map<String, Object> props = Map.of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092",
                ConsumerConfig.GROUP_ID_CONFIG, "driver-service",
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class,
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, deserializer
        );

        return new DefaultKafkaConsumerFactory<>(props, new StringDeserializer(), deserializer);
    }


    @Bean(name = "tripEndEventListenerFactory") // match this in @KafkaListener
    public ConcurrentKafkaListenerContainerFactory<String, TripEndEvent> tripEndEventListenerFactory() {
        var factory = new ConcurrentKafkaListenerContainerFactory<String, TripEndEvent>();
        factory.setConsumerFactory(tripEndEventConsumerFactory());
        return factory;
    }
}
