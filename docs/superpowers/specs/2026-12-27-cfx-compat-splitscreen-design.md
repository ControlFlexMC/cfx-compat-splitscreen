# cfx-compat-splitscreen 设计：分屏（失焦窗口）下的模组输入兼容

- 日期：2026-12-27；2026-12-28 由 `cfx-compat-unfocused` 更名为 `cfx-compat-splitscreen`（面向玩家使用场景命名）
- 状态：已实现；NeoForge + Fabric 1.21.1 启动验证通过（首个补丁 Immersive Aircraft 1.8.0）
- 适用版本：Minecraft 1.21.1，NeoForge 21.1+，Fabric Loader 0.19.5+
- 模组 id：`cfx_compat_splitscreen`

## 1. 背景与目标

### 问题

分屏/后台游玩时玩家会关闭「失焦后暂停」（`pauseOnLostFocus=false`），让 Minecraft 窗口在失焦时继续运行。ControlFlex 已在本体修复了失焦虚拟光标不派发 `mouseMoved/mouseDragged` 的问题，但部分模组把输入判定直接写在 `Minecraft.isWindowActive()` 上，在读取任何按键之前就短路返回，导致手柄映射在失焦时完全没有输入。典型例子是 Immersive Aircraft：

- `immersive_aircraft.client.AircraftInput.strength(KeyMapping)` / `throttle()`：`if (client.screen != null || !client.isWindowActive()) return ...`
- `immersive_aircraft.client.MouseFlight.tick()` / `yawInput()` / `pitchInput()`：`client.isWindowActive()` 门控

对这类模组，改 ControlFlex 的派发通道无济于事；也不能全局改写 `Minecraft.isWindowActive()`（会破坏 ControlFlex 的 OS 光标保护、相机降级、相位判定以及第三方模组的非输入逻辑）。

### 目标

- 做一个独立的可选兼容模组，集中存放「按模组放宽 `isWindowActive()` 输入门控」的小补丁，而不是每个模组一个 bridge 模组。
- 本体只改目标模组点名方法里的 `isWindowActive()` 调用，不动 `screen != null`、渲染、暂停、载具状态机等其它逻辑。
- 补丁按模组条件加载、版本校验、配置可关、失败安全降级（不崩游戏）。
- 仅在 `pauseOnLostFocus == false` 时生效；默认配置（开启失焦暂停）用户行为零变化。
- 同一套 common 代码同时支持 NeoForge 与 Fabric。

### 非目标

- 不全局改写 `Minecraft.isWindowActive()`。
- 不修补直接读 GLFW（`glfwGetKey`）或监听 GLFW 焦点回调的模组。
- 不修复 `isWindowActive()` 用于非输入用途的模组。
- 不替代 ControlFlex 本体已有的通用行为修复（失焦拖拽派发等）。
- 不做「自动适配所有模组」的承诺；支持列表按补丁逐个维护。

## 2. 设计决策

| 编号 | 决策 | 理由 |
|---|---|---|
| D1 | 激活条件只绑定原版 `mc.options.pauseOnLostFocus == false` | 与 ControlFlex `SplitscreenSupport.enabled()` 同源；不依赖 ControlFlex 内部类，键鼠分屏也能受益；默认用户零影响 |
| D2 | 条件加载用 `IMixinConfigPlugin`（`SplitscreenMixinPlugin`），按 mixin 包名映射到补丁 | mixin 判定发生在目标类加载期，早于任何模组入口，插件是唯一可靠时机 |
| D3 | 配置 `config/controlflex/compat/compat-splitscreen.json`：`enabled` + `patches.<mod_id>`，缺失键回落默认 `true` | 用户可单独关掉出问题的补丁；后续新增补丁不必改旧文件；首次启动自动生成默认文件 |
| D4 | 模组存在性与版本通过反射调用 FabricLoader / NeoForge LoadingModList（其次 ModList），最后退化为类资源探测 | common 模块不引入加载器编译依赖；NeoForge 在 mixin 配置选择阶段 `ModList` 尚未发布，`LoadingModList` 是更早的权威来源 |
| D5 | mixin 用 `@Pseudo` + `require = 0`，版本超出 `[1.6.0, 2.0.0)` 直接跳过 | 目标缺失或方法变化时降级为无补丁；版本范围外不冒险应用 |
| D6 | 注入用标准 Mixin `@Redirect`（回调声明为 `static`） | `@ModifyExpressionValue` 属于 MixinExtras，不在 Mixin 核心；目标方法是 static，回调必须 static，否则 Mixin 抛 `InvalidInjectionException` 直接崩启动 |
| D7 | 目标类与 IA 方法名在 mixin 注解里直接写 `targets = "immersive_aircraft.client.AircraftInput"`，`@At` 目标指向原版 `isWindowActive()` | Fabric 上 Loom 注解处理器生成 refmap，把 `Lnet/minecraft/client/Minecraft;isWindowActive()Z` 映射为 `Lnet/minecraft/class_310;method_1569()Z`，与 IA 发布 jar 内的 intermediary 调用一致；NeoForge 运行时使用 official 名，无需 refmap |
| D8 | 加载器元数据把 ControlFlex（0.9.1+）声明为**强依赖**；Immersive Aircraft 仍为可选依赖 | 强依赖保证手柄输入来源与整合包依赖关系明确；代码不调用 ControlFlex API，激活仍只看原版选项；IA 补丁只在 IA 存在且版本匹配时应用 |

