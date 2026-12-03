package co.superslice.types;

import java.util.Map;
import java.util.List;

/** Response object. Unknown fields from the API are ignored. */
public class SliceResult {
    private Long printTimeS;
    private Long modelTimeS;
    private Long silentTimeS;
    private Double filamentG;
    private Double filamentMm;
    private SupportResult support;
    private List<PlateResult> plates;
    private Map<String, String> applied;

    public Long getPrintTimeS() { return printTimeS; }
    public Long getModelTimeS() { return modelTimeS; }
    public Long getSilentTimeS() { return silentTimeS; }
    public Double getFilamentG() { return filamentG; }
    public Double getFilamentMm() { return filamentMm; }
    public SupportResult getSupport() { return support; }
    public List<PlateResult> getPlates() { return plates; }
    public Map<String, String> getApplied() { return applied; }
}
