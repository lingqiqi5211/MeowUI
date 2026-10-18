# 开始使用

## 基本要求

- Android 8.0（API 26）及以上
- Compose 项目
- libxposed API/service（仅 Xposed 场景，版本见 `gradle/libs.versions.toml`）
- RC 阶段仅支持源码级接入，并使用最新 Miuix 快照。

普通应用与 Xposed 共用组件 API，按场景选择入口和存储。Desktop 示例通过 `./gradlew :sample-desktop:run` 启动，Windows 双风格基本交互已验证；示例使用内存设置。

## 使用 composite build

目录示例：

```text
Projects/
├─ MeowUI/   ← git clone --recurse-submodules（miuix 是 submodule）
└─ MyXposedModule/
```

在宿主项目的 `settings.gradle.kts` 中加入：

```kotlin
includeBuild("../MeowUI")
```

路径按实际目录调整。已有 clone 使用 `git submodule update --init --recursive` 初始化子模块。
宿主接入与直接构建均使用固定的 Miuix 子模块源码（`meowui.miuix.mode=source`），不会切换到 Maven 0.9.4。宿主需要有 Git 提交，Android SDK 使用 `ANDROID_HOME` 或正确转义的 `local.properties` 路径。已验证普通 Android 宿主源码接入编译，外部 Xposed 宿主尚待验证。工具链和发行限制见 [README「源码级接入」](../README.md#源码级接入composite-build)。

### 设置页模块

```kotlin
dependencies {
    implementation("io.github.lingqiqi5211.meowui:meowui-xposed:0.2.0-rc01")
}
```

Blur 已内置在顶栏与悬浮底栏，由 `MeowAppearance.blurEnabled` 控制。底层 `miuix-blur-android` 声明 minSdk 33，本库 Manifest 携带针对它的 `tools:overrideLibrary`，Android 运行时按能力关闭模糊。低于 33 的宿主若在清单合并时报这一库的 minSdk 冲突，可在应用主 Manifest 明确写入同一覆盖：

```xml
<manifest xmlns:tools="http://schemas.android.com/tools">
    <uses-sdk tools:overrideLibrary="top.yukonga.miuix.kmp.blur" />
</manifest>
```

清单覆盖仅解决构建兼容检查，不证明运行时兼容；已有低 API 主机回退测试，真实 API 26 设备的画面与类加载仍待验收。

### Hook 模块 / 共享 key 模块

`PreferenceKey` 等类型定义在 KMP 模块 `meowui-core` 的 `io.github.lingqiqi5211.meowui.core.preference` 包，`meowui` 与 `meowui-xposed` 都以 `api` 传递，调用侧仍只需声明一个坐标。Hook 进程的远程设置连接也在 `meowui-xposed` 中（`io.github.lingqiqi5211.meowui.libxposed` 包）：

```kotlin
dependencies {
    implementation("io.github.lingqiqi5211.meowui:meowui-xposed:0.2.0-rc01")
}
```

普通应用（不涉及 Xposed）只需要 UI 库本体，核心类型经 `meowui` 自动可见：

```kotlin
dependencies {
    implementation("io.github.lingqiqi5211.meowui:meowui:0.2.0-rc01")
}
```

### 普通应用：内置本地存储

普通应用只引入 `meowui`，不需要 `libxposed`。Android 推荐使用应用私有文件中的 DataStore：

```kotlin
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setMeowContent {
            val store = rememberMeowPreferenceStore("settings")
            MeowPreferenceProvider(store) {
                MeowTheme(style = MeowUiStyle.MaterialExpressive) {
                    SettingsPage()
                }
            }
        }
    }
}
```

Desktop 需要显式指定应用自己的配置目录：

```kotlin
val store = rememberMeowPreferenceStore(
    File(System.getProperty("user.home"), ".my-app"),
    "settings",
)
```

两个平台入口都返回 `PreferenceStore`，组件只依赖这个契约。存储名只能是一段文件名；库按文件路径在进程内复用实例，读盘期间状态为 `Connecting`，失败会进入 `Disconnected`，不会清空原文件。DataStore 入口只支持单进程；已有同一文件的 DataStore delegate 时，二者只能选一个。

### Xposed：远程设置存储

Xposed 设置页与 Hook 进程继续使用 `meowui-xposed` 的远程 store 和 `preferenceName`；具体入口见 [libxposed 接入](xposed.md)。两种接入共用后面的 key、组件和 Section 文档。

## 定义共享 key

`PreferenceKey` 同时包含名称、类型和默认值。设置页与 Hook 进程必须使用同一份定义：

```kotlin
object SettingsKeys {
    val UiStyle = PreferenceKey("ui_style", "material")
    val Enabled = PreferenceKey("enabled", false)
    val ShowDetails = PreferenceKey("show_details", false)
    val Intensity = PreferenceKey("intensity", 0.5f)
    val Mode = PreferenceKey("mode", "balanced")
    val Nickname = PreferenceKey("nickname", "Meow")
}
```

支持的值类型：

- `Boolean`
- `Int`
- `Long`
- `Float`
- `String`
- `Set<String>`

同名 key 不得在不同进程中声明为不同类型。默认值应保证远程设置不可用时仍是安全行为。

## 创建设置 Activity

推荐使用 `setMeowXposedContent`。它会创建并管理远程设置连接，并把 `PreferenceStore` 提供给页面内的 key 绑定组件。

```kotlin
class SettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setMeowXposedContent(
            preferenceName = "settings",
            onWriteResult = ::handleWriteResult,
        ) {
            SettingsContent()
        }
    }

    private fun handleWriteResult(result: PreferenceWriteResult) {
        when (result) {
            PreferenceWriteResult.Success -> Unit
            is PreferenceWriteResult.NotConnected -> Unit
            is PreferenceWriteResult.Failure -> Unit
        }
    }
}
```

也可以继承 `MeowXposedActivity`：

```kotlin
class SettingsActivity : MeowXposedActivity() {
    override val preferenceName = "settings"

    @Composable
    override fun Content() {
        SettingsContent()
    }
}
```

## 一次编写，两套 UI

```kotlin
@Composable
private fun SettingsContent() {
    val styleName by rememberMeowPreferenceValue(SettingsKeys.UiStyle)
    val style = if (styleName == "miuix") {
        MeowUiStyle.Miuix
    } else {
        MeowUiStyle.MaterialExpressive
    }

    MeowTheme(
        style = style,
        dynamicColor = false,
    ) {
        SettingsPage()
    }
}
```

Material 3 Expressive 分支的配色始终由种子色展开为完整的 MD3 tonal palette：

- `dynamicColor = true` 且系统为 Android 12+ 时，以系统主色为种子。
- 否则以 `seedColor` 为种子。
- `paletteStyle`（`MeowPaletteStyle`，默认 `TonalSpot`）决定种子色的展开风格，
  例如 `Expressive`、`Vibrant`、`Monochrome`；支持 2025 color spec 的风格会自动启用。
- 浅深色或种子切换时所有色 role 平滑过渡。

Miuix 分支默认经 Miuix Monet 引擎生成配色：`dynamicColor = true` 且系统支持动态取色时以系统主色为种子，
否则使用 `seedColor` 与 `paletteStyle`。通过 `MeowAppearance.miuixMonetEnabled = false` 可切回 Miuix 原生配色，此时种子色与调色板不生效。

## 传入文本与 key

```kotlin
@Composable
private fun SettingsPage() {
    MeowPreferencePage(title = "模块设置") {
        MeowPreferenceSection(title = "功能") {
            switch(id = "enabled", title = "启用功能", key = SettingsKeys.Enabled)

            checkbox(id = "details", title = "显示详细信息", key = SettingsKeys.ShowDetails)

            slider(
                id = "intensity",
                title = "强度",
                key = SettingsKeys.Intensity,
                valueRange = 0f..1f,
                valueText = { "${(it * 100).toInt()}%" },
            )

            choice(
                id = "mode",
                title = "运行模式",
                key = SettingsKeys.Mode,
                options = listOf("balanced", "performance", "battery"),
            )

            textInput(
                id = "nickname",
                title = "昵称",
                key = SettingsKeys.Nickname,
                allowBlank = false,
            )
        }
    }
}
```

分组内每个可见行都要有唯一 `id`；`key` 只表示写哪个 `PreferenceKey`，不参与行身份。

`content` 是普通构建器，`if`、`for` 与空列表按普通 Kotlin 语义生效，不需要额外的可见性声明：

```kotlin
// 组合调用在分组之前算好；分组里只有普通 Kotlin。
val notice = stringResource(R.string.restart_notice)

MeowPreferenceSection(title = "功能") {
    switch(id = "enabled", title = "启用功能", key = SettingsKeys.Enabled)

    if (showAdvanced) {
        slider(id = "intensity", title = "强度", key = SettingsKeys.Intensity)
    }

    // 自定义内容放进 item，叶子里仍是普通 Composable。
    if (notice.isNotEmpty()) {
        item(id = "notice") {
            Text(notice, modifier = Modifier.padding(16.dp))
        }
    }
}
```

这些组件会自动读取、观察并写回最近的 `PreferenceStore`。连接状态为 `Disconnected` 时写入型组件不可操作；`Connecting` 不会自动禁用。写入结果由 `onWriteResult` 统一接收，调用侧应处理 `NotConnected` 与 `Failure`。

## Popup 与 Dialog 的选择

普通设置选项优先使用 `MeowPopupPreference`，用户可以直接从 Dropdown/Popup 中选择并写回。

只有以下情况才使用 `MeowSingleChoiceDialog`：

- 需要先暂存选择，再按“确认”提交。
- 选项需要更多说明或更复杂内容。
- 操作本身需要明确的确认步骤。

## 受控组件

组件也提供不绑定 key 的受控版本，适合临时状态或非持久化内容：

```kotlin
var enabled by remember { mutableStateOf(false) }

MeowPreferenceSection(title = "临时状态") {
    switch(
        id = "sessionEnabled",
        title = "本次会话启用",
        checked = enabled,
        onCheckedChange = { enabled = it },
    )
}
```

两种写法只应选择一种。已经传入 key 时，不要在附加回调里再次写入同一个 key。

## 下一步

- 查看 [组件手册](components.md)
- 查看 [libxposed 接入](xposed.md)
- 查看 [双 UI 设计规范](design-guidelines.md)
- 运行 `sample` 预览两套界面
