# MeowUI

MeowUI 是一套 **双风格 Compose UI 库**：业务层只编写一份页面、状态与回调，运行时在 **Material 3 Expressive**（MD3E）与 **Miuix** 之间切换。Miuix 一侧可以使用经典表面、Glass 材质，或让用户自己选择。没有用到的主题、色彩引擎、模糊和悬浮底栏不会打包进应用。

它的首要场景是给工具类应用——尤其是 **libxposed 模块设置页**——提供一套开箱即用的成套 UI：主题体系、自适应外观设置页、设置项组件、对话框、搜索与页面栈导航都已备好。libxposed 集成是独立可选模块；**普通 Android 应用、Magisk 管理器与 Desktop Compose 应用同样可以直接使用**。

## 特点

- **一份业务页面，三种主题组合**：可选 MD3E + Miuix、MD3E + Glass、MD3E + Miuix + Glass，用类型固定的 `MeowConfig` 声明。调用侧只依赖 `:meowui` 公共 API，不接触 Material 或 Miuix 私有类型。
- **能力插件化拆解**：HCT 色彩引擎与调色盘（`:meowui-color`）、实时背景磨砂（`:meowui-blur`）、跨风格滑动胶囊悬浮底栏（`:meowui-floating-bar`）与 Miuix 玻璃材质（`:themes:meowui-miuix-glass`）全部独立成模块，未引入时自动优雅回退。
- **自适应便捷外观页 + 每套主题独立开放定制**：内置 `MeowAppearancePage` 会根据 `MeowConfig` 实际注册的能力自动隐藏未安装的功能项（如未装 `:meowui-color` 时隐藏取色器、未启用模糊时隐藏模糊开关）；同时每套主题通过开放的 `MeowSuiteOption<T>` 声明并贡献各自专属的可调项（如 Material 的 AMOLED 纯黑与 Expressive 动效开关、Miuix 的 Monet 取色与回弹阻尼），开发者可按 `exposedOptions` 决定向用户开放哪些差异项。
- **设置项直接绑定 `PreferenceKey`**：常用组件只需传入 `title`、`key` 和必要选项，自动读取、观察并差量写回；写入结果通过 `PreferenceWriteResult` 统一暴露，同时保留全部受控重载。
- **各自遵循原生设计体系**：Material 分支使用 Material 3 Expressive 组件、segmented 圆角与 `MotionScheme`；Miuix 分支使用 Miuix 官方组件、squircle、滚动反馈与可选上游 `miuix-glass` 材质。

## 模块结构

所有主题套件统一归组在 `themes/` 文件夹下，保持清晰的目录层级，Maven / `includeBuild` 构件名统一为 `meowui-*`：

| 构件（`io.github.lingqiqi5211.meowui:*`） | 目录 | 用途 |
| --- | --- | --- |
| `meowui-bom` | `meowui-bom/` | 统一版本管理的 BOM |
| `meowui` | `meowui/` | 公共组件 API、Token、SPI、内置外观页与 DataStore 本地存储（零 `material3` / `miuix` 依赖，以 `api` 传递 `meowui-core`） |
| `meowui-core` | `meowui-core/` | 平台无关核心（`MeowUiStyle`、`MeowSuiteOption`、`PreferenceKey`、`PreferenceReader`、`PreferenceStore`） |
| `meowui-material` | `themes/material/` | Material 3 Expressive 主题套件（`MaterialExpressiveSuite`，零 Miuix 依赖） |
| `meowui-miuix` | `themes/miuix/` | 经典 Miuix 主题套件（`MiuixSuite`，零 Material3 / Glass / Blur 依赖） |
| `meowui-miuix-glass` | `themes/miuix-glass/` | 可选 Miuix Glass 主题（`GlassSuite` 与 `MiuixGlassSuite`，自动传递 `meowui-miuix` 与 `meowui-blur`） |
| `meowui-color` | `meowui-color/` | 可选 HCT 调色板引擎（`material-color-utilities` 6.1.0）+ 纯 Canvas `MeowColorPalette` 与 `MeowColorPicker` |
| `meowui-blur` | `meowui-blur/` | 可选顶栏/悬浮底栏与浮层实时磨砂扩展（`MeowBlurExtension`） |
| `meowui-floating-bar` | `meowui-floating-bar/` | 可选跨风格滑动胶囊悬浮底栏（`MeowFloatingBarExtension`） |
| `meowui-xposed` | `meowui-xposed/` | 可选 libxposed 集成：设置 Activity/Compose 入口 + Hook 进程只读远程设置连接 |
| `sample` / `sample-desktop` | `sample/`、`sample-desktop/` | Android 与 Desktop 多模块组装示例应用（不发布） |

## 主题组合

主题固定为三种组合，都包含 Material 3 Expressive：

