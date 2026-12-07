package com.learnjava.service;

import com.learnjava.model.LibraryEvent;
import com.learnjava.model.LibraryEventType;
import com.learnjava.producer.LibraryEventProducer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicInteger;

@Service
@Slf4j
public class LibraryEventsService {

    @Autowired
    private LibraryEventProducer producer;

    private static final AtomicInteger idGenerator = new AtomicInteger(1000);

    public LibraryEvent createLibraryEvent(LibraryEvent event) throws Exception {
        // Validate event type for POST
        if (event.getLibraryEventType() != LibraryEventType.ADD) {
            throw new IllegalArgumentException("POST requires libraryEventType=ADD");
        }

        // Generate ID if not provided
        if (event.getLibraryEventId() == null) {
            event.setLibraryEventId(idGenerator.incrementAndGet());
        }

        // Publish to Kafka
        producer.sendLibraryEvent(event);
        // producer.sendLibraryEventAsync(event);
        log.info("Created library event with id: {}", event.getLibraryEventId());
        return event;
    }

    public LibraryEvent updateLibraryEvent(LibraryEvent event) throws Exception {
        // Validate event type for PUT
        if (event.getLibraryEventType() != LibraryEventType.UPDATE) {
            throw new IllegalArgumentException("PUT requires libraryEventType=UPDATE");
        }

        // Validate libraryEventId is present for UPDATE
        if (event.getLibraryEventId() == null) {
            throw new IllegalArgumentException("libraryEventId is required for UPDATE");
        }

        // Publish to Kafka
        producer.sendLibraryEvent(event);
        // producer.sendLibraryEventAsync(event);
        log.info("Updated library event with id: {}", event.getLibraryEventId());
        return event;
    }
}
