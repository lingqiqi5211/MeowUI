# libxposed 接入

MeowUI **只支持 libxposed API**，本文所有示例均采用 libxposed API 进行演示。

## 模块关系

```text
meowui-core（io.github.lingqiqi5211.meowui.core.preference：同一份 PreferenceKey/PreferenceReader/PreferenceStore）
├─ 设置进程：meowui-xposed → XposedServicePreferenceStore → libxposed service
└─ Hook 进程：meowui-xposed（libxposed 包） → XposedModulePreferenceReader → remote preferences
```

`meowui-core` 是 KMP 模块（Android + desktop JVM），包名与 API 与 0.1 相同；`meowui-xposed` 通过 `meowui` 的 `api` 依赖拿到这些类型，仍然只需声明 `meowui-xposed` 一个坐标。Desktop 共享 UI 已有 `sample-desktop` 示例，Windows 双风格基本交互已验证；libxposed 接入仍仅适用于 Android，普通 Desktop 示例不依赖 libxposed。

`meowui-xposed` 同时承载两侧能力：`io.github.lingqiqi5211.meowui.xposed` 包提供设置 Activity/Compose 入口并自动管理设置进程的存储生命周期；`io.github.lingqiqi5211.meowui.libxposed` 包连接 libxposed 远程设置，供 Hook 进程使用（不涉及 Compose）。

## 依赖

