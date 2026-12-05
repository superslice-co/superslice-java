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
    private String appReleasedAt;
    private String retiresAt;
    private String notes;

    public String getId() { return id; }
    public String getSlicer() { return slicer; }
    public String getVersion() { return version; }
    public String getProfiles() { return profiles; }
    /** "active", "deprecated" or "retired". */
    public String getStatus() { return status; }
    public EngineSupports getSupports() { return supports; }
    public String getReleasedAt() { return releasedAt; }
    /** When this app version came out. Releases sort by it, newest first. */
    public String getAppReleasedAt() { return appReleasedAt; }
    public String getRetiresAt() { return retiresAt; }
    /** The vendor's change notes for this release. */
    public String getNotes() { return notes; }
}
