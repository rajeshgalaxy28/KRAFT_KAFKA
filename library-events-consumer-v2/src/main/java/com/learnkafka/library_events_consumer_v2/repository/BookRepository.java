package com.learnkafka.library_events_consumer_v2.repository;

import com.learnkafka.library_events_consumer_v2.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository for direct Book lookups. Useful for verifying a book exists
 * without loading the parent LibraryEvent aggregate.
 */
public interface BookRepository extends JpaRepository<Book, Integer> {
}
