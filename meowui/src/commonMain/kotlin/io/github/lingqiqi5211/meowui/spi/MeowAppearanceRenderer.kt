package io.github.lingqiqi5211.meowui.spi

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import io.github.lingqiqi5211.meowui.theme.MeowThemeMode

/**
 * 外观页中随设计体系变化的部分。
 *
 * 公共层只决定显示哪些选项、顺序与状态；预览、深浅模式、色票与自定义颜色编辑器由每套主题各自绘制，
 * 避免两种风格共用同一份外观。
 */
@Stable
interface MeowAppearanceRenderer {
    /** 外观页色票行的尺寸规则。 */
    val swatchLayout: MeowSwatchLayout

    /** 色票是否需要预先展开多色调色板；纯色圆点主题可返回 `false` 以跳过无效计算。 */
    val requiresSwatchScheme: Boolean
        get() = true

    /** 用本主题的列表、导航与底栏样式绘制设备预览，颜色取自当前主题。 */
    @Composable
    fun Preview(
        state: MeowAppearancePreviewState,
        modifier: Modifier,
    )

    @Composable
    fun ThemeModeSelector(
        selected: MeowThemeMode,
        label: (MeowThemeMode) -> String,
        onSelect: (MeowThemeMode) -> Unit,
        modifier: Modifier,
    )

    /** 绘制单个色票；尺寸、点击与无障碍语义已包含在 [modifier] 中。 */
    @Composable
    fun ColorSwatch(
        swatch: MeowColorSwatch,
        modifier: Modifier,
    )

    /**
     * 自定义颜色弹窗的正文，包含颜色预览、色块网格与透明度。
     *
     * @param fallback `:meowui-color` 提供的通用实现，没有原生色板的主题直接使用。
     */
    @Composable
    fun SeedColorEditor(
        color: Color,
        onColorChange: (Color) -> Unit,
        modifier: Modifier,
        fallback: @Composable () -> Unit,
    )
}

/**
 * 外观预览要表现的设备形态与开关状态。
 *
 * @param aspectRatio 当前窗口的宽高比。
 * @param sideRail 是否使用侧边导航栏；为 false 时显示底栏。
 * @param twoPane 是否为双栏布局。
 * @param foldable 是否为展开的折叠屏，此时在中间绘制折痕。
 */
@Immutable
data class MeowAppearancePreviewState(
    val aspectRatio: Float,
    val sideRail: Boolean,
    val twoPane: Boolean,
    val foldable: Boolean,
    val floatingBar: Boolean,
    val blur: Boolean,
)

/**
 * 色票行按可用宽度计算色票尺寸，让行尾露出半个色票提示可以滑动。
 *
 * @param visibleCount 目标可见数量，通常带小数。
 */
@Immutable
data class MeowSwatchLayout(
    val minSize: Dp,
    val maxSize: Dp,
    val spacing: Dp,
    val horizontalPadding: Dp,
    val topPadding: Dp,
    val bottomPadding: Dp,
    val visibleCount: Float,
)

enum class MeowColorSwatchKind {
    /** 跟随系统壁纸取色。 */
    Wallpaper,

    /** 预设种子色。 */
    Preset,

    /** 打开自定义颜色弹窗。 */
    Custom,
}

/**
 * @param seed 种子色；[MeowColorSwatchKind.Custom] 时为当前颜色。
 * @param colors [seed] 在当前主题下生成的配色。
 * @param icon 叠加在色票上的图标，仅 [MeowColorSwatchKind.Wallpaper] 提供。
 */
@Immutable
data class MeowColorSwatch(
    val kind: MeowColorSwatchKind,
    val seed: Color,
    val colors: MeowSwatchColors,
    val selected: Boolean,
    val icon: ImageVector? = null,
)
