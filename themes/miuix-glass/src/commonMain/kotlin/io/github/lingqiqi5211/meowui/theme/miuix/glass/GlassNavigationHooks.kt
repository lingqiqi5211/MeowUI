package io.github.lingqiqi5211.meowui.theme.miuix.glass

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.blur.asMiuixBackdrop
import io.github.lingqiqi5211.meowui.blur.asMiuixLayerBackdrop
import io.github.lingqiqi5211.meowui.component.MeowTabRowStyle
import io.github.lingqiqi5211.meowui.spi.MeowBackdropHandle
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassNavigationBarDefaults
import top.yukonga.miuix.kmp.glass.GlassSegmentedTabRow
import top.yukonga.miuix.kmp.glass.GlassSegmentedTabRowDefaults
import top.yukonga.miuix.kmp.glass.GlassTabRow
import top.yukonga.miuix.kmp.glass.GlassTabRowDefaults
import top.yukonga.miuix.kmp.glass.glassPanel
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.theme.MiuixTheme

private val FloatingGlassShape = GlassShape(32.dp)

// 选中块 40dp、总高 50dp，与经典 Miuix 的分段标签相同，切换 Glass 时页面不会跳动。
private val SegmentedTabHeight = 40.dp + GlassSegmentedTabRowDefaults.TrackPadding * 2
private val SegmentedTabVerticalPadding = 2.dp
private const val SegmentedTabIndicatorAlpha = 0.14f

/** 分段标签只画选中块，不采样背景；上游组件要求传入非空 backdrop。 */
private object EmptyBackdrop : Backdrop {
    override val isCoordinatesDependent: Boolean = false

    override fun DrawScope.drawBackdrop(
        density: Density,
        coordinates: LayoutCoordinates?,
        layerBlock: (GraphicsLayerScope.() -> Unit)?,
        downscaleFactor: Float,
    ) = Unit
}

@Composable
internal fun GlassTabRowContent(
    tabs: List<String>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier,
    style: MeowTabRowStyle,
    contentBackgroundBackdrop: MeowBackdropHandle?,
) {
    val contentBackdrop = contentBackgroundBackdrop.asMiuixBackdrop()
    when (style) {
        MeowTabRowStyle.Standard -> {
            GlassTabRow(
                tabs = tabs,
                selectedIndex = selectedIndex,
                onSelect = onTabSelected,
                backdrop = contentBackdrop,
                modifier = modifier,
                height = GlassTabRowDefaults.Height,
                tabGap = if (tabs.size >= 4) 8.dp else GlassTabRowDefaults.TabGap,
                colors =
                    GlassTabRowDefaults
                        .primaryColors()
                        .copy(selectedContentColor = MiuixTheme.colorScheme.onPrimary),
            )
        }

        MeowTabRowStyle.Contour -> {
            // 与经典 Miuix 一致，只保留滑动的选中块：去掉轨道的底色、描边、阴影与玻璃材质，避免看起来套了两层。
            GlassSegmentedTabRow(
                tabs = tabs,
                selectedIndex = selectedIndex,
                onSelect = onTabSelected,
                backdrop = EmptyBackdrop,
                modifier = modifier.padding(vertical = SegmentedTabVerticalPadding),
                surfaceAlpha = 0f,
                stroke = null,
                shadow = null,
                height = SegmentedTabHeight,
                trackColor = Color.Transparent,
                indicatorColor = MiuixTheme.colorScheme.primary.copy(alpha = SegmentedTabIndicatorAlpha),
            )
        }
    }
}

@Composable
internal fun glassFloatingBarSurface(
    modifier: Modifier,
    backdrop: MeowBackdropHandle?,
): Modifier? {
    val glass = backdrop.asMiuixLayerBackdrop() ?: backdrop.asMiuixBackdrop() ?: return null
    return modifier.glassPanel(
        backdrop = glass,
        shape = FloatingGlassShape,
        material = GlassNavigationBarDefaults.material(),
        stroke = GlassNavigationBarDefaults.stroke(),
        shadow = null,
        shading = false,
    )
}
