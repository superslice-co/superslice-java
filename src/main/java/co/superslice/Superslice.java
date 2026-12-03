package co.superslice;

import java.time.Duration;

/**
 * Client for the Superslice API.
 *
 * <pre>{@code
 * Superslice client = Superslice.builder().apiKey("ss_live_...").build();
 * Slice slice = client.slices().create(params);
 * }</pre>
 */
public final class Superslice {
    public static final String VERSION = "0.1.0";
    public static final String DEFAULT_BASE_URL = "https://api.superslice.co";

    private final Slices slices;
    private final Models models;
    private final Engines engines;
    private final Presets presets;
    private final Pricing pricing;
    private final Slicers slicers;

    private Superslice(Http http) {
        this.slices = new Slices(http);
        this.models = new Models(http);
        this.engines = new Engines(http);
        this.presets = new Presets(http);
        this.pricing = new Pricing(http);
        this.slicers = new Slicers(http);
    }

    public static Builder builder() { return new Builder(); }

    public Slices slices() { return slices; }
    public Models models() { return models; }
    public Engines engines() { return engines; }
    public Presets presets() { return presets; }
    public Pricing pricing() { return pricing; }
    public Slicers slicers() { return slicers; }
    /** Webhook helpers. The methods are static; this accessor is for symmetry with the other resources. */
    public Webhooks webhooks() { return new Webhooks(); }

    public static final class Builder {
        private String apiKey;
        private String baseUrl;
        private Duration timeout = Duration.ofSeconds(60);
        private int maxRetries = 2;
        private Duration backoffBase = Duration.ofMillis(500);

        /** The API key. Defaults to the SUPERSLICE_API_KEY environment variable. */
        public Builder apiKey(String apiKey) { this.apiKey = apiKey; return this; }
        /** Defaults to https://api.superslice.co. */
        public Builder baseUrl(String baseUrl) { this.baseUrl = baseUrl; return this; }
        /** Per-request timeout. Default 60 seconds. */
        public Builder timeout(Duration timeout) { this.timeout = timeout; return this; }
        /** Retries after the first attempt. Default 2. */
        public Builder maxRetries(int maxRetries) { this.maxRetries = maxRetries; return this; }
        /** Test hook: first retry delay for 5xx and network errors. */
        Builder backoffBase(Duration d) { this.backoffBase = d; return this; }

        public Superslice build() {
            String key = apiKey != null ? apiKey : System.getenv("SUPERSLICE_API_KEY");
            if (key == null || key.trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "No API key. Pass apiKey(...) to the builder or set the SUPERSLICE_API_KEY environment variable.");
            }
            String url = baseUrl != null ? baseUrl : DEFAULT_BASE_URL;
            while (url.endsWith("/")) url = url.substring(0, url.length() - 1);
            return new Superslice(new Http(url, key.trim(), timeout, Math.max(0, maxRetries), backoffBase));
        }
    }
}
