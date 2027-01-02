package io.github.lingqiqi5211.meowui.spi

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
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
import kotlinx.coroutines.delay

/**
 * 外观页「界面风格」下拉中的一个可选项。
 *
 * 按 [id] 判等，保证重组后弹窗内的选中匹配稳定。
 */
@Stable
class MeowStyleChoice(
    val id: String,
    val label: String,
    val selected: Boolean,
    val onSelect: (MeowAppearance) -> MeowAppearance,
) {
    override fun equals(other: Any?): Boolean = other is MeowStyleChoice && id == other.id

    override fun hashCode(): Int = id.hashCode()
}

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
    val appearancePage: MeowAppearanceRenderer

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

    /**
     * 当前风格是否内置绑定背景模糊（如 Miuix Glass）。
     * 返回 `true` 时，系统支持模糊即自动启用，且外观页隐藏独立的「背景模糊」开关避免状态冲突。
     */
    fun requiresBlur(appearance: MeowAppearance): Boolean = false

    /** 按本主题真实的色彩派生规则返回色票预览配色，保证外观页色票与实际主题一致。 */
    fun previewSwatchColors(
        seedColor: Color,
        isDark: Boolean,
        paletteStyle: MeowPaletteStyle,
        colorSpec: MeowColorSpec?,
        colorExtension: MeowColorExtension?,
    ): MeowSwatchColors

    /** 向外观页「界面风格」下拉提供本套件的可选风格；默认以 [displayName] 提供单一选项。 */
    fun styleChoices(
        appearance: MeowAppearance,
        labels: MeowAppearanceLabels,
        options: MeowAppearanceOptions,
    ): List<MeowStyleChoice> =
        listOf(
            MeowStyleChoice(
                id = style.name,
                label = displayName,
                selected = appearance.style == style,
                onSelect = { it.copy(style = style) },
            ),
        )

    /** 向内置外观页「颜色」分组贡献本主题专属的可调项（如 Miuix 的 Monet 开关）。 */
    fun contributeColorOptions(
        scope: MeowPreferenceSectionScope,
        appearance: MeowAppearance,
        onAppearanceChange: (MeowAppearance) -> Unit,
        labels: MeowAppearanceLabels,
        options: MeowAppearanceOptions,
    ) {}

    /** 与 [contributeColorOptions] 相同，但排在色票、色彩风格与色彩标准之后（如 Material 的 AMOLED 纯黑）。 */
    fun contributeTrailingColorOptions(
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
val LocalMeowOptionalThemeSuite = staticCompositionLocalOf<MeowThemeSuite?> { null }

@InternalMeowUiApi
val LocalMeowBackdropHandle = staticCompositionLocalOf<MeowBackdropHandle?> { null }

@InternalMeowUiApi
val LocalMeowOverlayBackdropHandle = compositionLocalOf<MeowBackdropHandle?> { null }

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
    var positionInWindow: Offset = Offset.Zero
    var widthPx: Int = 0
    var glassSearchExpanded: Boolean by mutableStateOf(false)
}

@InternalMeowUiApi
val LocalMeowOverlayHost = staticCompositionLocalOf<MeowOverlayHostState?> { null }

/**
 * 位于整窗最顶层（悬浮玻璃侧栏与顶底栏之上、背景采样层之外）的浮层宿主状态，
 * 用于承载上游 `GlassIconDropdownMenu` 等需要直接按窗口坐标绘制并跨过侧栏的玻璃弹出菜单。
 */
@Stable
@InternalMeowUiApi
class MeowTopLayerState {
    internal val entries = mutableStateListOf<MeowTopLayerEntry>()
}

@Stable
internal class MeowTopLayerEntry {
    var content: @Composable BoxScope.() -> Unit by mutableStateOf({})
}

@InternalMeowUiApi
val LocalMeowTopLayer = staticCompositionLocalOf<MeowTopLayerState?> { null }

