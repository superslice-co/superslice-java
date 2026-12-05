package co.superslice;

/** One app version to allow in "pick" mode, following the latest presets or staying on one preset version. */
public final class SlicerVersionChoice {
    private final String appVersion;
    private final String presets;

    private SlicerVersionChoice(String appVersion, String presets) {
        this.appVersion = appVersion;
        this.presets = presets;
    }

    /** Follow the newest preset version for this app version. */
    public static SlicerVersionChoice latest(String appVersion) {
        return new SlicerVersionChoice(appVersion, "latest");
    }

    /** Stay on one preset version, such as "02.08.00.60". */
    public static SlicerVersionChoice pinned(String appVersion, String presets) {
        return new SlicerVersionChoice(appVersion, presets);
    }
}
