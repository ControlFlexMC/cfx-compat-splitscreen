package com.ifels.cfx.splitscreen;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SplitscreenRuleTest {

    @Test
    void focusedWindowStaysActiveRegardlessOfSettings() {
        assertTrue(SplitscreenRule.inputActive(true, true, true));
        assertTrue(SplitscreenRule.inputActive(true, false, false));
    }

    @Test
    void unfocusedWindowBecomesActiveOnlyWhenPatchOnAndPauseOff() {
        assertTrue(SplitscreenRule.inputActive(false, true, false));
        assertFalse(SplitscreenRule.inputActive(false, true, true));
        assertFalse(SplitscreenRule.inputActive(false, false, false));
    }

    @Test
    void disabledConfigSkipsEvenWhenModIsPresent() {
        assertEquals(SplitscreenRule.Decision.SKIP_DISABLED,
                SplitscreenRule.evaluate(false, true, "1.8.0+1.21.1", Patch.IMMERSIVE_AIRCRAFT));
    }

    @Test
    void absentModSkips() {
        assertEquals(SplitscreenRule.Decision.SKIP_ABSENT,
                SplitscreenRule.evaluate(true, false, null, Patch.IMMERSIVE_AIRCRAFT));
    }

    @Test
    void unsupportedVersionSkips() {
        assertEquals(SplitscreenRule.Decision.SKIP_VERSION,
                SplitscreenRule.evaluate(true, true, "2.1.0+1.21.1", Patch.IMMERSIVE_AIRCRAFT));
        assertEquals(SplitscreenRule.Decision.SKIP_VERSION,
                SplitscreenRule.evaluate(true, true, "1.5.2+1.21.1", Patch.IMMERSIVE_AIRCRAFT));
    }

    @Test
    void supportedVersionApplies() {
        assertEquals(SplitscreenRule.Decision.APPLY,
                SplitscreenRule.evaluate(true, true, "1.8.0+1.21.1", Patch.IMMERSIVE_AIRCRAFT));
        assertEquals(SplitscreenRule.Decision.APPLY,
                SplitscreenRule.evaluate(true, true, "1.6.0", Patch.IMMERSIVE_AIRCRAFT));
    }

    @Test
    void unknownVersionAppliesBestEffort() {
        assertEquals(SplitscreenRule.Decision.APPLY,
                SplitscreenRule.evaluate(true, true, null, Patch.IMMERSIVE_AIRCRAFT));
        assertEquals(SplitscreenRule.Decision.APPLY,
                SplitscreenRule.evaluate(true, true, "  ", Patch.IMMERSIVE_AIRCRAFT));
    }
}
