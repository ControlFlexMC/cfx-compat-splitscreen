package com.ifels.cfx.splitscreen.neoforge;

import com.ifels.cfx.splitscreen.SplitscreenCompat;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

/**
 * NeoForge entry point (MC 1.21.11).
 *
 * <p>All behavior lives in the conditional mixins driven by {@code SplitscreenMixinPlugin}; this
 * entry point only writes one startup log line so a support log shows the mod loaded and which
 * patches its config enables.</p>
 */
@Mod(value = SplitscreenCompat.MOD_ID, dist = Dist.CLIENT)
public final class SplitscreenNeoForge {

    public SplitscreenNeoForge() {
        SplitscreenCompat.logStatus("NeoForge");
    }
}
