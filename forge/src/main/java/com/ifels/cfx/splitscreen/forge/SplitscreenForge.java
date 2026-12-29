package com.ifels.cfx.splitscreen.forge;

import com.ifels.cfx.splitscreen.SplitscreenCompat;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

/**
 * Forge entry point (MC 1.20.1).
 *
 * <p>All behavior lives in the conditional mixins driven by {@code SplitscreenMixinPlugin}; this
 * entry point only writes one startup log line so a support log shows the mod loaded and which
 * patches its config enables.</p>
 */
@Mod(SplitscreenCompat.MOD_ID)
public final class SplitscreenForge {

    public SplitscreenForge() {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            SplitscreenCompat.logStatus("Forge");
        }
    }
}
