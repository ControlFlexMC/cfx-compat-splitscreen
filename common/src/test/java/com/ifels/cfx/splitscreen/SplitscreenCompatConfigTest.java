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
    void defaultsAreEnabledWithNoPatches() {
        SplitscreenCompatConfig config = SplitscreenCompatConfig.defaults();
        assertTrue(config.enabled());
        assertTrue(config.patchStates().isEmpty());
    }

    @Test
    void globalSwitchDisablesEverything() {
        SplitscreenCompatConfig config = SplitscreenCompatConfig.fromJson("{\"enabled\": false}");
        assertFalse(config.enabled());
        assertTrue(config.patchStates().isEmpty());
    }

    @Test
    void unknownPatchKeysAreIgnored() {
        SplitscreenCompatConfig config = SplitscreenCompatConfig.fromJson(
                "{\"enabled\": true, \"patches\": {\"some_future_mod\": false}}");
        assertTrue(config.enabled());
        assertFalse(config.patchStates().containsKey("some_future_mod"));
        assertTrue(config.patchStates().isEmpty());
    }

    @Test
    void malformedJsonFallsBackToDefaults() {
        SplitscreenCompatConfig config = SplitscreenCompatConfig.fromJson("{not json");
        assertTrue(config.enabled());
        assertTrue(config.patchStates().isEmpty());

        SplitscreenCompatConfig nonObject = SplitscreenCompatConfig.fromJson("[1, 2, 3]");
        assertTrue(nonObject.enabled());
        assertTrue(nonObject.patchStates().isEmpty());
    }

    @Test
    void roundTripsThroughPrettyJson() {
        SplitscreenCompatConfig original = SplitscreenCompatConfig.fromJson("{\"enabled\": false}");
        String json = original.toPrettyJson();
        assertTrue(json.contains("\"enabled\": false"));
        assertTrue(json.contains("\"patches\": {}"));

        SplitscreenCompatConfig parsed = SplitscreenCompatConfig.fromJson(json);
        assertFalse(parsed.enabled());
        assertTrue(parsed.patchStates().isEmpty());
    }

    @Test
    void missingFileIsCreatedWithDefaults(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("config").resolve(SplitscreenCompatConfig.FILE_NAME);
        SplitscreenCompatConfig config = SplitscreenCompatConfig.loadOrCreate(file);

        assertTrue(Files.exists(file));
        assertTrue(config.enabled());
        assertTrue(config.patchStates().isEmpty());

        String written = Files.readString(file, StandardCharsets.UTF_8);
        assertTrue(written.contains("\"enabled\": true"));
        assertTrue(written.contains("\"patches\": {}"));
    }

    @Test
    void existingFileIsRead(@TempDir Path dir) throws Exception {
        Path file = dir.resolve(SplitscreenCompatConfig.FILE_NAME);
        Files.writeString(file, "{\"enabled\": false}", StandardCharsets.UTF_8);

        SplitscreenCompatConfig config = SplitscreenCompatConfig.loadOrCreate(file);
        assertFalse(config.enabled());
        assertTrue(config.patchStates().isEmpty());
    }
}
