package com.ifels.cfx.splitscreen;

import net.minecraft.client.Minecraft;

/**
 * Shared runtime gate for every patch in this mod.
 *
 * <p>A patch may only turn "window unfocused" into "input active" while the vanilla option
 * <em>Pause on lost focus</em> is off (F3+P, stored as {@code pauseOnLostFocus} in
 * {@code options.txt}). That is the same signal ControlFlex uses to detect splitscreen /
 * background play, and it keeps the default single-window experience untouched.</p>
 */
public final class FocusCompat {

    private FocusCompat() {
    }

    /**
     * Returns the effective value for a patched {@code Minecraft.isWindowActive()} call.
     *
     * <p>An actually focused window always stays true, so nothing changes for normal play.</p>
     */
    public static boolean inputActiveFor(Patch patch, boolean windowActive) {
        if (windowActive) {
            return true;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.options == null) {
            return false;
        }
        SplitscreenCompatConfig config = SplitscreenCompatConfig.get();
        return SplitscreenRule.inputActive(false, config.isPatchEnabled(patch), mc.options.pauseOnLostFocus);
    }
}
