package co.superslice.types;

/** Response object. Unknown fields from the API are ignored. */
public class SlicerVersion {
    private String appVersion;
    private String presets;
    private String engineRelease;

    public String getAppVersion() { return appVersion; }
    /** "latest", or the preset version this app version stays on. */
    public String getPresets() { return presets; }
    /** The release it resolves to now, or null if none is available. */
    public String getEngineRelease() { return engineRelease; }
}
