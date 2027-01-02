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
宿主接入与直接构建均使用固定的 Miuix 子模块源码（`meowui.miuix.mode=source`），不会切换到 Maven 0.9.4。宿主需要有 Git 提交，Android SDK 使用 `ANDROID_HOME` 或正确转义的 `local.properties` 路径。已验证普通 Android 应用和 libxposed 模块通过 `includeBuild` 完成 Kotlin 编译与主清单合并。工具链和发行限制见 [README「源码级接入」](../README.md#源码级接入composite-build与双轨发版说明)。

### 按需选择模块与设置页依赖

主题与可选能力都是独立模块，未引入的部分不会打包进应用。主题固定为三种组合，都包含 Material 3 Expressive（MD3E）：

| 组合 | 主题依赖 | `MeowConfig.miuix` | 外观页可选 |
| --- | --- | --- | --- |
| MD3E + Miuix | `meowui-material`、`meowui-miuix` | `MiuixSuite()` | Material 3 Expressive / Miuix |
| MD3E + Glass | `meowui-material`、`meowui-miuix-glass` | `GlassSuite()` | Material 3 Expressive / Miuix Glass |
| MD3E + Miuix + Glass | `meowui-material`、`meowui-miuix-glass` | `MiuixGlassSuite()` | Material 3 Expressive / Miuix / Miuix Glass |

以 MD3E + Miuix + Glass 为例，依赖如下：

```kotlin
dependencies {
    // 1. 组件与公共 API，自动传递 meowui-core
    implementation("io.github.lingqiqi5211.meowui:meowui:0.2.0-rc01")

    // 2. 主题。MD3E + Miuix 组合把第二行换成 meowui-miuix
    implementation("io.github.lingqiqi5211.meowui:meowui-material:0.2.0-rc01")
    implementation("io.github.lingqiqi5211.meowui:meowui-miuix-glass:0.2.0-rc01") // 自动包含 meowui-miuix 与 meowui-blur

    // 3. 可选能力，未引入时外观页隐藏对应选项
    implementation("io.github.lingqiqi5211.meowui:meowui-color:0.2.0-rc01")        // 10 种 HCT 调色板、2021-2026 标准与调色盘
    implementation("io.github.lingqiqi5211.meowui:meowui-floating-bar:0.2.0-rc01") // 滑动胶囊悬浮底栏
    // MD3E + Miuix 需要顶栏和底栏磨砂时再加 meowui-blur，并传入 blur = MeowBlurExtension()

    // 4. libxposed 远程设置集成，仅 Xposed 模块需要
    implementation("io.github.lingqiqi5211.meowui:meowui-xposed:0.2.0-rc01")
}
```

在应用入口声明一次 `MeowConfig`。`material` 与 `miuix` 是必填项，Glass 所需的模糊会自动注册：

```kotlin
val AppMeowConfig = MeowConfig(
    material = MaterialExpressiveSuite(),
    miuix = MiuixGlassSuite(),
    color = MeowColorExtension(),
    floatingBar = MeowFloatingBarExtension(),
)
```

Glass 依赖背景模糊，Android 13 起可用。设备不支持模糊时，两种 Glass 组合都显示为经典 Miuix 表面；支持模糊时 Glass 会自动启用所需模糊，不受外观页独立的「背景模糊」开关影响。底层 `miuix-blur-android` 声明 minSdk 33，`meowui-blur` 与 `meowui-miuix-glass` 的 Manifest 携带针对它的 `tools:overrideLibrary`，Android 低版本运行时自动关闭模糊。低于 33 的宿主若在清单合并时报这一库的 minSdk 冲突，可在应用主 Manifest 明确写入同一覆盖：

```xml
<manifest xmlns:tools="http://schemas.android.com/tools">
    <uses-sdk tools:overrideLibrary="top.yukonga.miuix.kmp.blur" />
</manifest>
```

清单覆盖仅解决构建兼容检查，不证明运行时兼容；已有低 API 主机回退测试，真实 API 26 设备的画面与类加载仍待验收。

### Hook 模块 / 共享 key 模块

`PreferenceKey`、`MeowUiStyle`、`MeowSuiteOption` 等类型定义在 KMP 模块 `meowui-core`，`meowui` 与 `meowui-xposed` 都以 `api` 传递。纯 Hook 进程（不包含设置界面）只需引入 `meowui-xposed`，完全不需要引入任何 `:themes:meowui-*` 主题套件：

```kotlin
dependencies {
    implementation("io.github.lingqiqi5211.meowui:meowui-xposed:0.2.0-rc01")
}
```

普通应用（不涉及 Xposed）引入 `meowui` 和所选组合的两个主题模块即可。

### 普通应用：内置本地存储

普通应用不需要 `libxposed`。Android 推荐使用应用私有文件中的 DataStore：

```kotlin
val AppMeowConfig = MeowConfig(
    material = MaterialExpressiveSuite(),
    miuix = MiuixSuite(),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setMeowContent {
            val store = rememberMeowPreferenceStore("settings")
            MeowPreferenceProvider(store) {
                val (appearance, setAppearance) = rememberMeowAppearanceState(AppMeowConfig)
                MeowTheme(appearance = appearance, config = AppMeowConfig) {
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

`MeowPreferenceProvider` 在 `Connecting` 时只组合 `loadingContent`（默认为空），不提前用 key 默认值渲染页面；首次快照就绪后才组合 `content`，避免外观和选中态闪烁。`Disconnected` 时仍显示 `content`，按安全默认值回退，写入型组件禁用并上报失败。需要加载提示时传入 `loadingContent`；直接在 Provider 外使用 `rememberMeowPreferenceValue` 时，仍须自行观察连接状态。

### 自行选择存储实现

`PreferenceReader` 只提供 `read`、`observe` 与 `connectionState`；`PreferenceStore` 在此基础上提供 `write`、`delete`、`clear`。只消费配置的业务依赖前者，需要保存的页面通过 `MeowPreferenceProvider` 注入后者。组件不会自行创建存储，也不复制数据。

应用已有 `DataStore<Preferences>` 时，直接复用实例：

```kotlin
// 在应用的存储持有者中创建一次，scope 覆盖所有使用者的生命周期。
val store: PreferenceStore = DataStorePreferenceStore(appDataStore, appScope)

// 页面仍使用同一个注入入口。
MeowPreferenceProvider(store, onWriteResult = ::handleWriteResult) {
    SettingsPage()
}
```

同一 DataStore 只创建一个适配器，写入统一经过适配器；不要再直接调用该实例的 `edit` / `updateData`，也不要同时用平台工厂打开同一文件。取消传入的 scope 会停止观察、使 store 进入 `Disconnected` 并拒绝后续写入，不会关闭应用自己的 DataStore。

使用其他后端时实现 `PreferenceStore` 即可，不需要继承库内实现。契约要求：

- `read` 同步读取本进程已有快照，不执行磁盘或 IPC；首次加载前可以返回默认值。要求首次画面就是持久值时，等待 `Connected` 后再显示。
- `observe` 发出当前值并跟随变化，允许合并中间状态。
- 写操作是挂起函数，返回后端提交结果；异步调用用应用的协程 scope，不能只发起任务就当作成功。取消不保证回滚。
- 单次写入应线程安全，但分开的 `read` 与 `write`、多键写入不是事务；备份格式、值域校验与批量事务由应用按后端能力实现。

不迁移或删除原有 SharedPreferences 数据。DataStore 只负责本地持久化，不替代 libxposed 的跨应用分发。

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
        config = AppMeowConfig,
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

需要在行内读取资源或调用 `remember` 时，使用 `preference(id) { MeowXxxPreference(...) }`；不必再包一层函数或传容器参数。只读状态用 `info(id, title, value = ...)`，页面跳转用 `action(..., navigation = true)`。完整写法见[设置分组](components.md#设置分组)，旧版本接入见 [0.1.5 → 0.2.0 迁移指南](migration-0.1-to-0.2.md)。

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

这些组件会自动读取、观察并写回最近的 `PreferenceStore`。Provider 在 `Connecting` 时不组合页面；`Disconnected` 时写入型组件不可操作。写入结果由 `onWriteResult` 统一接收，调用侧应处理 `NotConnected` 与 `Failure`。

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
