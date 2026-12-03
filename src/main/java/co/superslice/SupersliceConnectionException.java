package co.superslice;

/** The request never got a response (DNS, TLS, refused connection). */
public class SupersliceConnectionException extends SupersliceException {
    public SupersliceConnectionException(String message, Throwable cause) { super(message, cause); }
}
