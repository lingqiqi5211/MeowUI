package io.github.lingqiqi5211.meowui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.platform.rememberMeowWindowSizeDp
import io.github.lingqiqi5211.meowui.spi.InternalMeowUiApi
import io.github.lingqiqi5211.meowui.spi.LocalMeowThemeSuite
import io.github.lingqiqi5211.meowui.spi.MeowAppearancePreviewState
import io.github.lingqiqi5211.meowui.theme.MeowAppearance
import kotlin.math.max
import kotlin.math.min

/**
 * 随主题实时变化的设备预览。
 *
 * 画面由当前主题套件绘制，设备形态取自当前窗口：手机、展开的折叠屏与平板各有对应布局。
 */
@Composable
fun MeowAppearancePreview(
    appearance: MeowAppearance,
    modifier: Modifier = Modifier,
    sideNavigationRail: Boolean = true,
) {
    val windowSize = rememberMeowWindowSizeDp()
    val state =
        appearancePreviewState(
            widthDp = windowSize.width.value,
            heightDp = windowSize.height.value,
            sideNavigationRail = sideNavigationRail,
            floatingBar = appearance.floatingNavigationBarEnabled,
            blur = appearance.blurEnabled,
        )
    LocalMeowThemeSuite.current.appearancePage.Preview(
        state = state,
        // 预览仅供观看，不应成为读屏焦点。
        modifier = modifier.fillMaxWidth().clearAndSetSemantics {},
    )
}

internal fun appearancePreviewState(
    widthDp: Float,
    heightDp: Float,
    sideNavigationRail: Boolean,
    floatingBar: Boolean,
    blur: Boolean,
): MeowAppearancePreviewState {
    val shortest = min(widthDp, heightDp)
    val longest = max(widthDp, heightDp)
    val foldable = shortest >= 600f && longest / shortest < 1.25f
    val expanded =
        widthDp >= MeowWindowWidth.Expanded.value &&
            heightDp >= MeowWindowHeight.Medium.value
    return MeowAppearancePreviewState(
        aspectRatio = if (heightDp > 0f) widthDp / heightDp else MinPreviewAspectRatio,
        sideRail = sideNavigationRail && !floatingBar && widthDp >= MeowWindowWidth.Medium.value,
        twoPane = expanded || foldable,
        foldable = foldable,
        floatingBar = floatingBar,
        blur = blur,
    )
}

/** 预览的机身：负责尺寸、边框与折痕，屏幕内容由各主题绘制。 */
@Composable
@InternalMeowUiApi
fun MeowPreviewDevice(
    state: MeowAppearancePreviewState,
    cornerRadius: Dp,
    screenColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val aspectRatio = state.aspectRatio.coerceIn(MinPreviewAspectRatio, MaxPreviewAspectRatio)
    val targetHeight =
        when {
            state.foldable -> FoldableHeight
            aspectRatio >= LandscapePhoneAspectRatio -> LandscapePhoneHeight
            aspectRatio > 1f -> TabletHeight
            else -> PortraitHeight
        }
    val desiredWidth = targetHeight * aspectRatio
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Box(
            modifier =
                Modifier
                    .widthIn(max = desiredWidth)
                    .fillMaxWidth()
                    .aspectRatio(aspectRatio)
                    .background(
                        color = if (screenColor.luminance() < 0.5f) DarkBezel else LightBezel,
                        shape = RoundedCornerShape(cornerRadius),
                    ).padding(BezelWidth)
                    .clip(RoundedCornerShape(cornerRadius - BezelWidth))
                    .background(screenColor),
        ) {
            content()
            if (state.foldable) {
                Box(
                    modifier =
                        Modifier
                            .align(Alignment.Center)
                            .width(CreaseWidth)
                            .fillMaxHeight()
                            .background(CreaseBrush),
                )
            }
        }
    }
}

private const val MinPreviewAspectRatio = 0.46f
private const val MaxPreviewAspectRatio = 2.1f
private const val LandscapePhoneAspectRatio = 1.8f
private val PortraitHeight = 224.dp
private val FoldableHeight = 204.dp
private val TabletHeight = 184.dp
private val LandscapePhoneHeight = 140.dp
private val BezelWidth = 3.dp
private val CreaseWidth = 7.dp
private val LightBezel = Color(0xFF26252A)
private val DarkBezel = Color(0xFF5C5B63)
private val CreaseBrush =
    Brush.horizontalGradient(
        listOf(Color.Transparent, Color.Black.copy(alpha = 0.16f), Color.Transparent),
    )
