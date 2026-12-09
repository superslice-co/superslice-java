package co.superslice;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Parameters for {@code slices().create}. Supply the model with one of {@code file(...)},
 * {@code modelId(...)} or {@code modelUrl(...)}. Printer, process and filament are system preset
 * names, or your own presets through the {@code ...Preset(id)} methods.
 */
public final class SliceParams {
    private final Map<String, Object> fields = new LinkedHashMap<>();
    private final Map<String, Object> model;
    private final String filename;
    private final byte[] fileBytes;

    private SliceParams(Builder b) {
        fields.putAll(b.fields);
        this.model = b.model;
        this.filename = b.filename;
        this.fileBytes = b.fileBytes;
    }

    public static Builder builder() { return new Builder(); }

    boolean hasFile() { return fileBytes != null; }
    String fileName() { return filename; }
    byte[] fileBytes() { return fileBytes; }

    /** The JSON settings; for a JSON request this includes the model reference. */
    Map<String, Object> toMap(boolean includeModel) {
        Map<String, Object> m = new LinkedHashMap<>(fields);
        if (includeModel && model != null) m.put("model", model);
        return m;
    }

    public static final class Builder {
        private final Map<String, Object> fields = new LinkedHashMap<>();
        private Map<String, Object> model;
        private String filename;
        private byte[] fileBytes;

        public Builder slicer(String slicer) { fields.put("slicer", slicer); return this; }
        public Builder engineRelease(String release) { fields.put("engine_release", release); return this; }
        public Builder printer(String name) { fields.put("printer", name); return this; }
        public Builder printerPreset(String presetId) { fields.put("printer", ref(presetId)); return this; }
        public Builder process(String name) { fields.put("process", name); return this; }
        public Builder processPreset(String presetId) { fields.put("process", ref(presetId)); return this; }
        public Builder filament(String name) { fields.put("filament", name); return this; }
        public Builder filamentPreset(String presetId) { fields.put("filament", ref(presetId)); return this; }
        /** For a 3MF: "preset", "model" or "both". */
        public Builder modelSettings(String mode) { fields.put("model_settings", mode); return this; }
        public Builder plateType(String plateType) { fields.put("plate_type", plateType); return this; }
        /** The model's size in percent, 10 to 1000; 100 is as uploaded. Not on creality-print. */
        public Builder scale(double percent) { fields.put("scale", percent); return this; }
        /** Let the slicer turn the model to print best. bambu-studio, elegoo-slicer and orca-slicer only. */
        public Builder orient(boolean orient) { fields.put("orient", orient); return this; }

        public Builder supports(boolean enabled) { return supports(enabled, null, null); }

        public Builder supports(boolean enabled, String type, Boolean buildPlateOnly) {
            Map<String, Object> s = new LinkedHashMap<>();
            s.put("enabled", enabled);
            if (type != null) s.put("type", type);
            if (buildPlateOnly != null) s.put("build_plate_only", buildPlateOnly);
            fields.put("supports", s);
            return this;
        }

        /** Setting overrides; every value is a string. */
        public Builder overrides(Map<String, String> overrides) { fields.put("overrides", overrides); return this; }
        public Builder callbackUrl(String url) { fields.put("callback_url", url); return this; }
        public Builder metadata(Map<String, ?> metadata) { fields.put("metadata", metadata); return this; }

        /** Upload a model from disk. Reads the file when the builder is built. */
        public Builder file(Path path) {
            try {
                return file(path.getFileName().toString(), Files.readAllBytes(path));
            } catch (IOException e) {
                throw new SupersliceException("could not read " + path + ": " + e.getMessage(), e);
            }
        }

        public Builder file(String filename, byte[] bytes) {
            this.filename = filename;
            this.fileBytes = bytes;
            return this;
        }

        /** Upload a model from a stream. The stream is read fully and not closed. */
        public Builder file(String filename, InputStream in) {
            try {
                return file(filename, in.readAllBytes());
            } catch (IOException e) {
                throw new SupersliceException("could not read model stream: " + e.getMessage(), e);
            }
        }

        /** Slice a model uploaded earlier. */
        public Builder modelId(String id) {
            model = new LinkedHashMap<>();
            model.put("id", id);
            return this;
        }

        /** Have the API download the model from a public HTTPS URL. */
        public Builder modelUrl(String sourceUrl) { return modelUrl(sourceUrl, null); }

        public Builder modelUrl(String sourceUrl, String filename) {
            model = new LinkedHashMap<>();
            model.put("source_url", sourceUrl);
            if (filename != null) model.put("filename", filename);
            return this;
        }

        public SliceParams build() {
            for (String k : new String[] {"slicer", "printer", "process", "filament"}) {
                if (!fields.containsKey(k)) throw new IllegalArgumentException(k + " is required");
            }
            if (fileBytes == null && model == null) {
                throw new IllegalArgumentException("set one of file(...), modelId(...) or modelUrl(...)");
            }
            if (fileBytes != null && model != null) {
                throw new IllegalArgumentException("set only one of file(...), modelId(...) or modelUrl(...)");
            }
            return new SliceParams(this);
        }

        private static Map<String, Object> ref(String presetId) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("preset_id", presetId);
            return m;
        }
    }
}
