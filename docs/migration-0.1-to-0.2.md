# 从 0.1.5 迁移到 0.2.0

本文汇总从 0.1.5 升级至 0.2.0 开发树所需的改动。当前通过源码接入，Miuix 版本由子模块提交固定。

## 构建与源码接入

- `meowui-core` 已抽取到 KMP `commonMain`，由 `meowui` 自动传递；普通应用只依赖 `meowui`，Xposed 接入只依赖 `meowui-xposed`。
- `meowui` 已采用 KMP Android / Desktop 构建。组件、主题与设置绑定都在 `src/commonMain/kotlin`，测试在 `src/androidHostTest/kotlin`；`src/androidMain` 只保留 Activity 与系统/窗口能力的平台实现。Desktop 示例 `sample-desktop` 已验证 Windows 真窗口中的双风格设置写入、搜索、导航、内置外观页、深浅主题与空 backdrop 回退；其他系统和全部组件仍待覆盖。
- 坐标版本使用 `0.2.0-rc01`，必须配合[源码接入](getting-started.md#使用-composite-build)。
- 直接构建和宿主 `includeBuild` 都要求初始化 Miuix 子模块。唯一开发模式为 `meowui.miuix.mode=source`：固定源码提交与 utilities 6，不再按构建类型或宿主切换到 Maven 0.9.4。
- 普通 Android 应用和 libxposed 设置模块的独立宿主编译与主清单合并均已验证。当前 Glass 基线要求宿主 AGP 对齐至 `9.5.1`，完整工具链见 [README](../README.md#源码级接入composite-build)。
- `:meowui:testDebugUnitTest` 改为 `:meowui:testAndroidHostTest`，`compileDebugKotlin` 改为 `compileAndroidMain`，AAR 使用 `bundleAndroidMainAar`。核心测试使用 `:meowui-core:desktopTest` 与 `:meowui-core:testAndroidHostTest`。
- RC 不发布 Maven 制品，UI 与 Xposed 的 Maven 发布任务保持禁用。

## 设置分组：`MeowPreferenceSection` 改用普通构建器

### 变化

`content` 从 `@Composable MeowPreferenceSectionScope.() -> Unit` 改为普通的
`MeowPreferenceSectionScope.() -> Unit`：

- 每次组合都完整跑一趟，跑出来的就是这一帧最终可见的行。`if`、`for` 与空列表按普通 Kotlin
  语义生效，不再需要额外的“这一趟重跑了”声明。
- 条目身份从「`PreferenceKey` 名 / 行标题 / 声明序号」改为 `id: Any`。普通行与受控行仍要求显式传入 `id`；绑定 `PreferenceKey` 的行助手（`switch`、`checkbox`、`slider`、`choice`、`textInput`）默认以 `key.name` 作为 `id`，同一分组内复用同一 key 时显式传入不同 `id` 区分。同一趟里出现重复 `id` 会抛 `IllegalArgumentException`。
- 行助手改名为小写：`action`、`switch`、`checkbox`、`slider`、`choice`、`textInput`；新增只读 `info` 和自带容器设置行入口 `preference`。`textInput` 的两个重载与顶层 `MeowTextInputPreference(key, ...)` 均支持 `confirmText` / `cancelText` 本地化文案。
- `item(...)` 的第一个参数是必填 `id`，不再有 `visible` 参数；条件行直接写 `if`（`visible` 的便捷写法被删除，避免同一件事有两种写法）。
- `MeowAppearancePage` / `MeowAppearanceContent` 去掉冗余的 `showPreview` 参数，统一通过 `options = MeowAppearanceOptions(preview = false)` 控制；`colorItems`、`interfaceItems` 同样是普通构建器 lambda，需要组合调用的设置行放进 `preference` 的叶子，自定义内容放进 `item`。新增 `MeowAppearanceKeys` 与 `rememberMeowAppearanceState` 用于整组外观持久化。
- 图标集统一收口到 `io.github.lingqiqi5211.meowui.component.MeowIcons`（大驼峰命名、`@ReadOnlyComposable` 且惰性解析 Miuix 矢量），移除重复的 `theme.MeowIcons`。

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

## 存储与 libxposed

- 普通应用可用 Android 的 `rememberMeowPreferenceStore(name)` 或 Desktop 的 `rememberMeowPreferenceStore(directory, name)` 接入单进程 DataStore。已有 DataStore 可传给 `DataStorePreferenceStore`，自有后端可直接实现 `PreferenceStore`。旧应用本地键值的迁移由接入方处理。详见[自行选择存储实现](getting-started.md#自行选择存储实现)。
- libxposed 设置页继续注入可写的 `PreferenceStore`。Hook 侧的 `XposedModulePreferenceStore` / `XposedModule.createPreferenceStore` 更名为只读的 `XposedModulePreferenceReader` / `XposedModule.createPreferenceReader`（实现 `PreferenceReader`）；原有声明为 `PreferenceStore` 的变量同步改为 `PreferenceReader`。继续使用原来的 `preferenceName` 和 `PreferenceKey` 即可读取已有远程配置。详见 [libxposed 接入](xposed.md)。

## 页面加载与底部导航

`MeowPreferenceProvider` 在存储 `Connecting` 时只显示 `loadingContent`（默认为空），已保存值就绪后才组合页面，避免主题与选中态从默认值闪到保存值。需要加载提示时将其放入 `loadingContent`，不要放在被等待的页面内。断连后仍显示页面并禁用 key 绑定写入（`XposedServicePreferenceStore` 在未绑定 service 时同步进入 `Disconnected`，不会阻塞在空白页）。

少量固定 Tab 可用 `MeowNavigationScaffold` 替换手工拼接的 Scaffold、底栏（或 `navigationRail`）、Pager 和选中索引同步；自定义页面标题放在 `MeowNavigationItem.pageTitle`，按页变化的副标题与顶栏动作分别通过 `subtitle: (Int) -> String`、`actionItems: (Int) -> List<MeowTopBarAction>` 提供，Bottom Sheet 放入 `overlayContent`。它复用现有分页与状态保存，不适用于动态重排；需要外部控制页面时继续组合底层组件。详见[底部导航页面外壳](components.md#底部导航页面外壳)。

## Miuix Glass

Glass 默认关闭。使用内置外观页可在 Miuix 下启用它，自建外观页通过 `MeowAppearance.miuixGlassEnabled` 保存选择。Android 低于 API 33、关闭模糊或缺少背景采样时，控件使用常规 Miuix 表面。
