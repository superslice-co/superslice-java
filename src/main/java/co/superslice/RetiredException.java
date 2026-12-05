package co.superslice;

import co.superslice.types.FieldError;
import java.util.List;

/** HTTP 410: the slicer version named, or every version the organisation picked, has retired. Pick a newer version. */
public class RetiredException extends SupersliceException {
    public RetiredException(String message, int status, String code, String title,
            List<FieldError> errors, Double retryAfter, String body, Throwable cause) {
        super(message, status, code, title, errors, retryAfter, body, cause);
    }
}
