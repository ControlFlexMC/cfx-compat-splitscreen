package com.ifels.cfx.splitscreen;

/**
 * Mod-level patches shipped by this add-on.
 *
 * <p>Each constant binds a target mod to the mixin package and version window that were verified
 * against its source. New patches are added here and then wired into {@link SplitscreenMixinPlugin}
 * through {@link #forMixin(String)}.</p>
 */
public enum Patch {

    /**
     * Immersive Aircraft 1.21.1 (Fabric + NeoForge, 1.6.0 &lt;= x &lt; 2.0.0).
     *
     * <p>{@code AircraftInput.strength/throttle} and {@code MouseFlight} return early whenever
     * {@code Minecraft.isWindowActive()} is false, before any key state is read.</p>
     */
    IMMERSIVE_AIRCRAFT(
            "immersive_aircraft",
            "Immersive Aircraft",
            "com.ifels.cfx.splitscreen.mixin.immersiveaircraft.",
            "immersive_aircraft/client/AircraftInput.class",
            "1.6.0",
            "2.0.0");

    private final String modId;
    private final String displayName;
    private final String mixinPackagePrefix;
    private final String probeResource;
    private final String minVersionInclusive;
    private final String maxVersionExclusive;

    Patch(String modId,
          String displayName,
          String mixinPackagePrefix,
          String probeResource,
          String minVersionInclusive,
          String maxVersionExclusive) {
        this.modId = modId;
        this.displayName = displayName;
        this.mixinPackagePrefix = mixinPackagePrefix;
        this.probeResource = probeResource;
        this.minVersionInclusive = minVersionInclusive;
        this.maxVersionExclusive = maxVersionExclusive;
    }

    /** Mod id used both in loader metadata and as the config key under {@code patches}. */
    public String modId() {
        return modId;
    }

    public String displayName() {
        return displayName;
    }

    public String probeResource() {
        return probeResource;
    }

    public String minVersionInclusive() {
        return minVersionInclusive;
    }

    public String maxVersionExclusive() {
        return maxVersionExclusive;
    }

    /** True when {@code version} parses and falls within {@code [min, max)}. */
    public boolean supportsVersion(String version) {
        return VersionRange.contains(version, minVersionInclusive, maxVersionExclusive);
    }

    /**
     * Maps a mixin class name from our config to the patch that owns it, or {@code null} when the
     * mixin is not owned by a target-mod patch (for example an accessor).
     */
    public static Patch forMixin(String mixinClassName) {
        if (mixinClassName == null) {
            return null;
        }
        for (Patch patch : values()) {
            if (mixinClassName.startsWith(patch.mixinPackagePrefix)) {
                return patch;
            }
        }
        return null;
    }
}
