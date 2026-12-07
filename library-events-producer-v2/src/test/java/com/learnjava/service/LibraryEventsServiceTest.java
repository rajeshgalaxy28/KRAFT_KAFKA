package com.learnjava.service;

import com.learnjava.model.Book;
import com.learnjava.model.LibraryEvent;
import com.learnjava.model.LibraryEventType;
import com.learnjava.producer.LibraryEventProducer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("LibraryEventsService Unit Tests")
class LibraryEventsServiceTest {

    @Mock
    private LibraryEventProducer producer;

    @InjectMocks
    private LibraryEventsService service;

    private LibraryEvent testEvent;
    private Book testBook;

    @BeforeEach
    void setUp() {
        testBook = new Book(123, "Clean Code", "Robert C. Martin");
        testEvent = new LibraryEvent(null, LibraryEventType.ADD, testBook);
    }

    @Test
    @DisplayName("Should create library event with generated ID")
    void testCreateLibraryEventWithGeneratedId() throws Exception {
        // Act
        LibraryEvent result = service.createLibraryEvent(testEvent);

        // Assert
        assertNotNull(result.getLibraryEventId());
        assertTrue(result.getLibraryEventId() > 1000);
        assertEquals(LibraryEventType.ADD, result.getLibraryEventType());
        // createLibraryEvent uses the asynchronous send in the service implementation
        verify(producer, times(1)).sendLibraryEvent(result);
    }

    @Test
    @DisplayName("Should reject POST with UPDATE event type")
    void testCreateLibraryEventWithUpdateType() throws Exception {
        // Arrange
        testEvent.setLibraryEventType(LibraryEventType.UPDATE);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> service.createLibraryEvent(testEvent));
        verify(producer, never()).sendLibraryEvent(any());
    }

    @Test
    @DisplayName("Should update library event with valid ID")
    void testUpdateLibraryEventWithValidId() throws Exception {
        // Arrange
        testEvent.setLibraryEventId(1001);
        testEvent.setLibraryEventType(LibraryEventType.UPDATE);

        // Act
        LibraryEvent result = service.updateLibraryEvent(testEvent);

        // Assert
        assertEquals(1001, result.getLibraryEventId());
        assertEquals(LibraryEventType.UPDATE, result.getLibraryEventType());
        verify(producer, times(1)).sendLibraryEvent(result);
    }

    @Test
    @DisplayName("Should reject UPDATE without libraryEventId")
    void testUpdateLibraryEventWithoutId() throws Exception {
        // Arrange
        testEvent.setLibraryEventType(LibraryEventType.UPDATE);
        testEvent.setLibraryEventId(null);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> service.updateLibraryEvent(testEvent));
        verify(producer, never()).sendLibraryEvent(any());
    }

    @Test
    @DisplayName("Should reject PUT with ADD event type")
    void testUpdateLibraryEventWithAddType() throws Exception {
        // Arrange
        testEvent.setLibraryEventId(1001);
        testEvent.setLibraryEventType(LibraryEventType.ADD);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> service.updateLibraryEvent(testEvent));
        verify(producer, never()).sendLibraryEvent(any());
    }
}
