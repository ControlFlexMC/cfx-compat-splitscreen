package com.ifels.cfx.splitscreen;

import java.util.Objects;

/**
 * One version window of a {@link Patch}.
 *
 * <p>Different target-mod versions sometimes need different adaptation rules (different target
 * methods, classes or semantics). Each such rule set lives in its own mixin sub-package and gets
 * its own variant with the version window it was verified against:</p>
 *
 * <ul>
 *   <li>{@code mixinPackagePrefix} — package prefix that owns the variant's mixin classes, e.g.
 *       {@code com.ifels.cfx.splitscreen.mixin.immersiveaircraft.v1.}. Prefixes must not overlap
 *       with any other variant of the same patch (nor with another patch).</li>
 *   <li>{@code probeResource} — a class/resource path that exists in this version window and is
 *       only used as a last-resort presence probe when neither FabricLoader nor NeoForge's
 *       {@code LoadingModList} could be queried. Each variant supplies its own path, so a target
 *       class rename in a newer major version does not break presence detection for that
 *       variant.</li>
 *   <li>{@code minVersionInclusive} / {@code maxVersionExclusive} — half-open version window
 *       {@code [min, max)} compared on the leading numeric {@code major.minor.patch} part.</li>
 * </ul>
 *
 * <p>At startup {@link SplitscreenMixinPlugin} maps each mixin class to its owning variant and
 * applies it only when the installed mod version falls inside this variant's window. Adding a new
 * version rule means adding a variant here, placing its mixins in a new sub-package, and listing
 * them in both mixin configs; no plugin changes are needed.</p>
 */
public record PatchVariant(String mixinPackagePrefix,
                           String probeResource,
                           String minVersionInclusive,
                           String maxVersionExclusive) {

    public PatchVariant {
        Objects.requireNonNull(mixinPackagePrefix, "mixinPackagePrefix");
        Objects.requireNonNull(probeResource, "probeResource");
        Objects.requireNonNull(minVersionInclusive, "minVersionInclusive");
        Objects.requireNonNull(maxVersionExclusive, "maxVersionExclusive");
        if (mixinPackagePrefix.isBlank()) {
            throw new IllegalArgumentException("mixinPackagePrefix must not be blank");
        }
        if (probeResource.isBlank()) {
            throw new IllegalArgumentException("probeResource must not be blank");
        }
    }

    /** True when {@code version} parses and falls within {@code [min, max)}. */
    public boolean supportsVersion(String version) {
        return VersionRange.contains(version, minVersionInclusive, maxVersionExclusive);
    }

    /** True when {@code mixinClassName} belongs to this variant's mixin sub-package. */
    public boolean ownsMixin(String mixinClassName) {
        return mixinClassName != null && mixinClassName.startsWith(mixinPackagePrefix);
    }
}
