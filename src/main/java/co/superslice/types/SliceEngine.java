package co.superslice.types;

/** Response object. Unknown fields from the API are ignored. */
public class SliceEngine {
    private String release;
    private String slicer;
    private String version;
    private String profiles;

    public String getRelease() { return release; }
    public String getSlicer() { return slicer; }
    public String getVersion() { return version; }
    public String getProfiles() { return profiles; }
}
