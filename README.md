# MeowUI

MeowUI 是一套 **双风格 Compose UI 样式库**：业务层只编写一份页面、状态与回调，运行时即可在 **Material 3 Expressive** 与 **Miuix** 之间切换。两套界面共享同一套业务语义，但分别使用各自的原生布局、组件、配色与动效。

它的目标是给工具类应用——尤其是 **Xposed 模块**——提供一套开箱即用的成套 UI：主题体系、外观设置页、设置项组件、对话框与导航都已备好，模块作者不必从零搭界面。libxposed 集成是可选模块；**普通应用、Magisk 模块管理器等任何 Compose 应用同样可以使用**，只需提供一个 `PreferenceStore` 实现（或干脆不用偏好绑定，全部走受控状态）。`sample` 只是展示公开 API 的预览应用，库本身不依赖它。

## 特点

- **一次编写，两套 UI**：调用侧不维护 Material 与 Miuix 两份页面，风格分支全部封装在库内部，公共 API 不暴露任何 Material 或 Miuix 类型。
- **成套外观设置页**：内置 `MeowAppearancePage`，包含主题预览头图（按手机/折叠屏/平板自适应，可关闭或自定义）、色票取色、深浅模式、调色板风格与色彩标准、界面风格切换、预测式返回偏好与界面缩放；也可以用同一批积木（`MeowAppearancePreview`、`MeowColorPicker`、`MeowTabRow`、偏好分组）搭建完全自定义的外观页。
- **主题可定制**：种子色经 tonal palette 展开为完整 MD3 配色，Miuix 分支经 Monet 引擎生成同源配色（可整体关闭 Monet 回到 Miuix 原生配色）；支持多种调色板风格、2021/2025 色彩标准及 CMF 的 2026 标准、系统动态取色与统一取色窗口；浅深色与配色切换在两个分支都做逐色平滑过渡，系统栏亮暗自动跟随主题。
- **设置项直接绑定 key**：常用组件只需传入 `title`、`key` 和必要选项，即可自动读取、观察并写回设置；写入结果通过 `PreferenceWriteResult` 统一上报。也全部提供受控（`value` + 回调）版本。
- **各自遵循原生体系**：Material 分支使用 Material 3 Expressive 组件、segmented 圆角与 Expressive 动效（悬浮底栏为滑动胶囊指示器）；Miuix 分支使用 Miuix 官方组件、squircle 与滚动反馈。
- **完整设置页组件**：设置分组与列表、Dialog、Popup、可滚动大标题顶栏（含返回键与图标菜单）、Tab、普通/悬浮底栏、Bottom Sheet、Tip 和下拉刷新。
- 顶栏与悬浮底栏支持背景模糊。选择 Miuix 后可在外观页开启上游 Glass 材质，应用到栏体、锚定菜单、Dialog 和 Bottom Sheet。

## 模块

| 构件 | 用途 |
| --- | --- |
| `meowui` | 双 UI 主题、全部 Compose 组件、外观设置页、偏好绑定与 Blur；**不依赖 libxposed，任何 Compose 应用可直接使用** |
| `meowui-core` | 平台无关核心（KMP：Android + desktop JVM）：`MeowUiStyle`、`PreferenceKey`、只读 `PreferenceReader`、可写 `PreferenceStore` 与内存实现；由 `meowui` 以 `api` 传递，调用侧不需要单独声明 |
| `meowui-xposed` | libxposed 集成：设置 Activity/Compose 入口 + Hook 进程的远程设置连接 |
| `sample` | Android 双 UI 与公开 API 的预览应用（仅演示用，不发布） |
| `sample-desktop` | Desktop 双 UI 示例及真实窗口交互验证（仅演示用，不发布） |

