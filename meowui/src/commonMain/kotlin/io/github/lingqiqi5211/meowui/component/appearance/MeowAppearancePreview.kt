package io.github.lingqiqi5211.meowui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.platform.rememberMeowWindowSizeDp
import io.github.lingqiqi5211.meowui.theme.MeowAppearance
import io.github.lingqiqi5211.meowui.theme.MeowTheme
import kotlin.math.max
import kotlin.math.min

@Composable
fun MeowAppearancePreview(
    appearance: MeowAppearance,
    modifier: Modifier = Modifier,
    sideNavigationRail: Boolean = true,
) {
    val windowSize = rememberMeowWindowSizeDp()
    val widthDp = windowSize.width.value
    val heightDp = windowSize.height.value
    val shortest = min(widthDp, heightDp)
    val longest = max(widthDp, heightDp)
    val landscape = widthDp > heightDp
    val foldable = shortest >= 600f && longest / shortest < 1.25f
    val floatingBar = appearance.floatingNavigationBarEnabled
    val rail = sideNavigationRail && !floatingBar && widthDp >= MeowWindowWidth.Medium.value
    val twoPane =
        widthDp >= MeowWindowWidth.Expanded.value &&
            heightDp >= MeowWindowHeight.Medium.value

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        PreviewFrame(
            height = if (landscape) LandscapeFrameHeight else PortraitFrameHeight,
            aspectRatio = if (heightDp > 0f) widthDp / heightDp else 0.46f,
            foldable = foldable,
            sideRail = rail,
            twoPane = twoPane,
            floatingBar = floatingBar,
            blur = appearance.blurEnabled,
        )
    }
}

@Composable
private fun PreviewFrame(
    height: Dp,
    aspectRatio: Float,
    foldable: Boolean,
    sideRail: Boolean,
    twoPane: Boolean,
    floatingBar: Boolean,
    blur: Boolean,
) {
    val shape = RoundedCornerShape(FrameCorner)
    Row(
        modifier =
            Modifier
                .height(height)
                .aspectRatio(aspectRatio.coerceIn(0.46f, 2.0f))
                .clip(shape)
                .border(1.dp, MeowTheme.colors.outline.copy(alpha = 0.4f), shape)
                .background(MeowTheme.colors.background)
                .padding(FramePadding),
    ) {
        if (sideRail) {
            PreviewRail()
            Spacer(Modifier.width(FrameGap))
        }
        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
            if (blur) {
                PreviewContent(Modifier.fillMaxSize(), twoPane, foldable && !sideRail)
                PreviewTopBar(Modifier.align(Alignment.TopCenter), translucent = true)
                if (!sideRail) {
                    PreviewBottomBar(
                        modifier =
                            Modifier
                                .align(Alignment.BottomCenter)
                                .then(if (floatingBar) Modifier.padding(bottom = 4.dp) else Modifier),
                        floating = floatingBar,
                        translucent = true,
                    )
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    PreviewTopBar(Modifier, translucent = false)
                    Spacer(Modifier.height(FrameGap))
                    PreviewContent(Modifier.weight(1f), twoPane, foldable && !sideRail)
                    if (!sideRail) {
                        Spacer(Modifier.height(FrameGap))
                        PreviewBottomBar(
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                            floating = floatingBar,
                            translucent = false,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewContent(
    modifier: Modifier,
    twoPane: Boolean,
    foldable: Boolean,
) {
    Row(modifier = modifier) {
        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
            PreviewBlock(
                modifier = Modifier.weight(1f),
                color = MeowTheme.colors.primaryContainer,
            )
            Spacer(Modifier.height(BlockGap))
            PreviewBlock(
                modifier = Modifier.weight(1f),
                color = MeowTheme.colors.secondaryContainer,
            )
        }
        if (foldable) {
            Box(
                modifier =
                    Modifier
                        .width(2.dp)
                        .fillMaxHeight()
                        .background(MeowTheme.colors.outline.copy(alpha = 0.3f)),
            )
        }
        if (twoPane || foldable) {
            Spacer(Modifier.width(BlockGap))
            PreviewBlock(
                modifier = Modifier.weight(1.4f).fillMaxHeight(),
                color = MeowTheme.colors.tertiaryContainer,
            )
        }
    }
}

@Composable
private fun PreviewRail() {
    Column(
        modifier =
            Modifier
                .fillMaxHeight()
                .clip(CircleShape)
                .background(MeowTheme.colors.surfaceVariant)
                .padding(horizontal = 4.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        PreviewDot(MeowTheme.colors.primary)
        PreviewDot(MeowTheme.colors.onSurfaceVariant.copy(alpha = 0.45f))
        PreviewDot(MeowTheme.colors.onSurfaceVariant.copy(alpha = 0.45f))
    }
}

@Composable
private fun PreviewTopBar(
    modifier: Modifier,
    translucent: Boolean,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(BlockCorner))
                .background(MeowTheme.colors.surfaceVariant.copy(alpha = barAlpha(translucent)))
                .padding(horizontal = 4.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .size(DotSize)
                    .clip(CircleShape)
                    .background(MeowTheme.colors.primary),
        )
        Box(
            modifier =
                Modifier
                    .padding(start = 4.dp)
                    .size(width = 26.dp, height = 5.dp)
                    .clip(CircleShape)
                    .background(MeowTheme.colors.onBackground.copy(alpha = 0.5f)),
        )
    }
}

@Composable
private fun PreviewBottomBar(
    modifier: Modifier,
    floating: Boolean,
    translucent: Boolean,
) {
    Row(
        modifier =
            modifier
                .then(if (floating) Modifier else Modifier.fillMaxWidth())
                .clip(CircleShape)
                .background(MeowTheme.colors.surfaceVariant.copy(alpha = barAlpha(translucent)))
                .padding(horizontal = if (floating) 8.dp else 0.dp, vertical = 4.dp),
        horizontalArrangement =
            if (floating) {
                Arrangement.spacedBy(8.dp)
            } else {
                Arrangement.SpaceEvenly
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PreviewDot(MeowTheme.colors.primary)
        PreviewDot(MeowTheme.colors.onSurfaceVariant.copy(alpha = 0.45f))
        PreviewDot(MeowTheme.colors.onSurfaceVariant.copy(alpha = 0.45f))
    }
}

private fun barAlpha(translucent: Boolean): Float = if (translucent) 0.55f else 1f

@Composable
private fun PreviewBlock(
    modifier: Modifier,
    color: Color,
) {
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(BlockCorner))
                .background(color),
    )
}

@Composable
private fun PreviewDot(color: Color) {
    Box(
        modifier =
            Modifier
                .size(DotSize)
                .clip(CircleShape)
                .background(color),
    )
}

private val PortraitFrameHeight = 160.dp
private val LandscapeFrameHeight = 112.dp
private val FrameCorner = 14.dp
private val FramePadding = 6.dp
private val FrameGap = 4.dp
private val BlockCorner = 6.dp
private val BlockGap = 4.dp
private val DotSize = 6.dp
