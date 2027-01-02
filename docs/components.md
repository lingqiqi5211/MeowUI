# 组件手册

组件调用侧分为两种入口，页面和 key 契约相同：

| 接入方式 | 依赖 | 存储来源 | 适用场景 |
|---|---|---|---|
| 普通 Android / Desktop 应用 | `meowui` + 按需选择的 `meowui-material` / `meowui-miuix[-glass]` 及可选扩展（`meowui-color` / `meowui-blur` / `meowui-floating-bar`） | Android `rememberMeowPreferenceStore(name)`；Desktop `rememberMeowPreferenceStore(directory, name)`，或调用方自己的实现 | 普通应用、工具、Magisk 管理器 |
| libxposed 设置页 / Hook | `meowui-xposed` +（设置页按需选择的主题与扩展模块） | 设置页由 `setMeowXposedContent` 提供；Hook 进程使用只读的 `createPreferenceReader` | libxposed 模块 |

两种设置页入口使用相同的 `PreferenceKey`、组件、Section builder 和 `PreferenceWriteResult`；Hook 进程只读取或观察设置，不使用 Compose 页面组件。组件不暴露 DataStore、libxposed 或 Material/Miuix 私有类型；差异只在入口和存储后端。普通应用的内置 DataStore 只支持单进程，同一文件不能再由另一个 DataStore delegate 打开；存储加载失败会通过 `Disconnected` 与写入结果呈现，不会清空原文件。完整样例分别见[开始使用](getting-started.md)中的“普通应用：内置本地存储”章节与[libxposed 接入](xposed.md)。

MeowUI 的公共组件只暴露一套业务 API。`MeowTheme` 根据 `MeowUiStyle.MaterialExpressive` 或 `MeowUiStyle.Miuix` 选择对应实现，调用侧不应编写两份页面。

设置契约类型（`MeowUiStyle`、`PreferenceKey`、`PreferenceReader`、`PreferenceStore`、`InMemoryPreferenceStore`、`PreferenceWriteResult`）位于 KMP 模块 `meowui-core`，包名仍是 `io.github.lingqiqi5211.meowui.core[.preference]`；`meowui` 以 `api` 传递，组件页不需要额外依赖。Compose 组件同样只维护一份源码，位于 `meowui` 的 `commonMain`。

