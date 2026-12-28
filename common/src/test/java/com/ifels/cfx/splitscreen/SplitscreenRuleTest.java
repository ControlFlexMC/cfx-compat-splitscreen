package com.ifels.cfx.splitscreen;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SplitscreenRuleTest {

    private static final PatchVariant IMMERSIVE_AIRCRAFT_V1 =
            Patch.IMMERSIVE_AIRCRAFT.variants().get(0);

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
                SplitscreenRule.evaluate(false, true, "1.8.0+1.21.1", IMMERSIVE_AIRCRAFT_V1));
    }

    @Test
    void absentModSkips() {
        assertEquals(SplitscreenRule.Decision.SKIP_ABSENT,
                SplitscreenRule.evaluate(true, false, null, IMMERSIVE_AIRCRAFT_V1));
    }

    @Test
    void unsupportedVersionSkips() {
        assertEquals(SplitscreenRule.Decision.SKIP_VERSION,
                SplitscreenRule.evaluate(true, true, "2.1.0+1.21.1", IMMERSIVE_AIRCRAFT_V1));
        assertEquals(SplitscreenRule.Decision.SKIP_VERSION,
                SplitscreenRule.evaluate(true, true, "1.5.2+1.21.1", IMMERSIVE_AIRCRAFT_V1));
    }

    @Test
    void supportedVersionApplies() {
        assertEquals(SplitscreenRule.Decision.APPLY,
                SplitscreenRule.evaluate(true, true, "1.8.0+1.21.1", IMMERSIVE_AIRCRAFT_V1));
        assertEquals(SplitscreenRule.Decision.APPLY,
                SplitscreenRule.evaluate(true, true, "1.6.0", IMMERSIVE_AIRCRAFT_V1));
    }

    @Test
    void unknownVersionAppliesBestEffort() {
        assertEquals(SplitscreenRule.Decision.APPLY,
                SplitscreenRule.evaluate(true, true, null, IMMERSIVE_AIRCRAFT_V1));
        assertEquals(SplitscreenRule.Decision.APPLY,
                SplitscreenRule.evaluate(true, true, "  ", IMMERSIVE_AIRCRAFT_V1));
    }

    @Test
    void differentVariantsCoverDifferentVersionWindows() {
        PatchVariant v2 = new PatchVariant(
                "com.ifels.cfx.splitscreen.mixin.immersiveaircraft.v2.",
                "immersive_aircraft/client/NewAircraftInput.class",
                "2.0.0",
                "3.0.0");

        // Same installed version: v1 window rejects it, v2 window accepts it.
        assertEquals(SplitscreenRule.Decision.SKIP_VERSION,
                SplitscreenRule.evaluate(true, true, "2.1.0+1.21.1", IMMERSIVE_AIRCRAFT_V1));
        assertEquals(SplitscreenRule.Decision.APPLY,
                SplitscreenRule.evaluate(true, true, "2.1.0+1.21.1", v2));

        // And the reverse for the 1.x line.
        assertEquals(SplitscreenRule.Decision.APPLY,
                SplitscreenRule.evaluate(true, true, "1.8.0+1.21.1", IMMERSIVE_AIRCRAFT_V1));
        assertEquals(SplitscreenRule.Decision.SKIP_VERSION,
                SplitscreenRule.evaluate(true, true, "1.8.0+1.21.1", v2));
    }
}
