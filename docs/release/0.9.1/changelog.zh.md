> [English](changelog.md)

## 0.9.1 — 首个版本

在 Minecraft 窗口失焦（分屏/后台游玩）时，保持模组化的手柄输入继续工作。需要 ControlFlex 0.9.1+ 与 Minecraft 1.21.1，仅在关闭**失焦后暂停**（F3+P）时生效。

### 新增

*   **支持 Immersive Aircraft**（1.21.1，1.6.0–1.x，NeoForge 与 Fabric）—— 窗口失焦后飞行操作不再中断。
*   **按版本条件加载的补丁** —— 仅在模组已安装且版本匹配时应用；目标缺失或方法变化时跳过注入，不会崩溃。
*   **配置开关** —— `config/controlflex/compat/compat-splitscreen.json` 可全局或按模组开关，重启生效。