`rememberMeowPreferenceValue(key, store)` 与 `rememberMeowPreferenceConnectionState(store)` 接受只读 `PreferenceReader`；`MeowPreferenceProvider`、可写状态与写入绑定要求 `PreferenceStore`。Provider 在 `Connecting` 时只组合可选的 `loadingContent`，快照就绪后才显示 `content`，避免把默认值当成已保存的选中态。应用可复用已有 DataStore，也可提供自己的后端，见[自行选择存储实现](getting-started.md#自行选择存储实现)。

给接入方 AI 的阅读顺序、契约索引和可编译示例见 [AI 接入参考](ai/README.md)。

## 组件总览

| 类别 | API |
| --- | --- |
| 页面 | `MeowPreferencePage`、`MeowAppearancePage`、`MeowPreferenceScreen`、`MeowPreferenceSection`、`MeowPreferenceSectionHeader`、`MeowPreferenceItemContainer`、`MeowScaffold`、`MeowNavigationScaffold` |
| 设置项 | `MeowSwitchPreference`、`MeowCheckboxPreference`、`MeowSliderPreference`、`MeowPopupPreference`、`MeowMultiChoicePreference`、`MeowTextInputPreference`、`MeowInfoPreference`、`MeowActionPreference`、`MeowButton` |
| Dialog | `MeowAlertDialog`、`MeowSingleChoiceDialog`、`MeowMultiChoiceDialog`、`MeowTextInputDialog`、`MeowLoadingDialog` |
| 顶栏 | `MeowTopBar`、`MeowTopBarAction`、`MeowMenuItem` |
| 导航 | `MeowTabRow`、`MeowNavigationBar`、`MeowNavigationRail`、`MeowNavigationItem`、`MeowNavigationPager`、`MeowBreadcrumbBar` |
| 搜索 | `MeowSearchBar`、`MeowSearchOverlay` |
| 页面栈 | `MeowNavHost`（调用侧持有返回栈 `List`；宿主负责推入/弹出转场、预测式返回拖拽与页面层级） |
| 容器 | `MeowBottomSheet`、`MeowAdaptiveLayout`、`MeowCard`（首页式状态卡/信息卡；`containerColor` 给状态色调，`index`/`count` 让相邻卡片在 Material 下拼成分组卡片）、`MeowFab` |
| 提示与刷新 | `MeowTip`、`MeowText`、`MeowEmptyState`、`MeowPullToRefresh`、`MeowLoadingIndicator`、`rememberMeowSnackbarState` |
| 图标 | `MeowIconSpec`、`MeowIconSource`、`meowIcon`、`MeowIcon` |
| 取色（`:meowui-color`） | `MeowColorPicker`、`MeowColorPickerDialog`、`MeowColorPickerDefaults`、`MeowColorPalette`、`MeowColorPaletteDialog` |
| 效果 | `MeowScaffoldEffect` |

## 设置分组

`MeowPreferenceSection` 的 `content` 是普通构建器（不是 Composable）。每次组合都完整跑一趟，跑出来的就是这一帧最终可见的行，然后交给当前风格的渲染器：

- Material 3 Expressive 在首次绘制前就拿到最终数量，按最终位置计算单项、首项、中间项和末项圆角，不会先按错误数量显示、再二次修正。
- Miuix 仍是原生分组卡片，条目就是这一趟声明的那几行。

因为 `content` 不是 Composable，`if`、`for` 与空列表都按普通 Kotlin 语义生效：列表选出来是空的，分组自然变空；恢复后分组重新出现，不需要额外的“这一趟重跑了”声明。`stringResource`、`remember`、CompositionLocal 这类调用要么放在 `MeowPreferenceSection` 之前算好，要么放进行内的叶子 Composable。

- 每个可见行必须有唯一 `id`，id 决定重排时的状态归属。标题相同但内容不同的行用不同 id 即可共存；绑定 `PreferenceKey` 的行助手默认以 `key.name` 作为 `id`，同一分组内复用同一个 key 时显式传入不同 `id`。同一趟里出现重复 id 会抛 `IllegalArgumentException`。

```kotlin
// 组合调用放在分组之前：这里算好，content 里就只剩普通 Kotlin。
val sectionTitle = stringResource(R.string.section_features)

MeowPreferenceSection(title = sectionTitle) {
    switch(id = "enabled", title = "启用功能", key = SettingsKeys.Enabled)

    action(id = "advanced", title = "高级选项", onClick = { openAdvanced() })

    if (showAdvanced) {
        slider(id = "intensity", title = "强度", key = SettingsKeys.Intensity)
    }

    // 普通 for 循环：列表为空就是没有这些行。
    for (preset in presets) {
        action(id = preset.id, title = preset.name, onClick = { apply(preset) })
    }
}
```

常用行有对应的短助手（见下一节 [行助手](#行助手)）；需要组合调用或高级参数时用 `preference` 放一个完整设置行，`item` 留给自定义内容：

```kotlin
MeowPreferenceSection(title = "说明") {
    item(id = "notice") {
        Text("更改设置后重新启动目标应用。", modifier = Modifier.padding(16.dp))
    }

    // 需要 groups、optionLeading 等高级参数时，仍用顶层组件，行为和单用时一致。
    preference(id = "spinner") {
        MeowPopupPreference(
            title = "分组选项",
            value = mode,
            options = emptyList(),
            groups = listOf(listOf("快", "均衡"), listOf("慢", "手动")),
            onValueChange = { mode = it },
        )
    }
}
```

`preference(id) { … }` 内可直接调用 `stringResource`、`remember` 或 CompositionLocal，再使用顶层 `MeowXxxPreference`；不必为避开作用域而另包一层函数，也不用指定 `container = false`。一次声明对应一个始终存在的行；是否显示、循环和排序必须在外层 builder 中决定，不要在叶子内部隐藏整行。叶子中追加条目会明确报错。

`item` 的 `container` 为 true（默认）时由分区补上 Material 的条目容器；自绘容器的内容仍可传 `container = false`。原有调用保持可用。

### 封装自己的设置行

应用自己的 `SettingsSection` / `SettingsCard` 包装使用 `content: MeowPreferenceSectionScope.() -> Unit`。资源读取与行内状态放在叶子 Composable，简单信息与导航直接用短助手：

```kotlin
MeowPreferenceSection(title = stringResource(R.string.settings_module)) {
    preference(id = SettingsKeys.Enabled.name) {
        MeowSwitchPreference(
            key = SettingsKeys.Enabled,
            title = stringResource(R.string.module_enabled),
        )
    }
    info(id = "version", title = "版本", value = versionName)
    action(id = "scope", title = "作用域", navigation = true, onClick = openScope)
}
```

这里的 `stringResource` 由宿主平台提供；库的 commonMain 不接收 Android 资源 id。业务专属的文案、testTag 和 key 包装可以保留。旧版本接入请按 [0.1.5 → 0.2.0 迁移指南](migration-0.1-to-0.2.md)调整。

只影响某一行的状态，在 `preference` 叶子内读取，让更新局限在该行；影响整行可见性或排序的状态仍在 builder 中读取，以保证首次圆角和数量正确。不要缓存整个 builder 的执行结果，也不要在叶子内隐藏整行。

### 行助手

分组内可以直接用短助手，常用参数沿用下表对应组件的语义，第一个参数是必填的 `id`。助手未提供的高级参数通过 `preference` 调用对应组件。带 `key` 的重载绑定 `PreferenceKey`，此时 `key` 只表示设置项写哪个 key，`id` 仍要单独给。

| 助手 | 对应组件 |
| --- | --- |
| `info(id, title, …)` | `MeowInfoPreference` |
| `action(id, title, …, onClick)` | `MeowActionPreference` |
| `switch(id, title, checked, onCheckedChange)` / `switch(id, key, title)` | `MeowSwitchPreference` |
| `checkbox(id, title, checked, onCheckedChange)` / `checkbox(id, key, title)` | `MeowCheckboxPreference` |
| `slider(id, title, value, onValueChange)` / `slider(id, key, title)` | `MeowSliderPreference` |
| `choice(id, title, value, options, onValueChange)` / `choice(id, key, title, options)` | `MeowPopupPreference` |
| `textInput(id, title, value, onValueChange)` / `textInput(id, key, title)` | `MeowTextInputPreference` |

分组外的位置仍然直接用这些组件，两处行为一致。分组的行通过短助手、`preference` 或 `item` 声明；builder 不是 Composable，组合调用写在叶子内。

## 触觉反馈

两种风格下同一交互给同一种震感，取值照 Miuix 原生组件：开关、复选、单选切换；弹出菜单展开与选中一项；滑条到端与换档；下拉刷新到位；列表甩到尽头。Miuix 分支由原生组件触发，Material 分支由库补齐，调用侧不需要自己调 `LocalHapticFeedback`。

```kotlin
MeowPreferenceSection(title = "功能") {
    switch(id = "enabled", title = "启用功能", key = SettingsKeys.Enabled)

    if (showAdvanced) {
        slider(id = "intensity", title = "强度", key = SettingsKeys.Intensity)
    }
}
```

## 设置项

### Switch

布尔设置的主要开关。整行可以点击，组件负责语义、触觉反馈和一次写入。

```kotlin
MeowSwitchPreference(
    title = "启用功能",
    summary = "重启目标应用后生效",
    key = SettingsKeys.Enabled,
)
```

不绑定存储时使用 `checked` 与 `onCheckedChange`。

### Checkbox

适合次级、多项并列或不会作为页面主开关的布尔选项。

```kotlin
MeowCheckboxPreference(
    title = "显示详细日志",
    key = SettingsKeys.ShowDetails,
)
```

### Slider

当前 key 必须是 `PreferenceKey<Float>`。可设置范围、步数和显示文本。拖到两端时有一次触觉反馈；`steps > 0` 时每换一档轻响一下，两种风格相同。

`showDefaultValue = true` 让绑定 key 的滑条标出位于范围内部的默认值，范围端点不画标记；不绑定 key 时用 `defaultValue` 传入。标出默认值后拖到附近会吸上去，`snapToDefault = false` 只标不吸。值正好在默认值上时行尾显示 `defaultText`（默认 "Default"）而不是数值，传 null 一直显示数值。分档滑条默认只吸附、不画刻度点，`showSteps = true` 画出来。

绑定 key 的滑条在拖动时显示草稿，松手后写入；写入结束后恢复显示存储值，失败通过 `PreferenceWriteResult` 上报。单个绑定实例的连续写入按顺序执行，旧写入完成不会清除新一轮拖动的草稿。

`onClick` 让整行（标题、副文本、数值）可点，滑条本身仍归拖动，两种风格都不追加行尾箭头；用来打开精确输入之类的对话框。

```kotlin
MeowSliderPreference(
    title = "动画强度",
    summary = "调整界面动效幅度",
    key = SettingsKeys.Intensity,
    valueRange = 0f..1f,
    steps = 9,
    valueText = { "${(it * 100).toInt()}%" },
    onClick = { showIntensityDialog = true },
)
```

### Popup / Dropdown / Spinner

普通单选设置默认使用 `MeowPopupPreference`，表达 Dropdown/Spinner 的即时选择语义。Material 分支使用 Expressive 分组菜单并标记当前选项；Miuix 分支使用原生 `WindowSpinnerPreference`，由组件负责右侧当前值、箭头、弹窗位置与选中样式。两套样式都只在选中时提交一次新值。行尾的当前值最多占六成宽度，长文本在其中换行而不是截成一行。

```kotlin
MeowPopupPreference(
    title = "运行模式",
    key = SettingsKeys.Mode,
    options = listOf("balanced", "performance", "battery"),
    optionLabel = { mode ->
        when (mode) {
            "performance" -> "性能"
            "battery" -> "省电"
            else -> "均衡"
        }
    },
)
```

选项可以更丰富：`optionLeading`（选项图标）、`optionSummary`（副文本）、`optionEnabled`（单项禁用）；`groups` 非空时每个子列表为一个视觉分组（组间分隔，`options` 被忽略）；`collapseOnSelection = false` 时选中不收起弹窗，适合连续调整或对比选项。

```kotlin
MeowPopupPreference(
    title = "分组选择器",
    value = current,
    options = emptyList(),
    groups = listOf(listOf("快速", "均衡"), listOf("慢速", "手动", "关闭")),
    onValueChange = onPick,
    collapseOnSelection = false,
    optionEnabled = { it != "手动" },
)
```

只有需要先暂存选择、再由确认按钮提交，或选项说明较多、内容较复杂时，才使用 `MeowSingleChoiceDialog`。普通设置选项不要改成确认式 Dialog。

### Text input

点击设置行后编辑文本，确认时才提交。支持空值限制、行数和校验函数。

```kotlin
MeowTextInputPreference(
    title = "昵称",
    key = SettingsKeys.Nickname,
    placeholder = "输入昵称",
    allowBlank = false,
    validator = { value ->
        if (value.trim().length < 2) "至少输入两个字符" else null
    },
)
```

### Info

`MeowInfoPreference(title, modifier, summary, value, leading, trailing)` 显示版本、状态等只读信息。两种风格都不提供行点击、按压反馈或导航箭头，文字保持正常对比度。展示槽位不应放交互控件；不要用空 `onClick` 或禁用 Action 模拟只读信息。

```kotlin
MeowInfoPreference(title = "版本", value = versionName)
```

### Action

用于打开页面、Dialog、链接或执行一次性动作。`value` 可显示当前状态，也可以提供自定义 `trailing`。

```kotlin
MeowActionPreference(
    title = "检查更新",
    summary = "查看当前版本状态",
    value = "0.1.0",
    onClick = onCheckUpdate,
)
```

动作是打开另一个页面时置 `navigation = true`：两种风格均追加各自原生的导航箭头。`false` 表示普通操作，不显示导航箭头；Miuix 从始终带箭头调整为仅导航行带箭头，已有页面跳转调用应显式传 `true`。

### 带图标的列表项

设置行（`MeowInfoPreference`、`MeowActionPreference`、`MeowSwitchPreference`、`MeowCheckboxPreference`、`MeowPopupPreference`、`MeowMultiChoicePreference`、`MeowTextInputPreference` 及对应分组行助手）同时提供 `icon: MeowIconSpec? = null` 与 `leading: (@Composable () -> Unit)? = null`：

- 常规图标直接传 `icon = meowIcon(...)`：只填 `material` 时仅在 Material 3 Expressive 显示，Miuix（含 Glass）下不渲染且不留占位缩进；只填 `miuix` 反之；同时传 `leading` 时优先使用 `leading`。
- 自定义复杂内容（如 40dp 应用图标）使用 `leading` 槽位。

```kotlin
// 1. 仅 Material 显示图标，Miuix 下无图标无缩进
MeowActionPreference(
    title = "外观与主题",
    icon = meowIcon(material = Icons.Outlined.Palette),
    navigation = true,
    onClick = onOpenAppearance,
)

// 2. 两套主题各自填入原生图标（Material 用 ImageVector，Miuix 用 VariableSymbol）
MeowActionPreference(
    title = "外观与主题",
    icon = meowIcon(material = Icons.Outlined.Palette, miuix = MiuixIcons.Symbol.Theme),
    navigation = true,
    onClick = onOpenAppearance,
)

// 3. 应用列表（自定义大图标）仍用 leading 槽位
MeowActionPreference(
    title = "Meow Music",
    summary = "com.meow.music",
    leading = { AppIcon(packageInfo) },
    onClick = { openAppConfig() },
)
```

`icon` 在当前风格解析为 `null` 且 `leading == null` 时，布局自动收紧，同一分组内可自由混排有图标和无图标的行。

## 跨风格图标（`MeowIconSpec` 与 `MeowIcon`）

库不内置图标映射表，由调用侧按主题分别填入各自原生的图标：`Material 3 Expressive` 使用 Compose `ImageVector`（如 `Icons.Outlined.*` / `Icons.Rounded.*`），`Miuix`（含 Glass）直接复用 `:themes:meowui-miuix` 以 `api` 暴露的 `MiuixIcons.Symbol.*`（`VariableSymbol`，支持连续字重 `SymbolWeights.*`）。

```kotlin
// 双套原生图标
val homeIcon = meowIcon(
    material = Icons.Outlined.Home,
    miuix = MiuixIcons.Symbol.Home,
)

// 选中态支持图标切换或 Miuix 字重加重；未填某套主题的 selectedIcon 时自动保持该主题的普通图标
val navItems = listOf(
    MeowNavigationItem(
        label = "首页",
        icon = homeIcon,
        selectedIcon = meowIcon(material = Icons.Rounded.Home, miuix = MiuixIcons.Symbol.HomeFill),
    ),
    MeowNavigationItem(
        label = "弹窗",
        icon = meowIcon(material = Icons.Outlined.Apps, miuix = MiuixIcons.Symbol.Widget),
        selectedIcon = meowIcon(
            material = Icons.Rounded.Apps,
            miuix = MiuixIcons.Symbol.Widget,
            miuixWeight = SymbolWeights.Demibold,
        ),
    ),
)

// 独立绘制组件（当前风格未填时不渲染、不占位）
MeowIcon(
    icon = meowIcon(material = Icons.Rounded.Info, miuix = MiuixIcons.Symbol.Info),
    contentDescription = "关于",
)
```

- **可选槽位 vs 必填槽位**：
  - 可选槽位（设置列表行 `icon`、`MeowMenuItem.icon`、`MeowTip.icon`、`MeowEmptyState.icon`、`MeowIcon`）：当前风格未填时隐藏且不占位。
  - 必填槽位（`MeowNavigationItem.icon`、`MeowTopBarAction.Icon`、`MeowTopBarAction.Menu`、`MeowFab`）：只填了一侧时自动回退到已填的一侧（等同 `MeowIconSpec.same(...)`）。
  - 直接传入 `ImageVector` 的原有写法继续可用，两套主题共用同一个图标；`copy(icon = ...)` 等少数写法需要调整，见[迁移指南](migration-0.1-to-0.2.md#图标)。
- **Miuix `VariableSymbol` 字重**：默认跟随 `MiuixSuite(symbolWeight = ...)` / `GlassSuite(symbolWeight = ...)` / `MiuixGlassSuite(symbolWeight = ...)`（默认 `null`，取每个符号自身 `defaultWeight`），单个图标可通过 `miuixWeight` / `miuixGlassWeight` 覆盖。`miuixGlass` 默认复用 `miuix`，仅在经典 Miuix 与 Glass 需要区分实心/空心或字重时单独指定；只想给 Glass 配图标时使用 `meowGlassIcon(...)`。普通图标位通过 `rememberSymbolPainter` 绘制；底层硬性要求 `ImageVector` 的导航槽位走进程级有界缓存。

### Button

`MeowButton` 是独立按钮，不代表设置值，**不要放进设置分组**——按钮不是列表项，放在分组卡片内会破坏分组语义与圆角结构。把它放在分组之外（如页面底部）：

```kotlin
MeowPreferenceSection(title = "Controls") { /* 设置项 */ }

MeowButton(
    text = "立即应用",
    onClick = onApply,
    modifier = Modifier.fillMaxWidth(),
)
```

## Dialog

所有 Dialog 都是受控组件：`show` 由调用侧持有，`onDismissRequest` 负责关闭。保持调用在组合中，通过 `show = false` 关闭，让 Miuix 完成原生退出动画。

Alert/Loading 关闭时保留最近显示的标题与正文，调用侧可以同时清空结果。单选、多选和输入弹窗保留退出前的草稿，输入错误提示与确认按钮状态也保持到退出；`show = false` 后不再提交确认、选择、输入或取消回调。重新打开时加载最新传入值，打开期间的外部值变化不会覆盖正在编辑的草稿。隐藏时不运行输入校验或单选有效性扫描；打开期间仍响应校验规则变化。

### Alert

```kotlin
MeowAlertDialog(
    show = showResetDialog,
    title = "恢复默认设置",
    message = "此操作会清除当前配置。",
    style = MeowAlertStyle.Warning,
    confirmText = "恢复",
    cancelText = "取消",
    onConfirm = {
        resetSettings()
        showResetDialog = false
    },
    onDismissRequest = { showResetDialog = false },
)
```

`MeowAlertStyle.Standard` 用于普通信息或确认；`Warning` 用于需要警示的操作。

### Single choice

```kotlin
MeowSingleChoiceDialog(
    show = showModeDialog,
    title = "选择高级模式",
    selected = mode,
    options = modes,
    onSelected = {
        mode = it
        showModeDialog = false
    },
    onDismissRequest = { showModeDialog = false },
)
```

Dialog 内部保存临时选择，只有点击确认后才调用 `onSelected`；取消不会修改正式值。

### Text input

`MeowTextInputDialog` 适合需要明确确认的文本输入。它与设置项版本一样支持 `allowBlank`、`validator`、单行和多行设置。

```kotlin
MeowTextInputDialog(
    show = showNameDialog,
    title = "修改昵称",
    initialValue = nickname,
    allowBlank = false,
    onConfirm = {
        nickname = it
        showNameDialog = false
    },
    onDismissRequest = { showNameDialog = false },
)
```

### Loading

`MeowLoadingDialog` 用于短时间、必须阻止其他操作的任务。传入 `onDismissRequest = null` 时不可由用户关闭；普通后台加载优先使用页面内进度或 Tip，避免长期遮挡页面。

```kotlin
MeowLoadingDialog(
    show = saving,
    title = "正在保存",
    message = "请稍候",
)
```

## 顶栏图标与菜单 Popup

顶栏优先使用图标操作。多个次要操作放入 `MeowTopBarAction.Menu`，不要把 Bottom Sheet 按钮当作固定顶栏入口。

```kotlin
MeowPreferencePage(
    title = "模块设置",
    actionItems = listOf(
        MeowTopBarAction.Icon(
            icon = Icons.Rounded.Refresh,
            contentDescription = "刷新",
            onClick = onRefresh,
        ),
        MeowTopBarAction.Menu(
            icon = Icons.Rounded.MoreVert,
            contentDescription = "更多",
            items = listOf(
                MeowMenuItem("导入设置", onClick = onImport),
                MeowMenuItem("导出设置", onClick = onExport),
            ),
        ),
    ),
) {
    // 页面内容
}
```

Material 分支使用 Material Popup，Miuix 分支使用 Miuix Popup。所有图标操作都必须提供可读的 `contentDescription`。

`MeowMenuItem.children` 非空时该项成为子菜单入口（点击展开下一级，`onClick` 被忽略）：Miuix 用原生级联弹窗向外堆叠展开，Material 在同一弹窗内下钻并在顶部提供返回上级的行（下钻期间弹窗宽度锁定为主菜单宽度，不会跳位；Material 端只支持一层下钻）。

菜单还支持分组与选中态，对应 miuix 的 `DropdownEntry`/`DropdownItem` 模型：

- `Menu.groups`：每个子列表一个视觉分组（组间有分隔），非空时 `items` 被忽略；
- `MeowMenuItem.selected`：非 null 即可选中项，true 时行尾显示选中标记（两端都固定贴行右缘，槽位恒定，切换选中不会让弹窗重排）；`summary` 为副文本行，常用于父行显示当前值；
- `Menu.collapseOnSelection = false`：点选不收起弹窗，用于单选/多选式菜单；子菜单场景通常也应设为 false——选一下就把整栈收掉会丢掉用户导航进来的层级。

```kotlin
MeowTopBarAction.Menu(
    icon = Icons.Rounded.Tune,
    contentDescription = "显示选项",
    collapseOnSelection = false,
    groups = listOf(
        listOf(
            MeowMenuItem(
                text = "筛选",
                summary = currentFilterLabel,
                children = filters.map { filter ->
                    MeowMenuItem(
                        text = filter.label,
                        selected = filter == current,
                        onClick = { onFilter(filter) },
                    )
                },
            ),
        ),
        listOf(
            MeowMenuItem(
                text = "已启用优先",
                selected = redirectedFirst,
                onClick = { onRedirectedFirst(!redirectedFirst) },
            ),
        ),
    ),
)
```

## 搜索框

```kotlin
var query by rememberSaveable { mutableStateOf("") }
var expanded by rememberSaveable { mutableStateOf(false) }

MeowSearchBar(
    query = query,
    onQueryChange = { query = it },
    expanded = expanded,
    onExpandedChange = { expanded = it },
    placeholder = "搜索设置",
    cancelText = "取消",
) {
    // 展开后的搜索结果；空查询建议什么都不画（全量列表不是搜索结果）。
    // content 自带容器：列表项用 MeowPreferenceSection / MeowCard 就是
    // 库里一致的一块一块形态，组件只负责边距与系统栏/键盘让位。
    if (query.isNotBlank()) {
        MeowPreferenceSection {
            for (result in results) {
                action(id = result.id, title = result.title, onClick = { onPick(result) })
            }
        }
    }
}
```

动画照常见设置页区分两种入口：

- **内联搜索框（`MeowSearchBar`）**：折叠态渲染为页面里的一条输入条。Material 与经典 Miuix 点按后输入条从原位飞到状态栏下方，底面淡入盖住整页（含顶栏与底栏），取消/系统返回时飞回原位；Miuix Glass 折叠态与未滚动时为 `44.dp` 纯色 `surfaceContainerHigh` squircle 胶囊，展开时底页 150ms 淡出、顶栏内容 400ms 缩至 0.9 并模糊，不透明纯色胶囊从内联位置按 400ms `SearchModeEasing` 平滑飞入顶部，同时右端滑入 44dp 圆形关闭按钮（缩放与延迟 100ms 淡入去模糊），结果滚动后淡入顶部渐进模糊带并过渡为悬浮 Glass 材质。
- **按钮触发搜索面（`MeowSearchOverlay`）**：不渲染折叠态内联搜索框，适合挂在顶栏搜索图标等外部入口（放在 `MeowNavigationScaffold.overlayContent` 或页面内容中）。Miuix Glass 下 100% 对齐上游 `GlassSearchOverlay` 的淡入轻落与滚动玻璃过渡；Material 与经典 Miuix 下直接于顶部展开，不从屏幕顶端跳跃。

经典 Miuix 输入条直接用上游 `InputField`，Miuix 图标统一来自 `miuix-icons-symbol`。两者**都必须用在 `MeowScaffold` 内**——展开态画在 scaffold 的浮层插槽里，inset 与页面同一套；同一 scaffold 下多个搜索实例（常驻 pager 的多页面或同时挂顶栏按钮搜索与列表内联搜索）按槽位身份隔离，互不干扰。

交互约定（两端相同）：

- 折叠时整条输入条可点，点按回调 `onExpandedChange(true)`，随后组件自动抢焦点、弹键盘；
- 展开时的「取消」：Material 是输入条内前导位淡出换成的返回按钮，Miuix 是从右侧滑入的 `cancelText` 文字按钮；两者与系统返回键等效——清空查询词并回调 `onExpandedChange(false)`；
- 查询词非空且已展开时，行内出现清空按钮（缩放淡入），只清词不收起，焦点保留；
- 键盘上的搜索键回调 `onSearch(query)` 后**只收键盘、不收起**（结果就在下方，收起反而看不到）。需要提交即收起，在 `onSearch` 里自己置 `expanded = false`；
- 调用侧程序化把 `expanded` 置回 `false`（例如点中某条结果）不会清词，再次展开时保留查询词；折叠输入条始终显示 `placeholder`。

两端差异只在视觉：Material 为 `surfaceContainerHigh` 药丸容器、56dp 高、前导槽位在放大镜与返回按钮间淡入淡出；Miuix 为 45dp 圆角输入条、miuix 原生放大镜与清空图标，取消文字按钮从右侧挤进来。

## 页面栈

```kotlin
var backStack by remember { mutableStateOf(listOf(Route.Home)) }

MeowNavHost(
    backStack = backStack,
    onBack = { backStack = backStack.dropLast(1) },
    predictiveBackEnabled = appearance.predictiveBackEnabled,
) { route ->
    when (route) {
        Route.Home -> HomePage(onOpenDetail = { backStack = backStack + Route.Detail })
        Route.Detail -> DetailPage(onBack = { backStack = backStack.dropLast(1) })
    }
}
```

返回栈由调用侧持有——一个普通 `List`，入栈/出栈就是换一个列表传进来。宿主负责经典 activity 式推入/弹出转场（新页全宽滑入、旧页约 1/4 视差并轻微压暗）、预测式返回手势直接拖拽弹出转场进度（`predictiveBackEnabled = false` 时退化为普通返回键），以及由栈深度决定的方向与层级。`onBack` 为 null 时不接管系统返回；切换返回处理权不会重建页面组合。页面身份按对象的 `equals` / `hashCode` 判断，同一栈内不可出现相等的页面对象；同一路由的多个实例需带不同 ID。

页面的 `rememberSaveable` 状态与调用侧的返回栈保存是两回事。需要跨 Activity 重建保存返回栈时，使用可保存的路由类型，或为自定义类型提供 `Saver`。

## Scaffold 与滚动顶栏

### Preference page

`MeowPreferencePage` 是设置页的推荐入口，已经组合 `MeowScaffold`、滚动顶栏和 `MeowPreferenceScreen`。

```kotlin
MeowPreferencePage(
    title = "模块设置",
    subtitle = "MeowUI",
    bottomBar = {
        MeowNavigationBar(
            items = navigationItems,
            selectedIndex = selectedPage,
            onItemSelected = { selectedPage = it },
            style = MeowNavigationBarStyle.Floating,
        )
    },
) {
    // MeowPreferenceSection...
}
```

页面内容滚动时，Material 3 Expressive 与 Miuix 会分别使用各自的顶栏滚动行为。顶栏展开、过渡和收起期间，背景应始终与正文表面连续。

`MeowPreferenceScreen` 使用 `Column` + `verticalScroll`，每个分组在绘制前就把行定下来，适合数量有限的设置页。大量动态数据应使用 `MeowScaffold` + `LazyColumn`，每条数据放进独立且带稳定 key 的 lazy item；把整份长列表放进一个 `MeowPreferenceSection` 不会获得懒加载。

`MeowPreferenceScreen`、`MeowPullToRefresh` 等库内容器自动接入顶栏滚动行为，调用侧不必重复接。自建滚动容器（`LazyColumn` / `verticalScroll`）想让顶栏跟随折叠时，在其祖先上加 `Modifier.meowScaffoldScroll()`（不在 `MeowScaffold` 内时为空操作）。`MeowPullToRefresh` 还会在顶栏折叠着时把下拉增量先喂给顶栏展开，展开完毕剩余才进入下拉刷新。

### Scaffold

非设置页面可以直接使用 `MeowScaffold`。`content` 会收到系统栏、顶栏和底栏对应的 `PaddingValues`，内容必须使用这些间距。

## Tab

```kotlin
MeowTabRow(
    tabs = listOf("常规", "高级", "关于"),
    selectedIndex = selectedTab,
    onTabSelected = { selectedTab = it },
    style = MeowTabRowStyle.Standard,
)
```

- Material 3 Expressive：使用 connected button group 结构。
- Miuix：`Standard` 使用原生 `TabRow`，`Contour` 使用原生 `TabRowWithContour`。
- `selectedIndex` 必须位于 `tabs.indices`，页面状态由调用侧持有。

## 普通与悬浮底栏

```kotlin
val navigationItems = listOf(
    MeowNavigationItem("设置", Icons.Rounded.Settings),
    MeowNavigationItem("日志", Icons.Rounded.List, badge = "3"),
)

MeowNavigationBar(
    items = navigationItems,
    selectedIndex = selectedPage,
    onItemSelected = { selectedPage = it },
    style = MeowNavigationBarStyle.Floating,
)
```

- `MeowNavigationBarStyle.Standard`：Material 使用 Expressive `ShortNavigationBar`，Miuix 使用原生普通底栏。
- `MeowNavigationBarStyle.Floating`：两种风格共用库内的滑动胶囊布局，并分别取用当前风格的配色、形状与反馈；Material 高度为 64 dp。选中指示器支持直接拖动切页，两者都保留图标、单行文字、选中状态与安全区间距。
- `showFloatingLabels = false` 可隐藏悬浮底栏图标下方的名称，仅悬浮样式受影响。
- sample 的“Floating bottom bar”开关可直接比较普通与悬浮样式。
- `badge` 为空时不显示；`enabled = false` 时该项不可操作。
- Miuix Glass 限制（受上游 `GlassNavigationItem` / `GlassNavigationBar` / `GlassNavigationRail` 约束）：`MeowNavigationItem.enabled = false` 仍会拦截点击不触发切页，但外观与无障碍状态不区分禁用态；单条 `MeowNavigationItem.modifier` 与侧栏自定义 `header` 槽位在 Glass 风格下不生效；Glass 底栏的 `selectedIcon` 与 `icon` 不同时，切换选中项会重建对应条目，键盘焦点与颜色过渡不会延续，需要保持键盘焦点时 Glass 两种状态应使用同一图标。
- 重复点击当前项不会再次触发切页；悬浮指示器拖动时会接管并取消旧动画，松手后只提交一次最终目标。

## 底部导航页面外壳

少量固定 Tab 使用 `MeowNavigationScaffold`，由库同步顶栏标题、副标题、顶栏动作、底栏（或宽屏侧栏）选中态与分页，无需额外维护 `selectedPage`。

```kotlin
val navigationItems =
    listOf(
        MeowNavigationItem(label = "首页", icon = Icons.Outlined.Home, pageTitle = "应用首页"),
        MeowNavigationItem(label = "设置", icon = Icons.Outlined.Settings, pageTitle = "模块设置"),
    )

MeowNavigationScaffold(
    items = navigationItems,
    subtitle = { page -> if (page == 0) "运行正常" else "" },
    actionItems = { page -> if (page == 0) homeActions else emptyList() },
    navigationBarStyle = MeowNavigationBarStyle.Floating,
) { page, padding ->
    // 自建滚动容器使用 padding；MeowPreferenceScreen 已自动读取外壳间距。
    MeowPreferenceScreen {
        MeowPreferenceSection(title = if (page == 0) "概览" else "设置") {
            info(id = "page", title = "当前页", value = page.toString())
        }
    }
}
```

- `items` 非空；顶栏标题优先取 `MeowNavigationItem.pageTitle`，为 null 时回退到 `label`。
- `subtitle` 与 `actionItems` 接收当前 `page` 索引，允许不同 Tab 提供不同的副标题与顶栏按钮。
- 宽屏推荐两套正交结构二选一，不叠三栏：
  1. **持久导航轨（`MeowPersistentRailHost` + `MeowNavigationRail`）**：置于 `MeowNavHost` 外层，推入子页时保留导航轨；支持可选 `secondaryItems`（次级快捷入口，支持 `selectedIndex = -1`）。Material 用 `WideNavigationRail`，经典 Miuix 用 `NavigationRail`，Miuix Glass 用原生悬浮 `GlassNavigationRail`（展开为 `250.dp` 左侧悬浮玻璃栏并显示 `secondaryItems`，收起为顶部居中文字胶囊，主 Tab 淡出重复标题、推入子页保留标题并避让胶囊，搜索自动下移至胶囊下方）。
  2. **主从双栏（`MeowAdaptiveLayout`）**：用于列表 + 详情场景，左栏固定 `360–400.dp` 保持紧凑底栏，右栏独立 `MeowNavHost`。
- 在 `MeowNavigationScaffold` 内传入 `navigationRail` 或外层接入 `MeowPersistentRailHost` 时自动隐藏底栏，也可传入外部 `selection` 共享分页状态；Miuix Glass 下底部导航栏固定使用原生 `GlassNavigationBar`（无铺满标准底栏）。
- 页面按索引保存状态，只用于数量与顺序稳定的 Tab；动态业务路由仍使用 `MeowNavHost`。需要外部直接控制页码时，组合下方的底层 API。
- `keepPagesAlive` 默认保活当前页及左右相邻各一页（`beyondViewportPageCount = 1`），兼顾相邻页横滑即时响应与内存占用；重页面可关闭以仅保留当前可见页。后台任务仍由业务管理，保活不等于暂停。
- `onPageSettled` 在页面实际停稳且发生变化时通知；`enabled` 只限制导航项操作，不阻止滑动到该页。
- `overlayContent` 在 Scaffold 内、Pager 外只组合一份，适合 Bottom Sheet；`snackbarState` 复用统一消息宿主。

## 导航分页

`rememberMeowNavigationSelection(pagerState, onSettled, transition)` 提供导航选中态与 `select(index)`；配合 `MeowNavigationPager(selection)` 或 `MeowNavigationScaffold(transition = ...)` 使用。横滑切页采用上游弹簧参数并即时同步选中索引；点击底部栏/侧边栏切页支持三种过渡方式（`MeowNavigationTransition`）：

- `Instant`：闪现，无动画立即切换。
- `Fade`：缓变，淡出跳转再淡入。
- `Slide`（默认）：经过动画，沿分页轴以弹簧滑过中间页（对齐上游 Miuix）。

可在调用侧传 `transition` 写死，也可省略 `transition` 以跟随 `MeowAppearance.navigationTransition`，由内置外观页 `MeowAppearancePage`（`MeowAppearanceOptions.navigationTransition`）让用户自行选择并持久化。

`keepPagesAlive` 默认为 `true`，保活当前页及左右相邻各一页（`beyondViewportPageCount = 1`），适合少量固定导航页。重页面或后台页面有持续工作时，可设为 `false` 仅保留当前页；页面自身的长期任务仍应按业务可见状态管理。当前页面保存身份按索引区分，不适用于依赖稳定业务 key 的动态重排。

## Bottom Sheet

```kotlin
MeowBottomSheet(
    show = showSheet,
    title = "更多设置",
    onDismissRequest = { showSheet = false },
) {
    // Sheet 内容
}
```

`startAction` 与 `endAction` 可放置关闭、确认等操作。Bottom Sheet 适合承载与当前页面相关的补充内容，不应代替顶栏的常用图标菜单。Material、Miuix 与 Miuix Glass 分支均自带内容滚动、触觉/回弹反馈与底部安全区间距（导航栏与标题栏），在大屏下居中并限制最大宽度为 `640.dp`；空标题与空动作不会占位。内容槽位的左右与底部边距由组件自身提供，调用侧不需要再加。

Miuix 分支为应用内 `OverlayBottomSheet`，经由 miuix Scaffold 的 popup host 渲染：`MeowBottomSheet` 必须放在某个 `MeowScaffold` 的组合子树内（内容槽位即可），与 Scaffold 平级（例如直接挂在导航层）时 Miuix 风格下不会显示。

## 内容卡片

```kotlin
// 状态卡：容器色由运行状态决定，内容色一并传入。
MeowCard(
    containerColor = MeowTheme.colors.error,
    contentColor = MeowTheme.colors.onError,
) { /* 卡片内容 */ }

// 分段拼卡：相邻卡片在 Material 下拼成一张分组卡片，Miuix 下保持独立卡片。
items.forEachIndexed { index, item ->
    MeowCard(index = index, count = items.size) { /* 条目内容 */ }
}
```

常见设置页 首页式状态卡/信息卡。默认是当前风格的普通卡面；`containerColor`/`contentColor` 给状态色调（内容色会作为 `LocalContentColor` 提供）；`onClick` 让整卡可点。`index`/`count` 适合条目数由数据决定、放进 `LazyColumn` 的列表卡——这样拿不到同一个分组里的连续位置，用这两个参数自己给；组内间距由组件自动补齐。

## Snackbar

```kotlin
val snackbarState = rememberMeowSnackbarState()
val scope = rememberCoroutineScope()

MeowScaffold(
    title = "模块设置",
    snackbarState = snackbarState,
) { /* 页面内容 */ }

scope.launch {
    val result = snackbarState.show("已保存", actionLabel = "撤销")
    if (result == MeowSnackbarResult.ActionPerformed) {
        undo()
    }
}
```

`show` 挂起到 snackbar 消失并返回 `MeowSnackbarResult`；Material 与 Miuix 分别使用各自的原生 Snackbar 宿主与滑动关闭手势。`snackbarState` 也可传给 `MeowPreferencePage`。

切换 UI 风格时，当前消息以 `Dismissed` 结束，等待中的消息按新风格显示。使用与宿主同生命周期的协程作用域调用 `show`，页面移除时一并取消等待。

## Tip

```kotlin
MeowTip(
    title = "设置未保存",
    message = "libxposed service 当前不可用。",
    style = MeowTipStyle.Warning,
    actionText = "重试",
    onAction = onRetry,
)
```

支持 `Info`、`Success`、`Warning`、`Error`，原有 `message` 调用继续适用。Material 使用侧边图标、文本列和底部操作；Miuix 使用原生 Card 的标题行、全宽正文和原生按钮。颜色均来自当前风格主题，Miuix 不再使用固定的告警色板。级别由图标和文案共同表达，不保证跨主题固定为绿色或黄色。

- `icon = null` 使用该级别的默认图标；`showIcon = false` 移除图标及其占位。
- `actionText` 非 null 时必须提供 `onAction`；操作按钮位于正文下方，`actionModifier` 只作用于该按钮。
- `onDismissRequest` 非 null 时显示关闭按钮，并要求非空、本地化的 `dismissContentDescription`。
- 关闭只发出请求，不自动隐藏、不弹确认框、不读写设置。调用侧决定是否需要确认、是否只关闭本次提示或持久化“不再提示”，可以接任意存储实现。

多段说明、列表与强调文字使用正文槽；组件不解析 Markdown。槽内的 Compose Material `Text` 会继承当前风格的正文排版和颜色，业务无需按风格分支；`BasicText` 需要显式设置样式。

```kotlin
// import androidx.compose.material3.Text
var showNotice by rememberSaveable { mutableStateOf(true) }

if (showNotice) {
    MeowTip(
        title = "导出前请确认",
        style = MeowTipStyle.Warning,
        actionText = "查看说明",
        onAction = onOpenHelp,
        onDismissRequest = { showNotice = false },
        dismissContentDescription = "关闭导出提示",
    ) {
        Text("导出文件包含规则和目标目录。")
        Text("分享给其他设备前，请检查目录权限。")
    }
}
```

上述示例只保存页面显隐状态，不代表持久化“不再提示”。接入异步存储时，由调用侧区分“尚未加载”和“需要显示”，避免已关闭的提示在首次加载时闪现。

## 取色窗口

```kotlin
MeowColorPickerDialog(
    show = showColorPicker,
    dynamicColor = dynamicColor,
    seedColor = seedColor,
    onDynamicColorChange = { dynamicColor = it },
    onSeedColorChange = { seedColor = it },
    onDismissRequest = { showColorPicker = false },
)
```

统一的取色窗口：第一个色块表示跟随壁纸（系统动态取色，Android 12+ 显示），其余为自定义种子色，可用 `presetColors` 替换；每个色块以该种子展开后的配色按当前风格绘制色票预览，行末的彩虹色块打开调色盘自选任意颜色。选择即时通过回调生效，适合与 `MeowTheme` 的 `dynamicColor` / `seedColor` 直接绑定。

## 调色盘

```kotlin
// 内嵌控件：放在任意页面/自定义对话框里
MeowColorPalette(
    color = color,
    onColorChanged = { color = it },
    mode = MeowColorPaletteMode.Sliders, // 或 Grid（HSV 网格）
    colorSpace = MeowColorPaletteSpace.Hsv, // Sliders 模式可选 Hsv/OkHsv/OkLab/OkLch
)

// 弹窗形态：确认后一次性提交
MeowColorPaletteDialog(
    show = showPalette,
    initialColor = color,
    onConfirm = {
        color = it
        showPalette = false
    },
    onDismissRequest = { showPalette = false },
)
```

自选任意颜色的调色盘控件（位于可选模块 `:meowui-color`，包名保持 `io.github.lingqiqi5211.meowui.component`），纯 Compose Foundation + Canvas 绘制，不依赖 `miuix-ui` 或 `material3`，任何主题套件页面都可以直接内嵌；需要弹窗形态时用 `MeowColorPaletteDialog`（自动适配当前激活主题的原生弹窗容器，含 Miuix Glass）。`Sliders` 为滑条式（支持 `Hsv` / `OkHsv` / `OkLab` / `OkLch` 4 种色彩空间），`Grid` 为网格式取色盘，`showAlpha` 可开启透明度滑条；`MeowColorPaletteDialog` 的 `keepAlpha` 默认 false，确认时透明度强制为 1，适合直接作种子色。

## 外观设置页

普通应用、Xposed recipe 与 Desktop 示例都应优先复用 `MeowAppearancePage`；已有页面外壳时使用 `MeowAppearanceContent`。通过 `labels`、`options`、套件 `exposedOptions` 和条目扩展槽定制，不通过 `extraContent` 重复绘制内置设置。完整接入示例见 [AI 配方](ai/recipes.md#外观页统一复用)。

`MeowAppearance` 用 `style` 选择 Material 3 Expressive 或 Miuix，用 `suiteValues` 保存各主题专属选项；`amoledDarkEnabled`、`miuixMonetEnabled`、`miuixGlassEnabled` 是其中三项的便捷属性。把同一个 `MeowConfig` 传给 `rememberMeowAppearanceState(config)` 与 `MeowTheme(appearance, config)`，外观选项会自动读取、观察和保存：

```kotlin
val (appearance, setAppearance) = rememberMeowAppearanceState(config = AppMeowConfig)

MeowTheme(appearance = appearance, config = AppMeowConfig) {
    MeowAppearancePage(
        appearance = appearance,
        onAppearanceChange = setAppearance,
        onBackClick = onBack,
    )
}
```

- **自动隐藏未启用的能力**：「界面风格」按当前组合列出可选风格（`MiuixGlassSuite()` 在支持模糊时直接合并展示 `Material 3 Expressive`、`Miuix` 与 `Miuix Glass` 三项，不再单开开关）；未引入 `:meowui-color` 时隐藏色票与自定义颜色、配色风格及色彩标准行，未启用模糊时隐藏背景模糊开关，未引入 `:meowui-floating-bar` 时隐藏悬浮底栏开关。主题组合见[开始使用](getting-started.md#按需选择模块与设置页依赖)。
- **每套主题开放定制（`MeowSuiteOption<T>`）**：每套主题各自存在原生差异，可通过构造函数参数 `exposedOptions` 向使用者开放专属调节项，也可通过 `tokenTransform` 覆盖配色 token：
  - `MaterialExpressiveSuite(exposedOptions = setOf(MaterialSuiteOptions.AmoledDark, MaterialSuiteOptions.ExpressiveMotion))`：支持开放 AMOLED 纯黑与 Expressive 弹簧动效开关。
  - `MiuixGlassSuite(exposedOptions = setOf(MiuixSuiteOptions.MonetEnabled, MiuixSuiteOptions.OverscrollBounce))`：支持开放 Monet 取色与列表边缘弹性回弹开关。Glass 选项并入「界面风格」下拉，由主题组合决定，不在 `exposedOptions` 中设置。

- **头图与深浅切换**：默认显示内置的 `MeowAppearancePreview` —— 按当前激活风格实时绘制（Material 为分段列表与胶囊导航、Miuix 为大标题与整块卡片、Miuix Glass 为圆形玻璃按钮与半透明底栏），并随设备形态自动切换（手机含固定/悬浮底栏、展开态折叠屏含折痕双栏、平板为侧栏双栏）。紧贴其下的是对应风格的深浅模式分段切换（Material 为带图标的 connected button group，Miuix 为 `TabRowWithContour`，Glass 为纯色外框的 `GlassSegmentedTabRow`）。通过 `options = MeowAppearanceOptions(preview = false)` 可去掉头图（此时深浅切换上方补出分组标题）；`previewContent` 不为 null 时用自定义内容替换，同样不需要区分 Material 与 Miuix。
- **按功能块裁剪**：`options: MeowAppearanceOptions` 决定显示哪些功能块——头图、主题色（色票、Monet 开关、色彩风格、色彩标准）、深浅模式、AMOLED、界面风格、悬浮底栏、模糊、Miuix Glass、预测式返回、界面缩放，默认 `All`；`None` 关掉全部，只剩调用侧自己的内容。一个分组里的功能块全关、也没有自定义条目时，整组连标题一起不显示。使用 `MiuixGlassSuite()` 时，`Miuix Glass` 选项只在 `options.miuixGlass` 开启且设备支持背景模糊时显示，与 `options.blur` 和 `blurEnabled` 无关。
- **自定义条目**：`colorItems`、`interfaceItems` 是普通的 `MeowPreferenceSectionScope.() -> Unit`，追加到「颜色」「界面」分组末尾，可用分组内任何行助手；给了它们，对应分组就会显示。这个 lambda 不是 Composable，需要 `stringResource`、`remember` 或其它组合调用的内容，放进行内 `preference(id) { ... }` 或 `item(id) { ... }` 的叶子。`extraContent` 追加在全部内置分组之后，可放整组。
- 界面缩放范围为 80%–110%，松开 Slider 后即时提交生效；系统字体缩放比例保持不变。
- 当前源码基线的 `MeowPaletteStyle.Cmf` 固定使用 `MeowColorSpec.Spec2026`，两套 UI 都支持。utilities 6 对 TonalSpot、Neutral、Vibrant、Expressive 的 2026 请求会降为 2025，因此这四种风格只显示 2021 / 2025；直接传入 2026 时也归为 2025。其余风格继续使用 2021。色彩标准只有一个有效选项时不可切换，有多个选项时可打开菜单选择。色彩标准独立于 Material 3 Expressive 的组件、形状与动效。
- 直接构建与宿主 `includeBuild` 均使用固定 Miuix 源码及 utilities 6，不再使用 Maven 0.9.4 的旧配色适配路径。普通应用与 Xposed 的有效配色选项一致，默认值不变，取色预览与实际主题采用相同规则。RC 阶段仅支持源码级接入，并使用最新 Miuix 快照，见[开始使用](getting-started.md)。
- `amoledDarkEnabled` 为 AMOLED 纯黑深色开关（背景与 surface 容器压成纯黑，保留 surfaceBright 卡片层次），叠加在深色模式上——深色生效时（含跟随系统进入深色）即应用；仅 Material 3 Expressive 分支生效并显示该开关，Miuix 分支忽略。
- `blurEnabled`（默认开）控制顶栏与悬浮底栏的内置背景磨砂：在 `MeowScaffold` 内且设备支持 RuntimeShader 时，栏体对身后内容做模糊并叠半透明底色；关闭或设备不支持时自动回退不透明底色。该开关经 `MeowTheme(appearance = …)` 统一入口生效。模糊经 RuntimeShader 实现，Android 13 起可用（`MeowBlur.isSupported`）；更低版本外观页不显示模糊开关，主题也忽略 `blurEnabled`。
- `miuixGlassEnabled` 默认关闭，只在 MD3E + Miuix + Glass 组合（`MiuixGlassSuite()`）中生效；设备支持背景模糊时，外观页「界面风格」下拉直接提供 `Miuix Glass` 选项（不再显示单独开关）。MD3E + Glass 组合（`GlassSuite()`）固定使用 Glass，界面风格直接为 `Material 3 Expressive` / `Miuix Glass`。选中 `Miuix Glass` 时背景模糊与悬浮玻璃底栏（`GlassNavigationBar`）一体化启用，外观页自动隐藏「背景模糊」与「悬浮底栏」开关以避免状态冲突；切回 Material 或经典 Miuix 时两项开关照常显示。没有 `MeowScaffold` 提供的背景时，组件使用常规 Miuix 表面。可通过 `options.miuixGlass` 隐藏该风格选项。
- `floatingNavigationBarEnabled`（默认开）只保存偏好：应用的底栏按它选择 `MeowNavigationBarStyle.Floating` 或 `Standard`（sample 即如此）。外观页的界面分组有对应开关。
- 「颜色」分组内的色票行下方提供独立的「自定义颜色」行（已选自定义色时行尾显示当前色点），点击打开包含颜色预览、色块网格与透明度滑条的弹窗（Material 使用 `MeowColorPalette(mode = Grid, showAlpha = true)`，Miuix 与 Glass 使用 Miuix 原生 `ColorPalette`）；确认时按透明度与当前表面色混合为不透明种子色。弹窗标题与按钮文案经 `MeowAppearanceLabels.customColor/dialogConfirm/dialogCancel`（独立使用的 `MeowColorPicker` 仍在色票行末尾保留自定义色票，通过同名参数本地化）。
- Miuix 风格下可通过 Monet 开关关闭取色，改用 Miuix 原生配色；关闭后色票、自定义颜色与配色风格、色彩标准选项一并隐藏。Material 分支忽略该开关。
- 预测性返回只保存使用者偏好，导航层需要自行读取 `predictiveBackEnabled` 决定返回行为。使用 `MeowNavHost` 时直接把该值传给同名参数即可（sample 即如此）：开启时手势拖拽弹出转场进度，关闭时退化为普通返回键出栈；Android 14 以下不会显示该选项。自带导航层的应用可参考 InstallerX-Revived 的做法，用 `NavigationBackHandler` 在关闭时拦截系统预测手势。

### 自定义外观页

宿主自带顶栏与滚动容器（例如页面本身就是 `MeowNavHost` 里的一屏）时，用 `MeowAppearanceContent` 只嵌入选项正文，参数与 `MeowAppearancePage` 一致，去掉了页面壳。

只有内置页面及其 `labels`、`options`、条目扩展槽都无法满足布局需求时，才考虑组合基础组件实现自定义外观页；常规接入直接复用上述封装。自定义页面仍使用同一份 `MeowAppearance`：

```kotlin
@Composable
fun MyAppearancePage(
    appearance: MeowAppearance,
    onChange: (MeowAppearance) -> Unit,
    onBack: () -> Unit,
) {
    MeowPreferencePage(title = "外观", onBackClick = onBack) {
        // 1. 头图：内置预览或任何自定义 Composable
        MeowAppearancePreview(appearance)

        // 2. 主题色：横向色票选择器（也可以改用 MeowColorPickerDialog 弹窗取色）
        MeowColorPicker(
            dynamicColor = appearance.dynamicColor,
            seedColor = appearance.seedColor,
            paletteStyle = appearance.paletteStyle,
            colorSpec = appearance.colorSpec,
            onDynamicColorChange = { onChange(appearance.copy(dynamicColor = it)) },
            onSeedColorChange = {
                onChange(appearance.copy(dynamicColor = false, seedColor = it))
            },
        )

        // 3. 深浅模式：三段 Tab
        val modes = MeowThemeMode.entries
        MeowTabRow(
            tabs = listOf("跟随系统", "浅色", "深色"),
            selectedIndex = modes.indexOf(appearance.themeMode),
            onTabSelected = { onChange(appearance.copy(themeMode = modes[it])) },
            style = MeowTabRowStyle.Contour,
        )

        // 4. 其余选项照常用偏好分组组装
        MeowPreferenceSection(title = "界面") {
            choice(
                id = "paletteStyle",
                title = "调色板风格",
                value = appearance.paletteStyle,
                options = MeowPaletteStyle.entries,
                onValueChange = { onChange(appearance.copy(paletteStyle = it)) },
            )
            switch(
                id = "predictiveBack",
                title = "预测式返回",
                checked = appearance.predictiveBackEnabled,
                onCheckedChange = { onChange(appearance.copy(predictiveBackEnabled = it)) },
            )
        }
    }
}
```

要点：

- 把同一份 `MeowAppearance` 同时交给 `MeowTheme(appearance = …)` 和自定义页面，每次变更通过回调回传并持久化（sample 用 `PreferenceKey` 逐字段存取，见 [MainActivity.kt](../sample/src/main/kotlin/io/github/lingqiqi5211/meowui/sample/MainActivity.kt) 的 `updateAppearance`）。
- 所有积木都是风格自适应的，页面代码不需要出现任何 Material 或 Miuix 类型。
- Miuix 关闭 Monet 时种子色与调色板不生效，自定义页面建议参照默认页用 `appearance.style != MeowUiStyle.Miuix || appearance.miuixMonetEnabled` 控制相关选项的显隐。
- 不保存外观状态的页面可以使用 `MeowTheme(style = …, config = …)`；弹窗取色使用 `MeowColorPickerDialog`。

## 下拉刷新

```kotlin
MeowPullToRefresh(
    isRefreshing = refreshing,
    onRefresh = onRefresh,
) {
    RefreshableContent()
}
```

`isRefreshing` 是调用侧持有的正式状态。内容本身应可滚动；Miuix 分支会与当前顶栏滚动行为协作，调用侧不需要另建一套刷新状态机。

## Blur

顶栏与悬浮底栏在 `MeowScaffold` 内默认自带背景磨砂，由 `MeowAppearance.blurEnabled` 统一控制，无需任何额外接线；设备不支持 RuntimeShader（API < 33）时自动回退不透明底色，尺寸、间距和点击区域不变。悬浮底栏只在胶囊轮廓内取样和着色，不会出现底部矩形遮罩。

注意底层依赖声明 minSdk 33：**minSdk 低于 33 的应用（无论是否开启 Blur）都要在主 Manifest 加 `<uses-sdk tools:overrideLibrary="top.yukonga.miuix.kmp.blur" />`**。

## 库内渲染控件的 modifier

MeowUI 自己渲染的控件，调用侧通过对应的 modifier 参数触达——用于打 testTag、约束尺寸，而不必把控件搬回业务层重写。

| 组件 | 参数 | 作用于 |
| --- | --- | --- |
| `MeowTopBarAction.Icon` / `.Text` / `.Menu` | `modifier` | 该操作渲染出的按钮本体（点击与语义同一节点） |
| `MeowNavigationItem` | `modifier` | 承载点击与选中状态的导航项。Material 悬浮底栏在胶囊指示器内还会绘制一份装饰性副本，该副本不套用此 modifier，避免语义重复 |
| `MeowTopBar` / `MeowScaffold` / `MeowPreferencePage` / `MeowAppearancePage` | `navigationModifier` | 由 `onBackClick` 生成的内置返回按钮；传了自定义 `navigationIcon` 时不生效（自定义内容自带 modifier） |
| `MeowAlertDialog` / `MeowSingleChoiceDialog` / `MeowTextInputDialog` | `confirmModifier`、`cancelModifier` | 对话框自己构建的确认/取消按钮 |
| `MeowTextInputDialog` | `fieldModifier` | 对话框内的输入框 |
| `MeowTip` | `actionModifier` | Tip 右侧的操作按钮 |

`MeowAlertDialog` 另外提供两个行为参数：

- `confirmEnabled`：草稿非法时禁用确认按钮，和 `MeowTextInputDialog` 的校验行为一致。
- `onCancel`：取消按钮默认上报 `onDismissRequest`（两者语义相同时正确）。需要区分时传 `onCancel`——例如「未保存更改」提示里按钮表示放弃，而返回键或点击外部表示留在当前页。

顶栏菜单项 `MeowMenuItem` 没有 `modifier`：Miuix 原生 dropdown 不接受逐项 modifier，加一个在 Miuix 分支被静默丢弃的参数会破坏「同一组件在两种风格下行为一致」的约定。需要逐项定位时改用 `MeowPopupPreference`。

## 自适应布局

`MeowAdaptiveLayout` 在宽屏显示列表与详情双栏，在窄屏根据 `MeowCompactPane` 显示其中一栏。设置状态仍由调用侧持有，不会因布局切换而复制。
