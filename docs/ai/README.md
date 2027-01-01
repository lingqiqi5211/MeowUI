# MeowUI 接入参考（给 AI 与调用方）

这组文档只覆盖**使用 MeowUI 写应用代码**：普通 Compose 应用与 libxposed 模块设置页。库内部实现规则见 [`AGENTS.md`](../../AGENTS.md)，这里不重复。

对应 **0.2.0-rc01**。RC 阶段仅支持源码级接入，并使用最新 Miuix 快照。文中的行号与签名指向当前源码，API 以源码为准。

## 阅读顺序

1. 本页：两个入口、禁止事项、可信来源。
2. [组件契约](component-contracts.md)：key、受控状态、Section id、写入失败、连接状态、平台边界，按功能族链到真实源码与组件手册。
3. [配方与可编译示例](recipes.md)：普通应用与 Xposed 两条完整接入路径，直接链到仓库里能编译的文件。

需要人类可读的完整说明时，权威文档是 [开始使用](../getting-started.md)、[组件手册](../components.md)、[libxposed 接入](../xposed.md)。

## 接入方案

先根据运行位置选择入口，再开始写页面。不要从组件名称反推模块依赖。

| 目标 | 方案 | 页面与状态归属 |
| --- | --- | --- |
| 普通 Android 应用 | `meowui` + 一种主题组合（`meowui-material` 加 `meowui-miuix` 或 `meowui-miuix-glass`）+ 按需扩展 + `rememberMeowPreferenceStore` + `MeowPreferenceProvider` | 调用侧持有 `MeowConfig`、store、key、页面状态和写入结果 |
| Desktop 应用 | `meowui` + 一种主题组合 + Desktop store 或自定义 `PreferenceStore` | 与 Android 共用页面与 `MeowConfig`，平台只替换 store 和窗口入口 |
| libxposed 设置页 | `meowui-xposed` + 一种主题组合 + 按需扩展 + `setMeowXposedContent` / `MeowXposedPreferenceHost` | 设置入口管理远程 store，页面仍只依赖公共 API |
| libxposed Hook 进程 | 仅 `meowui-xposed` 的 `libxposed` 包（无需引入任何主题套件） | 只读取或观察 `PreferenceReader`，不引入 Compose 页面 |
| 同时提供普通应用和 Xposed 设置页 | 把 key、业务页面和 `MeowConfig` / `MeowAppearance` 提取到共享源码 | 两个宿主只保留入口、store 和平台回调差异 |

RC 阶段所有方案都通过源码级接入，并使用当前仓库固定的 Miuix 快照。不要把 Maven 坐标当成可用依赖，也不要为了解决接入问题复制一套 UI 模块。

## AI 编写步骤

收到“接入 MeowUI”或“把页面改成 MeowUI”任务时，按下面顺序处理：

