> [English](changelog.md)

## 0.9.1 — 首个版本

在 Minecraft 窗口失焦（分屏/后台游玩）时，保持模组化的手柄输入继续工作。

### 新增

*   **支持 Immersive Aircraft**（1.21.1，1.6.0–1.x，NeoForge 与 Fabric）—— 窗口失焦后飞行操作不再中断：在关闭 **失焦后暂停** 时，放宽 `AircraftInput` 与 `MouseFlight` 的窗口焦点检查。
*   **按版本条件加载的补丁** —— 每个被适配模组按版本窗口携带各自的 mixin 组（`PatchVariant`），只有模组已安装且版本落在已验证区间内才应用；每次判定都会写入日志（`applying …` / `skipping …`）。
*   **配置开关** —— `config/controlflex/compat/compat-splitscreen.json` 提供全局开关与按模组开关，修改后重启生效。
*   **安全降级** —— 目标模组缺失或方法变化时跳过注入，不会导致游戏崩溃。

### 注意

*   需要 **ControlFlex 0.9.1+** 与 **Minecraft 1.21.1**（NeoForge 21.1+ / Fabric Loader 0.19.5+），仅客户端。
*   Immersive Aircraft 为可选依赖，未安装时本模组不做任何事。
*   仅在 **失焦后暂停** 关闭（F3+P）时生效；默认设置下行为不变。
*   Immersive Aircraft 的按键没有默认手柄绑定，需要在 ControlFlex 的绑定界面中自行绑定。
*   只修补已列出的模组。
