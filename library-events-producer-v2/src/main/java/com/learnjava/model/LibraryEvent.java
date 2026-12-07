package com.learnjava.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(
        name = "LibraryEvent",
        description = "Represents a library event (CREATE/ADD or UPDATE) with associated book details"
)
public class LibraryEvent {
    
    @Schema(
            description = "Unique identifier for the library event. Auto-generated if not provided during creation.",
            example = "1001",
            nullable = true
    )
    private Integer libraryEventId;

    @NotNull(message = "libraryEventType cannot be null")
    @Schema(
            description = "Type of library event: ADD for creating new events, UPDATE for modifying existing ones",
            example = "ADD",
            allowableValues = {"ADD", "UPDATE"}
    )
    private LibraryEventType libraryEventType;

    @NotNull(message = "book cannot be null")
    @Valid
    @Schema(description = "Book information associated with the library event")
    private Book book;
}
