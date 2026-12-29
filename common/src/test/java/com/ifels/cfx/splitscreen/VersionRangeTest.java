package com.ifels.cfx.splitscreen;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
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
    void variantCarriesOwnWindowAndProbeResource() {
        PatchVariant v2 = new PatchVariant(
                "com.ifels.cfx.splitscreen.mixin.example.v2.",
                "example/client/NewInput.class",
                "2.0.0",
                "3.0.0");

        assertTrue(v2.supportsVersion("2.1.0+1.21.1"));
        assertFalse(v2.supportsVersion("1.8.0+1.21.1"));
        assertFalse(v2.supportsVersion("3.0.0+1.21.1"));
        assertEquals("example/client/NewInput.class", v2.probeResource());
        assertTrue(v2.ownsMixin(
                "com.ifels.cfx.splitscreen.mixin.example.v2.InputFocusMixin"));
        assertFalse(v2.ownsMixin(
                "com.ifels.cfx.splitscreen.mixin.example.v1.InputFocusMixin"));
    }

    @Test
    void noPatchesAreRegisteredOnThisBranch() {
        assertEquals(0, Patch.values().length);
        assertNull(Patch.ownerOf("com.ifels.cfx.splitscreen.mixin.example.v1.InputFocusMixin"));
        assertNull(Patch.ownerOf(null));
    }
}
