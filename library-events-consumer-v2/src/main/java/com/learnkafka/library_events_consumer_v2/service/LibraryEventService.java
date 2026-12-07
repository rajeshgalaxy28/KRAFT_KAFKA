package com.learnkafka.library_events_consumer_v2.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.learnkafka.library_events_consumer_v2.dto.LibraryEventDto;
import com.learnkafka.library_events_consumer_v2.mapper.LibraryEventMapper;
import com.learnkafka.library_events_consumer_v2.model.LibraryEvent;
import com.learnkafka.library_events_consumer_v2.repository.LibraryEventRepository;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.util.Set;

@Service
public class LibraryEventService {

    private static final Logger log = LoggerFactory.getLogger(LibraryEventService.class);

    private final ObjectMapper objectMapper;
    private final Validator validator;
    private final LibraryEventRepository libraryEventRepository;
    private final LibraryEventMapper libraryEventMapper;

    public LibraryEventService(ObjectMapper objectMapper,
                               Validator validator,
                               LibraryEventRepository libraryEventRepository,
                               LibraryEventMapper libraryEventMapper) {
        this.objectMapper = objectMapper;
        this.validator = validator;
        this.libraryEventRepository = libraryEventRepository;
        this.libraryEventMapper = libraryEventMapper;
    }

    public void processEvent(LibraryEventDto libraryEvent) {
        if (libraryEvent == null) {
            log.warn("Received null ConsumerRecord in service");
            return;
        }

        String value = libraryEvent.toString();
        try {
            // Validate DTO structure
            Set<ConstraintViolation<LibraryEventDto>> violations = validator.validate(libraryEvent);
            if (!violations.isEmpty()) {
                log.error("Validation failed for deserialized LibraryEventDto: {}", violations);
                return;
            }

            log.info("Processed LibraryEventDto: {}", libraryEvent);

            // Branch by event type
            switch (libraryEvent.getLibraryEventType()) {
                case ADD -> {
                    // book must be present for ADD
                    if (libraryEvent.getBook() == null) {
                        throw new IllegalArgumentException("Book must be provided for ADD events");
                    }

                    // Map to new entity and persist
                    LibraryEvent toSave = libraryEventMapper.toEntity(libraryEvent);
                    libraryEventRepository.save(toSave);
                    log.info("Saved new LibraryEvent with id={}", toSave.getLibraryEventId());
                }
                case UPDATE -> {
                    Integer id = libraryEvent.getLibraryEventId();
                    if (id == null) {
                        throw new IllegalArgumentException("LibraryEventId must be provided for UPDATE events");
                    }
                    // book must be present for UPDATE
                    if (libraryEvent.getBook() == null) {
                        throw new IllegalArgumentException("Book must be provided for UPDATE events");
                    }

                    LibraryEvent existing = libraryEventRepository.findById(id)
                            .orElseThrow(() -> new IllegalArgumentException(
                                    "LibraryEvent with id=" + id + " not found for update"));

                    libraryEventMapper.updateEntity(libraryEvent, existing);
                    libraryEventRepository.save(existing);
                    log.info("Updated LibraryEvent id={}", existing.getLibraryEventId());
                }
                default -> log.warn("Unhandled LibraryEventType: {}", libraryEvent.getLibraryEventType());
            }
        } catch (Exception e) {
            log.error("Failed to process message value='{}'. Error: {}", value, e.getMessage(), e);
        }
    }
}
