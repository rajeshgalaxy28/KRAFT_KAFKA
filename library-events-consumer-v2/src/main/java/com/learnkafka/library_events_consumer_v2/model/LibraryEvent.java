package com.learnkafka.library_events_consumer_v2.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "library_event")
@Schema(
        name = "LibraryEvent",
        description = "Represents a library event (CREATE/ADD or UPDATE) with associated book details"
)
public class LibraryEvent {

    @Id
    // @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(
            description = "Unique identifier for the library event. Auto-generated if not provided during creation.",
            example = "1001",
            nullable = true
    )
    private Integer libraryEventId;

    @NotNull(message = "libraryEventType cannot be null")
    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false)
    @Schema(
            description = "Type of library event: ADD for creating new events, UPDATE for modifying existing ones",
            example = "ADD",
            allowableValues = {"ADD", "UPDATE"}
    )
    private LibraryEventType libraryEventType;

    @NotNull(message = "book cannot be null")
    @Valid
    @OneToOne(mappedBy = "libraryEvent", cascade = CascadeType.ALL)
    @Schema(description = "Book information associated with the library event")
    private Book book;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
