# 配方与可编译示例

这里的代码都指向仓库里真实存在的文件，示例本身就是编译对象。文档不复制整页代码，避免第二份副本与源码漂移。

| 配方 | 场景 | 可编译文件 |
| --- | --- | --- |
| 普通 Android 设置页 | 自己持有 DataStore `PreferenceStore`，无 libxposed | [`sample/.../recipes/AppSettingsRecipe.kt`](../../sample/src/main/kotlin/io/github/lingqiqi5211/meowui/sample/recipes/AppSettingsRecipe.kt) |
| Xposed 设置页 | `setMeowXposedContent` / `MeowXposedPreferenceHost`，远程设置 | [`meowui-xposed/.../recipes/XposedSettingsRecipe.kt`](../../meowui-xposed/src/test/kotlin/io/github/lingqiqi5211/meowui/xposed/recipes/XposedSettingsRecipe.kt) |
| 完整双风格示例应用 | 全部公开组件、外观页、导航、搜索 | [`sample/.../MainActivity.kt`](../../sample/src/main/kotlin/io/github/lingqiqi5211/meowui/sample/MainActivity.kt) |
| Desktop 示例 | 同一份共享 UI 在桌面窗口运行 | [`sample-desktop/.../SampleDesktopApp.kt`](../../sample-desktop/src/desktopMain/kotlin/io/github/lingqiqi5211/meowui/sampledesktop/SampleDesktopApp.kt) |

两个 recipe 文件都是普通源文件，不含 `@Test`，作用是把接入写法纳入编译流程：`XposedSettingsRecipe.kt` 位于测试源集，因此不会进入库的发布 API，也不需要真实 service 才能编译。两份样例独立声明页面与 key，演示相同契约；它们没有直接共享源码。实际业务需要同时提供两种宿主时，应把页面与 key 提取到共同源码中。

## 配方一：普通 Android 应用

最小结构，四步：

1. 集中声明一次 `RecipeMeowConfig`（声明主题组合与可选扩展）。
2. `rememberMeowPreferenceStore("app_settings_recipe")` 拿应用私有目录里的 DataStore，并通过 `MeowPreferenceProvider(store, onWriteResult = …)` 注入页面。
3. 用 `rememberMeowAppearanceState(config = RecipeMeowConfig, keys = RecipeKeys.Appearance)` 读写外观及套件专属选项，交给 `MeowTheme(appearance = appearance, config = RecipeMeowConfig)`。
4. 业务页用 `MeowPreferencePage` + `MeowPreferenceSection`；外观入口打开内置 `MeowAppearancePage`，传入同一份状态与写回回调。

关键片段（完整版见源文件）：

```kotlin
val store = rememberMeowPreferenceStore(RecipeStoreName)
var writeFailure by remember { mutableStateOf<PreferenceWriteResult?>(null) }
val connectionState by rememberMeowPreferenceConnectionState(store)

MeowPreferenceProvider(
    store = store,
    onWriteResult = { result ->
        if (result !is PreferenceWriteResult.Success) writeFailure = result
    },
) {
    val (appearance, setAppearance) = rememberMeowAppearanceState(
        config = RecipeMeowConfig,
        keys = RecipeKeys.Appearance,
    )
    MeowTheme(appearance = appearance, config = RecipeMeowConfig) {
        AppSettingsRecipePage(
            appearance, setAppearance, connectionState, writeFailure,
            onDismissWriteFailure = { writeFailure = null },
        )
    }
}
```

页面里覆盖的四类行：

- switch：`switch(id = "enabled", key = RecipeKeys.Enabled, title = …)`，附加回调只设置本地 `showRestartReminder`，不再写同一个 key，也不将交互通知当作保存成功。
- slider：`slider(id = "intensity", key = RecipeKeys.Intensity, valueRange = 0f..1f, steps = 9, …)`。
- choice：`choice(id = "mode", key = RecipeKeys.Mode, options = RecipeModes, optionLabel = ::recipeModeLabel)`。
- 条件 Section：`val showAdvanced by rememberMeowPreferenceValue(RecipeKeys.ShowAdvanced)` 在 Section 之前读，`if (showAdvanced) { MeowPreferenceSection(…) { … } }` 直接决定分组是否出现。

失败与连接状态都是可见的：

- `writeFailure` 非空时渲染 `MeowTip(style = MeowTipStyle.Error, actionText = "关闭", onAction = …)`，把 `NotConnected` 与 `Failure(cause)` 分开描述。
- Provider 在 `Connecting` 时不组合页面，可使用 `loadingContent` 显示加载提示，不会把 key 默认值当成已保存状态。页面组合后，`connectionState` 为 `Disconnected` 时用 `MeowTip` 说明写入型设置项已禁用。

受控写法也在同一个页面里：`sessionPreview` 是普通 `mutableFloatStateOf`，不绑定 key，所以拖动只改内存，不产生写入。两种写法二选一，不混用同一个值。

## 配方二：Xposed 设置页

使用与配方一相同的内置外观页、`MeowAppearance`、Section 与行助手 API，外观 key 由远程存储保存：

```kotlin
internal class RecipeSettingsActivity : ComponentActivity() {
    private var writeFailure by mutableStateOf<PreferenceWriteResult?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setMeowXposedContent(
            preferenceName = RecipePreferenceName,
            onWriteResult = { result ->
                if (result !is PreferenceWriteResult.Success) writeFailure = result
            },
        ) {
            RecipeTheme { appearance, onAppearanceChange ->
                RecipeSettingsPage(
                    appearance, onAppearanceChange, writeFailure,
                    onDismissWriteFailure = { writeFailure = null },
                )
            }
        }
    }
}
```

