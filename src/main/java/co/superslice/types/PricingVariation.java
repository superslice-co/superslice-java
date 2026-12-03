package co.superslice.types;

/** Response object. Unknown fields from the API are ignored. */
public class PricingVariation {
    private String kind;
    private String slicer;
    private String amount;
    private String preset;
    private String presetId;
    private String presetStatus;

    public String getKind() { return kind; }
    public String getSlicer() { return slicer; }
    public String getAmount() { return amount; }
    public String getPreset() { return preset; }
    public String getPresetId() { return presetId; }
    public String getPresetStatus() { return presetStatus; }
}
