package co.superslice;

import co.superslice.types.Preset;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Your own presets. */
public final class Presets {
    private final Http http;

    Presets(Http http) { this.http = http; }

    /** Upload a preset file (.json, .zip, .bbscfg, .bbsflmt, .elegoo_printer, .elegoo_filament, .orca_printer, .orca_filament, .ini). The API may create several presets. */
    public List<Preset> create(Path file, String slicer) {
        try {
            return create(file.getFileName().toString(), Files.readAllBytes(file), slicer);
        } catch (IOException e) {
            throw new SupersliceException("could not read " + file + ": " + e.getMessage(), e);
        }
    }

    /** @param slicer required except for .ini files, where it may be null */
    public List<Preset> create(String filename, byte[] content, String slicer) {
        Map<String, String> fields = new LinkedHashMap<>();
        if (slicer != null) fields.put("slicer", slicer);
        Http.Body body = Http.multipart(fields, "file", filename, content);
        return Http.list(http.request("POST", "/v1/presets", null, body, null), Preset.class);
    }

    public List<Preset> list() {
        return Http.list(http.request("GET", "/v1/presets", null, null, null), Preset.class);
    }

    public Preset get(String id) {
        return Http.convert(http.request("GET", "/v1/presets/" + Http.enc(id), null, null, null), Preset.class);
    }

    public Preset update(String id, String name) {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("name", name);
        return Http.convert(http.request("PATCH", "/v1/presets/" + Http.enc(id), null, Http.json(m), null), Preset.class);
    }

    public void delete(String id) {
        http.request("DELETE", "/v1/presets/" + Http.enc(id), null, null, null);
    }
}
