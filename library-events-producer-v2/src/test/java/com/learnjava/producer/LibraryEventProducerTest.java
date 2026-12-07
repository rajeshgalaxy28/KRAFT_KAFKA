package com.learnjava.producer;

import com.learnjava.model.Book;
import com.learnjava.model.LibraryEvent;
import com.learnjava.model.LibraryEventType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("LibraryEventProducer Unit Tests")
class LibraryEventProducerTest {

    @Mock
    private KafkaTemplate<String, LibraryEvent> kafkaTemplate;

    @InjectMocks
    private LibraryEventProducer producer;

    private LibraryEvent testEvent;

    @BeforeEach
    void setUp() throws Exception {
        Book testBook = new Book(123, "Clean Code", "Robert C. Martin");
        testEvent = new LibraryEvent(1001, LibraryEventType.ADD, testBook);
        // Ensure the producer has a topic configured for ProducerRecord creation
        java.lang.reflect.Field topicField = producer.getClass().getDeclaredField("libraryEventsTopic");
        topicField.setAccessible(true);
        topicField.set(producer, "library-events");
    }

    @Test
    @DisplayName("Should send library event to Kafka")
    void testSendLibraryEvent() throws Exception {
        // Arrange
        SendResult<String, LibraryEvent> mockSendResult = mock(SendResult.class);
        CompletableFuture<SendResult<String, LibraryEvent>> mockFuture = CompletableFuture.completedFuture(mockSendResult);
        when(kafkaTemplate.send(any(org.apache.kafka.clients.producer.ProducerRecord.class))).thenReturn(mockFuture);

        // Act
        producer.sendLibraryEvent(testEvent);

        // Assert
        verify(kafkaTemplate, times(1)).send(any(org.apache.kafka.clients.producer.ProducerRecord.class));
    }

    @Test
    @DisplayName("Should use libraryEventId as key")
    void testSendLibraryEventWithKey() throws Exception {
        // Arrange
        SendResult<String, LibraryEvent> mockSendResult = mock(SendResult.class);
        CompletableFuture<SendResult<String, LibraryEvent>> mockFuture = CompletableFuture.completedFuture(mockSendResult);
        when(kafkaTemplate.send(any(org.apache.kafka.clients.producer.ProducerRecord.class))).thenReturn(mockFuture);

        // Act
        producer.sendLibraryEvent(testEvent);

        // Assert
        verify(kafkaTemplate, times(1)).send(argThat((org.apache.kafka.clients.producer.ProducerRecord<String, LibraryEvent> record) ->
                record.key() != null && record.key().equals("1001")
        ));
    }

    @Test
    @DisplayName("Should throw exception when producer fails")
    void testSendLibraryEventThrowsException() {
        // Arrange - make kafkaTemplate.send() throw an exception directly
        doThrow(new RuntimeException("Kafka unavailable"))
                .when(kafkaTemplate).send(any(org.apache.kafka.clients.producer.ProducerRecord.class));

        // Act & Assert
        assertThrows(Exception.class, () -> producer.sendLibraryEvent(testEvent));
    }

    @Test
    @DisplayName("Should handle null libraryEventId")
    void testSendLibraryEventWithNullId() throws Exception {
        // Arrange
        testEvent.setLibraryEventId(null);
        SendResult<String, LibraryEvent> mockSendResult = mock(SendResult.class);
        CompletableFuture<SendResult<String, LibraryEvent>> mockFuture = CompletableFuture.completedFuture(mockSendResult);
        when(kafkaTemplate.send(any(org.apache.kafka.clients.producer.ProducerRecord.class))).thenReturn(mockFuture);

        // Act
        producer.sendLibraryEvent(testEvent);

        // Assert
        verify(kafkaTemplate, times(1)).send(argThat((org.apache.kafka.clients.producer.ProducerRecord<String, LibraryEvent> record) ->
                record.key() == null
        ));
    }
}
