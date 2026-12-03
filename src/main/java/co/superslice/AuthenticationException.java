package co.superslice;

import co.superslice.types.FieldError;
import java.util.List;

/** HTTP 401: the API key is missing, wrong, revoked or expired. */
public class AuthenticationException extends SupersliceException {
    public AuthenticationException(String message, int status, String code, String title,
            List<FieldError> errors, Double retryAfter, String body, Throwable cause) {
        super(message, status, code, title, errors, retryAfter, body, cause);
    }
}