1. **确认宿主**：判断代码属于普通应用、Desktop、libxposed 设置页还是 Hook 进程；先读对应配方和入口源码。
2. **确认设置契约**：列出需要保存的字段，为每个字段定义唯一的 `PreferenceKey`、类型和安全默认值。设置页与 Hook 进程共用 key 名、类型、默认值和 `preferenceName`。
3. **接通存储**：普通应用建立 `PreferenceStore` 和 `MeowPreferenceProvider`；Xposed 使用库管理的设置入口；Hook 只创建一次运行时 store。先让读写结果可观察，再写页面。
4. **写共享页面**：页面只接收业务状态、回调和公共类型；用 `MeowPreferencePage`、`MeowPreferenceSection` 和行助手组织内容。每个可见行提供稳定、唯一的 `id`。
5. **接入主题与外观**：在宿主入口集中构造 `MeowConfig(material = ..., miuix = ..., color = ..., blur = ..., floatingBar = ...)`（只有三种主题组合，见[主题组合表](../getting-started.md#按需选择模块与设置页依赖)；Glass 组合不用传 `blur`），并同时交给 `rememberMeowAppearanceState(config, keys)` 与 `MeowTheme(appearance, config)`；外观页复用 `MeowAppearancePage`（已有页面外壳时用 `MeowAppearanceContent`）。
6. **处理结果**：把 `PreferenceWriteResult` 映射成页面可见的失败提示；附加回调只处理业务反应，不重复写 key，也不把点击当作保存成功。
7. **验证范围**：先编译宿主和相关 source set，再按需求验证 Material 3 Expressive、Miuix、读写失败和系统返回。没有运行过的场景只写“未验证”。

如果现有项目已有导航、存储或错误提示，优先接入这些已有边界；不要为了套用示例而重建宿主架构。

## 修改边界

AI 默认只修改调用侧页面、key、store 适配、入口和文档。除非任务明确要求修改 MeowUI 库本身，否则不改库内部主题、Material/Miuix 适配、导航驱动、Blur 实现或公开 API。

不要自行扩展任务范围来“优化”性能、布局、动画或交互。只有用户提出相应目标，或实际验证得到可复现问题时，才提出针对性修改；静态猜测应作为单独的风险说明，不应混入接入实现。使用库已有的页面、容器、主题和自适应组件，不通过手写布局覆盖它们的职责。

遇到需求不明确时，先保留现有行为并列出需要确认的产品决定：页面层级、保存时机、取消行为、默认值、错误提示和平台范围。不要用自造 API、未声明的依赖或直接导入 Material/Miuix 私有控件来填补空白。

## 两个入口与按需构件

| 入口 | 依赖 | `PreferenceStore` 来源 | 页面代码 |
| --- | --- | --- | --- |
| 普通 Android / Desktop 应用 | `meowui` + 一种主题组合（`meowui-material` 加 `meowui-miuix` 或 `meowui-miuix-glass`）+ 可选扩展（`meowui-color` / `meowui-blur` / `meowui-floating-bar`） | `rememberMeowPreferenceStore(name)`（Android）或 `rememberMeowPreferenceStore(directory, name)`（Desktop），再交给 `MeowPreferenceProvider` | 同一份 |
| libxposed 设置页 | `meowui-xposed` + 一种主题组合 + 可选扩展 | `setMeowXposedContent(preferenceName)`、`MeowXposedActivity` 或 `MeowXposedPreferenceHost` | 同一份 |

- 仓库提供 10 个发布级模块：`meowui-bom`、`meowui-core`、`meowui`、位于 `themes/` 下的 `meowui-material` / `meowui-miuix` / `meowui-miuix-glass`，以及可选扩展 `meowui-color`、`meowui-blur`、`meowui-floating-bar`、`meowui-xposed`。`meowui-core` 由 `meowui` 以 `api` 传递，调用侧不单独声明。
- **普通应用不引入 `meowui-xposed`，也不依赖 libxposed；纯 Hook 模块不引入任何 `meowui-material` / `meowui-miuix` 主题套件。**
- libxposed 接入仅适用于 Android；Desktop 没有也不会模拟 service。

## 单份业务、两种风格

页面、`PreferenceKey`、回调与 Section 只写一份，`MeowTheme(appearance = appearance, config = appConfig)` 根据外观状态选择 Material 3 Expressive 或 Miuix。调用侧不写风格分支拼界面，也不接收底层私有控件类型。

外观设置优先复用内置页面（内置页面会自动裁剪 `MeowConfig` 未安装的模块能力，并展示各套件通过 `MeowSuiteOption` 开放的差异项）；存储映射的可编译写法见[配方](recipes.md)：

```kotlin
MeowTheme(appearance = appearance, config = appConfig) {
    MeowAppearancePage(
        appearance = appearance,
        onAppearanceChange = onAppearanceChange,
    )
}
```

主题和外观页共用同一份状态。通过 `MeowAppearanceLabels`、`MeowAppearanceOptions` 定制文案和选项；已有页面外壳时嵌入 `MeowAppearanceContent`。不要自行重画内置外观选项，也不要通过 `extraContent` 添加重复设置。

同一份业务页面可放入普通应用的 `MeowPreferenceProvider` 或 Xposed 的 `setMeowXposedContent`；差别在 store 与宿主入口。

## 禁止杜撰

写代码前先在源码里确认名字与参数，不要凭印象补全：

- 本组文档是常用入口的索引，不是完整 API 清单。未列出的 `MeowXxx` 函数、参数和枚举值，必须在当前源码或组件手册核实后才能使用。
- 绑定 key 的重载按组件区分：switch / checkbox 用 `PreferenceKey<Boolean>`，slider 用 `PreferenceKey<Float>`，textInput 用 `PreferenceKey<String>`；popup / `choice` 可绑定存储支持的任意 `PreferenceKey<T>`，包括 `Int`、`Long` 和 `Set<String>`。需要其它交互形式时，用 `rememberMeowPreferenceValue` 与受控组件组合，不要把非 Float key 传给滑条。
- 不把 `onWriteResult` 加给不提供它的函数。Android 侧它在 `MeowPreferenceProvider`、`setMeowXposedContent`、`MeowXposedPreferenceHost`、`MeowXposedActivity.onWriteResult` 上；`rememberMeowPreferenceWriter` 也有自己的可选 `onWriteResult`。
- 不写“已发布坐标”“独立 Hook 制品”“Desktop 已全平台验证”。0.2 只在源码模式可用：需要 `includeBuild` 与已初始化的 Miuix 子模块，`meowui` 与 `meowui-xposed` 的 Maven 发布任务会主动拒绝执行。
- 这些示例使用已有依赖即可接入；不要为切换两套风格再添加底层 UI 依赖或维护第二份页面。

## 可信来源

| 内容 | 位置 |
| --- | --- |
| 界面风格、套件差异项与 key/store 契约 | [`MeowUiStyle.kt`](../../meowui-core/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/core/MeowUiStyle.kt)、[`MeowSuiteOption.kt`](../../meowui-core/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/core/MeowSuiteOption.kt)、[`PreferenceStore.kt`](../../meowui-core/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/core/preference/PreferenceStore.kt)、[`PreferenceKey.kt`](../../meowui-core/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/core/preference/PreferenceKey.kt) |
| `MeowConfig` 与主题套件 SPI | [`MeowThemeSuite.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/spi/MeowThemeSuite.kt)、[`MeowExtensions.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/spi/MeowExtensions.kt) |
| key 绑定、外观绑定与 Provider | [`MeowPreferenceBinding.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/preference/MeowPreferenceBinding.kt)、[`MeowAppearanceBinding.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/preference/MeowAppearanceBinding.kt) |
| 绑定 key 的组件实现 | [`MeowStoredPreferences.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/component/preference/MeowStoredPreferences.kt) |
| 组件与 Section builder | [`MeowPreferenceRows.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/component/preference/MeowPreferenceRows.kt)、[`MeowPreferenceSection.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/component/preference/MeowPreferenceSection.kt) |
| 主题入口与具体套件 | [`MeowTheme.kt`](../../meowui/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/theme/MeowTheme.kt)、[`MaterialExpressiveSuite.kt`](../../themes/material/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/theme/material/MaterialExpressiveSuite.kt)、[`MiuixSuite.kt`](../../themes/miuix/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/theme/miuix/MiuixSuite.kt)、[`MiuixGlassSuite.kt`](../../themes/miuix-glass/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/theme/miuix/glass/MiuixGlassSuite.kt) |
| 可选色彩、模糊与悬浮底栏扩展 | [`MeowColorExtension.kt`](../../meowui-color/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/color/MeowColorExtension.kt)、[`MeowBlurExtension.kt`](../../meowui-blur/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/blur/MeowBlurExtension.kt)、[`MeowFloatingBarExtension.kt`](../../meowui-floating-bar/src/commonMain/kotlin/io/github/lingqiqi5211/meowui/floatingbar/MeowFloatingBarExtension.kt) |
| Android 本地存储 | [`MeowDataStorePreferenceStore.android.kt`](../../meowui/src/androidMain/kotlin/io/github/lingqiqi5211/meowui/preference/MeowDataStorePreferenceStore.android.kt) |
| Desktop 本地存储 | [`MeowDataStorePreferenceStore.desktop.kt`](../../meowui/src/desktopMain/kotlin/io/github/lingqiqi5211/meowui/preference/MeowDataStorePreferenceStore.desktop.kt) |
| Xposed 页面入口 | [`MeowXposed.kt`](../../meowui-xposed/src/main/kotlin/io/github/lingqiqi5211/meowui/xposed/MeowXposed.kt) |
| Xposed 存储与 Hook 进程 | [`LibXposedPreferenceStore.kt`](../../meowui-xposed/src/main/kotlin/io/github/lingqiqi5211/meowui/libxposed/LibXposedPreferenceStore.kt) |

## 验证方式

改动只涉及调用侧代码时，按自己的工程跑编译即可；在 MeowUI 仓库内改动示例后至少运行：

```bash
./gradlew :sample:compileDebugKotlin :meowui-xposed:compileDebugUnitTestKotlin
```

需要 `--offline` 时先确认依赖已经缓存。真机、截图与 ADB 检查不属于编译验证，未执行就不要声称通过。
