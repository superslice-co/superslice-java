package co.superslice.types;

/** Response object. Unknown fields from the API are ignored. */
public class SliceModel {
    private String id;
    private String filename;
    private Long bytes;

    public String getId() { return id; }
    public String getFilename() { return filename; }
    public Long getBytes() { return bytes; }
}
