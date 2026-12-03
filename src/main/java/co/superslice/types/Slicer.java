package co.superslice.types;

import java.util.List;

/** Response object. Unknown fields from the API are ignored. */
public class Slicer {
    private String slicer;
    private String mode;
    private List<String> engineReleases;
    private String defaultEngineRelease;

    public String getSlicer() { return slicer; }
    public String getMode() { return mode; }
    public List<String> getEngineReleases() { return engineReleases; }
    public String getDefaultEngineRelease() { return defaultEngineRelease; }
}
