# Control Flex × Split Screen

A compatibility add-on for [ControlFlex](https://www.curseforge.com/minecraft/mc-mods/control-flex) that keeps modded inputs working when the window is unfocused.

## What It Does

Some mods stop reading input when the Minecraft window loses focus: they check `Minecraft.isWindowActive()` and return early, so controller inputs delivered by ControlFlex are ignored even when **Pause on Lost Focus** is turned off (splitscreen / background play).

This add-on patches those mod-specific focus checks so they keep working while the window is unfocused. It only activates while **Pause on Lost Focus** is OFF; with the default setting it changes nothing.

## Supported Mods

| Mod | Supported Versions | What Is Patched |
|---|---|---|
| Immersive Aircraft | 26.1.2, 1.6.0–1.x (1.8.0 verified) | `AircraftInput` and `MouseFlight` input focus checks |
