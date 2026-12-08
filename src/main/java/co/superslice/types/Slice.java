package co.superslice.types;

import java.util.Map;

/** Response object. Unknown fields from the API are ignored. */
public class Slice {
    private String id;
    private String status;
    private SliceModel model;
    private SliceEngine engine;
    private SlicePreset preset;
    private Map<String, String> overrides;
    private Double scale;
    private boolean orient;
    private SliceResult result;
    private ErrorInfo error;
    private Price price;
    private String settingsSource;
    private PairedSlice pairedSlice;
    private Map<String, Object> metadata;
    private String createdAt;
    private String finishedAt;

    public String getId() { return id; }
    public String getStatus() { return status; }
    public SliceModel getModel() { return model; }
    public SliceEngine getEngine() { return engine; }
    public SlicePreset getPreset() { return preset; }
    public Map<String, String> getOverrides() { return overrides; }
    /** null when sliced as uploaded. */
    public Double getScale() { return scale; }
    public boolean getOrient() { return orient; }
    public SliceResult getResult() { return result; }
    public ErrorInfo getError() { return error; }
    public Price getPrice() { return price; }
    public String getSettingsSource() { return settingsSource; }
    public PairedSlice getPairedSlice() { return pairedSlice; }
    public Map<String, Object> getMetadata() { return metadata; }
    public String getCreatedAt() { return createdAt; }
    public String getFinishedAt() { return finishedAt; }
}
