package com.ifels.cfx.splitscreen;

/**
 * Pure decision logic for the compat patches. Kept free of Minecraft and Mixin types so it can be
 * unit tested on both loaders.
 */
public final class SplitscreenRule {

    private SplitscreenRule() {
    }

    /** Outcome of evaluating whether a target patch variant should be applied. */
    public enum Decision {
        APPLY,
        SKIP_DISABLED,
        SKIP_ABSENT,
        SKIP_VERSION
    }

    /**
     * Decides the effective value of a focus-gated input check.
     *
     * @param windowActive    the real {@code Minecraft.isWindowActive()} value
     * @param patchActive     global config enabled and this mod's patch enabled
     * @param pauseOnLostFocus the vanilla "Pause on lost focus" option (F3+P)
     * @return {@code true} when the mod should treat the input as active
     */
    public static boolean inputActive(boolean windowActive, boolean patchActive, boolean pauseOnLostFocus) {
        return windowActive || (patchActive && !pauseOnLostFocus);
    }

    /**
     * Decides whether a patch variant's mixins should be applied.
     *
     * <p>A present-but-unreadable version is applied anyway: the loader API failed rather than the
     * version being known to be out of range, and the mixins themselves use {@code require = 0}
     * so a mismatched target degrades instead of crashing.</p>
     */
    public static Decision evaluate(boolean enabledByConfig, boolean modPresent, String modVersion,
                                    PatchVariant variant) {
        if (!enabledByConfig) {
            return Decision.SKIP_DISABLED;
        }
        if (!modPresent) {
            return Decision.SKIP_ABSENT;
        }
        if (modVersion != null && !modVersion.isBlank() && !variant.supportsVersion(modVersion)) {
            return Decision.SKIP_VERSION;
        }
        return Decision.APPLY;
    }
}
