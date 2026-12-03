package co.superslice;

import co.superslice.types.FieldError;
import java.util.List;

/** HTTP 403: the key lacks the scope. */
public class PermissionException extends SupersliceException {
    public PermissionException(String message, int status, String code, String title,
            List<FieldError> errors, Double retryAfter, String body, Throwable cause) {
        super(message, status, code, title, errors, retryAfter, body, cause);
    }
}