## 3. 架构与组件

### 3.1 common（两个加载器共用）

| 组件 | 职责 |
|---|---|
| `SplitscreenCompat` | 模组常量与启动日志 |
| `SplitscreenCompatConfig` | 加载/创建 `config/controlflex/compat/compat-splitscreen.json`，宽松解析，畸形 JSON 回落默认；进程级缓存 |
| `Patch` | 补丁登记表：`immersive_aircraft` 的模组 id、显示名与一组 `PatchVariant`；`ownerOf(mixinClassName)` 映射 mixin 类名到具体 `Patch` + `PatchVariant` |
| `PatchVariant` | 一个版本窗口的适配规则：mixin 子包前缀、兜底探测资源 `probeResource`、版本区间 `[min, max)`；同一 `Patch` 可挂多个互不重叠的变体 |
| `VersionRange` | 纯数字版本解析与 `[min, max)` 比较，忽略 `+build` 与预发布后缀 |
| `SplitscreenRule` | 纯决策逻辑：`inputActive(windowActive, patchActive, pauseOnLostFocus)` 与补丁应用决策 `evaluate(...)` |
| `FocusCompat` | 运行时入口：读取 `Minecraft.getInstance().options.pauseOnLostFocus` 与配置，调用 `SplitscreenRule` |
| `ModPresence` | 反射查询 Fabric/NeoForge 模组存在性与版本，资源探测兜底 |
| `SplitscreenMixinPlugin` | 实现 `IMixinConfigPlugin`：把 mixin 解析到 `PatchVariant`，按配置（`Patch.modId`）、模组存在性（`variant.probeResource` 兜底）、该变体版本范围决定 `shouldApplyMixin`，记录 `applying` / `skipping` 日志 |
| `mixin.immersiveaircraft.v1.AircraftInputFocusMixin` | v1 窗口（`[1.6.0, 2.0.0)`）：`@Redirect` `AircraftInput.strength/throttle` 中的 `Minecraft.isWindowActive()` |
| `mixin.immersiveaircraft.v1.MouseFlightFocusMixin` | v1 窗口：`@Redirect` `MouseFlight.tick/yawInput/pitchInput` 中的 `Minecraft.isWindowActive()` |

### 3.2 加载器专有

- `neoforge/`：`SplitscreenNeoForge` `@Mod(dist = CLIENT)` 入口、`neoforge.mods.toml`、`pack.mcmeta`、`cfx-compat-splitscreen.neoforge.mixins.json`（无 refmap）。
- `fabric/`：`SplitscreenFabric` `ClientModInitializer` 入口、`fabric.mod.json`；共用 `cfx-compat-splitscreen.mixins.json`（带 refmap 与插件）。

### 3.3 多版本规则（PatchVariant）

同一模组不同版本需要不同适配规则（方法签名变化、目标类改名、语义变化）时，在对应 `Patch` 下新增一个 `PatchVariant`：

```java
new PatchVariant("com.ifels.cfx.splitscreen.mixin.immersiveaircraft.v2.",
                 "immersive_aircraft/client/NewAircraftInput.class",
                 "2.0.0", "3.0.0")
```

