package io.github.lingqiqi5211.meowui.theme.miuix.appearance

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.component.MeowPreviewDevice
import io.github.lingqiqi5211.meowui.spi.InternalMeowUiApi
import io.github.lingqiqi5211.meowui.spi.MeowAppearancePreviewState
import io.github.lingqiqi5211.meowui.theme.LocalMeowDarkTheme
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.theme.MiuixTheme

private const val NavigationItemCount = 3
private val PreviewCardCorner = 9.dp

/**
 * Miuix 预览：大标题、不分割的整块卡片与常规底栏。
 *
 * [glass] 为 true 时改为居中标题、圆形玻璃按钮与半透明底栏，与 Glass 生效后的页面一致。
 */
@OptIn(InternalMeowUiApi::class)
@Composable
internal fun MiuixPreviewDevice(
    state: MeowAppearancePreviewState,
    glass: Boolean,
    modifier: Modifier,
) {
    MeowPreviewDevice(
        state = state,
        cornerRadius = 21.dp,
        screenColor = MiuixTheme.colorScheme.surface,
        modifier = modifier,
    ) {
        Row(Modifier.fillMaxSize()) {
            // 侧栏与列表合占左半边，折叠屏的详情栏才能正好落在折痕右侧。
            Row(Modifier.weight(1f)) {
                if (state.sideRail) PreviewRail(glass)
                PreviewListPane(
                    glass = glass,
                    compact = !state.twoPane,
                    modifier =
                        Modifier
                            .weight(1f)
                            .padding(start = if (state.sideRail) 6.dp else 8.dp, end = if (state.twoPane) 5.dp else 8.dp),
                )
            }
            if (state.twoPane) {
                // 折叠屏以折痕分栏，不再重复画分割线。
                if (!state.foldable) PreviewVerticalDivider()
                PreviewDetailPane(
                    glass = glass,
                    modifier = Modifier.weight(if (state.foldable) 1f else 1.1f),
                )
            }
        }
        if (!state.sideRail) {
            if (state.floatingBar) {
                PreviewFloatingBar(glass = glass, blur = state.blur)
            } else {
                PreviewBottomBar(glass = glass, blur = state.blur)
            }
        }
    }
}

@Composable
private fun PreviewListPane(
    glass: Boolean,
    compact: Boolean,
    modifier: Modifier,
) {
    val colors = MiuixTheme.colorScheme
    Column(
        modifier =
            modifier
                .wrapContentHeight(Alignment.Top, unbounded = true)
                .padding(top = if (glass && compact) 12.dp else 18.dp),
    ) {
        if (glass && compact) {
            Box(Modifier.fillMaxWidth().height(17.dp), contentAlignment = Alignment.Center) {
                PreviewLine(0.34f, colors.onSurface, 5.dp)
                PreviewGlassButton(Modifier.align(Alignment.CenterStart))
                PreviewGlassButton(Modifier.align(Alignment.CenterEnd))
            }
            Spacer(Modifier.height(8.dp))
        } else {
            PreviewLine(0.48f, colors.onSurface, 7.dp)
            Spacer(Modifier.height(10.dp))
        }
        if (compact) {
            PreviewHero(41.dp)
            Spacer(Modifier.height(6.dp))
        }
        PreviewCard(rows = 3, showSwitch = true)
        Spacer(Modifier.height(6.dp))
        if (glass && compact) {
            // 底栏压在色块上，才能看出玻璃的通透感。
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PreviewColorBlock(colors.primary)
                PreviewColorBlock(colors.primaryContainer)
            }
        } else {
            PreviewCard(rows = 3, showSwitch = false)
        }
    }
}

@Composable
private fun PreviewDetailPane(
    glass: Boolean,
    modifier: Modifier,
) {
    Column(
        modifier =
            modifier
                .wrapContentHeight(Alignment.Top, unbounded = true)
                .padding(start = 6.dp, top = 16.dp, end = 8.dp),
    ) {
        if (glass) {
            PreviewGlassButton(Modifier)
            Spacer(Modifier.height(7.dp))
        }
        PreviewHero(54.dp)
        Spacer(Modifier.height(6.dp))
        PreviewCard(rows = 3, showSwitch = false)
    }
}

@Composable
private fun RowScope.PreviewColorBlock(color: Color) {
    Box(
        Modifier
            .weight(1f)
            .height(54.dp)
            .squircleClip(PreviewCardCorner)
            .background(color),
    )
}

@Composable
private fun PreviewHero(height: Dp) {
    val colors = MiuixTheme.colorScheme
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(height)
                .squircleClip(PreviewCardCorner)
                .background(colors.primary)
                .padding(8.dp),
        verticalArrangement = Arrangement.Bottom,
    ) {
        PreviewLine(0.6f, colors.onPrimary, 4.dp)
        Spacer(Modifier.height(4.dp))
        PreviewLine(0.4f, colors.onPrimary.copy(alpha = 0.5f), 3.dp)
    }
}

