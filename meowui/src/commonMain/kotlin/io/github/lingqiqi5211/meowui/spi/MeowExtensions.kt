package io.github.lingqiqi5211.meowui.spi

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.component.MeowNavigationItem
import io.github.lingqiqi5211.meowui.component.MeowSnackbarResult
import io.github.lingqiqi5211.meowui.theme.MeowAppearance
import io.github.lingqiqi5211.meowui.theme.MeowColorSpec
import io.github.lingqiqi5211.meowui.theme.MeowPaletteStyle

/** 不透明的背景图层句柄；具体实现由 `:meowui-blur` 提供。 */
@Stable
interface MeowBackdropHandle

/**
 * 可选背景模糊扩展协议（由 `:meowui-blur` 实现）。
 *
 * 未引入 `:meowui-blur` 时不注册本扩展，所有顶栏、悬浮底栏与浮层自动走零开销不透明回退。
 */
interface MeowBlurExtension {
    val isSupported: Boolean

    @Composable
    fun rememberBackdrop(backgroundColor: Color = Color.Unspecified): MeowBackdropHandle?

    /** 组合页面正文、顶栏与底栏三层图层快照，供 Glass 弹窗/抽屉采样而不录进弹窗自身。 */
    @Composable
    fun rememberPageOverlayBackdrop(
        body: MeowBackdropHandle,
        topBar: MeowBackdropHandle,
        bottomBar: MeowBackdropHandle,
    ): MeowBackdropHandle? = body

    fun captureBackdrop(
        modifier: Modifier,
        handle: MeowBackdropHandle,
    ): Modifier

    fun drawFrostedSurface(
        modifier: Modifier,
        handle: MeowBackdropHandle,
        shape: Shape,
        blurRadius: Dp = 25.dp,
        surfaceColor: Color,
        surfaceAlpha: Float = 0.65f,
    ): Modifier
}

/** 六组 HCT 色阶调色板与可选预生成 MD3 色表，供任意主题套件按自身规范取色。 */
interface MeowTonalPalettes {
    fun primary(tone: Int): Color
    fun secondary(tone: Int): Color
    fun tertiary(tone: Int): Color
    fun neutral(tone: Int): Color
    fun neutralVariant(tone: Int): Color
    fun error(tone: Int): Color

    /** 完整 MD3 dynamic roles（共 48 项，按标准顺序排列），供 Material 套件直接展开。 */
    val materialRoles: MeowMaterialRoles?
        get() = null
}

@Immutable
data class MeowMaterialRoles(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val inversePrimary: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val tertiary: Color,
    val onTertiary: Color,
    val tertiaryContainer: Color,
    val onTertiaryContainer: Color,
    val background: Color,
    val onBackground: Color,
    val surface: Color,
    val onSurface: Color,
    val surfaceVariant: Color,
    val onSurfaceVariant: Color,
    val surfaceTint: Color,
    val inverseSurface: Color,
    val inverseOnSurface: Color,
    val error: Color,
    val onError: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,
    val outline: Color,
    val outlineVariant: Color,
    val scrim: Color,
    val surfaceBright: Color,
    val surfaceDim: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val surfaceContainerHighest: Color,
    val surfaceContainerLow: Color,
    val surfaceContainerLowest: Color,
    val primaryFixed: Color,
    val primaryFixedDim: Color,
    val onPrimaryFixed: Color,
    val onPrimaryFixedVariant: Color,
    val secondaryFixed: Color,
    val secondaryFixedDim: Color,
    val onSecondaryFixed: Color,
    val onSecondaryFixedVariant: Color,
    val tertiaryFixed: Color,
    val tertiaryFixedDim: Color,
    val onTertiaryFixed: Color,
    val onTertiaryFixedVariant: Color,
)

/** 色票预览所需的色角色，由当前激活主题套件按其真实映射规则给出。 */
@Immutable
data class MeowSwatchColors(
    val surfaceContainer: Color,
    val primaryContainer: Color,
    val tertiaryContainer: Color,
    val primary: Color,
    val onPrimary: Color,
    val secondaryContainer: Color = primaryContainer,
)

/**
 * 可选色彩与取色盘扩展协议（由 `:meowui-color` 实现）。
 *
 * 未引入 `:meowui-color` 时，各主题退回自带浅/深配色或系统原生动态色，外观页自动收起色票与调色板项。
 */
interface MeowColorExtension {
    fun resolveTonalPalettes(
        seedColor: Color,
        isDark: Boolean,
        paletteStyle: MeowPaletteStyle,
        colorSpec: MeowColorSpec?,
    ): MeowTonalPalettes

    /** 外观页「颜色」分组中的色票行。 */
    @Composable
    fun RenderAppearanceColorPicker(
        appearance: MeowAppearance,
        onAppearanceChange: (MeowAppearance) -> Unit,
    )

    /** 外观页「颜色」分组中的自定义颜色行，点击后打开取色弹窗。 */
    @Composable
    fun RenderAppearanceCustomColor(
        appearance: MeowAppearance,
        onAppearanceChange: (MeowAppearance) -> Unit,
        title: String,
        confirmText: String,
        cancelText: String,
    )
}

/**
 * 可选跨风格悬浮胶囊底栏扩展协议（由 `:meowui-floating-bar` 实现）。
 *
 * 未引入 `:meowui-floating-bar` 时，`MeowNavigationBarStyle.Floating` 自动回退至当前主题的标准底栏。
 */
interface MeowFloatingBarExtension {
    @Composable
    fun RenderFloatingBar(
        items: List<MeowNavigationItem>,
        selectedIndex: Int,
        onSelectItem: (Int) -> Unit,
        modifier: Modifier,
        containerColorOverride: Color?,
        showLabels: Boolean,
    )
}

/** 单套主题的 Snackbar 投递驱动。 */
interface MeowSnackbarDriver {
    suspend fun show(
        message: String,
        actionLabel: String?,
    ): MeowSnackbarResult

    fun onDeactivated() {}

    @InternalMeowUiApi
    val currentMessage: String?
        get() = null

    @InternalMeowUiApi
    suspend fun dismissCurrent() {}
}
