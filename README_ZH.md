# cfx-compat-splitscreen

ControlFlex 的分屏输入兼容附加模组 —— 关闭「失焦后暂停」进行分屏/后台游玩时，保持模组化的手柄输入可用。

[English](README.md)

支持 Minecraft **1.20.1** 的 **Forge** 与 **Fabric**。

## 为什么单独做成模组

部分模组把输入判定挂在 `Minecraft.isWindowActive()` 上。窗口失焦后它们会直接停止读取按键 —— 包括 ControlFlex 送出的手柄输入 —— 即使玩家已经关闭 **失焦后暂停**（Pause on Lost Focus）让分屏/后台实例继续运行。要放开这个判定只能改目标模组自己的类，这既不该塞进 ControlFlex 核心，也不该默认装进每个玩家的游戏。本模组把这类补丁集中到一个可选 jar 中：每个补丁都做版本校验、可单独开关，并且失败时安全降级。

## 已支持的补丁

| 模组 | 测试 / 支持版本 | 放开的判定 |
|---|---|---|
| Immersive Aircraft | `1.6.0 <= x < 2.0.0`（已在 1.21.1 用 1.8.0 验证） | `AircraftInput.strength` / `throttle`、`MouseFlight.tick` / `yawInput` / `pitchInput`：只改其中的 `Minecraft.isWindowActive()` 调用 |

在 1.20.1 线上 Immersive Aircraft 最新版本是 1.5.0，它直接通过 `KeyMapping.isDown()` 读输入，没有 `isWindowActive()` 门控。因此该线 v1 补丁会被跳过（日志显示 `skipping …`），框架保持就绪，可随时新增针对 1.20.1 的 `PatchVariant`。

其它逻辑一律不动：`screen != null` 判定、暂停处理、渲染和载具逻辑保持原样。

## 工作原理

* 每个补丁都是针对目标模组类的客户端 mixin，带 `@Pseudo` 与 `require = 0`，目标方法缺失或签名变化时跳过注入而不是崩溃。
* 补丁按版本窗口拆成 `PatchVariant`：每个变体拥有自己的 mixin 子包、兜底探测资源和 `[min, max)` 版本区间。同一模组因此可以按版本使用不同适配规则（目标类改名也能覆盖），只有版本落在区间内的变体才会应用。
* `SplitscreenMixinPlugin` 在启动时决定每个补丁是否应用：配置里已开启、目标模组已安装、版本在支持范围内。每个决定都会写日志（`applying …` / `skipping …`）。
* `FocusCompat` 在运行时计算放开的判定：窗口真正聚焦时永远保持可用；窗口失焦时，只有原版选项 **失焦后暂停** 处于关闭状态才算可用（`options.txt` 中的 `pauseOnLostFocus:false`，游戏内按 F3+P 切换）。默认选项下本模组不改变任何行为。
* ControlFlex（0.9.1+）在加载器元数据中是强依赖。本模组自身不调用 ControlFlex 的类或 API，只依赖原版「失焦后暂停」选项，因此补丁逻辑与 ControlFlex 内部实现保持解耦。

## 配置

首次启动会自动创建 `config/controlflex/compat/compat-splitscreen.json`：

```json
{
  "enabled": true,
  "patches": {
    "immersive_aircraft": true
  }
}
```

* `enabled` —— 全局总开关。
* `patches.<mod_id>` —— 按模组开关；已有文件中缺少的键按默认值（`true`）处理，新补丁默认开启。
* 修改后需重启游戏生效。

## 验证日志

在日志中筛选 `cfx_compat_splitscreen`：

```
[cfx_compat_splitscreen] mixin plugin loaded — enabled=true, patches={immersive_aircraft=true}
[cfx_compat_splitscreen] skipping AircraftInputFocusMixin — Immersive Aircraft version 1.5.0+1.20.1 is outside supported range [1.6.0, 2.0.0)
[cfx_compat_splitscreen] skipping MouseFlightFocusMixin — Immersive Aircraft version 1.5.0+1.20.1 is outside supported range [1.6.0, 2.0.0)
```

目标版本落在区间内时会显示 `applying …`；出现 `skipping …` 时，后面的原因会说明是配置关闭、模组未安装还是版本超出范围。

## 环境要求

| | |
|---|---|
| Minecraft | 1.20.1（仅客户端） |
| 加载器 | Forge 47+ / Fabric Loader 0.15.11+ |
| ControlFlex | 0.9.1+（必需） |
| Immersive Aircraft | 1.6.0–1.x（可选；1.20.1 的 1.5.0 没有焦点门控，无需补丁） |

## 局限

* 只修补列出名单中的模组。直接读取 GLFW 状态（`glfwGetKey`）或监听 GLFW 焦点回调的模组覆盖不到；`isWindowActive()` 用于非输入用途的模组也有意不改。
* 在 1.21.1 构建中，Immersive Aircraft 的 `KeyboardHandlerMixin`（Ctrl + 数字换座位）未修补，该热键仍需要窗口处于聚焦状态。
* 优先推动上游修复。如果 Immersive Aircraft 自行放宽焦点判定，关闭对应补丁即可。
* 修改配置或增删目标模组后需要重启游戏，mixin 才会重新判定。

## 项目结构

```
common/     共用：配置、判定规则、模组探测、条件加载插件与补丁 mixin
forge/      @Mod 入口、mods.toml、pack.mcmeta、Forge mixin 配置
fabric/     ClientModInitializer 入口、fabric.mod.json
tools/      分加载器构建与部署脚本
```

不同加载器只有入口、元数据和 mixin 配置不同，补丁代码完全一致。

## 构建

```bash
./gradlew :forge:build      # 产物在 forge/build/libs/
./gradlew :fabric:build     # 产物在 fabric/build/libs/
./gradlew test              # 共用单测，两个加载器子项目各跑一遍

tools/build-forge.sh        # 构建并部署到 $MC_1_20_1_FORGE_PATH/mods
tools/build-fabric.sh       # 构建并部署到 $MC_1_20_1_FABRIC_PATH/mods
```

`MC_1_20_1_FORGE_PATH` / `MC_1_20_1_FABRIC_PATH` 指向实例的 `minecraft` 游戏目录。`--release` 额外复制到 `$RELEASE_DEPLOY_PATH`；`--clean` 先执行 clean。
