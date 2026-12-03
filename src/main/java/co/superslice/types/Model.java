package co.superslice.types;

/** Response object. Unknown fields from the API are ignored. */
public class Model {
    private String id;
    private String status;
    private String filename;
    private String format;
    private Long bytes;
    private String sha256;
    private String sourceUrl;
    private ErrorInfo error;
    private String createdAt;
    private String expiresAt;

    public String getId() { return id; }
    public String getStatus() { return status; }
    public String getFilename() { return filename; }
    public String getFormat() { return format; }
    public Long getBytes() { return bytes; }
    public String getSha256() { return sha256; }
    public String getSourceUrl() { return sourceUrl; }
    public ErrorInfo getError() { return error; }
    public String getCreatedAt() { return createdAt; }
    public String getExpiresAt() { return expiresAt; }
}
