package com.ifels.cfx.splitscreen.fabric;

import com.ifels.cfx.splitscreen.SplitscreenCompat;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/**
 * Fabric entry point (MC 1.21.11).
 *
 * <p>All behavior lives in the conditional mixins driven by {@code SplitscreenMixinPlugin}; this
 * initializer only writes one startup log line so a support log shows the mod loaded and which
 * patches its config enables.</p>
 */
@Environment(EnvType.CLIENT)
public final class SplitscreenFabric implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        SplitscreenCompat.logStatus("Fabric");
    }
}
