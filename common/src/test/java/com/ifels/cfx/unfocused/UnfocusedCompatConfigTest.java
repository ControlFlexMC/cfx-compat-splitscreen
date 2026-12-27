package com.ifels.cfx.unfocused;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UnfocusedCompatConfigTest {

    @Test
    void defaultsEnableEverything() {
        UnfocusedCompatConfig config = UnfocusedCompatConfig.defaults();
        assertTrue(config.enabled());
        assertTrue(config.isPatchEnabled(Patch.IMMERSIVE_AIRCRAFT));
        assertTrue(config.patchStates().containsKey("immersive_aircraft"));
    }

    @Test
    void globalSwitchDisablesAllPatches() {
        UnfocusedCompatConfig config = UnfocusedCompatConfig.fromJson("{\"enabled\": false}");
        assertFalse(config.enabled());
        assertFalse(config.isPatchEnabled(Patch.IMMERSIVE_AIRCRAFT));
    }

    @Test
    void perModSwitchDisablesOnlyThatPatch() {
        UnfocusedCompatConfig config = UnfocusedCompatConfig.fromJson(
                "{\"enabled\": true, \"patches\": {\"immersive_aircraft\": false}}");
        assertTrue(config.enabled());
        assertFalse(config.isPatchEnabled(Patch.IMMERSIVE_AIRCRAFT));
    }

    @Test
    void missingOrUnknownKeysKeepDefaults() {
        UnfocusedCompatConfig config = UnfocusedCompatConfig.fromJson(
                "{\"patches\": {\"some_future_mod\": false}}");
        assertTrue(config.enabled());
        assertTrue(config.isPatchEnabled(Patch.IMMERSIVE_AIRCRAFT));
    }

    @Test
    void malformedJsonFallsBackToDefaults() {
        UnfocusedCompatConfig config = UnfocusedCompatConfig.fromJson("{not json");
        assertTrue(config.enabled());
        assertTrue(config.isPatchEnabled(Patch.IMMERSIVE_AIRCRAFT));

        UnfocusedCompatConfig nonObject = UnfocusedCompatConfig.fromJson("[1, 2, 3]");
        assertTrue(nonObject.enabled());
        assertTrue(nonObject.isPatchEnabled(Patch.IMMERSIVE_AIRCRAFT));
    }

    @Test
    void roundTripsThroughPrettyJson() {
        UnfocusedCompatConfig original = UnfocusedCompatConfig.fromJson(
                "{\"enabled\": true, \"patches\": {\"immersive_aircraft\": false}}");
        UnfocusedCompatConfig parsed = UnfocusedCompatConfig.fromJson(original.toPrettyJson());
        assertTrue(parsed.enabled());
        assertFalse(parsed.isPatchEnabled(Patch.IMMERSIVE_AIRCRAFT));
    }

    @Test
    void missingFileIsCreatedWithDefaults(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("config").resolve(UnfocusedCompatConfig.FILE_NAME);
        UnfocusedCompatConfig config = UnfocusedCompatConfig.loadOrCreate(file);

        assertTrue(Files.exists(file));
        assertTrue(config.enabled());
        assertTrue(config.isPatchEnabled(Patch.IMMERSIVE_AIRCRAFT));

        String written = Files.readString(file, StandardCharsets.UTF_8);
        assertTrue(written.contains("\"immersive_aircraft\": true"));
        assertTrue(written.contains("\"enabled\": true"));
    }

    @Test
    void existingFileIsRead(@TempDir Path dir) throws Exception {
        Path file = dir.resolve(UnfocusedCompatConfig.FILE_NAME);
        Files.writeString(file,
                "{\"enabled\": true, \"patches\": {\"immersive_aircraft\": false}}",
                StandardCharsets.UTF_8);

        UnfocusedCompatConfig config = UnfocusedCompatConfig.loadOrCreate(file);
        assertTrue(config.enabled());
        assertFalse(config.isPatchEnabled(Patch.IMMERSIVE_AIRCRAFT));
    }
}
