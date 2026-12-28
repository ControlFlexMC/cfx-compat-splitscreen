package com.ifels.cfx.splitscreen;

import java.util.Optional;
/**
 * Loader-neutral mod lookup used by {@link SplitscreenMixinPlugin} while mixins are being applied,
 * before any mod entry point has run.
 *
 * <p>Uses reflection so the common module has no compile-time dependency on Fabric Loader or
 * NeoForge. Falls back to a class-resource probe when neither API is ready yet.</p>
 */
public final class ModPresence {

    public record Info(boolean present, String version, String source) {
    }

    private ModPresence() {
    }

    public static Info lookup(String modId, String probeResource) {
        Info fabric = lookupFabric(modId);
        if (fabric != null) {
            return fabric;
        }
        Info neoForge = lookupNeoForge(modId);
        if (neoForge != null) {
            return neoForge;
        }
        return new Info(resourcePresent(probeResource), null, "resource");
    }

    private static Info lookupFabric(String modId) {
        try {
            Class<?> loaderApi = Class.forName("net.fabricmc.loader.api.FabricLoader");
            Object loader = loaderApi.getMethod("getInstance").invoke(null);
            boolean present = Boolean.TRUE.equals(
                    loaderApi.getMethod("isModLoaded", String.class).invoke(loader, modId));
            if (!present) {
                return new Info(false, null, "fabric");
            }
            String version = null;
            try {
                Object containerOpt = loaderApi.getMethod("getModContainer", String.class).invoke(loader, modId);
                if (containerOpt instanceof Optional<?> opt && opt.isPresent()) {
                    Class<?> containerApi = Class.forName("net.fabricmc.loader.api.ModContainer");
                    Object metadata = containerApi.getMethod("getMetadata").invoke(opt.get());
                    Class<?> metadataApi = Class.forName("net.fabricmc.loader.api.metadata.ModMetadata");
                    Object versionObj = metadataApi.getMethod("getVersion").invoke(metadata);
                    Class<?> versionApi = Class.forName("net.fabricmc.loader.api.Version");
                    Object friendly = versionApi.getMethod("getFriendlyString").invoke(versionObj);
                    version = friendly == null ? null : friendly.toString();
                }
            } catch (Throwable ignored) {
                // Presence is known; version stays null and the patch is applied best-effort.
            }
            return new Info(true, version, "fabric");
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Info lookupNeoForge(String modId) {
        // During mixin config selection FML may not have published ModList yet; the loading list
        // is the earliest authoritative source and already knows every discovered mod file.
        try {
            Class<?> loadingApi = Class.forName("net.neoforged.fml.loading.LoadingModList");
            Object loading = loadingApi.getMethod("get").invoke(null);
            if (loading != null) {
                Object fileInfo = loadingApi.getMethod("getModFileById", String.class).invoke(loading, modId);
                if (fileInfo == null) {
                    return new Info(false, null, "neoforge-loading");
                }
                return new Info(true, neoforgeVersion(fileInfo), "neoforge-loading");
            }
        } catch (Throwable ignored) {
            // Fall through to the regular ModList lookup.
        }
        try {
            Class<?> modListApi = Class.forName("net.neoforged.fml.ModList");
            Object modList = modListApi.getMethod("get").invoke(null);
            if (modList == null) {
                return null;
            }
            Object fileInfo = modListApi.getMethod("getModFileById", String.class).invoke(modList, modId);
            if (fileInfo == null) {
                return new Info(false, null, "neoforge");
            }
            return new Info(true, neoforgeVersion(fileInfo), "neoforge");
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String neoforgeVersion(Object fileInfo) {
        try {
            Class<?> fileInfoApi = Class.forName("net.neoforged.neoforgespi.language.IModFileInfo");
            Object value = fileInfoApi.getMethod("versionString").invoke(fileInfo);
            return value == null ? null : value.toString();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean resourcePresent(String probeResource) {
        if (probeResource == null) {
            return false;
        }
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        if (cl == null) {
            cl = ModPresence.class.getClassLoader();
        }
        return cl != null && cl.getResource(probeResource) != null;
    }
}
