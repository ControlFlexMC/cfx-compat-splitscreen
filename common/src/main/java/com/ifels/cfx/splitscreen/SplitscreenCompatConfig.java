package com.ifels.cfx.splitscreen;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Runtime configuration at {@code config/controlflex/compat/compat-splitscreen.json}.
 *
 * <pre>{@code
 * {
 *   "enabled": true,
 *   "patches": {
 *     "immersive_aircraft": true
 *   }
 * }
 * }</pre>
 *
 * <p>Loaded once when mixins are set up. Missing keys fall back to defaults so adding a new patch
 * later does not require users to edit their existing file. Read-only use after construction;
 * changes require a game restart.</p>
 */
public final class SplitscreenCompatConfig {

    public static final String FILE_NAME = "compat-splitscreen.json";
    /** Optional override of the config path, useful for testing. */
    public static final String PATH_PROPERTY = "cfx.compat.splitscreen.config";

    private static final Logger LOGGER = LoggerFactory.getLogger(SplitscreenCompat.MOD_ID);
    private static volatile SplitscreenCompatConfig current;

    private final boolean enabled;
    private final Map<String, Boolean> patches;

    private SplitscreenCompatConfig(boolean enabled, Map<String, Boolean> patches) {
        this.enabled = enabled;
        this.patches = Collections.unmodifiableMap(new LinkedHashMap<>(patches));
    }

    public static SplitscreenCompatConfig defaults() {
        Map<String, Boolean> patches = new LinkedHashMap<>();
        for (Patch patch : Patch.values()) {
            patches.put(patch.modId(), true);
        }
        return new SplitscreenCompatConfig(true, patches);
    }

    /** Returns the process-wide config, loading or creating the file on first use. */
    public static SplitscreenCompatConfig get() {
        SplitscreenCompatConfig config = current;
        if (config == null) {
            synchronized (SplitscreenCompatConfig.class) {
                config = current;
                if (config == null) {
                    config = loadOrCreate(defaultPath());
                    current = config;
                }
            }
        }
        return config;
    }

    public static Path defaultPath() {
        String override = System.getProperty(PATH_PROPERTY);
        if (override != null && !override.isBlank()) {
            return Path.of(override);
        }
        // Both launchers run with the game directory as the working directory.
        // Lives beside ControlFlex's compat config layers; ControlFlex only scans the
        // default/mods/pack/user sub-directories, so this file is ignored by its loader.
        return Path.of("config", "controlflex", "compat", FILE_NAME);
    }

    public static SplitscreenCompatConfig loadOrCreate(Path path) {
        try {
            if (!Files.exists(path)) {
                SplitscreenCompatConfig fresh = defaults();
                fresh.writeDefault(path);
                LOGGER.info("[{}] created default config at {}", SplitscreenCompat.MOD_ID, path.toAbsolutePath());
                return fresh;
            }
            return fromJson(Files.readString(path, StandardCharsets.UTF_8));
        } catch (Exception e) {
            LOGGER.warn("[{}] could not load config {} — using defaults ({})",
                    SplitscreenCompat.MOD_ID, path, e.toString());
            return defaults();
        }
    }

    /** Parses JSON leniently; malformed input falls back to defaults with a warning. */
    public static SplitscreenCompatConfig fromJson(String json) {
        try {
            JsonElement root = JsonParser.parseString(json);
            if (root == null || !root.isJsonObject()) {
                LOGGER.warn("[{}] config root is not a JSON object — using defaults", SplitscreenCompat.MOD_ID);
                return defaults();
            }
            JsonObject obj = root.getAsJsonObject();

            boolean enabled = true;
            JsonElement enabledEl = obj.get("enabled");
            if (enabledEl != null && enabledEl.isJsonPrimitive() && enabledEl.getAsJsonPrimitive().isBoolean()) {
                enabled = enabledEl.getAsBoolean();
            }

            Map<String, Boolean> patches = new LinkedHashMap<>(defaults().patches);
            JsonElement patchesEl = obj.get("patches");
            if (patchesEl != null && patchesEl.isJsonObject()) {
                JsonObject patchObj = patchesEl.getAsJsonObject();
                for (String key : patches.keySet()) {
                    JsonElement value = patchObj.get(key);
                    if (value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isBoolean()) {
                        patches.put(key, value.getAsBoolean());
                    }
                }
            }
            return new SplitscreenCompatConfig(enabled, patches);
        } catch (Exception e) {
            LOGGER.warn("[{}] malformed config JSON — using defaults ({})", SplitscreenCompat.MOD_ID, e.toString());
            return defaults();
        }
    }

    private void writeDefault(Path path) {
        try {
            Path parent = path.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(path, toPrettyJson(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOGGER.warn("[{}] could not write default config {} ({})",
                    SplitscreenCompat.MOD_ID, path, e.toString());
        }
    }

    public String toPrettyJson() {
        JsonObject root = new JsonObject();
        root.addProperty("enabled", enabled);
        JsonObject patchObj = new JsonObject();
        for (Map.Entry<String, Boolean> entry : patches.entrySet()) {
            patchObj.addProperty(entry.getKey(), entry.getValue());
        }
        root.add("patches", patchObj);
        return new GsonBuilder().setPrettyPrinting().create().toJson(root) + System.lineSeparator();
    }

    public boolean enabled() {
        return enabled;
    }

    /** True only when the global switch and this mod's patch are both enabled. */
    public boolean isPatchEnabled(Patch patch) {
        return enabled && patches.getOrDefault(patch.modId(), true);
    }

    public Map<String, Boolean> patchStates() {
        return patches;
    }
}
