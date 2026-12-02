package dev.varsha.quote.common;

import org.springframework.http.HttpStatus;

/**
 * A business error that maps to one HTTP status and problem title.
 * New errors extend this class, so the exception handler does not need to change.
 */
public abstract class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final String title;

    protected ApiException(HttpStatus status, String title, String detail) {
        super(detail);
        this.status = status;
        this.title = title;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getTitle() {
        return title;
    }
}
