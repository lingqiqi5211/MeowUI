# 从 0.1 迁移到 0.2

本文对应 0.2.0-rc01。RC 阶段仅支持源码级接入，并使用最新 Miuix 快照。

## 构建与源码接入

- `meowui-core` 已抽取到 KMP `commonMain`，由 `meowui` 自动传递；普通应用只依赖 `meowui`，Xposed 接入只依赖 `meowui-xposed`。
- `meowui` 已采用 KMP Android / Desktop 构建。组件、主题与设置绑定都在 `src/commonMain/kotlin`，测试在 `src/androidHostTest/kotlin`；`src/androidMain` 只保留 Activity 与系统/窗口能力的平台实现。Desktop 示例 `sample-desktop` 已验证 Windows 真窗口中的双风格设置写入、搜索、导航、内置外观页、深浅主题与空 backdrop 回退；其他系统和全部组件仍待覆盖。
- 坐标版本使用 `0.2.0-rc01`，必须配合[源码接入](getting-started.md#使用-composite-build)。
- 直接构建和宿主 `includeBuild` 都要求初始化 Miuix 子模块。唯一开发模式为 `meowui.miuix.mode=source`：固定源码提交与 utilities 6，不再按构建类型或宿主切换到 Maven 0.9.4。
- 普通 Android 外部宿主源码编译已验证；外部 Xposed 宿主仍待验证。宿主需要 Git 提交，工具链要求见 README。
- `:meowui:testDebugUnitTest` 改为 `:meowui:testAndroidHostTest`，`compileDebugKotlin` 改为 `compileAndroidMain`，AAR 使用 `bundleAndroidMainAar`。核心测试使用 `:meowui-core:desktopTest` 与 `:meowui-core:testAndroidHostTest`。
- RC 不发布 Maven 制品，UI 与 Xposed 的 Maven 发布任务保持禁用。

## 设置分组：`MeowPreferenceSection` 改用普通构建器

### 变化

`content` 从 `@Composable MeowPreferenceSectionScope.() -> Unit` 改为普通的
`MeowPreferenceSectionScope.() -> Unit`：

- 每次组合都完整跑一趟，跑出来的就是这一帧最终可见的行。`if`、`for` 与空列表按普通 Kotlin
  语义生效，不再需要额外的“这一趟重跑了”声明。
- 条目身份从「`PreferenceKey` 名 / 行标题 / 声明序号」改为必填的 `id: Any`。`key` 只表示绑定哪个
  `PreferenceKey`，不再兼职行身份；同一趟里出现重复 `id` 会抛 `IllegalArgumentException`。
- 行助手改名为小写：`action`、`switch`、`checkbox`、`slider`、`choice`、`textInput`。
- `item(...)` 的第一个参数是必填 `id`，不再有 `visible` 参数；条件行直接写 `if`（`visible` 的便捷写法被删除，避免同一件事有两种写法）。
- `MeowAppearancePage` / `MeowAppearanceContent` 的 `colorItems`、`interfaceItems` 同样是普通构建器
  lambda，需要组合调用的内容放进 `item` 的叶子。

顶层组件本身（`MeowActionPreference`、`MeowSwitchPreference` 等）的参数、行为与绑定语义不变；
分组外继续直接使用它们。

### 改法

0.1：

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

0.2：

```kotlin
// 组合调用放在分组之前，或者放进 item 的叶子。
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
- `MeowXxxPreference(...)` 写在分组里 → 对应的小写助手，或 `item(id = …) { MeowXxxPreference(...) }`
  以保留 `groups`、`optionLeading` 等不在助手参数表里的高级参数。放顶层组件时传
  `container = false`：它们自带容器。
- 分组内原来用 `stringResource`、`remember`、CompositionLocal 计算的行参数，移到
  `MeowPreferenceSection` 之前，或放进 `item` 的叶子。

### 不变的部分

- 首次绘制前就确定最终行数与位置，Material 分支据此计算分段圆角；Miuix 分支仍是原生分组卡片。
- 每个可见行只保留一处点击语义，key 绑定组件的读取、观察与写入行为不变。
- 重复 `id` 是调用侧错误，不做静默合并。

## 普通应用持久化

- 不承诺行消失后恢复原有的行内临时状态（例如未提交的输入草稿）；这类状态由调用侧持有。
`meowui` 的普通应用持久化入口已提供：Android `meowPersistentPreferenceStore(context, name)` / `rememberMeowPreferenceStore(name)`，Desktop `meowPersistentPreferenceStore(directory, name)` / `rememberMeowPreferenceStore(directory, name)`；后端为 DataStore Preferences，按文件路径进程内复用，当前仅支持单进程。

## 已知未覆盖
