package co.superslice.types;

import java.util.List;

/** Response object. Unknown fields from the API are ignored. */
public class Price {
    private String currency;
    private Long totalMinor;
    private List<PriceLine> lines;
    private Long minimumAdjustmentMinor;

    public String getCurrency() { return currency; }
    public Long getTotalMinor() { return totalMinor; }
    public List<PriceLine> getLines() { return lines; }
    public Long getMinimumAdjustmentMinor() { return minimumAdjustmentMinor; }
}
