package co.superslice.types;

import java.util.Map;
import java.util.List;

/** Response object. Unknown fields from the API are ignored. */
public class Preset {
    private String id;
    private String slicer;
    private String kind;
    private String name;
    private String base;
    private Map<String, Object> settings;
    private String status;
    private List<PresetRelease> releases;
    private List<String> usedInPricing;
    private String createdAt;

    public String getId() { return id; }
    public String getSlicer() { return slicer; }
    public String getKind() { return kind; }
    public String getName() { return name; }
    public String getBase() { return base; }
    public Map<String, Object> getSettings() { return settings; }
    public String getStatus() { return status; }
    public List<PresetRelease> getReleases() { return releases; }
    public List<String> getUsedInPricing() { return usedInPricing; }
    public String getCreatedAt() { return createdAt; }
}
