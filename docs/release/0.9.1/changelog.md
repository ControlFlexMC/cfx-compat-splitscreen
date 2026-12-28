> [中文版](changelog.zh.md)

## 0.9.1 — First Release

Keep modded controller inputs working while the Minecraft window is unfocused (splitscreen / background play). Requires ControlFlex 0.9.1+ and Minecraft 1.21.1; only active while **Pause on Lost Focus** is OFF (F3+P).

### Added

*   **Immersive Aircraft support** (1.21.1, 1.6.0–1.x, NeoForge & Fabric) — flight controls keep working when the window loses focus.
*   **Version-aware patches** — a patch applies only when the mod is installed and its version matches; missing or changed targets are skipped safely instead of crashing.
*   **Config switches** — `config/controlflex/compat/compat-splitscreen.json` offers global and per-mod toggles (restart to apply).
