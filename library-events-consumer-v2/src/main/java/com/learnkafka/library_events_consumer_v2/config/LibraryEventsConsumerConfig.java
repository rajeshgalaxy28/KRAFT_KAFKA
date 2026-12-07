package com.learnkafka.library_events_consumer_v2.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.learnkafka.library_events_consumer_v2.dto.LibraryEventDto;

import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.ErrorHandlingDeserializer;
import org.springframework.kafka.support.serializer.JsonDeserializer;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class LibraryEventsConsumerConfig {

    @org.springframework.beans.factory.annotation.Value("${spring.kafka.consumer.bootstrap-servers:localhost:9092}")
    private String bootstrapServers;

    @org.springframework.beans.factory.annotation.Value("${spring.kafka.consumer.group-id:library-events-listener-group}")
    private String groupId;

    @Autowired
    private ObjectMapper objectMapper;

    @Bean
    public ConsumerFactory<String, LibraryEventDto> consumerFactory() {
        Map<String, Object> props = new HashMap<>();
        props.put(org.apache.kafka.clients.consumer.ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(org.apache.kafka.clients.consumer.ConsumerConfig.GROUP_ID_CONFIG, groupId);
        props.put(org.apache.kafka.clients.consumer.ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "latest");

        // Create delegate deserializers
        StringDeserializer keyDeserializer = new StringDeserializer();
        JsonDeserializer<LibraryEventDto> jsonDeserializer = new JsonDeserializer<>(LibraryEventDto.class, objectMapper);
        // Restrict to DTO package for security
        jsonDeserializer.addTrustedPackages("com.learnkafka.library_events_consumer_v2.dto");

        // Wrap with ErrorHandlingDeserializer so deserialization exceptions are delivered
        // to the container's error handler instead of failing the listener thread.
        ErrorHandlingDeserializer<String> errorKeyDeserializer = new ErrorHandlingDeserializer<>(keyDeserializer);
        ErrorHandlingDeserializer<LibraryEventDto> errorValueDeserializer = new ErrorHandlingDeserializer<>(jsonDeserializer);

        return new DefaultKafkaConsumerFactory<>(props, errorKeyDeserializer, errorValueDeserializer);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, LibraryEventDto> kafkaListenerContainerFactory(
            ConsumerFactory<String, LibraryEventDto> consumerFactory) {

        ConcurrentKafkaListenerContainerFactory<String, LibraryEventDto> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory);
        // using default error handler for now; consider configuring DefaultErrorHandler
        return factory;
    }
}
