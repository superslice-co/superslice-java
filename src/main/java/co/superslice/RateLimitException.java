package co.superslice;

import co.superslice.types.FieldError;
import java.util.List;

/** HTTP 429. See getRetryAfter(). */
public class RateLimitException extends SupersliceException {
    public RateLimitException(String message, int status, String code, String title,
            List<FieldError> errors, Double retryAfter, String body, Throwable cause) {
        super(message, status, code, title, errors, retryAfter, body, cause);
    }
}
