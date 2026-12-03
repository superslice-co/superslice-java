package co.superslice.types;

import java.util.List;

/** Response object. Unknown fields from the API are ignored. */
public class Filament {
    private String name;
    private String vendor;
    private List<String> plateTypes;
    private Double density;

    public String getName() { return name; }
    public String getVendor() { return vendor; }
    public List<String> getPlateTypes() { return plateTypes; }
    public Double getDensity() { return density; }
}
