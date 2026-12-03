package co.superslice.types;

/** Response object. Unknown fields from the API are ignored. */
public class PlateResult {
    private Integer index;
    private Double printTimeS;
    private Double modelTimeS;
    private Double silentTimeS;
    private Double filamentG;
    private Double filamentMm;
    private Double supportFilamentG;

    public Integer getIndex() { return index; }
    public Double getPrintTimeS() { return printTimeS; }
    public Double getModelTimeS() { return modelTimeS; }
    public Double getSilentTimeS() { return silentTimeS; }
    public Double getFilamentG() { return filamentG; }
    public Double getFilamentMm() { return filamentMm; }
    public Double getSupportFilamentG() { return supportFilamentG; }
}
