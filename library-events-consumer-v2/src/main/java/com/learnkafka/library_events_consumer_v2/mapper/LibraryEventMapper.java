package com.learnkafka.library_events_consumer_v2.mapper;

import org.springframework.stereotype.Component;

import com.learnkafka.library_events_consumer_v2.dto.LibraryEventDto;
import com.learnkafka.library_events_consumer_v2.dto.BookDto;
import com.learnkafka.library_events_consumer_v2.model.Book;
import com.learnkafka.library_events_consumer_v2.model.LibraryEvent;

/**
 * Simple mapper between LibraryEventDto and LibraryEvent entity.
 */
@Component
public class LibraryEventMapper {

    public LibraryEvent toEntity(LibraryEventDto dto) {
        if (dto == null) return null;

        LibraryEvent entity = new LibraryEvent();
        entity.setLibraryEventId(dto.getLibraryEventId());
        entity.setLibraryEventType(dto.getLibraryEventType());

        BookDto bookDto = dto.getBook();
        if (bookDto != null) {
            Book book = new Book();
            book.setBookId(bookDto.getBookId());
            book.setBookName(bookDto.getBookName());
            book.setBookAuthor(bookDto.getBookAuthor());
            // set bidirectional relationship
            book.setLibraryEvent(entity);
            entity.setBook(book);
        }

        return entity;
    }

    /**
     * Apply updates from DTO onto an existing entity instance.
     * This mutates the provided existing entity and does not return a new instance.
     */
    public void updateEntity(LibraryEventDto dto, LibraryEvent existing) {

        existing.setLibraryEventType(dto.getLibraryEventType());

        BookDto bookDto = dto.getBook();

        if (bookDto != null) {

            Book existingBook = existing.getBook();

            if (existingBook == null) {
                existingBook = new Book();
                existingBook.setBookId(bookDto.getBookId());
                existingBook.setLibraryEvent(existing);
                existing.setBook(existingBook);
            }

            existingBook.setBookName(bookDto.getBookName());
            existingBook.setBookAuthor(bookDto.getBookAuthor());
        }
    }
}