| 组合 | 主题依赖 | `MeowConfig.miuix` | 外观页可选 |
| --- | --- | --- | --- |
| MD3E + Miuix | `meowui-material`、`meowui-miuix` | `MiuixSuite()` | Material 3 Expressive / Miuix |
| MD3E + Glass | `meowui-material`、`meowui-miuix-glass` | `GlassSuite()` | Material 3 Expressive / Miuix Glass |
| MD3E + Miuix + Glass | `meowui-material`、`meowui-miuix-glass` | `MiuixGlassSuite()` | Material 3 Expressive / Miuix / Miuix Glass |

设备不支持模糊时，Glass 自动显示为经典 Miuix 表面（启用 Glass 时所需模糊由主题自动绑定，不受外观页独立模糊开关限制）。

依赖示例（MD3E + Miuix + Glass，启用全部可选能力）：

```kotlin
dependencies {
    implementation("io.github.lingqiqi5211.meowui:meowui:0.2.0-rc02")
    implementation("io.github.lingqiqi5211.meowui:meowui-material:0.2.0-rc02")
    implementation("io.github.lingqiqi5211.meowui:meowui-miuix-glass:0.2.0-rc02") // 自动包含 meowui-miuix 与 meowui-blur
    implementation("io.github.lingqiqi5211.meowui:meowui-color:0.2.0-rc02")
    implementation("io.github.lingqiqi5211.meowui:meowui-floating-bar:0.2.0-rc02")
    // libxposed 模块再加：
    implementation("io.github.lingqiqi5211.meowui:meowui-xposed:0.2.0-rc02")
}
```

### 源码级接入（composite build）与双轨发版说明

初始化子模块后在宿主项目的 `settings.gradle.kts` 中加入 `includeBuild("../MeowUI")`：

```bash
git submodule update --init --recursive
```

- **开发预览轨（`dev` / `meowui.miuix.mode=source`）**：默认固定跟踪 `third_party/miuix` 子模块快照（当前 `132b6d35`），Gradle 自动将 `io.github.lingqiqi5211.meowui:*` 替换为本地各子工程（含 `:themes:meowui-*`）。工具链基线为 Gradle 9.9.3、JDK 25、AGP 9.5.3、Kotlin 2.5.0，字节码目标 JVM 21。
- **稳定发版轨（`main` / `meowui.miuix.mode=maven`）**：不依赖 Miuix 的模块（`meowui-bom`、`meowui-core`、`meowui`、`meowui-color`、`meowui-floating-bar`、`meowui-material`、`meowui-xposed`）与跟踪 Miuix 的模块（`meowui-blur`、`meowui-miuix`、`meowui-miuix-glass`）默认一起发布。发版由维护者在本机手动执行 `./gradlew publishAndReleaseToMavenCentral -Pmeowui.miuix.mode=maven`，所有模块会合并为一个 zip 上传，只占一个 Central deployment；不要按模块分多次执行。此模式使用 Maven Central 上的 Miuix `0.9.5-rc08`。RC 阶段当前仅开放源码级接入。

## 最小示例

在应用入口集中声明一次 `MeowConfig`，同时交给 `rememberMeowAppearanceState(config)`、`MeowTheme(appearance, config)` 与 `MeowAppearancePage`：

```kotlin
val AppMeowConfig = MeowConfig(
    material = MaterialExpressiveSuite(),
    miuix = MiuixGlassSuite(),
    color = MeowColorExtension(),
    floatingBar = MeowFloatingBarExtension(),
)

object SettingsKeys {
    val Appearance = MeowAppearanceKeys.prefixed("app_")
    val Enabled = PreferenceKey("enabled", false)
    val Mode = PreferenceKey("mode", "balanced")
}

class SettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setMeowXposedContent(preferenceName = "settings") {
            val (appearance, setAppearance) = rememberMeowAppearanceState(
                config = AppMeowConfig,
                keys = SettingsKeys.Appearance,
            )
            MeowTheme(appearance = appearance, config = AppMeowConfig) {
                MeowPreferencePage(title = "模块设置") {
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

## 文档

- [文档目录](docs/README.md)
- [接入参考（给 AI）](docs/ai/README.md)
- [开始使用](docs/getting-started.md)
- [组件手册](docs/components.md)
- [libxposed 接入](docs/xposed.md)
- [双 UI 设计规范](docs/design-guidelines.md)
- [0.1.5 → 0.2.0 迁移指南](docs/migration-0.1-to-0.2.md)

运行 `sample` 模块可在 Android 设备上对比各风格及扩展开关（`./gradlew :sample:assembleDebug`）；Desktop 示例使用 `./gradlew :sample-desktop:run`。

许可证见 [LICENSE](LICENSE)。
