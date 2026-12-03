package co.superslice.types;

/** Response object. Unknown fields from the API are ignored. */
public class PriceLine {
    private String name;
    private String basis;
    private String amount;
    private Long amountMinor;

    public String getName() { return name; }
    public String getBasis() { return basis; }
    public String getAmount() { return amount; }
    public Long getAmountMinor() { return amountMinor; }
}
