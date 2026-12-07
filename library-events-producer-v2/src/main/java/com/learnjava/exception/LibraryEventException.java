package com.learnjava.exception;

public class LibraryEventException extends Exception {
    public LibraryEventException(String message) {
        super(message);
    }

    public LibraryEventException(String message, Throwable cause) {
        super(message, cause);
    }
}