RC 阶段仅支持[源码级接入](getting-started.md#使用-composite-build)，并使用最新 Miuix 快照。

```kotlin
// 设置页与 Hook 模块使用 meowui-xposed，主题模块按所选组合引入，见“开始使用”的主题组合表
dependencies {
    implementation("io.github.lingqiqi5211.meowui:meowui-xposed:0.2.0-rc01")
    implementation("io.github.lingqiqi5211.meowui:meowui-material:0.2.0-rc01")
    implementation("io.github.lingqiqi5211.meowui:meowui-miuix-glass:0.2.0-rc01") // 不需要 Glass 时换成 meowui-miuix
    // 可选：完整调色板与取色器
    implementation("io.github.lingqiqi5211.meowui:meowui-color:0.2.0-rc01")

    // libxposed API 在本库中是 compileOnly（运行时由框架提供，不进 POM），
    // Hook 模块需要自行声明——Xposed 模块工程通常本来就有这一行：
    compileOnly("io.github.libxposed:api:<version>")
}
```

宿主项目仍应按自己的 libxposed API 模块结构完成入口和清单配置；MeowUI 不替代 libxposed 本身的模块声明。

## 共享 key 与 preference name

设置进程和 Hook 进程必须引用同一份 key，并使用完全相同的非空 `preferenceName`：

```kotlin
const val PreferenceName = "settings"

object SettingsKeys {
    val Enabled = PreferenceKey("enabled", false)
    val Mode = PreferenceKey("mode", "balanced")
    val Threshold = PreferenceKey("threshold", 0.5f)
}
```

要求：

- 同名 key 在所有进程中保持同一类型。
- 默认值必须能作为远程设置不可用时的安全行为。
- 不在设置页和 Hook 模块分别复制字符串常量。
- 已发布 key 不随意改名；需要变更时创建新 key 并执行明确迁移。

## 设置进程

### 推荐：`setMeowXposedContent`

```kotlin
val ModuleUiConfig = MeowConfig(
    material = MaterialExpressiveSuite(),
    miuix = MiuixGlassSuite(),
    color = MeowColorExtension(),
)

class SettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setMeowXposedContent(
            preferenceName = PreferenceName,
            onWriteResult = ::handleWriteResult,
        ) {
            val (appearance, setAppearance) = rememberMeowAppearanceState(ModuleUiConfig)
            MeowTheme(appearance = appearance, config = ModuleUiConfig) {
                SettingsPage()
            }
        }
    }

    private fun handleWriteResult(result: PreferenceWriteResult) {
        when (result) {
            PreferenceWriteResult.Success -> Unit
            is PreferenceWriteResult.NotConnected -> {
                // 更新页面状态并显示连接提示
            }
            is PreferenceWriteResult.Failure -> {
                // 显示保存失败提示，并记录 result.cause
            }
        }
    }
}
```

该入口会创建 `XposedServicePreferenceStore`、提供 `MeowPreferenceProvider`，并在持有者销毁时关闭连接。

### 基类：`MeowXposedActivity`

```kotlin
class SettingsActivity : MeowXposedActivity() {
    override val preferenceName = PreferenceName

    @Composable
    override fun Content() {
        MeowTheme(style = MeowUiStyle.MaterialExpressive, config = ModuleUiConfig) {
            SettingsPage()
        }
    }

    override fun onWriteResult(result: PreferenceWriteResult) {
        // 显示连接或保存失败提示
    }
}
```

已经有其他 Activity 基类时使用 `setMeowXposedContent`；否则可以使用 `MeowXposedActivity`。

### 直接绑定 key

页面位于上述入口内后，设置项只需传入文本和 key：

```kotlin
MeowPreferenceSection(title = "功能") {
    switch(id = "enabled", title = "启用功能", key = SettingsKeys.Enabled)

    choice(
        id = "mode",
        title = "运行模式",
        key = SettingsKeys.Mode,
        options = listOf("balanced", "performance"),
    )
}
```

分组内的行用 `switch`、`choice` 等助手或 `item` 声明，每个可见行要有唯一 `id`；`key` 只表示写哪个 `PreferenceKey`。普通 `if`/`for` 决定这一帧有哪些行，空列表就是没有行。`stringResource`、`remember` 这类组合调用放在 `MeowPreferenceSection` 之前，或放进 `item` 的叶子。

组件会读取、观察并写回当前 `PreferenceStore`。附加回调用于业务通知，不要在回调中再次写入同一个 key。同一份页面代码在普通应用中（自己提供 `PreferenceStore`）与 Xposed 设置页中通用，两边的差别只是 store 与入口。

## 连接状态

```kotlin
val connectionState by rememberMeowPreferenceConnectionState()
```

状态包括：

- `PreferenceConnectionState.Connecting`
- `PreferenceConnectionState.Connected`
- `PreferenceConnectionState.Disconnected(cause)`

连接已断开（`Disconnected`）时，key 绑定的写入型设置项会自动不可操作。`XposedServicePreferenceStore` 在尚未绑定 service（含模块未激活）时会同步进入 `Disconnected` 而非停留在 `Connecting`，因此设置页会立即按安全默认值渲染，不会因 `MeowPreferenceProvider` 的 `Connecting` 边界而白屏；service 绑定后界面自动刷新为已保存值。写入结果仍通过 `PreferenceWriteResult` 上报。可在 `Disconnected` 页面用 `MeowTip` 显示状态，不要用无法关闭的 Loading Dialog 长期阻塞页面。

## Hook 进程

在已有的 `XposedModule` 实例中创建一次长期读取器：

```kotlin
class ModuleSettings(module: XposedModule) : AutoCloseable {
    private val reader = module.createPreferenceReader(PreferenceName)

    fun isEnabled(): Boolean = reader.read(SettingsKeys.Enabled)

    fun mode(): String = reader.read(SettingsKeys.Mode)

    override fun close() {
        reader.close()
    }
}
```

`createPreferenceReader` 返回只实现 `PreferenceReader` 的 `XposedModulePreferenceReader`：支持 `read`、`observe`、`connectionState` 和 `close`，不提供 `write` / `delete` / `clear`。不要在每次 Hook 回调中重复创建读取器；在对应模块或进程持有者结束时调用 `close()`。

如果旧代码使用 0.1.x 的 `createPreferenceStore` / `XposedModulePreferenceStore` 且声明为 `PreferenceStore`，改为 `createPreferenceReader` / `XposedModulePreferenceReader`（类型 `PreferenceReader`）并移除宿主写入调用。设置页的 `XposedServicePreferenceStore` 仍是可写的 `PreferenceStore`。宿主写入暂不提供，后续以 libxposed 实际 API 能力为准。

SharedPreferences 仅留在 `meowui-xposed` 内部以适配官方接口，业务代码不接触它，也不将远程数据复制到 DataStore。一个配置域由应用选择一个后端；普通本地存储或自定义实现见[自行选择存储实现](getting-started.md#自行选择存储实现)。

远程设置不可用时，读取会回退到 key 默认值。Hook 逻辑必须保证只得到默认值时也能安全运行，不得让目标应用崩溃。

## 观察设置变化

只在确实需要运行时更新时长期观察：

```kotlin
scope.launch {
    store.observe(SettingsKeys.Enabled).collect { enabled ->
        updateRuntimeState(enabled)
    }
}
```

- `observe` 会先发出当前值，再发出后续变化。
- 使用与目标进程生命周期一致的 `CoroutineScope`。
- 不在每次 Hook callback 中重复启动 collector。
- 只需要一次判断时直接使用 `read`。

## 手动管理设置进程存储

需要自行控制生命周期时：

```kotlin
val store = remember { XposedServicePreferenceStore(PreferenceName) }

DisposableEffect(store) {
    onDispose { store.close() }
}

MeowPreferenceProvider(
    store = store,
    onWriteResult = ::handleWriteResult,
) {
    SettingsPage()
}
```

一般优先使用 `setMeowXposedContent` 或 `MeowXposedActivity`，避免遗漏关闭连接。

## 写入结果

| 结果 | 含义 | 页面处理 |
| --- | --- | --- |
| `PreferenceWriteResult.Success` | 后端确认提交，不代表所有 Hook 进程已收到通知或框架文件已 fsync | 通常无需提示 |
| `PreferenceWriteResult.NotConnected` | service 当前不可用 | 显示连接提示并保留安全状态 |
| `PreferenceWriteResult.Failure` | 写入失败 | 显示错误 Tip，并保留原始异常供日志记录 |

不得吞掉失败，也不得把失败显示成保存成功。

## key 类型与迁移

错误示例：

```kotlin
// 已发布版本
val Mode = PreferenceKey("mode", "balanced")

// 错误：同名 key 改成 Int
val Mode = PreferenceKey("mode", 0)
```

正确做法是使用新名称，并由模块版本明确处理旧值：

```kotlin
val ModeV2 = PreferenceKey("mode_v2", 0)
```

## 排查

### 设置项全部不可操作

检查：

1. 页面是否位于 `setMeowXposedContent`、`MeowXposedActivity` 或 `MeowXposedPreferenceHost` 内。
2. `rememberMeowPreferenceConnectionState()` 是否为 `Connected`。
3. libxposed service 是否可用。

### 设置页已修改，Hook 仍读取默认值

检查：

1. 两端是否引用同一个 `PreferenceKey` 定义。
2. `preferenceName` 是否完全一致。
3. 同名 key 类型是否一致。
4. Hook 逻辑是否把旧结果长期缓存，而没有重新读取或观察。

### 写入失败但界面短暂变化

以 `PreferenceWriteResult` 为准。失败时显示明确提示，不要仅依据组件的短暂交互状态判断已经保存。
