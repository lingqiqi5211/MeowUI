package io.github.lingqiqi5211.meowui.spi

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.component.MeowAppearanceLabels
import io.github.lingqiqi5211.meowui.component.MeowAppearanceOptions
import io.github.lingqiqi5211.meowui.component.MeowPreferenceSectionScope
import io.github.lingqiqi5211.meowui.component.MeowScaffoldEffect
import io.github.lingqiqi5211.meowui.core.MeowSuiteOption
import io.github.lingqiqi5211.meowui.core.MeowUiStyle
import io.github.lingqiqi5211.meowui.theme.MeowAppearance
import io.github.lingqiqi5211.meowui.theme.MeowColorSpec
import io.github.lingqiqi5211.meowui.theme.MeowDimensions
import io.github.lingqiqi5211.meowui.theme.MeowPaletteStyle

/**
 * 一套主题的完整实现契约。应用通过 [MeowMaterialSuite] 与 [MeowMiuixSuite] 两个位置接入，不直接实现本接口。
 */
@Stable
interface MeowThemeSuite {
    val style: MeowUiStyle

    /** 外观页「界面风格」选项里显示的名称。 */
    val displayName: String
    val icons: MeowIconCatalog

    /** 本套件声明的所有可持久化差异项，供 `rememberMeowAppearanceState` 自动绑定。 */
    val declaredOptions: List<MeowSuiteOption<*>>
        get() = emptyList()

    val layout: MeowLayoutRenderer
    val navigation: MeowNavigationRenderer
    val preference: MeowPreferenceRenderer
    val overlay: MeowOverlayRenderer
    val feedback: MeowFeedbackRenderer

    /** 应用本套主题的底层配色、排版、形状与动效，并通过 `ProvideMeowTokens(...)` 注入统一 MeowToken。 */
    @Composable
    fun ProvideTheme(
        appearance: MeowAppearance,
        darkTheme: Boolean,
        dimensions: MeowDimensions,
        colorExtension: MeowColorExtension?,
        content: @Composable () -> Unit,
    )

    /** 当前配置下种子色与调色板是否可调（如 Miuix 关闭 Monet 时返回 `false`）。 */
    fun isSeedColorCustomizable(appearance: MeowAppearance): Boolean = true

    /** 按本主题真实的色彩派生规则返回色票预览 5 色，保证外观页色票与实际主题一致。 */
    fun previewSwatchColors(
        seedColor: Color,
        isDark: Boolean,
        paletteStyle: MeowPaletteStyle,
        colorSpec: MeowColorSpec?,
        colorExtension: MeowColorExtension?,
    ): MeowSwatchColors

    /** 向内置外观页「颜色」分组贡献本主题专属的可调项（如 Material 的 AMOLED 纯黑、Miuix 的 Monet 开关）。 */
    fun contributeColorOptions(
        scope: MeowPreferenceSectionScope,
        appearance: MeowAppearance,
        onAppearanceChange: (MeowAppearance) -> Unit,
        labels: MeowAppearanceLabels,
        options: MeowAppearanceOptions,
    ) {}

    /** 向内置外观页「界面」分组贡献本主题专属的可调项（如 Miuix Glass 开关、列表回弹等）。 */
    fun contributeInterfaceOptions(
        scope: MeowPreferenceSectionScope,
        appearance: MeowAppearance,
        onAppearanceChange: (MeowAppearance) -> Unit,
        labels: MeowAppearanceLabels,
        options: MeowAppearanceOptions,
    ) {}

    fun createSnackbarDriver(): MeowSnackbarDriver
}

/** `MeowConfig.material` 位置的主题套件，由 `:themes:meowui-material` 的 `MaterialExpressiveSuite` 实现。 */
@Stable
interface MeowMaterialSuite : MeowThemeSuite {
    override val style: MeowUiStyle
        get() = MeowUiStyle.MaterialExpressive
}

/** `MeowConfig.miuix` 位置的主题套件，由 `:themes:meowui-miuix` 的 `MiuixSuite` 实现。 */
@Stable
interface MeowMiuixSuite : MeowThemeSuite {
    override val style: MeowUiStyle
        get() = MeowUiStyle.Miuix

    /** 套件自带的背景模糊；Glass 依赖模糊才能生效，由此默认注册到 [MeowConfig.blur]。 */
    val bundledBlur: MeowBlurExtension?
        get() = null
}

