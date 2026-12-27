package com.ifels.cfx.unfocused.neoforge;

import com.ifels.cfx.unfocused.UnfocusedCompat;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

/**
 * NeoForge entry point (MC 1.21.1).
 *
 * <p>All behavior lives in the conditional mixins driven by {@code UnfocusedMixinPlugin}; this
 * entry point only writes one startup log line so a support log shows the mod loaded and which
 * patches its config enables.</p>
 */
@Mod(value = UnfocusedCompat.MOD_ID, dist = Dist.CLIENT)
public final class UnfocusedNeoForge {

    public UnfocusedNeoForge() {
        UnfocusedCompat.logStatus("NeoForge");
    }
}
