package co.superslice;

import co.superslice.types.FieldError;
import java.util.List;

/** Base class for every error this library throws. */
public class SupersliceException extends RuntimeException {
    private final int status;
    private final String code;
    private final String title;
    private final List<FieldError> errors;
    private final Double retryAfter;
    private final String body;

    public SupersliceException(String message) {
        this(message, 0, null, null, null, null, null, null);
    }

    public SupersliceException(String message, Throwable cause) {
        this(message, 0, null, null, null, null, null, cause);
    }

    public SupersliceException(String message, int status, String code, String title,
                               List<FieldError> errors, Double retryAfter, String body, Throwable cause) {
        super(message, cause);
        this.status = status;
        this.code = code;
        this.title = title;
        this.errors = errors;
        this.retryAfter = retryAfter;
        this.body = body;
    }

    /** HTTP status, or 0 for transport errors. */
    public int getStatus() { return status; }
    /** The stable error code, such as {@code not_found}. */
    public String getCode() { return code; }
    public String getTitle() { return title; }
    /** Field-level validation errors, or null. */
    public List<FieldError> getErrors() { return errors; }
    /** Seconds from the Retry-After header, or null. */
    public Double getRetryAfter() { return retryAfter; }
    /** The raw response body. */
    public String getBody() { return body; }
}