`meowui-core` 的核心实现位于 `commonMain`；`meowui` 的组件、主题、设置绑定与两套适配同样只在 `commonMain` 维护一份，Android 侧仅保留 Activity 与系统/窗口能力的平台实现。Desktop 示例 `sample-desktop` 使用相同的共享 UI；Windows 已验证复用内置外观页后的双风格设置写入、搜索、导航、深浅主题和空 backdrop 回退（49 项通过）。尚未验证 macOS / Linux，也不代表全部组件均已完成桌面验收。普通应用接入 `meowui`、Xposed 接入 `meowui-xposed` 的单入口方式不变，两边使用同一份组件文档，仅 `PreferenceStore` 与入口不同。

## 引入

本页示例对应 **0.2.0 开发树**。Gradle 源码替换坐标沿用 `0.2.0-rc01`，实际 API 由 `includeBuild` 指向的检出版本决定。普通应用与 Xposed 均通过源码接入。

### Xposed 模块（设置页与 Hook 进程同一构件）

```kotlin
dependencies {
    implementation("io.github.lingqiqi5211.meowui:meowui-xposed:0.2.0-rc01")
}
```

### 普通应用 / Magisk 模块管理器

```kotlin
dependencies {
    implementation("io.github.lingqiqi5211.meowui:meowui:0.2.0-rc01")
}
```

用 `MeowPreferenceProvider` 提供一个 `PreferenceStore`。普通应用推荐使用库内置的 DataStore 入口；它在 Android 使用应用私有目录，在 Desktop 使用调用方指定的配置目录：

```kotlin
setMeowContent {
    val store = rememberMeowPreferenceStore("settings") // Android
    MeowPreferenceProvider(store) {
        MeowTheme(style = MeowUiStyle.MaterialExpressive) {
            SettingsPage()
        }
    }
}
```

Desktop 将目录显式传入：

```kotlin
val store = rememberMeowPreferenceStore(
    directory = File(System.getProperty("user.home"), ".my-app"),
    name = "settings",
)
```

