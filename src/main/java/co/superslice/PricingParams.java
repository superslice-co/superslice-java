package co.superslice;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Rules for {@code pricing().set}. Amounts are decimal strings in major units, such as "0.05".
 */
public final class PricingParams {
    private final boolean enabled;
    private final String currency;
    private final String minimum;
    private final List<Line> lines;

    /** @param currency ISO 4217 code, three letters
     *  @param minimum the lowest total a slice is priced at, a decimal string */
    public PricingParams(boolean enabled, String currency, String minimum, List<Line> lines) {
        this.enabled = enabled;
        this.currency = currency;
        this.minimum = minimum;
        this.lines = new ArrayList<>(lines);
    }

    Map<String, Object> toMap() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("enabled", enabled);
        m.put("currency", currency);
        m.put("minimum", minimum);
        List<Object> ls = new ArrayList<>();
        for (Line l : lines) ls.add(l.toMap());
        m.put("lines", ls);
        return m;
    }

    /** One priced line. basis is "gram", "hour", "order" or "percent". */
    public static final class Line {
        private final String name;
        private final String basis;
        private final String amount;
        private final List<Variation> variations;

        public Line(String name, String basis, String amount) { this(name, basis, amount, new ArrayList<>()); }

        public Line(String name, String basis, String amount, List<Variation> variations) {
            this.name = name;
            this.basis = basis;
            this.amount = amount;
            this.variations = new ArrayList<>(variations);
        }

        Map<String, Object> toMap() {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("name", name);
            m.put("basis", basis);
            m.put("amount", amount);
            List<Object> vs = new ArrayList<>();
            for (Variation v : variations) vs.add(v.toMap());
            m.put("variations", vs);
            return m;
        }
    }

    /** A different amount for one printer ("machine") or filament. */
    public static final class Variation {
        private final String kind;
        private final String slicer;
        private final String amount;
        private final String preset;
        private final String presetId;

        private Variation(String kind, String slicer, String amount, String preset, String presetId) {
            this.kind = kind;
            this.slicer = slicer;
            this.amount = amount;
            this.preset = preset;
            this.presetId = presetId;
        }

        /** Match a built-in or own preset by name. kind is "filament" or "machine". */
        public static Variation byName(String kind, String slicer, String preset, String amount) {
            return new Variation(kind, slicer, amount, preset, null);
        }

        /** Match one of your own presets by id; stays matched when the preset is renamed. */
        public static Variation byPresetId(String kind, String slicer, String presetId, String amount) {
            return new Variation(kind, slicer, amount, null, presetId);
        }

        Map<String, Object> toMap() {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("kind", kind);
            m.put("slicer", slicer);
            if (preset != null) m.put("preset", preset);
            if (presetId != null) m.put("preset_id", presetId);
            m.put("amount", amount);
            return m;
        }
    }
}
