package com.ifels.cfx.unfocused;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Shared startup logging for the loader entry points. */
public final class UnfocusedCompat {

    public static final String MOD_ID = "cfx_compat_unfocused";

    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private UnfocusedCompat() {
    }

    public static void logStatus(String loader) {
        UnfocusedCompatConfig config = UnfocusedCompatConfig.get();
        LOGGER.info("[{}] {} entry ready — config enabled={}, patches={}; patches only activate while Pause on Lost Focus is OFF",
                MOD_ID, loader, config.enabled(), config.patchStates());
    }
}
