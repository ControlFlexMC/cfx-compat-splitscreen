> [中文版](changelog.zh.md)

## 0.9.1 — First Release

Keep modded controller inputs working while the Minecraft window is unfocused (splitscreen / background play).

### Added

*   **Immersive Aircraft support** (1.21.1, 1.6.0–1.x, NeoForge & Fabric) — flight controls no longer stop when the window loses focus: `AircraftInput` and `MouseFlight` focus checks are relaxed while **Pause on Lost Focus** is OFF.
*   **Conditional, version-aware patches** — each patched mod carries version-windowed mixin sets (`PatchVariant`). A patch only applies when the mod is installed and its version is inside the verified range; every decision is logged (`applying …` / `skipping …`).
*   **Config switches** — `config/controlflex/compat/compat-splitscreen.json` offers a global switch and a per-mod switch; changes take effect after a restart.
*   **Fail-soft mixins** — missing mods or changed methods skip the injection instead of crashing.

### Notes

*   Requires **ControlFlex 0.9.1+** and **Minecraft 1.21.1** (NeoForge 21.1+ / Fabric Loader 0.19.5+). Client-side only.
*   Immersive Aircraft is optional — without it the add-on is inert.
*   Only active while **Pause on Lost Focus** is OFF (F3+P). With the default setting nothing changes.
*   Immersive Aircraft actions have no default controller bindings; bind them in ControlFlex's binding screen.
*   Only the listed mods are patched.
