-- V1__init_schema.sql
-- Schema derived from LibraryEventDto and nested BookDto

-- Create library_event table
CREATE TABLE IF NOT EXISTS library_event (
    library_event_id SERIAL PRIMARY KEY,
    event_type       VARCHAR(255) NOT NULL
);

-- Create book table. Enforce one-to-one relationship by making library_event_id UNIQUE
-- and cascade deletes from library_event to book.
CREATE TABLE IF NOT EXISTS book (
    book_id          INTEGER      PRIMARY KEY,
    book_name        VARCHAR(255) NOT NULL,
    book_author      VARCHAR(255) NOT NULL,
    library_event_id INTEGER,
    CONSTRAINT fk_book_library_event
        FOREIGN KEY (library_event_id)
        REFERENCES library_event (library_event_id)
        ON DELETE CASCADE,
    CONSTRAINT uq_book_library_event UNIQUE (library_event_id)
);

-- Optional comments mapping SQL columns to Java fields/annotations (Postgres supports COMMENT)
COMMENT ON TABLE library_event IS 'Library event table for LibraryEvent entity';
COMMENT ON COLUMN library_event.library_event_id IS 'libraryEventId -> @Id @GeneratedValue(strategy = IDENTITY)';
COMMENT ON COLUMN library_event.event_type IS 'libraryEventType -> @Enumerated(EnumType.STRING) @NotNull';

COMMENT ON TABLE book IS 'Book table for Book entity';
COMMENT ON COLUMN book.book_id IS 'bookId -> @Id (client-assigned)';
COMMENT ON COLUMN book.book_name IS 'bookName -> @NotBlank';
COMMENT ON COLUMN book.book_author IS 'bookAuthor -> @NotBlank';
COMMENT ON COLUMN book.library_event_id IS 'libraryEvent -> @OneToOne @JoinColumn(name = "library_event_id")';
