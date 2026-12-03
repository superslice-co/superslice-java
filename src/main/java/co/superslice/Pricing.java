package co.superslice;

import co.superslice.types.PricingRules;
import com.fasterxml.jackson.databind.JsonNode;

public final class Pricing {
    private final Http http;

    Pricing(Http http) { this.http = http; }

    /** The current rules, or null when none are set. */
    public PricingRules get() { return rules(http.request("GET", "/v1/pricing", null, null, null)); }

    public PricingRules set(PricingParams params) {
        return rules(http.request("PUT", "/v1/pricing", null, Http.json(params.toMap()), null));
    }

    public void delete() { http.request("DELETE", "/v1/pricing", null, null, null); }

    private static PricingRules rules(JsonNode n) {
        JsonNode d = n.get("data");
        return d == null || d.isNull() ? null : Http.convert(d, PricingRules.class);
    }
}
