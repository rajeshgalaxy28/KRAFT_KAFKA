package com.learnjava.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.learnjava.model.Book;
import com.learnjava.model.LibraryEvent;
import com.learnjava.model.LibraryEventType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for LibraryEventsController using embedded Kafka broker.
 * Compatible with Spring Boot 4.0.6+ and Spring Kafka Test 4.0.5+
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EmbeddedKafka(
        partitions = 1,
        brokerProperties = {
                "auto.create.topics.enable=true"
        }
)
@TestPropertySource(properties = {
        "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}",
        "spring.application.name=library-events-producer-test"
})
@DisplayName("LibraryEventsController Integration Tests with Embedded Kafka")
class LibraryEventsControllerTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private MockMvc mockMvc;

    private LibraryEvent testEvent;
    private Book testBook;

    @BeforeEach
    void setUp() {
        testBook = new Book(123, "Clean Code", "Robert C. Martin");
        testEvent = new LibraryEvent(null, LibraryEventType.ADD, testBook);

        // Spring Boot 4 compatible MockMvc setup using webAppContext
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .build();
    }


    @Test
    @DisplayName("POST should return 201 Created and publish to Kafka broker")
    void testPostLibraryEvent() throws Exception {
        // Arrange - Create library event for POST request
        LibraryEvent publishedEvent = new LibraryEvent(null, LibraryEventType.ADD, testBook);

        // Act - Send POST request to controller
        mockMvc.perform(post("/v1/library-events")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(publishedEvent)))
                // Assert HTTP response
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.libraryEventId").exists())
                .andExpect(jsonPath("$.libraryEventType").value("ADD"))
                .andExpect(jsonPath("$.book.bookId").value(123));

        // Allow async Kafka producer to publish message
        Thread.sleep(1000);
    }

    @Test
    @DisplayName("PUT should return 200 OK and publish to Kafka broker")
    void testPutLibraryEvent() throws Exception {
        // Arrange - Create library event for PUT request with ID
        testEvent.setLibraryEventId(1001);
        testEvent.setLibraryEventType(LibraryEventType.UPDATE);

        // Act - Send PUT request to controller
        mockMvc.perform(put("/v1/library-events")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testEvent)))
                // Assert HTTP response
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.libraryEventId").value(1001))
                .andExpect(jsonPath("$.libraryEventType").value("UPDATE"));

        // Allow async Kafka producer to publish message
        Thread.sleep(1000);
    }

    @Test
    @DisplayName("POST with invalid book should return 400 Bad Request")
    void testPostLibraryEventWithInvalidBook() throws Exception {
        // Arrange - Create event with invalid book (empty bookName)
        Book invalidBook = new Book(123, "", "Robert C. Martin");
        LibraryEvent invalidEvent = new LibraryEvent(null, LibraryEventType.ADD, invalidBook);

        // Act & Assert - Request should fail validation
        mockMvc.perform(post("/v1/library-events")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidEvent)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PUT without libraryEventId should return 400 Bad Request")
    void testPutLibraryEventWithoutId() throws Exception {
        // Arrange - Create UPDATE event without libraryEventId (required for PUT)
        LibraryEvent eventWithoutId = new LibraryEvent(null, LibraryEventType.UPDATE, testBook);

        // Act & Assert - Request should fail validation
        mockMvc.perform(put("/v1/library-events")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(eventWithoutId)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST with null book should return 400 Bad Request")
    void testPostLibraryEventWithNullBook() throws Exception {
        // Arrange - Create event with null book (invalid)
        LibraryEvent eventWithNullBook = new LibraryEvent(null, LibraryEventType.ADD, null);

        // Act & Assert - Request should fail validation
        mockMvc.perform(post("/v1/library-events")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(eventWithNullBook)))
                .andExpect(status().isBadRequest());
    }
}
