package com.ifels.cfx.splitscreen;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Shared startup logging for the loader entry points. */
public final class SplitscreenCompat {

    public static final String MOD_ID = "cfx_compat_splitscreen";

    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private SplitscreenCompat() {
    }

    public static void logStatus(String loader) {
        SplitscreenCompatConfig config = SplitscreenCompatConfig.get();
        LOGGER.info("[{}] {} entry ready — config enabled={}, patches={}; patches only activate while Pause on Lost Focus is OFF",
                MOD_ID, loader, config.enabled(), config.patchStates());
    }
}
