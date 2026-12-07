package com.learnkafka.library_events_consumer_v2.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(
        name = "BookDto",
        description = "DTO representing book information included in a library event"
)
public class BookDto {

    @NotNull(message = "bookId cannot be null")
    @Schema(description = "Unique identifier for the book", example = "123", required = true)
    private Integer bookId;

    @NotBlank(message = "bookName cannot be blank")
    @Schema(description = "Title of the book", example = "Clean Code", required = true)
    private String bookName;

    @NotBlank(message = "bookAuthor cannot be blank")
    @Schema(description = "Author name of the book", example = "Robert C. Martin", required = true)
    private String bookAuthor;
}
