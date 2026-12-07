package co.superslice.types;

/** Response object. Unknown fields from the API are ignored. */
public class PricingVariation {
    private String kind;
    private String slicer;
    private String amount;
    private String preset;
    private String presetId;
    private String presetStatus;
    private String key;
    private String value;

    public String getKind() { return kind; }
    public String getSlicer() { return slicer; }
    public String getAmount() { return amount; }
    public String getPreset() { return preset; }
    public String getPresetId() { return presetId; }
    public String getPresetStatus() { return presetStatus; }
    /** Setting variations: the setting. Metadata variations: the metadata key. Null otherwise. */
    public String getKey() { return key; }
    /** Supports variations: "on" or "off". Setting and metadata variations: the value that matches. Null otherwise. */
    public String getValue() { return value; }
}
