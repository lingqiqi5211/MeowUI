package io.github.lingqiqi5211.meowui.component

import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.spi.InternalMeowUiApi
import io.github.lingqiqi5211.meowui.spi.LocalMeowThemeSuite

@Stable
data class MeowBreadcrumbItem(
    val path: String,
    val text: String? = null,
)

@Composable
fun MeowBreadcrumbBar(
    items: List<MeowBreadcrumbItem>,
    onItemClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    highlightIndex: Int = items.lastIndex,
    enabled: Boolean = true,
    itemMaxWidth: Dp = MeowBreadcrumbBarDefaults.ItemMaxWidth,
    contentPadding: PaddingValues = MeowBreadcrumbBarDefaults.ContentPadding,
    edgeFadeWidth: Dp = MeowBreadcrumbBarDefaults.EdgeFadeWidth,
    edgeFadeInset: Dp = 0.dp,
) {
    Box(modifier = modifier) {
        LocalMeowThemeSuite.current.navigation.BreadcrumbBar(
            items = items,
            onItemClick = onItemClick,
            modifier = Modifier,
            highlightIndex = highlightIndex,
            enabled = enabled,
            itemMaxWidth = itemMaxWidth,
            contentPadding = contentPadding,
            edgeFadeWidth = edgeFadeWidth,
            edgeFadeInset = edgeFadeInset,
        )
    }
}

fun List<MeowBreadcrumbItem>.joinToPath(separator: String = "/"): String =
    joinToString(separator = separator) { item -> item.path }

object MeowBreadcrumbBarDefaults {
    val ItemMaxWidth: Dp = 160.dp
    val ItemHeight: Dp = 32.dp
    val ContentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
    val EdgeFadeWidth: Dp = 1.dp
    val ItemPadding: PaddingValues = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
}

@InternalMeowUiApi
fun Modifier.breadcrumbEdgeFade(
    scrollState: ScrollableState,
    fadeWidth: Dp,
    inset: Dp,
): Modifier =
    this
        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        .drawWithContent {
            drawContent()
            val fade = fadeWidth.toPx().coerceAtMost(size.width / 2f)
            if (fade <= 0f) return@drawWithContent
            val gap = inset.toPx().coerceAtMost(size.width / 2f - fade).coerceAtLeast(0f)
            val rtl = layoutDirection == LayoutDirection.Rtl
            val fadeLeft = if (rtl) scrollState.canScrollForward else scrollState.canScrollBackward
            val fadeRight = if (rtl) scrollState.canScrollBackward else scrollState.canScrollForward
            if (fadeLeft) {
                if (gap > 0f) {
                    drawRect(
                        color = Color.Transparent,
                        size = Size(gap, size.height),
                        blendMode = BlendMode.DstIn,
                    )
                }
                drawRect(
                    brush =
                        Brush.horizontalGradient(
                            colors = listOf(Color.Transparent, Color.Black),
                            startX = gap,
                            endX = gap + fade,
                        ),
                    topLeft = Offset(gap, 0f),
                    size = Size(fade, size.height),
                    blendMode = BlendMode.DstIn,
                )
            }
            if (fadeRight) {
                if (gap > 0f) {
                    drawRect(
                        color = Color.Transparent,
                        topLeft = Offset(size.width - gap, 0f),
                        size = Size(gap, size.height),
                        blendMode = BlendMode.DstIn,
                    )
                }
                drawRect(
                    brush =
                        Brush.horizontalGradient(
                            colors = listOf(Color.Black, Color.Transparent),
                            startX = size.width - gap - fade,
                            endX = size.width - gap,
                        ),
                    topLeft = Offset(size.width - gap - fade, 0f),
                    size = Size(fade, size.height),
                    blendMode = BlendMode.DstIn,
                )
            }
        }
