package co.superslice.types;

/** Response object. Unknown fields from the API are ignored. */
public class Engine {
    private String id;
    private String slicer;
    private String version;
    private String profiles;
    private String status;
    private EngineSupports supports;
    private String releasedAt;
    private String retiresAt;

    public String getId() { return id; }
    public String getSlicer() { return slicer; }
    public String getVersion() { return version; }
    public String getProfiles() { return profiles; }
    public String getStatus() { return status; }
    public EngineSupports getSupports() { return supports; }
    public String getReleasedAt() { return releasedAt; }
    public String getRetiresAt() { return retiresAt; }
}
