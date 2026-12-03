package co.superslice;

import co.superslice.types.Slicer;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Which slicers and engine releases your organisation allows. */
public final class Slicers {
    private final Http http;

    Slicers(Http http) { this.http = http; }

    public List<Slicer> list() {
        return Http.list(http.request("GET", "/v1/slicers", null, null, null), Slicer.class);
    }

    /** @param mode "off", "latest" or "pick" */
    public Slicer update(String slicer, String mode) { return update(slicer, mode, null); }

    /** @param engineReleases required when mode is "pick" */
    public Slicer update(String slicer, String mode, List<String> engineReleases) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("mode", mode);
        if (engineReleases != null) m.put("engine_releases", engineReleases);
        return Http.convert(http.request("PUT", "/v1/slicers/" + Http.enc(slicer), null, Http.json(m), null), Slicer.class);
    }
}
