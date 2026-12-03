package co.superslice.types;

import java.util.List;

/** Response object. Unknown fields from the API are ignored. */
public class PricingRules {
    private Boolean enabled;
    private String currency;
    private String minimum;
    private List<PricingLine> lines;
    private String updatedAt;

    public Boolean getEnabled() { return enabled; }
    public String getCurrency() { return currency; }
    public String getMinimum() { return minimum; }
    public List<PricingLine> getLines() { return lines; }
    public String getUpdatedAt() { return updatedAt; }
}
