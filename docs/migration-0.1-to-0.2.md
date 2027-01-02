# 从 0.1.5 迁移到 0.2.0

本文列出从 0.1.5 升级到 0.2.0 需要修改的代码。0.2.0 仍在 RC 阶段，当前通过源码接入，步骤见[开始使用](getting-started.md#使用-composite-build)。

## 必改项

| 0.1.5 | 0.2.0 | 说明 |
| --- | --- | --- |
| 只依赖 `meowui` 或 `meowui-xposed` | 再加两套主题模块 | [依赖与主题组合](#依赖与主题组合) |
| `MeowTheme(appearance)`、`MeowTheme(style = …)` | 增加必填参数 `config` | [主题入口](#主题入口) |
| `MeowPreferenceSection { MeowSwitchPreference(…) }` | `MeowPreferenceSection { switch(…) }` | [设置分组](#设置分组meowpreferencesection-改用普通构建器) |
| `item(key = …, visible = …)` | `if (…) item(id = …)` | [设置分组](#设置分组meowpreferencesection-改用普通构建器) |
| `MeowAppearancePage(showPreview = false)` | `options = MeowAppearanceOptions(preview = false)` | [外观设置页](#外观设置页) |
| `MeowAppearancePreview()` | `MeowAppearancePreview(appearance)` | [外观设置页](#外观设置页) |
| `MeowIcons`、`MeowNavigateIcon`、`MeowFolderIcon`、`MeowFileIcon`、`MeowSortIcon` | 直接传入 `ImageVector` | [图标](#图标) |
| `XposedModule.createPreferenceStore` | `XposedModule.createPreferenceReader` | [存储与 libxposed](#存储与-libxposed) |

以上改动都会在编译时报错，可以按报错逐项修改。

## 依赖与主题组合

0.1.5 的 `meowui` 自带两套界面。0.2.0 把主题、取色、模糊和悬浮底栏拆成独立模块，应用只打包用到的部分。`meowui-core` 由 `meowui` 传递，不用单独声明。

主题固定为三种组合，都包含 Material 3 Expressive（MD3E）：

| 组合 | 主题依赖 | `MeowConfig.miuix` | 外观页可选 |
| --- | --- | --- | --- |
| MD3E + Miuix | `meowui-material`、`meowui-miuix` | `MiuixSuite()` | Material 3 Expressive / Miuix |
| MD3E + Glass | `meowui-material`、`meowui-miuix-glass` | `GlassSuite()` | Material 3 Expressive / Miuix Glass |
| MD3E + Miuix + Glass | `meowui-material`、`meowui-miuix-glass` | `MiuixGlassSuite()` | Material 3 Expressive / Miuix / Miuix Glass |

其余模块按需添加：

| 模块 | 提供的能力 | 不引入时 |
| --- | --- | --- |
| `meowui-color` | 完整调色板、色彩标准与取色器 | 外观页隐藏取色相关选项 |
| `meowui-blur` | 顶栏和底栏的背景磨砂 | 使用不透明表面。两种 Glass 组合已自带，不用再引入 |
| `meowui-floating-bar` | 悬浮胶囊底栏 | 悬浮样式按标准底栏显示 |

想得到与 0.1.5 接近的功能，可选择 MD3E + Miuix，并引入以上三个模块：

```kotlin
dependencies {
    implementation("io.github.lingqiqi5211.meowui:meowui:0.2.0-rc01") // Xposed 模块改用 meowui-xposed
    implementation("io.github.lingqiqi5211.meowui:meowui-material:0.2.0-rc01")
    implementation("io.github.lingqiqi5211.meowui:meowui-miuix:0.2.0-rc01")
    implementation("io.github.lingqiqi5211.meowui:meowui-color:0.2.0-rc01")
    implementation("io.github.lingqiqi5211.meowui:meowui-blur:0.2.0-rc01")
    implementation("io.github.lingqiqi5211.meowui:meowui-floating-bar:0.2.0-rc01")
}
```

只有 Hook 进程、没有设置页的模块只依赖 `meowui-xposed`，不需要主题模块。

## 主题入口

在应用入口声明一次 `MeowConfig`，再传给 `MeowTheme`。漏掉 `material`、`miuix` 或 `config` 都无法编译。

0.1.5：

```kotlin
MeowTheme(appearance = appearance) { SettingsPage() }
```

0.2.0：

```kotlin
val AppMeowConfig = MeowConfig(
    material = MaterialExpressiveSuite(),
    miuix = MiuixSuite(),
    color = MeowColorExtension(),
    blur = MeowBlurExtension(),
    floatingBar = MeowFloatingBarExtension(),
)

MeowTheme(appearance = appearance, config = AppMeowConfig) { SettingsPage() }
```

`MeowTheme(style = …)` 同样需要加上 `config = AppMeowConfig`。

`MeowAppearance` 有两处变化：

- 它不再是 data class，不能解构。`copy` 和相等比较照常可用。
- 构造参数在 `blurEnabled` 之后新增了 `floatingNavigationBarEnabled`，末尾新增了 `miuixGlassEnabled`。按位置传参的代码改用具名参数。

## 设置分组：`MeowPreferenceSection` 改用普通构建器

### 变化

`content` 从 `@Composable MeowPreferenceSectionScope.() -> Unit` 改为普通的
`MeowPreferenceSectionScope.() -> Unit`：

- 每次组合都完整跑一趟，跑出来的就是这一帧最终可见的行。`if`、`for` 与空列表按普通 Kotlin
  语义生效，不再需要额外的“这一趟重跑了”声明。
- 条目身份从「`PreferenceKey` 名 / 行标题 / 声明序号」改为 `id: Any`。普通行与受控行仍要求显式传入 `id`；绑定 `PreferenceKey` 的行助手（`switch`、`checkbox`、`slider`、`choice`、`textInput`）默认以 `key.name` 作为 `id`，同一分组内复用同一 key 时显式传入不同 `id` 区分。同一趟里出现重复 `id` 会抛 `IllegalArgumentException`。
- 行助手改名为小写：`action`、`switch`、`checkbox`、`slider`、`choice`、`textInput`，其中 `MeowPopupPreference` 对应 `choice`；新增只读 `info` 和自带容器设置行入口 `preference`。`textInput` 的两个重载与顶层 `MeowTextInputPreference(key, ...)` 均支持 `confirmText` / `cancelText` 本地化文案。
- `item(...)` 的第一个参数是必填 `id`，不再有 `visible` 参数；条件行直接写 `if`（`visible` 的便捷写法被删除，避免同一件事有两种写法）。

分组外继续直接使用顶层组件（`MeowActionPreference`、`MeowSwitchPreference` 等）。
只读信息使用 `MeowInfoPreference`；页面跳转显式传 `navigation = true`，普通动作不显示导航箭头。

### 改法

0.1.5：

```kotlin
MeowPreferenceSection(title = "功能") {
    MeowSwitchPreference(
        title = "启用功能",
        key = SettingsKeys.Enabled,
    )

    item(key = "notice", visible = showNotice) {
        Text(stringResource(R.string.notice), modifier = Modifier.padding(16.dp))
    }

    if (showAdvanced) {
        MeowSliderPreference(
            title = "强度",
            key = SettingsKeys.Intensity,
        )
    }
}
```

0.2.0：

```kotlin
// 组合调用放在分组之前，或者放进 preference / item 的叶子。
val notice = stringResource(R.string.notice)

MeowPreferenceSection(title = "功能") {
    switch(id = "enabled", title = "启用功能", key = SettingsKeys.Enabled)

    if (showNotice) {
        item(id = "notice") {
            Text(notice, modifier = Modifier.padding(16.dp))
        }
    }

    if (showAdvanced) {
        slider(id = "intensity", title = "强度", key = SettingsKeys.Intensity)
    }
}
```

- `item(key = "x", visible = v) { … }` → `if (v) item(id = "x") { … }`。
- `MeowXxxPreference(...)` 写在分组里 → 对应的小写助手，或 `preference(id = …) { MeowXxxPreference(...) }`，以保留 `groups`、`optionLeading` 等高级参数；不再需要传容器参数。
- 应用自己的 `SettingsSection` / `SettingsCard` 包装使用 `content: MeowPreferenceSectionScope.() -> Unit`，去掉参数类型上的 `@Composable`。
- 分组内原来用 `stringResource`、`remember`、CompositionLocal 计算的行参数，移到 `MeowPreferenceSection` 之前，或放进 `preference` / `item` 的叶子。只影响某一行的状态尽量在叶子内读取；影响可见性或排序的状态必须在 builder 中读取。
- 原来用 `MeowActionPreference(onClick = {})` 展示静态信息的行，改用 `info` 或 `MeowInfoPreference`，不再伪造点击行为。
- 页面跳转使用 `action(..., navigation = true)`；普通动作保留默认值 `false`。

### 不变的部分

- 首次绘制前就确定最终行数与位置，Material 分支据此计算分段圆角；Miuix 分支仍是原生分组卡片。
- 每个可见行只保留一处点击语义，key 绑定组件的读取、观察与写入行为不变。
- 同一分组内的每个可见行都需要唯一的 `id`。由调用侧持有需要在行移除后恢复的状态，例如输入草稿。

## 外观设置页

- `MeowAppearancePage` 与 `MeowAppearanceContent` 删除了 `showPreview`，改用 `options = MeowAppearanceOptions(preview = false)`。`options` 也能隐藏其他内置选项。
- `MeowAppearancePreview` 需要传入当前的 `appearance`。
- `colorItems` 与 `interfaceItems` 可以向内置分组追加设置行，写法与设置分组相同。
- 外观页新增悬浮底栏、背景模糊开关，以及「界面风格」中的 Miuix Glass 选项，只在 `MeowConfig` 启用了对应能力时显示。
- **Miuix Glass 与模糊解耦**：在 `MiuixGlassSuite()` 或 `GlassSuite()` 下，选中或固定使用 Miuix Glass 时，只要设备支持模糊就会自动启用 Glass 所需模糊，不再受独立的 `blurEnabled` 开关限制。若用户旧版本持久化数据里开启了 `miuixGlassEnabled` 但关闭了 `blurEnabled`，升级后在支持模糊的设备上会直接显示 Glass（且不覆盖其原本保存的 `blurEnabled` 值，切回经典 Miuix 或 Material 时仍沿用原值）。

自行保存外观的代码可以继续使用。想省去逐项读写，可以改用 `rememberMeowAppearanceState(config, keys)`。已有的设置键名通过 `MeowAppearanceKeys` 传入，类型不变时原来的值可以继续读取。枚举项按名称保存，例如 `Miuix`；以前用其他格式保存的应用需要自行转换。

## 图标

0.2.0 不再提供跨风格的图标集。业务图标直接传入 `ImageVector`，图标库由应用自行依赖：

```kotlin
// 0.1.5
MeowNavigationItem(label = "文件", icon = MeowIcons.folder)

// 0.2.0
MeowNavigationItem(label = "文件", icon = Icons.Rounded.Folder)
```

需要给 Material 与 Miuix 配不同图标，或只在其中一套主题显示图标时，使用 `meowIcon(...)`，详见[跨风格图标](components.md#跨风格图标meowiconspec-与-meowicon)。

`MeowNavigationItem`、`MeowTopBarAction.Icon`、`MeowTopBarAction.Menu` 与 `MeowMenuItem` 的 `icon` 属性类型改为 `MeowIconSpec`，以下写法需要调整：

- `item.copy(icon = Icons.Rounded.Folder)` 改为 `item.copy(icon = MeowIconSpec.same(Icons.Rounded.Folder))`；
- 把 `item.icon` 当作 `ImageVector` 读取的代码，改为自行保存原图标；
- 直接写 `icon = null` 的 `MeowMenuItem`、`MeowTip`、`MeowEmptyState` 会出现重载歧义，删去该参数即可；传入 `ImageVector?` 变量不受影响。

返回、搜索、关闭和 `MeowTip` 状态等组件自带的图标不受影响。

## 存储与 libxposed

- Hook 进程的 `XposedModulePreferenceStore` 改名为 `XposedModulePreferenceReader`，`createPreferenceStore` 改名为 `createPreferenceReader`。返回类型变为只读的 `PreferenceReader`，声明为 `PreferenceStore` 的变量要同步修改。`preferenceName` 和 `PreferenceKey` 保持原样即可读取已有配置。详见 [libxposed 接入](xposed.md)。
- 设置页的 `setMeowXposedContent`、`MeowXposedActivity` 和可写的 `PreferenceStore` 用法不变。
- 普通应用新增内置的 DataStore 存储：Android 使用 `rememberMeowPreferenceStore(name)`，Desktop 使用 `rememberMeowPreferenceStore(directory, name)`。自己实现的 `PreferenceStore` 可以继续使用，旧数据不会自动导入。详见[自行选择存储实现](getting-started.md#自行选择存储实现)。

## 页面加载与底部导航

`MeowPreferenceProvider` 在存储 `Connecting` 时只显示 `loadingContent`（默认为空），已保存值就绪后才组合页面，避免主题与选中态从默认值闪到保存值。需要加载提示时将其放入 `loadingContent`，不要放在被等待的页面内。断连后仍显示页面并禁用 key 绑定写入（`XposedServicePreferenceStore` 在未绑定 service 时同步进入 `Disconnected`，不会阻塞在空白页）。

少量固定 Tab 可用 `MeowNavigationScaffold` 替换手工拼接的 Scaffold、底栏（或 `navigationRail`）、Pager 和选中索引同步；自定义页面标题放在 `MeowNavigationItem.pageTitle`，按页变化的副标题与顶栏动作分别通过 `subtitle: (Int) -> String`、`actionItems: (Int) -> List<MeowTopBarAction>` 提供，Bottom Sheet 放入 `overlayContent`。`MeowNavigationPager` / `MeowNavigationScaffold` 的 `keepPagesAlive = true` 已从保活全部页面调整为仅保活当前页与左右相邻各一页（`beyondViewportPageCount = 1`），较远页面在离开相邻区后释放组合并由 `rememberSaveable` 恢复状态；不适用于动态重排，需要外部控制页面时继续组合底层组件。详见[底部导航页面外壳](components.md#底部导航页面外壳)。

## 参与本仓库开发

各模块改为 Kotlin Multiplatform，源码从 `src/main` 移到 `src/commonMain`，`meowui-xposed` 仍是 Android 模块。单元测试任务由 `testDebugUnitTest` 改为 `testAndroidHostTest`，编译任务由 `compileDebugKotlin` 改为 `compileAndroidMain`。
