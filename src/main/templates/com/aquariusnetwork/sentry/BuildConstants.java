package ${maven_group};

// Filled in from gradle.properties before compilation.
public final class BuildConstants {
    public static final String VERSION = "${version}";
    public static final String MC_VERSION = "${mc_version}";
    public static final String PLUGIN_ID = "${plugin_id}";
    /** Which proxy this jar was compiled for: AquariusProxy or ZenithProxy. */
    public static final String BRAND = "${brand}";

    private BuildConstants() {}
}
