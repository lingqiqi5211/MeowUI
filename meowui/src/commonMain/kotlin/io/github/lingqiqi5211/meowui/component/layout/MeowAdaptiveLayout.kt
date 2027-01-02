package io.github.lingqiqi5211.meowui.component

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.spi.LocalMeowScaffoldContentPadding
import io.github.lingqiqi5211.meowui.theme.MeowTheme

enum class MeowCompactPane {
    List,
    Detail,
}

object MeowWindowWidth {
    val Medium = 600.dp
    val Expanded = 840.dp
    val Large = 1200.dp
}

object MeowWindowHeight {
    val Medium = 480.dp
}

@Composable
fun MeowAdaptiveLayout(
    compactPane: MeowCompactPane,
    listPane: @Composable () -> Unit,
    detailPane: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    expandedBreakpoint: Dp = MeowWindowWidth.Expanded,
    expandedMinHeight: Dp = MeowWindowHeight.Medium,
    listPaneWidth: Dp = 360.dp,
    detailPaneMinWidth: Dp = 360.dp,
    compactContent: (@Composable (Dp) -> Unit)? = null,
) {
    val latestListPane by rememberUpdatedState(listPane)
    val latestDetailPane by rememberUpdatedState(detailPane)
    val stableListPane: @Composable () -> Unit = remember { { latestListPane() } }
    val stableDetailPane: @Composable () -> Unit = remember { { latestDetailPane() } }

    // 避免使用 BoxWithConstraints（SubcomposeLayout），否则放进 MeowTheme 的 movableContentOf
    // 并在跨主题切换时迁移子树会导致 Compose 1.13 子树测量失灵。等待 onSizeChanged 拿到实际容器尺寸
    // 后再组合单/双栏分支，避免在宽屏侧栏旁等窄容器里首帧按整窗宽度先画双栏再跳单栏。
    val density = LocalDensity.current
    var measuredSize by remember { mutableStateOf<IntSize?>(null) }

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .onSizeChanged { size ->
                    if (measuredSize != size) {
                        measuredSize = size
                    }
                },
    ) {
        val resolvedSize = measuredSize ?: return@Box
        val availableWidth = with(density) { resolvedSize.width.toDp() }
        val availableHeight = with(density) { resolvedSize.height.toDp() }
        val isDualPane = availableWidth >= expandedBreakpoint && availableHeight >= expandedMinHeight

        if (isDualPane) {
            val targetListWidth =
                listPaneWidth.coerceAtMost(
                    (availableWidth - detailPaneMinWidth).coerceAtLeast(0.dp),
                )
            DualPaneRow(
                targetListWidth = targetListWidth,
                listPane = stableListPane,
                detailPane = stableDetailPane,
            )
        } else if (compactContent != null) {
            compactContent(availableWidth)
        } else {
            when (compactPane) {
                MeowCompactPane.List -> stableListPane()
                MeowCompactPane.Detail -> stableDetailPane()
            }
        }
    }
}

@Composable
private fun DualPaneRow(
    targetListWidth: Dp,
    listPane: @Composable () -> Unit,
    detailPane: @Composable () -> Unit,
) {
    val paneWidth = animateDpAsState(targetValue = targetListWidth, label = "meowListPaneWidth")
    Row(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier =
                Modifier
                    .animatedWidth(paneWidth)
                    .fillMaxHeight()
                    .consumeWindowInsets(
                        WindowInsets.safeDrawing.only(WindowInsetsSides.End),
                    )
                    .clipToBounds(),
        ) {
            listPane()
        }
        PaneDivider()
        Box(
            modifier =
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .consumeWindowInsets(
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Start),
                    )
                    .clipToBounds(),
        ) {
            detailPane()
        }
    }
}

@Composable
private fun PaneDivider() {
    val topInset = LocalMeowScaffoldContentPadding.current.calculateTopPadding()
    Box(
        modifier =
            Modifier
                .padding(top = topInset)
                .width(1.dp)
                .fillMaxHeight()
                .background(MeowTheme.colors.divider),
    )
}

internal fun Modifier.animatedWidth(width: State<Dp>): Modifier =
    layout { measurable, constraints ->
        val target = width.value.roundToPx().coerceIn(constraints.minWidth, constraints.maxWidth)
        val placeable = measurable.measure(constraints.copy(minWidth = target, maxWidth = target))
        layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    }
