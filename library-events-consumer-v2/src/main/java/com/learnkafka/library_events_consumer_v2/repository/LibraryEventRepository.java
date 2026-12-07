package com.learnkafka.library_events_consumer_v2.repository;

import com.learnkafka.library_events_consumer_v2.model.LibraryEvent;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository for LibraryEvent aggregate root.
 * Provides CRUD operations (save, findById, findAll, deleteById) out of the box.
 */
public interface LibraryEventRepository extends JpaRepository<LibraryEvent, Integer> {
}
