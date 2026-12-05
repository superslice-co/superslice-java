package co.superslice.types;

import java.util.List;

/** Response object. Unknown fields from the API are ignored. */
public class Slicer {
    private String slicer;
    private String mode;
    private List<String> engineReleases;
    private String defaultEngineRelease;
    private List<SlicerVersion> versions;

    public String getSlicer() { return slicer; }
    public String getMode() { return mode; }
    public List<String> getEngineReleases() { return engineReleases; }
    public String getDefaultEngineRelease() { return defaultEngineRelease; }
    /** Pick mode: the app versions chosen and how each tracks presets. */
    public List<SlicerVersion> getVersions() { return versions; }
}
