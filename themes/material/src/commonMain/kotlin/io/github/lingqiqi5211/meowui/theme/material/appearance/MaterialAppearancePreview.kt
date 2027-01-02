package io.github.lingqiqi5211.meowui.theme.material.appearance

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.component.MeowPreviewDevice
import io.github.lingqiqi5211.meowui.spi.InternalMeowUiApi
import io.github.lingqiqi5211.meowui.spi.MeowAppearancePreviewState

private const val NavigationItemCount = 3
private const val TranslucentBarAlpha = 0.72f

/** Expressive 预览：大标题、tonal 主卡、分段列表，以及胶囊指示器导航。 */
@OptIn(InternalMeowUiApi::class)
@Composable
internal fun MaterialPreviewDevice(state: MeowAppearancePreviewState) {
    MeowPreviewDevice(
        state = state,
        cornerRadius = 18.dp,
        screenColor = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Row(Modifier.fillMaxSize()) {
            // 侧栏与列表合占左半边，折叠屏的详情栏才能正好落在折痕右侧。
            Row(Modifier.weight(1f)) {
                if (state.sideRail) PreviewRail(compact = state.twoPane)
                PreviewListPane(
                    twoPane = state.twoPane,
                    modifier =
                        Modifier
                            .weight(1f)
                            .padding(
                                start = if (state.sideRail) 3.dp else 8.dp,
                                end = if (state.twoPane) 4.dp else 8.dp,
                            ),
                )
            }
            if (state.twoPane) {
                PreviewDetailPane(Modifier.weight(if (state.foldable) 1f else 1.1f))
            }
        }
        if (!state.sideRail) {
            if (state.floatingBar) PreviewFloatingBar(state.blur) else PreviewBottomBar(state.blur)
        }
    }
}

@Composable
private fun PreviewListPane(
    twoPane: Boolean,
    modifier: Modifier,
) {
    Column(
        modifier = modifier.wrapContentHeight(Alignment.Top, unbounded = true).padding(top = 14.dp),
    ) {
        PreviewLine(0.5f, MaterialTheme.colorScheme.onSurface, 7.dp)
        Spacer(Modifier.height(9.dp))
        if (!twoPane) {
            PreviewHero(48.dp)
            Spacer(Modifier.height(6.dp))
        }
        PreviewSegmentedList(count = 6, compact = twoPane)
    }
}

@Composable
private fun PreviewDetailPane(modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier =
            modifier
                .fillMaxHeight()
                .padding(start = 4.dp, top = 8.dp, end = 8.dp, bottom = 8.dp)
                .background(colors.surfaceBright, RoundedCornerShape(12.dp))
                .padding(7.dp),
    ) {
        PreviewHero(56.dp)
        Spacer(Modifier.height(8.dp))
        PreviewLine(0.8f, colors.onSurface.copy(alpha = 0.6f), 4.dp)
        Spacer(Modifier.height(5.dp))
        PreviewLine(0.6f, colors.onSurface.copy(alpha = 0.3f), 4.dp)
    }
}

@Composable
private fun PreviewHero(height: Dp) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(height)
                .background(colors.primaryContainer, RoundedCornerShape(11.dp))
                .padding(8.dp),
    ) {
        PreviewLine(0.6f, colors.onPrimaryContainer.copy(alpha = 0.85f), 4.dp)
        Spacer(Modifier.height(4.dp))
        PreviewLine(0.4f, colors.onPrimaryContainer.copy(alpha = 0.4f), 3.dp)
        Spacer(Modifier.weight(1f))
        Box(Modifier.size(30.dp, 11.dp).background(colors.primary, CircleShape))
    }
}

