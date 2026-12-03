package co.superslice;

/** A request, or {@code slices().wait(...)}, ran out of time. */
public class SupersliceTimeoutException extends SupersliceException {
    public SupersliceTimeoutException(String message, Throwable cause) { super(message, cause); }
}
