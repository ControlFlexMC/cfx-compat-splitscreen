package com.ifels.cfx.splitscreen;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VersionRangeTest {

    @Test
    void inclusiveLowerBoundAndExclusiveUpperBound() {
        assertTrue(VersionRange.contains("1.6.0", "1.6.0", "2.0.0"));
        assertFalse(VersionRange.contains("2.0.0", "1.6.0", "2.0.0"));
        assertTrue(VersionRange.contains("1.99.99", "1.6.0", "2.0.0"));
        assertFalse(VersionRange.contains("1.5.9", "1.6.0", "2.0.0"));
    }

    @Test
    void buildMetadataAndPrereleaseSuffixAreIgnored() {
        assertTrue(VersionRange.contains("1.8.0+1.21.1", "1.6.0", "2.0.0"));
        assertTrue(VersionRange.contains("1.8.0-beta.2", "1.6.0", "2.0.0"));
        assertTrue(VersionRange.contains("v1.7.0", "1.6.0", "2.0.0"));
    }

    @Test
    void parsesShortAndPaddedVersions() {
        assertArrayEquals(new int[]{1, 8, 0}, VersionRange.parse("1.8"));
        assertArrayEquals(new int[]{2, 0, 0}, VersionRange.parse("2"));
        assertArrayEquals(new int[]{1, 2, 3}, VersionRange.parse(" 1.2.3 "));
    }

    @Test
    void rejectsMalformedVersions() {
        assertNull(VersionRange.parse(null));
        assertNull(VersionRange.parse(""));
        assertNull(VersionRange.parse("abc"));
        assertNull(VersionRange.parse("1."));
        assertFalse(VersionRange.contains("garbage", "1.6.0", "2.0.0"));
    }

    @Test
    void immersiveAircraftPatchRange() {
        assertTrue(Patch.IMMERSIVE_AIRCRAFT.supportsVersion("1.8.0+1.21.1"));
        assertTrue(Patch.IMMERSIVE_AIRCRAFT.supportsVersion("1.6.0+1.21.1"));
        assertFalse(Patch.IMMERSIVE_AIRCRAFT.supportsVersion("1.5.2+1.21.1"));
        assertFalse(Patch.IMMERSIVE_AIRCRAFT.supportsVersion("2.0.0+1.21.1"));
    }

    @Test
    void mixinClassNameMapsToOwningPatch() {
        assertEquals(Patch.IMMERSIVE_AIRCRAFT, Patch.forMixin(
                "com.ifels.cfx.splitscreen.mixin.immersiveaircraft.AircraftInputFocusMixin"));
        assertEquals(Patch.IMMERSIVE_AIRCRAFT, Patch.forMixin(
                "com.ifels.cfx.splitscreen.mixin.immersiveaircraft.MouseFlightFocusMixin"));
        assertNull(Patch.forMixin("com.ifels.cfx.splitscreen.mixin.SomeAccessor"));
        assertNull(Patch.forMixin(null));
    }

    private static void assertEquals(Object expected, Object actual) {
        org.junit.jupiter.api.Assertions.assertEquals(expected, actual);
    }
}