/** 将 [content] 提升到最近的 [MeowTopLayerHost] 渲染；未提供宿主时就地渲染。 */
@Composable
@InternalMeowUiApi
fun MeowTopLayer(content: @Composable BoxScope.() -> Unit) {
    val layer = LocalMeowTopLayer.current
    if (layer == null) {
        Box(modifier = Modifier.fillMaxSize(), content = content)
        return
    }
    val entry = remember { MeowTopLayerEntry() }
    SideEffect { entry.content = content }
    DisposableEffect(layer, entry) {
        layer.entries += entry
        onDispose { layer.entries -= entry }
    }
}

/** 渲染由 [MeowTopLayer] 提升的浮层，需放在页面内容与悬浮侧栏之后。 */
@Composable
@InternalMeowUiApi
fun MeowTopLayerHost(
    state: MeowTopLayerState,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        state.entries.forEach { entry ->
            key(entry) { entry.content(this) }
        }
    }
}

/**
 * 追踪当前页是否有弹窗、菜单或抽屉处于显示/退场期，仅在需要采样时才录制外层 `pageBackdrop`，
 * 避免正常滚动期间无条件多录离屏图层。
 */
@Stable
@InternalMeowUiApi
class MeowOverlayBackdropTracker {
    private var activeCount by mutableIntStateOf(0)

    val isActive: Boolean
        get() = activeCount > 0

    fun acquire() {
        activeCount += 1
    }

    fun release() {
        activeCount = (activeCount - 1).coerceAtLeast(0)
    }
}

@InternalMeowUiApi
val LocalMeowOverlayBackdropTracker = compositionLocalOf<MeowOverlayBackdropTracker?> { null }

/** 在浮层显示期间及其退场动画窗口内保持外层采样层激活。 */
@Composable
@InternalMeowUiApi
fun rememberMeowOverlayBackdropActive(
    visible: Boolean,
    exitHoldMillis: Long = 350L,
) {
    val tracker = LocalMeowOverlayBackdropTracker.current ?: return
    var held by remember { mutableStateOf(visible) }
    if (visible && !held) {
        held = true
    }
    LaunchedEffect(visible) {
        if (!visible && held) {
            delay(exitHoldMillis)
            held = false
        }
    }
    DisposableEffect(tracker, held) {
        if (held) {
            tracker.acquire()
            onDispose { tracker.release() }
        } else {
            onDispose {}
        }
    }
}

/**
 * 悬浮侧边导航栏（如 Miuix Glass `GlassNavigationRail`）向宿主 [MeowScaffold]、顶栏与搜索层同步的布局信号。
 *
 * 各回调均在 layout/draw 阶段读取，变形动画期间不会触发页面重组。
 */
