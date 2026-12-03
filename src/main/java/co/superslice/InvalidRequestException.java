package co.superslice;

import co.superslice.types.FieldError;
import java.util.List;

/** HTTP 400 or 413 (or another 4xx the API adds later). */
public class InvalidRequestException extends SupersliceException {
    public InvalidRequestException(String message, int status, String code, String title,
            List<FieldError> errors, Double retryAfter, String body, Throwable cause) {
        super(message, status, code, title, errors, retryAfter, body, cause);
    }
}
