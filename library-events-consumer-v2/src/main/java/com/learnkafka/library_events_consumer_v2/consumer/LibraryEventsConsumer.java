package com.learnkafka.library_events_consumer_v2.consumer;

import java.lang.System.Logger;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.hibernate.validator.internal.util.logging.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import org.springframework.kafka.support.KafkaHeaders;

import com.learnkafka.library_events_consumer_v2.dto.LibraryEventDto;
import com.learnkafka.library_events_consumer_v2.service.LibraryEventService;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class LibraryEventsConsumer {

    //private static final Logger log = LoggerFactory.getLogger(LibraryEventsConsumer.class);

    private final LibraryEventService libraryEventService;

    @Autowired
    public LibraryEventsConsumer(LibraryEventService libraryEventService) {
        this.libraryEventService = libraryEventService;
    }

    @KafkaListener(topics = "library-events", groupId = "library-events-listener-group")
    public void onMessage(ConsumerRecord<String, LibraryEventDto> consumerRecord,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {
    	
    	 try {

             LibraryEventDto libraryEvent = consumerRecord.value();
    	
             log.info("Received Library Event");
             log.info("Topic     : {}", topic);
             log.info("Partition : {}", partition);
             log.info("Offset    : {}", offset);
             log.info("Key       : {}", consumerRecord.key());
             log.info("Value     : {}", libraryEvent);
             
             consumerRecord.headers().forEach(header ->
             log.info(
                     "Header -> {} : {}",
                     header.key(),
                     new String(header.value()))
            		);

             libraryEventService.processEvent(libraryEvent);
             
    	 } catch (Exception ex) {

             log.error(
                     "Error processing message with key : {}",
                     consumerRecord.key(),
                     ex);

             throw ex;
         }
     //}

    	
    	
		/*
		 * if (consumerRecord == null) { log.warn("Received null ConsumerRecord");
		 * return; }
		 * 
		 * log.
		 * info("Consumed message — topic: {}, partition: {}, offset: {}, key: {}, value: {}"
		 * , consumerRecord.topic(), consumerRecord.partition(),
		 * consumerRecord.offset(), consumerRecord.key(), consumerRecord.value());
		 * 
		 * // Delegate to service for deserialization and validation
		 * libraryEventService.processEvent(consumerRecord);
		 */
    }
}
