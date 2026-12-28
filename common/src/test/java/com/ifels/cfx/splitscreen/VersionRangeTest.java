package com.ifels.cfx.splitscreen;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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
    void variantCarriesOwnWindowAndProbeResource() {
        PatchVariant v2 = new PatchVariant(
                "com.ifels.cfx.splitscreen.mixin.immersiveaircraft.v2.",
                "immersive_aircraft/client/NewAircraftInput.class",
                "2.0.0",
                "3.0.0");

        assertTrue(v2.supportsVersion("2.1.0+1.21.1"));
        assertFalse(v2.supportsVersion("1.8.0+1.21.1"));
        assertFalse(v2.supportsVersion("3.0.0+1.21.1"));
        assertEquals("immersive_aircraft/client/NewAircraftInput.class", v2.probeResource());
        assertTrue(v2.ownsMixin(
                "com.ifels.cfx.splitscreen.mixin.immersiveaircraft.v2.AircraftInputFocusMixin"));
        assertFalse(v2.ownsMixin(
                "com.ifels.cfx.splitscreen.mixin.immersiveaircraft.v1.AircraftInputFocusMixin"));
    }

    @Test
    void mixinClassNameMapsToOwningPatchAndVariant() {
        String v1Prefix = "com.ifels.cfx.splitscreen.mixin.immersiveaircraft.v1.";
        Patch.MixinOwner input = Patch.ownerOf(v1Prefix + "AircraftInputFocusMixin");
        Patch.MixinOwner flight = Patch.ownerOf(v1Prefix + "MouseFlightFocusMixin");

        assertNotNull(input);
        assertNotNull(flight);
        assertEquals(Patch.IMMERSIVE_AIRCRAFT, input.patch());
        assertEquals(Patch.IMMERSIVE_AIRCRAFT, flight.patch());
        assertEquals(input.variant(), flight.variant());
        assertEquals(0, Patch.IMMERSIVE_AIRCRAFT.variants().indexOf(input.variant()));
        assertEquals("immersive_aircraft/client/AircraftInput.class", input.variant().probeResource());

        // Unregistered v2 package, unrelated packages and null are not owned by any variant.
        assertNull(Patch.ownerOf("com.ifels.cfx.splitscreen.mixin.immersiveaircraft.v2.AircraftInputFocusMixin"));
        assertNull(Patch.ownerOf("com.ifels.cfx.splitscreen.mixin.SomeAccessor"));
        assertNull(Patch.ownerOf(null));
    }
}
