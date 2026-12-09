package co.superslice.types;

import java.util.List;

/** Response object. Unknown fields from the API are ignored. */
public class Printer {
    private String name;
    private String vendor;
    private String printerModel;
    private List<String> plateTypes;
    private String defaultProcess;
    private String defaultFilament;
    private String unsupported;

    public String getName() { return name; }
    public String getVendor() { return vendor; }
    public String getPrinterModel() { return printerModel; }
    public List<String> getPlateTypes() { return plateTypes; }
    public String getDefaultProcess() { return defaultProcess; }
    public String getDefaultFilament() { return defaultFilament; }
    public String getUnsupported() { return unsupported; }
}
