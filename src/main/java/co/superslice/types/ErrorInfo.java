package co.superslice.types;

/** Response object. Unknown fields from the API are ignored. */
public class ErrorInfo {
    private String code;
    private String message;

    public String getCode() { return code; }
    public String getMessage() { return message; }
}
