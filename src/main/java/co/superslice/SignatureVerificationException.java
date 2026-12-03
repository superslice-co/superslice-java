package co.superslice;

/** A webhook signature did not match, or its timestamp is too old. */
public class SignatureVerificationException extends SupersliceException {
    public SignatureVerificationException(String message) { super(message); }
}
