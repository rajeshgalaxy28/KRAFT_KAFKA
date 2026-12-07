package com.learnkafka.library_events_consumer_v2.model;

/**
 * Enum representing the type of library event.
 * - ADD: Used for POST requests to create new library events
 * - UPDATE: Used for PUT requests to update existing library events
 */
public enum LibraryEventType {
    /**
     * CREATE/ADD event type - used when publishing new library events via POST
     */
    ADD,
    
    /**
     * UPDATE event type - used when updating existing library events via PUT
     */
    UPDATE
}
