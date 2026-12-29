# cfx-compat-splitscreen

Splitscreen input compatibility add-on for [ControlFlex](https://www.curseforge.com/minecraft/mc-mods/control-flex) — keeps modded controller inputs working while the Minecraft window is unfocused (Pause on Lost Focus OFF), for splitscreen and background play.

[中文文档](README_ZH.md)

Supports **Forge** and **Fabric** on Minecraft **1.20.1**.

## Why a separate mod

Some mods gate their input handling on `Minecraft.isWindowActive()`. Once the window loses focus they stop reading keys — including controller inputs delivered by ControlFlex — even though the player chose **Pause on Lost Focus: OFF** so a splitscreen or background instance keeps running. Lifting that gate means patching the mod's own classes, which belongs neither in ControlFlex core nor in every player's default install. This add-on carries those patches in one optional jar: each patch is version-checked, individually switchable and fail-soft.

## Supported patches

No target-mod patches are registered on the 1.20.1 branch yet. The framework (version-windowed `Patch` / `PatchVariant` registry, config, mixin plugin and `FocusCompat`) is in place; new 1.20.1 targets are added by declaring a `Patch` constant and its mixins without touching the loader or plugin code.

Nothing else is changed: `screen != null` checks, pause handling, rendering and vehicle logic stay untouched.

## How it works

* Every patch is a client mixin against the target mod's class, with `@Pseudo` and `require = 0` so a missing or changed method disables the injection instead of crashing.
* Patches are split into version-windowed `PatchVariant`s: each variant owns a mixin sub-package, its own fallback probe resource and a `[min, max)` version window. One mod can therefore carry different rules for different versions (even when a target class is renamed); only the variant whose window matches applies.
* Once a patch registers its mixin config, `SplitscreenMixinPlugin` decides at startup whether each patch applies: enabled in the config, target mod installed, version inside the supported range. Every decision is logged (`applying …` / `skipping …`).
* `FocusCompat` evaluates the relaxed check at runtime: an actually focused window always stays active, and an unfocused window only counts as active while the vanilla option **Pause on Lost Focus** is OFF (`pauseOnLostFocus:false` in `options.txt`, toggled in-game with F3+P). With the default option the mod changes nothing.
* ControlFlex (0.9.1+) is a required dependency in the loader metadata. The add-on itself does not call ControlFlex classes or its API — it only relies on the vanilla Pause on Lost Focus option — so the patch logic stays independent of ControlFlex internals.

## Configuration

`config/controlflex/compat/compat-splitscreen.json` is created with defaults on first launch:

```json
{
  "enabled": true,
  "patches": {}
}
```

* `enabled` — global master switch.
* `patches.<mod_id>` — per-mod switch; keys missing from an existing file fall back to their default (`true`), so new patches arrive enabled.
* Changes take effect after restarting the game.

## Verification log lines

Filter the log for `cfx_compat_splitscreen`:

```
[cfx_compat_splitscreen] Forge entry ready — config enabled=true, patches={}; patches only activate while Pause on Lost Focus is OFF
```

Once patches are registered, applying ones log `applying …`; `skipping …` lines explain why a patch did not apply (disabled in config, mod absent, unsupported version).

## Requirements

| | |
|---|---|
| Minecraft | 1.20.1 (client only) |
| Loader | Forge 47+ / Fabric Loader 0.15.11+ |
| ControlFlex | 0.9.1+ (required) |

## Limitations

* Only the listed mods are patched. Mods that read raw GLFW state (`glfwGetKey`) or listen to GLFW focus events directly are out of scope, and mods that call `isWindowActive()` for non-input reasons are intentionally not touched.
* A game restart is required after editing the config or installing/removing the target mod so the mixins are re-evaluated.

## Project layout

```
common/     shared config, decision rules, mod lookup, conditional mixin plugin and patches
forge/      @Mod entry, mods.toml, pack.mcmeta, Forge mixin setup
fabric/     ClientModInitializer entry, fabric.mod.json
tools/      per-loader build + deploy scripts
```

Only the entry point, mod metadata and mixin config differ per loader; the patch code is byte-identical.

## Building

```bash
./gradlew :forge:build      # jar in forge/build/libs/
./gradlew :fabric:build     # jar in fabric/build/libs/
./gradlew test              # shared unit tests, run on both loaders

tools/build-forge.sh        # build + deploy Forge jar to $MC_1_20_1_FORGE_PATH/mods
tools/build-fabric.sh       # build + deploy Fabric jar to $MC_1_20_1_FABRIC_PATH/mods
```

`MC_1_20_1_FORGE_PATH` / `MC_1_20_1_FABRIC_PATH` point at the instance's `minecraft` game directory. `--release` adds a copy to `$RELEASE_DEPLOY_PATH`; `--clean` runs `clean` first.