- `setMeowXposedContent` 建立并管理远程设置连接，负责 `close()`；不要自己再建第二个连接。
- 在已有 Compose 树中嵌入设置页时用 `MeowXposedPreferenceHost(preferenceName, onWriteResult) { … }`，它在 `onDispose` 关闭 store；外层可用 `setMeowContent` 处理 edge-to-edge。真正需要手动持有连接时见[手动管理设置进程存储](../xposed.md#手动管理设置进程存储)。
- 继承 `MeowXposedActivity` 时只声明 `preferenceName` 与 `Content()`，失败通过覆写 `onWriteResult(result)` 拿。
- `RecipeTheme` 读取外观 key，将同一份 `MeowAppearance` 交给主题与外观页。回调只写变化字段，写入结果仍经宿主的 `onWriteResult` 返回。

## 外观页统一复用

三个新增示例均从业务页进入 `MeowAppearancePage`，不再手写风格、深浅模式、取色或模糊设置行。`rememberRecipeAppearance` 与 writer 是示例内的存储映射函数，不是库 API；内置外观页本身不保存设置。

- 完整页面用 `MeowAppearancePage`；已有顶栏和滚动容器时用 `MeowAppearanceContent`，避免叠加两套顶栏。
- 用 `MeowAppearanceLabels` 定制文案，用 `MeowAppearanceOptions` 裁剪功能；不通过 `extraContent` 重复内置选项。`extraContent` 可用于写入失败反馈等业务内容。
- Android/Xposed recipe 隐藏未使用的底栏、侧栏与预测返回选项；Desktop 的悬浮底栏选项驱动实际底栏样式。
- Android/Xposed 使用各自 store 保存外观。Desktop 示例仍使用内存 store，关闭进程后不保留设置。
- 两个 Android recipe 的顶栏返回和系统返回都关闭外观页；外观页内也提供可关闭的写入失败提示。

## 同一份业务页面放两个 host

不需要复制业务页。以下为结构示意：`appearance`、`onAppearanceChange`、`store`、`writeFailure`、`onWriteResult` 和 `onDismissWriteFailure` 由调用侧持有，`RecipeSettingsPage` 已提取为可共享的页面；完整可编译入口见上面的源文件。

```kotlin
// 普通应用
MeowPreferenceProvider(store = store, onWriteResult = onWriteResult) {
    MeowTheme(appearance = appearance, config = appConfig) {
        RecipeSettingsPage(appearance, onAppearanceChange, writeFailure, onDismissWriteFailure)
    }
}

// Xposed 设置页
setMeowXposedContent(preferenceName = "recipe_settings", onWriteResult = onWriteResult) {
    MeowTheme(appearance = appearance, config = appConfig) {
        RecipeSettingsPage(appearance, onAppearanceChange, writeFailure, onDismissWriteFailure)
    }
}
```

能共用的前提是页面只依赖 `PreferenceKey`、`rememberMeowPreferenceValue`、`rememberMeowPreferenceConnectionState` 与组件本身，不直接接触 store 或平台类型。页面需要展示写入失败时，把 `PreferenceWriteResult?` 作为参数传入，而不是在页面内部再建一个 store。

`preferenceName` 是 store 的名字，`PreferenceKey.name` 是设置项的名字，两者都不参与对方；但设置进程与 Hook 进程必须用同一个 `preferenceName`。

## Hook 进程

`meowui-xposed` 的 `io.github.lingqiqi5211.meowui.libxposed` 包不涉及 Compose：

```kotlin
val reader = module.createPreferenceReader(PreferenceName) // XposedModulePreferenceReader
val enabled = reader.read(SettingsKeys.Enabled)            // 无连接时回退默认值
reader.observe(SettingsKeys.Enabled).collect { updateRuntimeState(it) }
// 持有者销毁时 reader.close()
```

- 只在确实需要运行时跟随时才长期 `observe`；一次性判断用 `read`。
- 不在每次 Hook 回调里创建 store 或启动 collector。
- 只拿到默认值时逻辑必须安全，不能让目标应用崩溃。

详见 [libxposed 接入](../xposed.md#hook-进程)。

## 判断该用哪条路

| 需求 | 选择 |
| --- | --- |
| 普通应用、Magisk 管理器、工具 App | 配方一；依赖 `meowui` + 所选主题组合及可选扩展 |
| Xposed 模块设置页 | 配方二；依赖 `meowui-xposed` + 所选主题组合及可选扩展 |
| 纯 Xposed Hook 模块（无设置页） | 仅依赖 `meowui-xposed`（无需引入任何主题套件） |
| 只用组件、不要持久化 | key 绑定示例用 `InMemoryPreferenceStore` + `MeowPreferenceProvider`；纯受控组件不需要 Provider，但仍需要 `MeowTheme(appearance, config)` |
| 需要默认外观页 | `MeowAppearancePage` + `MeowTheme(appearance, config)`，见[外观设置页](../components.md#外观设置页) |

## 验证

```bash
./gradlew :sample:compileDebugKotlin :meowui-xposed:compileDebugUnitTestKotlin
```

这条命令只证明示例可编译。两套风格的视觉、首次显示、状态切换与 Blur 回退需要运行 sample 或你自己的应用；未运行就不要写成已验证。
