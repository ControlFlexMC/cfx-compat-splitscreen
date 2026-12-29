package com.ifels.cfx.splitscreen;

import java.util.List;

/**
 * Mod-level patches shipped by this add-on.
 *
 * <p>Each constant binds a target mod to one or more {@link PatchVariant}s. A variant pairs a
 * mixin sub-package, a fallback probe resource and the version window it was verified against,
 * so the same mod can carry different adaptation rules for different version ranges (including
 * renamed target classes). New patches are added here and wired into
 * {@link SplitscreenMixinPlugin} automatically through {@link #ownerOf(String)}.</p>
 */
public enum Patch {

    /**
     * Immersive Aircraft 1.6.0+ (focus-gated input code; introduced after the 1.20.1 line).
     *
     * <p>v1 window {@code 1.6.0 <= x < 2.0.0}: {@code AircraftInput.strength/throttle} and
     * {@code MouseFlight} return early whenever {@code Minecraft.isWindowActive()} is false,
     * before any key state is read.</p>
     *
     * <p>Future rules for 2.x go into a second variant with a {@code ...immersiveaircraft.v2.}
     * mixin sub-package, its own probe resource and its own version window.</p>
     */
    IMMERSIVE_AIRCRAFT(
            "immersive_aircraft",
            "Immersive Aircraft",
            List.of(new PatchVariant(
                    "com.ifels.cfx.splitscreen.mixin.immersiveaircraft.v1.",
                    "immersive_aircraft/client/AircraftInput.class",
                    "1.6.0",
                    "2.0.0")));

    /** A patch plus the concrete variant that owns a mixin class. */
    public record MixinOwner(Patch patch, PatchVariant variant) {
    }

    private final String modId;
    private final String displayName;
    private final List<PatchVariant> variants;

    Patch(String modId, String displayName, List<PatchVariant> variants) {
        this.modId = modId;
        this.displayName = displayName;
        this.variants = List.copyOf(variants);
    }

    /** Mod id used both in loader metadata and as the config key under {@code patches}. */
    public String modId() {
        return modId;
    }

    public String displayName() {
        return displayName;
    }

    /** Verified version windows of this patch; ranges should be disjoint. */
    public List<PatchVariant> variants() {
        return variants;
    }

    /** True when any variant's version window contains {@code version}. */
    public boolean supportsVersion(String version) {
        for (PatchVariant variant : variants) {
            if (variant.supportsVersion(version)) {
                return true;
            }
        }
        return false;
    }

    /** Returns the variant owning {@code mixinClassName}, or {@code null} when none matches. */
    public PatchVariant variantForMixin(String mixinClassName) {
        for (PatchVariant variant : variants) {
            if (variant.ownsMixin(mixinClassName)) {
                return variant;
            }
        }
        return null;
    }

    /**
     * Maps a mixin class name from our config to its owning patch and variant, or {@code null}
     * when the mixin does not belong to a target-mod patch (for example an accessor).
     */
    public static MixinOwner ownerOf(String mixinClassName) {
        if (mixinClassName == null) {
            return null;
        }
        for (Patch patch : values()) {
            PatchVariant variant = patch.variantForMixin(mixinClassName);
            if (variant != null) {
                return new MixinOwner(patch, variant);
            }
        }
        return null;
    }
}
