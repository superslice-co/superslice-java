package co.superslice.types;

/** Response object. Unknown fields from the API are ignored. */
public class SlicePreset {
    private String printer;
    private String process;
    private String filament;
    private String plate;

    public String getPrinter() { return printer; }
    public String getProcess() { return process; }
    public String getFilament() { return filament; }
    public String getPlate() { return plate; }
}
