package com.ifels.cfx.unfocused;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UnfocusedRuleTest {

    @Test
    void focusedWindowStaysActiveRegardlessOfSettings() {
        assertTrue(UnfocusedRule.inputActive(true, true, true));
        assertTrue(UnfocusedRule.inputActive(true, false, false));
    }

    @Test
    void unfocusedWindowBecomesActiveOnlyWhenPatchOnAndPauseOff() {
        assertTrue(UnfocusedRule.inputActive(false, true, false));
        assertFalse(UnfocusedRule.inputActive(false, true, true));
        assertFalse(UnfocusedRule.inputActive(false, false, false));
    }

    @Test
    void disabledConfigSkipsEvenWhenModIsPresent() {
        assertEquals(UnfocusedRule.Decision.SKIP_DISABLED,
                UnfocusedRule.evaluate(false, true, "1.8.0+1.21.1", Patch.IMMERSIVE_AIRCRAFT));
    }

    @Test
    void absentModSkips() {
        assertEquals(UnfocusedRule.Decision.SKIP_ABSENT,
                UnfocusedRule.evaluate(true, false, null, Patch.IMMERSIVE_AIRCRAFT));
    }

    @Test
    void unsupportedVersionSkips() {
        assertEquals(UnfocusedRule.Decision.SKIP_VERSION,
                UnfocusedRule.evaluate(true, true, "2.1.0+1.21.1", Patch.IMMERSIVE_AIRCRAFT));
        assertEquals(UnfocusedRule.Decision.SKIP_VERSION,
                UnfocusedRule.evaluate(true, true, "1.5.2+1.21.1", Patch.IMMERSIVE_AIRCRAFT));
    }

    @Test
    void supportedVersionApplies() {
        assertEquals(UnfocusedRule.Decision.APPLY,
                UnfocusedRule.evaluate(true, true, "1.8.0+1.21.1", Patch.IMMERSIVE_AIRCRAFT));
        assertEquals(UnfocusedRule.Decision.APPLY,
                UnfocusedRule.evaluate(true, true, "1.6.0", Patch.IMMERSIVE_AIRCRAFT));
    }

    @Test
    void unknownVersionAppliesBestEffort() {
        assertEquals(UnfocusedRule.Decision.APPLY,
                UnfocusedRule.evaluate(true, true, null, Patch.IMMERSIVE_AIRCRAFT));
        assertEquals(UnfocusedRule.Decision.APPLY,
                UnfocusedRule.evaluate(true, true, "  ", Patch.IMMERSIVE_AIRCRAFT));
    }
}
