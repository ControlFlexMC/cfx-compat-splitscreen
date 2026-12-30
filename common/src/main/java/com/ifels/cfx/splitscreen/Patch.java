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
 *
 * <p>The MC 1.21.11 branch currently ships no target-mod patches, so the constant list is empty.
 * Future patches are added as new enum constants without touching the plugin or config code.</p>
 */
public enum Patch {

    ;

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
