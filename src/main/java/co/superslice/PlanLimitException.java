package co.superslice;

import co.superslice.types.FieldError;
import java.util.List;

/** HTTP 402: a slice or plan limit was reached. */
public class PlanLimitException extends SupersliceException {
    public PlanLimitException(String message, int status, String code, String title,
            List<FieldError> errors, Double retryAfter, String body, Throwable cause) {
        super(message, status, code, title, errors, retryAfter, body, cause);
    }
}