应用已有 DataStore 时可用 `DataStorePreferenceStore(appDataStore, appScope)` 直接适配；其他后端实现 `PreferenceStore` 即可。只读业务依赖 `PreferenceReader`，libxposed Hook store 也只提供读取能力。同一 DataStore 只创建一个适配器，写入统一经它执行；同一文件不能再由平台工厂重复打开。生命周期与接入契约见[自行选择存储实现](docs/getting-started.md#自行选择存储实现)。普通应用入口不依赖 libxposed。

### 源码级接入（composite build）

将宿主指向含所需功能的 MeowUI 工作树，并在该工作树根目录初始化 Miuix 子模块。

```bash
git submodule update --init --recursive
```

然后在宿主项目的 `settings.gradle.kts` 中加入（路径按实际目录调整）：

```kotlin
includeBuild("../MeowUI")
```

依赖坐标保持上面的写法，Gradle 会把 `io.github.lingqiqi5211.meowui:*` 替换为源码工程。普通 Android 宿主可以保留原有 Android 工程结构。独立的普通应用和 libxposed 设置模块均已通过 Kotlin 编译与主清单合并，覆盖 DataStore 页面、设置 Activity 和模块侧只读 key。

**注意事项：**

- **submodule 初始化**：直接构建和宿主 `includeBuild` 都要求执行 `git submodule update --init --recursive`。
- **Android SDK 定位**：MeowUI 会把自己 `local.properties` 里的 `sdk.dir` 同步给 Miuix，保留其他属性；也可以设置 `ANDROID_HOME`。Windows 的 `local.properties` 路径需符合 Java Properties 转义规则，使用正斜杠可避免反斜杠转义问题。
- **工具链对齐**：复合构建运行在宿主 Gradle 上，以本仓库的 wrapper、`.java-version` 与版本目录为准：Gradle 9.9.3、JDK 25、AGP 9.5.3、Kotlin 2.5.0，字节码 JVM 21。
- **源码构建要求**：两种接入均包含 Miuix 源码编译。当前上游发布插件会调用 Git，宿主需位于有提交的 Git 仓库中，否则配置可能失败。
- **工程名避让**：复合构建树内工程名不要与 `meowui`、`miuix` 只差大小写，避免 Windows 生成文件冲突。

### 开发依赖与发行状态

`meowui.miuix.mode=source` 是当前唯一支持的模式：固定子模块提交 `aae541d3`（`third_party/miuix`），配合 `material-color-utilities` 6.1.0。直接构建与宿主接入使用同一功能基线，不再按 debug / release 或宿主切换到 Maven 0.9.4。

CMF 使用 2026 标准；TonalSpot、Neutral、Vibrant、Expressive 的 2026 请求归为 2025，页面只显示实际有效的标准。其他不支持现代标准的调色板使用 2021。取色预览与实际主题规则一致。

Compose Multiplatform 插件为 1.13.0，CMP Material3 为 1.13.0-alpha01；Android 保留 Material3 1.5.0-beta01。版本声明见 `gradle/libs.versions.toml`。

**RC 阶段仅支持源码级接入。** 当前 Miuix 快照包含 `miuix-glass` 与 `miuix-icons-symbol`，与项目的 Compose Multiplatform 1.13.0 和 Android SDK 37.2 配套。Maven 发布暂不开放。

## 最小示例

设置页与 Hook 进程引用同一份 key：

```kotlin
object SettingsKeys {
    val UiStyle = PreferenceKey("ui_style", "material")
    val Enabled = PreferenceKey("enabled", false)
    val Mode = PreferenceKey("mode", "balanced")
}
```

设置 Activity 中，设置项只需传入文本与 key：

```kotlin
class SettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setMeowXposedContent(preferenceName = "settings") {
            val styleName by rememberMeowPreferenceValue(SettingsKeys.UiStyle)
            val style = if (styleName == "miuix") {
                MeowUiStyle.Miuix
            } else {
                MeowUiStyle.MaterialExpressive
            }

            MeowTheme(
                style = style,
                seedColor = Color(0xFF7B4DFF),
                paletteStyle = MeowPaletteStyle.TonalSpot,
            ) {
                MeowPreferencePage(title = "模块设置") {
                    MeowPreferenceSection(title = "界面") {
                        choice(
                            key = SettingsKeys.UiStyle,
                            title = "界面风格",
                            options = listOf("material", "miuix"),
                            optionLabel = {
                                if (it == "miuix") "Miuix" else "Material 3 Expressive"
                            },
                        )
                    }

                    MeowPreferenceSection(title = "功能") {
                        switch(key = SettingsKeys.Enabled, title = "启用功能")
                        choice(
                            key = SettingsKeys.Mode,
                            title = "运行模式",
                            options = listOf("balanced", "performance"),
                        )
                    }
                }
            }
        }
    }
}
```

分组内容是普通构建器，`stringResource`、`remember` 等组合调用应放在 `MeowPreferenceSection` 之前，或放进 `item` 的叶子内容；子页面顶栏通过 `MeowPreferencePage(onBackClick = ...)` 获得风格原生的返回按钮。

完整的外观设置能力（统一状态 `MeowAppearance` + 默认页 `MeowAppearancePage` + 自定义外观页指引）见[组件手册的「外观设置页」章节](docs/components.md#外观设置页)。

## 文档

- [文档目录](docs/README.md)
- [接入参考（给 AI）](docs/ai/README.md)
- [开始使用](docs/getting-started.md)
- [组件手册](docs/components.md)
- [libxposed 接入](docs/xposed.md)
- [双 UI 设计规范](docs/design-guidelines.md)

运行 `sample` 模块可在同一部 Android 设备上对比两套风格（`./gradlew :sample:assembleDebug`）。Desktop 示例使用 `./gradlew :sample-desktop:run`；需要可见桌面会话的交互验证使用 `./gradlew :sample-desktop:runAutomation`。示例当前使用内存设置，退出进程后不保存。

许可证见 [LICENSE](LICENSE)。