@Stable
@InternalMeowUiApi
class MeowOverlayRailHostState(
    private val parent: MeowOverlayRailHostState? = null,
) {
    var overlayStartDp: () -> Dp by mutableStateOf({ 0.dp })
    var titleAlpha: () -> Float by mutableStateOf({ 1f })
    var collapsedStart: () -> Dp by mutableStateOf({ Dp.Unspecified })
    var searchTopDp: () -> Dp by mutableStateOf({ 0.dp })
    private var localIsExpanded: Boolean by mutableStateOf(false)
    var isExpanded: Boolean
        get() = parent?.isExpanded ?: localIsExpanded
        set(value) {
            if (parent != null) {
                parent.isExpanded = value
            } else {
                localIsExpanded = value
            }
        }
    var persistentAcrossRoutes: Boolean by mutableStateOf(parent?.persistentAcrossRoutes ?: false)

    /**
     * 当 [hidden] 为真时冻结侧栏展开边距与搜索栏顶距，复用上次可见值，
     * 避免被遮挡路由或离屏分页在悬浮玻璃侧栏变形期间逐帧重排。
     *
     * 若尚未可见过（如旋转或进程重建后直接停在子页），回退读取实时值且不写入冻结缓存，
     * 防止底层页在预测式返回期间以 `0.dp` 边距绘制后突跳。
     */
    fun whenHidden(hidden: () -> Boolean): MeowOverlayRailHostState {
        val live = this
        var lastStart = Dp.Unspecified
        var lastSearchTop = Dp.Unspecified
        return MeowOverlayRailHostState(parent = live).also { child ->
            child.overlayStartDp = {
                if (hidden()) {
                    if (lastStart != Dp.Unspecified) lastStart else live.overlayStartDp()
                } else {
                    live.overlayStartDp().also { lastStart = it }
                }
            }
            child.searchTopDp = {
                if (hidden()) {
                    if (lastSearchTop != Dp.Unspecified) lastSearchTop else live.searchTopDp()
                } else {
                    live.searchTopDp().also { lastSearchTop = it }
                }
            }
            child.titleAlpha = { live.titleAlpha() }
            child.collapsedStart = { live.collapsedStart() }
        }
    }

    /** 仅在布局阶段读取 [overlayStartDp] 的起始边安全区，避免变形动画期间触发页面重组。 */
    val startInsets: WindowInsets =
        object : WindowInsets {
            override fun getLeft(
                density: Density,
                layoutDirection: LayoutDirection,
            ): Int =
                if (layoutDirection == LayoutDirection.Ltr) {
                    with(density) { overlayStartDp().roundToPx().coerceAtLeast(0) }
                } else {
                    0
                }

            override fun getTop(density: Density): Int = 0

            override fun getRight(
                density: Density,
                layoutDirection: LayoutDirection,
            ): Int =
                if (layoutDirection == LayoutDirection.Rtl) {
                    with(density) { overlayStartDp().roundToPx().coerceAtLeast(0) }
                } else {
                    0
                }

            override fun getBottom(density: Density): Int = 0
        }
}

/** 标记由内层分页容器（如 `MeowNavigationPager`）按页施加悬浮侧栏起始边距，避免压缩 `HorizontalPager` 视口。 */
@InternalMeowUiApi
val LocalMeowDeferRailStartInset = compositionLocalOf { false }

/** 当前处于持久导航轨内时，指示当前渲染页是否为主 Tab 页（主 Tab 收起态淡出标题，子页保留标题并避让胶囊）。 */
@InternalMeowUiApi
val LocalMeowRailPrimaryRoute = compositionLocalOf { true }

/** 标记当前子树位于持久导航轨宿主内部，避免内层页面再套第二层外框 `Scaffold`。 */
@InternalMeowUiApi
val LocalMeowInsidePersistentRailHost = compositionLocalOf { false }

/** 标识多页外壳（如 `MeowNavigationScaffold`）当前激活的稳定分页键；无键时顶栏不因标题变化重置滚动偏移。 */
@InternalMeowUiApi
val LocalMeowScaffoldScrollPageKey = compositionLocalOf<Any?> { null }

/** 当前 Miuix 套件是否正处于 Glass 激活态，供跨风格图标解析等公共层区分经典 Miuix 与 Miuix Glass。 */
@InternalMeowUiApi
val LocalMeowMiuixGlassActive = compositionLocalOf { false }

@InternalMeowUiApi
val LocalMeowOverlayRailHost = compositionLocalOf<MeowOverlayRailHostState?> { null }

@InternalMeowUiApi
val LocalMeowOverlayRailBackdropHandle = compositionLocalOf<MeowBackdropHandle?> { null }

@Stable
@InternalMeowUiApi
class MeowBottomBarInset {
    var deadSpaceTop: Dp by mutableStateOf(0.dp)

    /**
     * 悬浮按钮与消息为贴近悬浮底栏共同下移的距离。
     *
     * 两者必须使用同一个值：消息排在按钮上方，只移动其中一个会互相遮挡。
     */
    val contentShift: Dp
        get() = (deadSpaceTop - MeowSnackbarGap).coerceAtLeast(0.dp)
}

@InternalMeowUiApi
val LocalMeowBottomBarInset = staticCompositionLocalOf<MeowBottomBarInset?> { null }

@InternalMeowUiApi
val MeowSnackbarGap = 8.dp
