package co.superslice.types;

/** Response object. Unknown fields from the API are ignored. */
public class PresetRelease {
    private String engineRelease;
    private String status;
    private ErrorInfo error;
    private String validatedAt;

    public String getEngineRelease() { return engineRelease; }
    public String getStatus() { return status; }
    public ErrorInfo getError() { return error; }
    public String getValidatedAt() { return validatedAt; }
}
