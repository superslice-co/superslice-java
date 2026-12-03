package co.superslice.types;

import java.util.List;

/** Response object. Unknown fields from the API are ignored. */
public class PricingLine {
    private String name;
    private String basis;
    private String amount;
    private List<PricingVariation> variations;

    public String getName() { return name; }
    public String getBasis() { return basis; }
    public String getAmount() { return amount; }
    public List<PricingVariation> getVariations() { return variations; }
}
