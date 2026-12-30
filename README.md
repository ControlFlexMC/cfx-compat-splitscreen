# cfx-compat-splitscreen

Splitscreen input compatibility add-on for [ControlFlex](https://www.curseforge.com/minecraft/mc-mods/control-flex) — keeps modded controller inputs working while the Minecraft window is unfocused (Pause on Lost Focus OFF), for splitscreen and background play.

[中文文档](README_ZH.md)

Supports **NeoForge** and **Fabric** on Minecraft **26.1.2**.

## Why a separate mod

Some mods gate their input handling on `Minecraft.isWindowActive()`. Once the window loses focus they stop reading keys — including controller inputs delivered by ControlFlex — even though the player chose **Pause on Lost Focus: OFF** so a splitscreen or background instance keeps running. Lifting that gate means patching the mod's own classes, which belongs neither in ControlFlex core nor in every player's default install. This add-on carries those patches in one optional jar: each patch is version-checked, individually switchable and fail-soft.

## Supported patches

| Mod | Tested / supported versions | What is relaxed |
|---|---|---|
| Immersive Aircraft | 26.1.2, `1.6.0 <= x < 2.0.0` (verified with 1.8.0+26.1.2) | `AircraftInput.strength` / `throttle`, `MouseFlight.tick` / `yawInput` / `pitchInput`: only the `Minecraft.isWindowActive()` call |

Nothing else is changed: `screen != null` checks, pause handling, rendering and vehicle logic stay untouched.

## How it works

* Every patch is a client mixin against the target mod's class, with `@Pseudo` and `require = 0` so a missing or changed method disables the injection instead of crashing.
* Patches are split into version-windowed `PatchVariant`s: each variant owns a mixin sub-package, its own fallback probe resource and a `[min, max)` version window. One mod can therefore carry different rules for different versions (even when a target class is renamed); only the variant whose window matches applies.
* `SplitscreenMixinPlugin` decides at startup whether each patch applies: enabled in the config, target mod installed, version inside the supported range. Every decision is logged (`applying …` / `skipping …`).
* `FocusCompat` evaluates the relaxed check at runtime: an actually focused window always stays active, and an unfocused window only counts as active while the vanilla option **Pause on Lost Focus** is OFF (`pauseOnLostFocus:false` in `options.txt`, toggled in-game with F3+P). With the default option the mod changes nothing.
* ControlFlex (0.9.1+) is a required dependency in the loader metadata. The add-on itself does not call ControlFlex classes or its API — it only relies on the vanilla Pause on Lost Focus option — so the patch logic stays independent of ControlFlex internals.

## Configuration

`config/controlflex/compat/compat-splitscreen.json` is created with defaults on first launch:

```json
{
  "enabled": true,
  "patches": {
    "immersive_aircraft": true
  }
}
```

* `enabled` — global master switch.
* `patches.<mod_id>` — per-mod switch; keys missing from an existing file fall back to their default (`true`), so new patches arrive enabled.
* Changes take effect after restarting the game.

## Verification log lines

Filter the log for `cfx_compat_splitscreen`:

```
[cfx_compat_splitscreen] mixin plugin loaded — enabled=true, patches={immersive_aircraft=true}
[cfx_compat_splitscreen] applying AircraftInputFocusMixin for Immersive Aircraft 1.8.0+26.1.2 (source=...) -> immersive_aircraft.client.AircraftInput
[cfx_compat_splitscreen] applying MouseFlightFocusMixin for Immersive Aircraft 1.8.0+26.1.2 (source=...) -> immersive_aircraft.client.MouseFlight
```

`skipping …` lines explain why a patch did not apply (disabled in config, mod absent, unsupported version).

## Requirements

| | |
|---|---|
| Minecraft | 26.1.2 (client only) |
| Java | 25 |
| Loader | NeoForge 26.1.2+ / Fabric Loader 0.20.1+ |
| ControlFlex | 0.9.1+ (required) |
| Immersive Aircraft | 26.1.2, 1.6.0–1.x (optional; required for that patch) |

## Limitations

* Only the listed mods are patched. Mods that read raw GLFW state (`glfwGetKey`) or listen to GLFW focus events directly are out of scope, and mods that call `isWindowActive()` for non-input reasons are intentionally not touched.
* Immersive Aircraft's `KeyboardHandlerMixin` (Ctrl + number seat switching) is not patched; that hotkey still needs a focused window.
* Upstream fixes are preferred. If Immersive Aircraft relaxes its own focus check, this patch can simply be turned off.
* A game restart is required after editing the config or installing/removing the target mod so the mixins are re-evaluated.

## Project layout

```
common/     shared config, decision rules, mod lookup, conditional mixin plugin and patches
neoforge/   @Mod entry, neoforge.mods.toml, pack.mcmeta, NeoForge mixin config
fabric/     ClientModInitializer entry, fabric.mod.json
tools/      per-loader build + deploy scripts
```

Only the entry point, mod metadata and mixin config differ per loader; the patch code is byte-identical.

## Building

```bash
./gradlew :neoforge:build   # jar in neoforge/build/libs/
./gradlew :fabric:build     # jar in fabric/build/libs/
./gradlew test              # shared unit tests, run on both loaders

tools/build-neoforge.sh     # build + deploy NeoForge jar to $MC_26_1_2_NEOFORGE_PATH/mods
tools/build-fabric.sh       # build + deploy Fabric jar to $MC_26_1_2_FABRIC_PATH/mods
```

The instance env var name follows the Minecraft version (`26.1.2` → `MC_26_1_2_<LOADER>_PATH`). `MC_26_1_2_NEOFORGE_PATH` / `MC_26_1_2_FABRIC_PATH` point at the instance's `minecraft` game directory. The 26.x Fabric build skips Loom (the game is unobfuscated) and downloads the Mojang client jar directly for compilation. `--release` adds a copy to `$RELEASE_DEPLOY_PATH`; `--clean` runs `clean` first.
