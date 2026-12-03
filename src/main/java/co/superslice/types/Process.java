package co.superslice.types;

/** Response object. Unknown fields from the API are ignored. */
public class Process {
    private String name;
    private String vendor;

    public String getName() { return name; }
    public String getVendor() { return vendor; }
}
