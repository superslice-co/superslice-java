package co.superslice.types;

/** Response object. Unknown fields from the API are ignored. */
public class SupportResult {
    private Boolean enabled;
    private String type;
    private Boolean buildPlateOnly;
    private Double filamentG;
    private Double printTimeS;

    public Boolean getEnabled() { return enabled; }
    public String getType() { return type; }
    public Boolean getBuildPlateOnly() { return buildPlateOnly; }
    public Double getFilamentG() { return filamentG; }
    public Double getPrintTimeS() { return printTimeS; }
}
