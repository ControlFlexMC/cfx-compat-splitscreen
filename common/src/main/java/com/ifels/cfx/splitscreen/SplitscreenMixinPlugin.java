package com.ifels.cfx.splitscreen;

import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/**
 * Conditionally applies each mod patch variant.
 *
 * <p>Mixin decisions are taken when the target classes load, so they cannot live in a mod entry
 * point. For every mixin in our config that belongs to a {@link PatchVariant}, this plugin
 * checks:</p>
 * <ol>
 *   <li>the patch is enabled in {@code config/controlflex/compat/compat-splitscreen.json} (global and per-mod);</li>
 *   <li>the target mod is installed (Fabric/NeoForge lookup, variant resource fallback);</li>
 *   <li>the installed version is inside the variant's verified window.</li>
 * </ol>
 *
 * <p>Every decision is logged once at startup so a support log immediately shows whether a patch
 * variant actually applied.</p>
 */
public final class SplitscreenMixinPlugin implements IMixinConfigPlugin {

    private static final Logger LOGGER = LoggerFactory.getLogger(SplitscreenCompat.MOD_ID);

    @Override
    public void onLoad(String mixinPackage) {
        SplitscreenCompatConfig config = SplitscreenCompatConfig.get();
        LOGGER.info("[{}] mixin plugin loaded — enabled={}, patches={}",
                SplitscreenCompat.MOD_ID, config.enabled(), config.patchStates());
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        Patch.MixinOwner owner = Patch.ownerOf(mixinClassName);
        if (owner == null) {
            return true;
        }
        Patch patch = owner.patch();
        PatchVariant variant = owner.variant();
        String mixinName = mixinClassName.substring(mixinClassName.lastIndexOf('.') + 1);
        SplitscreenCompatConfig config = SplitscreenCompatConfig.get();
        boolean enabledByConfig = config.isPatchEnabled(patch);
        ModPresence.Info info = ModPresence.lookup(patch.modId(), variant.probeResource());
        SplitscreenRule.Decision decision =
                SplitscreenRule.evaluate(enabledByConfig, info.present(), info.version(), variant);

        switch (decision) {
            case APPLY -> {
                LOGGER.info("[{}] applying {} for {} {} (source={}) -> {}",
                        SplitscreenCompat.MOD_ID, mixinName, patch.displayName(),
                        info.version() == null ? "unknown version" : info.version(),
                        info.source(), targetClassName);
                return true;
            }
            case SKIP_DISABLED -> LOGGER.info(
                    "[{}] skipping {} — patch '{}' is disabled in the config",
                    SplitscreenCompat.MOD_ID, mixinName, patch.modId());
            case SKIP_ABSENT -> LOGGER.info(
                    "[{}] skipping {} — {} ({}) is not installed",
                    SplitscreenCompat.MOD_ID, mixinName, patch.displayName(), patch.modId());
            case SKIP_VERSION -> LOGGER.warn(
                    "[{}] skipping {} — {} version {} is outside supported range [{}, {})",
                    SplitscreenCompat.MOD_ID, mixinName, patch.displayName(), info.version(),
                    variant.minVersionInclusive(), variant.maxVersionExclusive());
            default -> {
                // unreachable
            }
        }
        return false;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
