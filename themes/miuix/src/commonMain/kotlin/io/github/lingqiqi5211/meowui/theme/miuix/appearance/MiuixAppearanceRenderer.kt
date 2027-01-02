package io.github.lingqiqi5211.meowui.theme.miuix.appearance

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.component.MeowTabRow
import io.github.lingqiqi5211.meowui.component.MeowTabRowStyle
import io.github.lingqiqi5211.meowui.spi.MeowAppearancePreviewState
import io.github.lingqiqi5211.meowui.spi.MeowAppearanceRenderer
import io.github.lingqiqi5211.meowui.spi.MeowColorSwatch
import io.github.lingqiqi5211.meowui.spi.MeowColorSwatchKind
import io.github.lingqiqi5211.meowui.spi.MeowSwatchLayout
import io.github.lingqiqi5211.meowui.theme.MeowThemeMode
import io.github.lingqiqi5211.meowui.theme.miuix.currentActiveGlass
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.ColorPalette as MiuixColorPalette
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** Miuix 外观页：卡片预览、带外框的分段标签、纯色圆点与原生色板；Glass 生效时预览改用玻璃表面。 */
internal object MiuixAppearanceRenderer : MeowAppearanceRenderer {
    override val requiresSwatchScheme: Boolean = false

    override val swatchLayout: MeowSwatchLayout =
        MeowSwatchLayout(
            minSize = 36.dp,
            maxSize = 44.dp,
            spacing = 10.dp,
            horizontalPadding = 16.dp,
            topPadding = 4.dp,
            bottomPadding = 12.dp,
            visibleCount = 7.5f,
        )

    @Composable
    override fun Preview(
        state: MeowAppearancePreviewState,
        modifier: Modifier,
    ) {
        MiuixCard(modifier = modifier) {
            MiuixPreviewDevice(
                state = state,
                glass = currentActiveGlass() != null,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp),
            )
        }
    }

    @Composable
    override fun ThemeModeSelector(
        selected: MeowThemeMode,
        label: (MeowThemeMode) -> String,
        onSelect: (MeowThemeMode) -> Unit,
        modifier: Modifier,
    ) {
        val modes = MeowThemeMode.entries
        MeowTabRow(
            tabs = modes.map(label),
            selectedIndex = modes.indexOf(selected),
            onTabSelected = { index -> onSelect(modes[index]) },
            modifier = modifier,
            style = MeowTabRowStyle.Contour,
        )
    }

    @Composable
    override fun ColorSwatch(
        swatch: MeowColorSwatch,
        modifier: Modifier,
    ) {
        val selection by animateFloatAsState(
            targetValue = if (swatch.selected) 1f else 0f,
            label = "miuixSwatchSelection",
        )
        val ringColor = MiuixTheme.colorScheme.primary
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Canvas(Modifier.matchParentSize()) {
                val ringWidth = 2.5.dp.toPx()
                drawCircle(
                    color = ringColor,
                    radius = (size.minDimension - ringWidth) / 2f,
                    alpha = selection,
                    style = Stroke(ringWidth),
                )
                // 选中时圆点内收，露出与外圈之间的间隙。
                val radius = size.minDimension / 2f - 3.dp.toPx() - 2.dp.toPx() * selection
                if (swatch.kind == MeowColorSwatchKind.Custom) {
                    drawCircle(brush = CustomSwatchBrush, radius = radius)
                } else {
                    drawCircle(color = swatch.seed, radius = radius)
                }
            }
            swatch.icon?.let { icon ->
                MiuixIcon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = if (swatch.seed.luminance() > 0.5f) Color.Black else Color.White,
                )
            }
        }
    }

    @Composable
    override fun SeedColorEditor(
        color: Color,
        onColorChange: (Color) -> Unit,
        modifier: Modifier,
        fallback: @Composable () -> Unit,
    ) {
        MiuixColorPalette(
            color = color,
            onColorChanged = onColorChange,
            modifier = modifier,
        )
    }
}

private val CustomSwatchBrush =
    Brush.sweepGradient(
        listOf(
            Color(0xFFE57373),
            Color(0xFFFFD54F),
            Color(0xFF81C784),
            Color(0xFF4DD0E1),
            Color(0xFF7986CB),
            Color(0xFFBA68C8),
            Color(0xFFE57373),
        ),
    )