@Composable
private fun PreviewCard(
    rows: Int,
    showSwitch: Boolean,
) {
    val colors = MiuixTheme.colorScheme
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .squircleClip(PreviewCardCorner)
                .background(colors.surfaceContainer)
                .padding(vertical = 2.dp),
    ) {
        repeat(rows) { index ->
            Row(
                modifier = Modifier.fillMaxWidth().height(19.dp).padding(horizontal = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.weight(1f)) {
                    PreviewLine(if (index % 2 == 0) 0.7f else 0.55f, colors.onSurface.copy(alpha = 0.8f), 3.5.dp)
                }
                if (showSwitch && index == 0) {
                    PreviewSwitch()
                } else {
                    Box(
                        Modifier
                            .size(9.dp, 3.dp)
                            .background(colors.onSurfaceVariantActions.copy(alpha = 0.4f), CircleShape),
                    )
                }
            }
        }
    }
}

@Composable
private fun PreviewSwitch() {
    val colors = MiuixTheme.colorScheme
    Box(
        modifier = Modifier.size(15.dp, 9.dp).background(colors.primary, CircleShape).padding(1.5.dp),
        contentAlignment = Alignment.CenterEnd,
    ) {
        Box(Modifier.size(6.dp).background(colors.onPrimary, CircleShape))
    }
}

@Composable
private fun RowScope.PreviewRail(glass: Boolean) {
    val modifier =
        if (glass) {
            Modifier
                .align(Alignment.CenterVertically)
                .padding(start = 6.dp, end = 2.dp)
                .previewGlass(MiuixTheme.colorScheme.surface)
        } else {
            Modifier.fillMaxHeight().padding(start = 4.dp)
        }
    Column(
        modifier = modifier.padding(horizontal = 5.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp, Alignment.CenterVertically),
    ) {
        repeat(NavigationItemCount) { PreviewNavigationItem(selected = it == 0, glass = glass) }
    }
    if (!glass) PreviewVerticalDivider()
}

@Composable
private fun PreviewVerticalDivider() {
    Box(Modifier.width(0.5.dp).fillMaxHeight().background(MiuixTheme.colorScheme.dividerLine))
}

@Composable
private fun BoxScope.PreviewBottomBar(
    glass: Boolean,
    blur: Boolean,
) {
    val colors = MiuixTheme.colorScheme
    Column(
        modifier =
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(colors.surface.copy(alpha = if (blur) 0.8f else 1f)),
    ) {
        Box(Modifier.fillMaxWidth().height(0.5.dp).background(colors.dividerLine))
        Row(
            modifier = Modifier.fillMaxWidth().height(23.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(NavigationItemCount) { PreviewNavigationItem(selected = it == 0, glass = glass) }
        }
    }
}

@Composable
private fun BoxScope.PreviewFloatingBar(
    glass: Boolean,
    blur: Boolean,
) {
    val colors = MiuixTheme.colorScheme
    val surface =
        when {
            glass -> Modifier.previewGlass(colors.primary)
            blur -> Modifier.background(colors.surfaceContainer.copy(alpha = 0.8f), CircleShape)
            else -> Modifier.shadow(4.dp, CircleShape).background(colors.surfaceContainer, CircleShape)
        }
    Row(
        modifier =
            Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp)
                .then(surface)
                .padding(horizontal = 11.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(13.dp),
    ) {
        repeat(NavigationItemCount) { PreviewNavigationItem(selected = it == 0, glass = glass) }
    }
}

@Composable
private fun PreviewNavigationItem(
    selected: Boolean,
    glass: Boolean,
) {
    val colors = MiuixTheme.colorScheme
    val color =
        when {
            !selected -> colors.onSurfaceVariantActions.copy(alpha = 0.45f)
            glass -> colors.primary
            else -> colors.onSurface
        }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Box(Modifier.size(7.dp).squircleClip(2.5.dp).background(color))
        Box(Modifier.size(9.dp, 2.dp).background(color, CircleShape))
    }
}

@Composable
private fun PreviewGlassButton(modifier: Modifier) {
    val colors = MiuixTheme.colorScheme
    Box(
        modifier = modifier.size(16.dp).previewGlass(colors.surface),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(6.dp, 1.5.dp).background(colors.onSurface, CircleShape))
    }
}

/** 预览尺寸下的玻璃表面：不采样背景，把 [behind] 混进底色并叠加高光描边。 */
@Composable
private fun Modifier.previewGlass(behind: Color): Modifier {
    val highlight = if (LocalMeowDarkTheme.current) 0.45f to 0.1f else 1f to 0.5f
    val shadowColor = Color.Black.copy(alpha = 0.6f)
    return shadow(5.dp, CircleShape, ambientColor = shadowColor, spotColor = shadowColor)
        .background(
            MiuixTheme.colorScheme.surfaceContainer
                .copy(alpha = 0.78f)
                .compositeOver(behind),
            CircleShape,
        ).border(
            width = 0.75.dp,
            brush =
                Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = highlight.first), Color.White.copy(alpha = highlight.second)),
                ),
            shape = CircleShape,
        )
}

@Composable
private fun PreviewLine(
    fraction: Float,
    color: Color,
    height: Dp,
) {
    Box(Modifier.fillMaxWidth(fraction).height(height).background(color, CircleShape))
}