@Composable
private fun PreviewSegmentedList(
    count: Int,
    compact: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    val leadingColors = listOf(colors.primaryContainer, colors.tertiaryContainer, colors.secondaryContainer)
    val horizontalPadding = if (compact) 4.dp else 6.dp
    val dotSize = if (compact) 8.dp else 11.dp
    val dotSpacing = if (compact) 3.5.dp else 5.dp
    Column(verticalArrangement = Arrangement.spacedBy(1.5.dp)) {
        repeat(count) { index ->
            val top = if (index == 0) 9.dp else 2.5.dp
            val bottom = if (index == count - 1) 9.dp else 2.5.dp
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(23.dp)
                        .background(colors.surfaceBright, RoundedCornerShape(top, top, bottom, bottom))
                        .padding(horizontal = horizontalPadding),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(dotSize).background(leadingColors[index % leadingColors.size], CircleShape))
                Spacer(Modifier.width(dotSpacing))
                Column(Modifier.weight(1f)) {
                    PreviewLine(0.75f, colors.onSurface.copy(alpha = 0.8f), 3.5.dp)
                    Spacer(Modifier.height(3.dp))
                    PreviewLine(0.5f, colors.onSurfaceVariant.copy(alpha = 0.4f), 2.5.dp)
                }
                if (index == 0) PreviewSwitch(compact = compact)
            }
        }
    }
}

@Composable
private fun PreviewSwitch(compact: Boolean) {
    val colors = MaterialTheme.colorScheme
    val width = if (compact) 13.dp else 15.dp
    val height = if (compact) 8.dp else 9.dp
    val thumb = if (compact) 5.dp else 6.dp
    Box(
        modifier = Modifier.size(width, height).background(colors.primary, CircleShape).padding(1.5.dp),
        contentAlignment = Alignment.CenterEnd,
    ) {
        Box(Modifier.size(thumb).background(colors.onPrimary, CircleShape))
    }
}

@Composable
private fun PreviewRail(compact: Boolean) {
    val railWidth = if (compact) 22.dp else 28.dp
    val fabSize = if (compact) 13.dp else 17.dp
    val fabCorner = if (compact) 4.5.dp else 6.dp
    Column(
        modifier = Modifier.width(railWidth).fillMaxHeight().padding(top = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(Modifier.size(fabSize).background(MaterialTheme.colorScheme.tertiaryContainer, RoundedCornerShape(fabCorner)))
        repeat(NavigationItemCount) { PreviewNavigationItem(selected = it == 0, compact = compact) }
    }
}

@Composable
private fun BoxScope.PreviewBottomBar(blur: Boolean) {
    Row(
        modifier =
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(24.dp)
                .background(MaterialTheme.colorScheme.surfaceContainer.translucentIf(blur)),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(NavigationItemCount) { PreviewNavigationItem(selected = it == 0) }
    }
}

@Composable
private fun PreviewNavigationItem(
    selected: Boolean,
    compact: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    PreviewPill(
        container = if (selected) colors.secondaryContainer else Color.Transparent,
        content = if (selected) colors.onSecondaryContainer else colors.onSurfaceVariant.copy(alpha = 0.6f),
        modifier = Modifier.size(if (compact) 16.dp else 20.dp, if (compact) 9.dp else 11.dp),
        dotSize = if (compact) 5.dp else 6.dp,
    )
}

@Composable
private fun BoxScope.PreviewFloatingBar(blur: Boolean) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier =
            Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp)
                .background(colors.primaryContainer.translucentIf(blur), CircleShape)
                .padding(horizontal = 4.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        repeat(NavigationItemCount) { index ->
            PreviewPill(
                container = if (index == 0) colors.primary else Color.Transparent,
                content = if (index == 0) colors.onPrimary else colors.onPrimaryContainer.copy(alpha = 0.6f),
                modifier = Modifier.size(19.dp, 13.dp),
            )
        }
    }
}

@Composable
private fun PreviewPill(
    container: Color,
    content: Color,
    modifier: Modifier,
    dotSize: Dp = 6.dp,
) {
    Box(modifier = modifier.background(container, CircleShape), contentAlignment = Alignment.Center) {
        Box(Modifier.size(dotSize).background(content, RoundedCornerShape(2.dp)))
    }
}

@Composable
private fun PreviewLine(
    fraction: Float,
    color: Color,
    height: Dp,
) {
    Box(Modifier.fillMaxWidth(fraction).height(height).background(color, CircleShape))
}

private fun Color.translucentIf(blur: Boolean): Color = if (blur) copy(alpha = alpha * TranslucentBarAlpha) else this
