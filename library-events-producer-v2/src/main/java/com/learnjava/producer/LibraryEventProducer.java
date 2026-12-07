package com.learnjava.producer;

import com.learnjava.model.LibraryEvent;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class LibraryEventProducer {

    @Autowired
    private KafkaTemplate<String, LibraryEvent> kafkaTemplate;

    @Value("${spring.kafka.topic.library-events}")
    private String libraryEventsTopic;

    public void sendLibraryEvent(LibraryEvent libraryEvent) throws Exception {
        String key = libraryEvent.getLibraryEventId() != null
                ? libraryEvent.getLibraryEventId().toString()
                : null;

        ProducerRecord<String, LibraryEvent> record =
                new ProducerRecord<>(libraryEventsTopic, key, libraryEvent);

        // Add headers for observability
        record.headers().add("event-source", "library-events-producer-v2".getBytes());
        record.headers().add("event-version", "v1".getBytes());
        record.headers().add("content-type", "application/json".getBytes());

        try {
        	kafkaTemplate.send(record)
            .whenComplete((result, ex) -> {

                if (ex != null) {

                    log.error(
                            "Failed to send library event with id: {}",
                            libraryEvent.getLibraryEventId(),
                            ex);

                } else {

                    log.info(
                            "Sent library event with id: {} to topic: {} partition: {} offset: {}",
                            libraryEvent.getLibraryEventId(),
                            result.getRecordMetadata().topic(),
                            result.getRecordMetadata().partition(),
                            result.getRecordMetadata().offset());

                }
            });
        } catch (Exception e) {
            log.error("Error publishing library event with id: {}", libraryEvent.getLibraryEventId(), e);
            throw new Exception("Failed to publish library event to Kafka", e);
        }
    }

    public void sendLibraryEventAsync(LibraryEvent libraryEvent) throws Exception {
        String key = libraryEvent.getLibraryEventId() != null
                ? libraryEvent.getLibraryEventId().toString()
                : null;

        ProducerRecord<String, LibraryEvent> record =
                new ProducerRecord<>(libraryEventsTopic, key, libraryEvent);

        // Add headers for observability
        record.headers().add("event-source", "library-events-producer-v2".getBytes());
        record.headers().add("event-version", "v1".getBytes());
        record.headers().add("content-type", "application/json".getBytes());

        try {
            // Synchronous send - blocks until the message is successfully sent
            var result = kafkaTemplate.send(record).get();

            log.info(
                    "Synchronously sent library event with id: {} to topic: {} partition: {} offset: {}",
                    libraryEvent.getLibraryEventId(),
                    result.getRecordMetadata().topic(),
                    result.getRecordMetadata().partition(),
                    result.getRecordMetadata().offset());

        } catch (Exception e) {
            log.error("Error publishing library event synchronously with id: {}", libraryEvent.getLibraryEventId(), e);
            throw new Exception("Failed to publish library event to Kafka synchronously", e);
        }
    }
}