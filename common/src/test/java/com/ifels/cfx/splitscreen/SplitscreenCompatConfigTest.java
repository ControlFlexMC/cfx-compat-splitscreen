package com.ifels.cfx.splitscreen;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SplitscreenCompatConfigTest {

    @Test
    void defaultPathLivesUnderControlFlexCompatDir() {
        String previous = System.getProperty(SplitscreenCompatConfig.PATH_PROPERTY);
        System.clearProperty(SplitscreenCompatConfig.PATH_PROPERTY);
        try {
            assertEquals(Path.of("config", "controlflex", "compat", SplitscreenCompatConfig.FILE_NAME),
                    SplitscreenCompatConfig.defaultPath());
        } finally {
            if (previous != null) {
                System.setProperty(SplitscreenCompatConfig.PATH_PROPERTY, previous);
            }
        }
    }

    @Test
    void defaultsEnableEverything() {
        SplitscreenCompatConfig config = SplitscreenCompatConfig.defaults();
        assertTrue(config.enabled());
        assertTrue(config.isPatchEnabled(Patch.IMMERSIVE_AIRCRAFT));
        assertTrue(config.patchStates().containsKey("immersive_aircraft"));
    }

    @Test
    void globalSwitchDisablesAllPatches() {
        SplitscreenCompatConfig config = SplitscreenCompatConfig.fromJson("{\"enabled\": false}");
        assertFalse(config.enabled());
        assertFalse(config.isPatchEnabled(Patch.IMMERSIVE_AIRCRAFT));
    }

    @Test
    void perModSwitchDisablesOnlyThatPatch() {
        SplitscreenCompatConfig config = SplitscreenCompatConfig.fromJson(
                "{\"enabled\": true, \"patches\": {\"immersive_aircraft\": false}}");
        assertTrue(config.enabled());
        assertFalse(config.isPatchEnabled(Patch.IMMERSIVE_AIRCRAFT));
    }

    @Test
    void missingOrUnknownKeysKeepDefaults() {
        SplitscreenCompatConfig config = SplitscreenCompatConfig.fromJson(
                "{\"patches\": {\"some_future_mod\": false}}");
        assertTrue(config.enabled());
        assertTrue(config.isPatchEnabled(Patch.IMMERSIVE_AIRCRAFT));
    }

    @Test
    void malformedJsonFallsBackToDefaults() {
        SplitscreenCompatConfig config = SplitscreenCompatConfig.fromJson("{not json");
        assertTrue(config.enabled());
        assertTrue(config.isPatchEnabled(Patch.IMMERSIVE_AIRCRAFT));

        SplitscreenCompatConfig nonObject = SplitscreenCompatConfig.fromJson("[1, 2, 3]");
        assertTrue(nonObject.enabled());
        assertTrue(nonObject.isPatchEnabled(Patch.IMMERSIVE_AIRCRAFT));
    }

    @Test
    void roundTripsThroughPrettyJson() {
        SplitscreenCompatConfig original = SplitscreenCompatConfig.fromJson(
                "{\"enabled\": true, \"patches\": {\"immersive_aircraft\": false}}");
        SplitscreenCompatConfig parsed = SplitscreenCompatConfig.fromJson(original.toPrettyJson());
        assertTrue(parsed.enabled());
        assertFalse(parsed.isPatchEnabled(Patch.IMMERSIVE_AIRCRAFT));
    }

    @Test
    void missingFileIsCreatedWithDefaults(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("config").resolve(SplitscreenCompatConfig.FILE_NAME);
        SplitscreenCompatConfig config = SplitscreenCompatConfig.loadOrCreate(file);

        assertTrue(Files.exists(file));
        assertTrue(config.enabled());
        assertTrue(config.isPatchEnabled(Patch.IMMERSIVE_AIRCRAFT));

        String written = Files.readString(file, StandardCharsets.UTF_8);
        assertTrue(written.contains("\"immersive_aircraft\": true"));
        assertTrue(written.contains("\"enabled\": true"));
    }

    @Test
    void existingFileIsRead(@TempDir Path dir) throws Exception {
        Path file = dir.resolve(SplitscreenCompatConfig.FILE_NAME);
        Files.writeString(file,
                "{\"enabled\": true, \"patches\": {\"immersive_aircraft\": false}}",
                StandardCharsets.UTF_8);

        SplitscreenCompatConfig config = SplitscreenCompatConfig.loadOrCreate(file);
        assertTrue(config.enabled());
        assertFalse(config.isPatchEnabled(Patch.IMMERSIVE_AIRCRAFT));
    }
}
