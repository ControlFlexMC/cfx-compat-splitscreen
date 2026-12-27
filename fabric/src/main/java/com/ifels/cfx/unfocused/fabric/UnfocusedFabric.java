package com.ifels.cfx.unfocused.fabric;

import com.ifels.cfx.unfocused.UnfocusedCompat;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/**
 * Fabric entry point (MC 1.21.1).
 *
 * <p>All behavior lives in the conditional mixins driven by {@code UnfocusedMixinPlugin}; this
 * initializer only writes one startup log line so a support log shows the mod loaded and which
 * patches its config enables.</p>
 */
@Environment(EnvType.CLIENT)
public final class UnfocusedFabric implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        UnfocusedCompat.logStatus("Fabric");
    }
}
