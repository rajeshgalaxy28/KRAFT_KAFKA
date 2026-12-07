package com.learnkafka.library_events_consumer_v2.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "book")
@Schema(
        name = "Book",
        description = "Represents book information included in a library event"
)
public class Book {
    
    @Id
    @NotNull(message = "bookId cannot be null")
    @Schema(
            description = "Unique identifier for the book",
            example = "123",
            required = true
    )
    private Integer bookId;

    @NotBlank(message = "bookName cannot be blank")
    @Column(name = "book_name", nullable = false)
    @Schema(
            description = "Title of the book",
            example = "Clean Code",
            required = true
    )
    private String bookName;

    @NotBlank(message = "bookAuthor cannot be blank")
    @Column(name = "book_author", nullable = false)
    @Schema(
            description = "Author name of the book",
            example = "Robert C. Martin",
            required = true
    )
    private String bookAuthor;

    @OneToOne
    @JoinColumn(name = "library_event_id")
    private LibraryEvent libraryEvent;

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
