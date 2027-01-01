package io.github.lingqiqi5211.meowui.component

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.theme.MeowTheme

enum class MeowCompactPane {
    List,
    Detail,
}

object MeowWindowWidth {
    val Medium = 600.dp
    val Expanded = 840.dp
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
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val availableWidth = maxWidth
        if (availableWidth >= expandedBreakpoint && maxHeight >= expandedMinHeight) {
            val paneWidth =
                animateDpAsState(
                    targetValue =
                        listPaneWidth.coerceAtMost(
                            (availableWidth - detailPaneMinWidth).coerceAtLeast(0.dp),
                        ),
                    label = "meowListPaneWidth",
                )
            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier =
                        Modifier
                            .animatedWidth(paneWidth)
                            .fillMaxHeight()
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
                            .clipToBounds(),
                ) {
                    detailPane()
                }
            }
        } else if (compactContent != null) {
            compactContent(availableWidth)
        } else {
            when (compactPane) {
                MeowCompactPane.List -> listPane()
                MeowCompactPane.Detail -> detailPane()
            }
        }
    }
}

@Composable
private fun PaneDivider() {
    Box(
        modifier =
            Modifier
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
