package com.learnjava.controller;

import com.learnjava.model.LibraryEvent;
import com.learnjava.service.LibraryEventsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/v1/library-events")
@Slf4j
@Tag(name = "Library Events", description = "APIs for managing library events - CREATE/UPDATE operations")
public class LibraryEventsController {

    @Autowired
    private LibraryEventsService service;

    @PostMapping
    @Operation(
            summary = "Create a new library event",
            description = "Creates a new library event with type ADD and publishes it to Kafka. " +
                    "The event ID is auto-generated if not provided.",
            tags = {"Create"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Library event created successfully",
                    content = @Content(schema = @Schema(implementation = LibraryEvent.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request body - validation failed",
                    content = @Content(schema = @Schema(example = "{\"error\": \"bookName cannot be blank\"}"))),
            @ApiResponse(responseCode = "500", description = "Internal server error during event creation",
                    content = @Content(schema = @Schema(example = "{\"error\": \"Failed to create library event\"}")))
    })
    public ResponseEntity<Object> createLibraryEvent(
            @Valid @RequestBody LibraryEvent event,
            BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            bindingResult.getFieldErrors().forEach(error ->
                    errors.put(error.getField(), error.getDefaultMessage())
            );
            log.warn("Validation errors: {}", errors);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);
        }

        // Log after validation succeeded so we don't log invalid payloads as created/updated
        log.info("Creating library event: {}", event);

        try {
            LibraryEvent createdEvent = service.createLibraryEvent(event);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdEvent);
        } catch (IllegalArgumentException e) {
            log.warn("Validation error creating library event: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Error creating library event", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to create library event"));
        }
    }

    @PutMapping
    @Operation(
            summary = "Update an existing library event",
            description = "Updates an existing library event with type UPDATE and publishes it to Kafka. " +
                    "The libraryEventId is required for UPDATE operations.",
            tags = {"Update"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Library event updated successfully",
                    content = @Content(schema = @Schema(implementation = LibraryEvent.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request body - validation failed or missing event ID",
                    content = @Content(schema = @Schema(example = "{\"error\": \"libraryEventId is required for UPDATE\"}"))),
            @ApiResponse(responseCode = "500", description = "Internal server error during event update",
                    content = @Content(schema = @Schema(example = "{\"error\": \"Failed to update library event\"}")))
    })
    public ResponseEntity<Object> updateLibraryEvent(
            @Valid @RequestBody LibraryEvent event,
            BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            bindingResult.getFieldErrors().forEach(error ->
                    errors.put(error.getField(), error.getDefaultMessage())
            );
            log.warn("Validation errors: {}", errors);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);
        }
        // Log after validation succeeded so we don't log invalid payloads as created/updated
        log.info("Updating library event: {}", event);

        try {
            LibraryEvent updatedEvent = service.updateLibraryEvent(event);
            return ResponseEntity.ok(updatedEvent);
        } catch (IllegalArgumentException e) {
            log.warn("Validation error updating library event: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Error updating library event", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to update library event"));
        }
    }
}
