package com.library.api.exception;

import org.springframework.http.HttpStatus;

/**
 * Custom exception for library business-rule violations.
 * Carries an HTTP status so the global handler can respond correctly.
 */
public class LibraryException extends RuntimeException {

    private final HttpStatus status;

    public LibraryException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    /** Convenience factory — 409 Conflict (most common rule violation). */
    public static LibraryException conflict(String message) {
        return new LibraryException(message, HttpStatus.CONFLICT);
    }

    /** Convenience factory — 404 Not Found. */
    public static LibraryException notFound(String message) {
        return new LibraryException(message, HttpStatus.NOT_FOUND);
    }

    /** Convenience factory — 400 Bad Request. */
    public static LibraryException badRequest(String message) {
        return new LibraryException(message, HttpStatus.BAD_REQUEST);
    }

    public HttpStatus getStatus() {
        return status;
    }
}
