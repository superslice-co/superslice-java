package co.superslice.types;

/** Response object. Unknown fields from the API are ignored. */
public class FieldError {
    private String path;
    private String message;

    public String getPath() { return path; }
    public String getMessage() { return message; }
}