- mixin 放进对应的 `...mixin.<mod>.vN.` 子包并登记到两份 mixin 配置；
- `probeResource` 按该版本窗口填写（目标类改名时用新类路径，或该版本稳定的资源），只作为加载器 API 不可用时的兜底存在性探测；
- 配置开关仍按 `Patch.modId()`（一个模组一个开关，控制它所有变体）；
- 版本窗口互不重叠；同一时刻只有一个变体的 mixin 会匹配当前安装版本；
- mixin 仍用 `@Pseudo` + `require = 0`，窗口内但目标方法再变化时只降级不崩溃。

## 4. 运行流程

1. 启动时 Mixin 加载配置，调用 `SplitscreenMixinPlugin.onLoad`，读取/创建配置文件并打印摘要。
2. Mixin 为每个 mixin 类调用 `shouldApplyMixin`：
   - 非补丁包内的 mixin 直接放行；
   - 先由 mixin 子包前缀定位到 `Patch` + `PatchVariant`；
   - 配置开关（按 `Patch.modId`）→ 模组存在性（加载器 API 优先，`variant.probeResource` 兜底）→ 该 variant 的版本范围，任一不满足返回 `false` 并写明原因。
3. 目标类（IA 的 `AircraftInput` / `MouseFlight`）实际加载时应用 `@Redirect`。
4. IA 每 tick 调用 `AircraftInput.strength/throttle` 或 `MouseFlight` 输入方法时，`isWindowActive()` 被替换为 `FocusCompat.inputActiveFor(patch, realValue)`：
   - 真实聚焦 → 返回 `true`，行为与原来一致；
   - 失焦且 `pauseOnLostFocus == false` 且补丁开启 → 返回 `true`，IA 继续读取按键状态（ControlFlex 已把对应 `KeyMapping` 置为按下）；
   - 其它情况 → 返回真实 `false`。

## 5. 验证

### 单元测试（common/src/test，两个子项目均运行）

- `SplitscreenRuleTest`：聚焦恒真；失焦仅在补丁开 + 暂停关时为真；变体决策（禁用/缺失/版本不符/支持/版本未知）；同一模组 v1/v2 变体分别覆盖不同版本窗口。
- `VersionRangeTest`：边界、`+1.21.1` 后缀、`v` 前缀、畸形串、IA 补丁范围、`PatchVariant` 自带窗口与 probeResource、mixin→`Patch`+`PatchVariant` 映射。
- `SplitscreenCompatConfigTest`：默认值、全局/单模组关闭、未知键与畸形 JSON 回落、JSON 往返、缺失文件自动生成。

### 端到端（真实实例）

- NeoForge：Prism 实例 `1.21.1-neoforge` + ControlFlex 0.9.1.244 + Immersive Aircraft 1.8.0（NeoForge）。
  - 日志：`mixin plugin loaded …` → 两条 `applying … for Immersive Aircraft 1.8.0+1.21.1 (source=neoforge-loading)` → `NeoForge entry ready …`；无 crash，debug 日志确认两个 mixin 均 `Mixing … into …`。
- Fabric：Prism 实例 `1.21.1-fabric` + ControlFlex 0.9.1.239 + Immersive Aircraft 1.8.0（Fabric）。
  - 日志：`created default config …` → `mixin plugin loaded …` → 两条 `applying … (source=fabric)` → `Fabric entry ready …`；refmap 被正确读取（无 `could not be read` 警告），无 crash，进入标题界面（ControlFlex `[StickMode] screen=TitleScreen`）。
- 实际飞行操作（拿手柄开飞机、失焦对比）由用户在实例中完成。

### 发现并修正的问题

- 初版用 `@Redirect` 的非静态回调：NeoForge 启动即崩（`non-static callback method … targets a static method`）。目标方法全为 `static`，回调改为 `private static` 后通过。
- 初版 NeoForge 版本探测走 `ModList`，mixin 选择阶段尚未发布 → 退化为资源探测（版本 unknown）。加入 `LoadingModList` 路径后版本正确解析为 `1.8.0+1.21.1`。

## 6. 已知局限

- 仅修补已登记模组；`isWindowActive()` 语义不变。
- IA 自身 `KeyboardHandlerMixin`（Ctrl+数字换座）未覆盖。
- 版本范围外直接跳过补丁（日志 WARN）；需要新版本规则时新增 `PatchVariant`（新 mixin 子包 + 新 `probeResource` + 版本窗口），不改插件代码。
- 配置修改与模组增删需重启生效。
- `require = 0` 对「方法缺失」可静默跳过，但回调签名错误这类应用期异常仍可能致命（已通过真实启动验证覆盖当前版本）。