/**
 * 应用级的 MeowUI 主题组合配置。
 *
 * 在宿主入口集中声明一次，同时传给 `rememberMeowAppearanceState(config)` 与 `MeowTheme(appearance, config)`。
 * [material] 固定为 Material 3 Expressive，[miuix] 决定使用哪种组合：
 *
 * | 组合 | [miuix] 传入 |
 * | --- | --- |
 * | MD3E + Miuix | `MiuixSuite()` |
 * | MD3E + Glass | `GlassSuite()` |
 * | MD3E + Miuix + Glass | `MiuixGlassSuite()` |
 *
 * @param color 引入 `:meowui-color` 时传入，提供 10 种 HCT 调色板、2021-2026 标准与调色盘 UI。
 * @param blur 背景磨砂。两种 Glass 组合会自动注册；MD3E + Miuix 需要磨砂时引入 `:meowui-blur` 并传入。
 * @param floatingBar 引入 `:meowui-floating-bar` 时传入，提供跨风格悬浮胶囊底栏。
 */
@Immutable
data class MeowConfig(
    val material: MeowMaterialSuite,
    val miuix: MeowMiuixSuite,
    val color: MeowColorExtension? = null,
    val blur: MeowBlurExtension? = miuix.bundledBlur,
    val floatingBar: MeowFloatingBarExtension? = null,
) {
    /** 可切换的套件，按外观页的显示顺序排列。 */
    val suites: List<MeowThemeSuite>
        get() = listOf(material, miuix)

    fun resolveSuite(style: MeowUiStyle): MeowThemeSuite =
        when (style) {
            MeowUiStyle.MaterialExpressive -> material
            MeowUiStyle.Miuix -> miuix
        }

    val allDeclaredOptions: List<MeowSuiteOption<*>>
        get() = suites.flatMap { it.declaredOptions }.distinctBy { it.key.name }
}

val LocalMeowConfig =
    staticCompositionLocalOf<MeowConfig> {
        error("MeowTheme is missing: wrap your content in MeowTheme(appearance, config) { ... }")
    }

val LocalMeowThemeSuite =
    staticCompositionLocalOf<MeowThemeSuite> {
        error("MeowTheme is missing: wrap your content in MeowTheme(appearance, config) { ... }")
    }

@InternalMeowUiApi
val LocalMeowBackdropHandle = staticCompositionLocalOf<MeowBackdropHandle?> { null }

@InternalMeowUiApi
val LocalMeowOverlayBackdropHandle = compositionLocalOf<MeowBackdropHandle?> { null }

@InternalMeowUiApi
val LocalMeowContentBackgroundBackdropHandle = compositionLocalOf<MeowBackdropHandle?> { null }

@InternalMeowUiApi
val LocalMeowOnSheet = compositionLocalOf { false }

@InternalMeowUiApi
val LocalMeowScaffoldContentPadding = compositionLocalOf { PaddingValues(0.dp) }

@InternalMeowUiApi
val LocalMeowScaffoldEffect = staticCompositionLocalOf { MeowScaffoldEffect() }

@Stable
@InternalMeowUiApi
data class MeowScrollContext(
    val nestedScrollConnection: NestedScrollConnection? = null,
    val nativeScrollBehavior: Any? = null,
)

@InternalMeowUiApi
val LocalMeowScrollContext = staticCompositionLocalOf { MeowScrollContext() }

@Stable
@InternalMeowUiApi
class MeowOverlayHostState {
    var content: (@Composable () -> Unit)? by mutableStateOf(null)
    var positionInWindow: Offset by mutableStateOf(Offset.Zero)
    var widthPx: Int by mutableStateOf(0)
    var glassSearchExpanded: Boolean by mutableStateOf(false)
}

@InternalMeowUiApi
val LocalMeowOverlayHost = staticCompositionLocalOf<MeowOverlayHostState?> { null }

@Stable
@InternalMeowUiApi
class MeowBottomBarInset {
    var deadSpaceTop: Dp by mutableStateOf(0.dp)
}

@InternalMeowUiApi
val LocalMeowBottomBarInset = staticCompositionLocalOf<MeowBottomBarInset?> { null }

@InternalMeowUiApi
val MeowSnackbarGap = 8.dp
