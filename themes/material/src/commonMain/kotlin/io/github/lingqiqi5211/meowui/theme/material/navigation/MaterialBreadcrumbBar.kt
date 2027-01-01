package io.github.lingqiqi5211.meowui.theme.material

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.component.MeowBreadcrumbBarDefaults
import io.github.lingqiqi5211.meowui.component.MeowBreadcrumbItem
import androidx.compose.material3.Icon as MaterialIcon
import androidx.compose.material3.Text as MaterialText

@Composable
internal fun MaterialBreadcrumbBar(
    items: List<MeowBreadcrumbItem>,
    onItemClick: (Int) -> Unit,
    scrollState: ScrollState,
    modifier: Modifier,
    highlightIndex: Int,
    enabled: Boolean,
    itemMaxWidth: Dp,
    contentPadding: PaddingValues,
) {
    val hasHighlight = highlightIndex >= 0
    val direction = LocalLayoutDirection.current
    val contentCoordinates =
        remember {
            object {
                var value: LayoutCoordinates? = null
            }
        }
    var highlightStart by remember { mutableFloatStateOf(0f) }
    var highlightWidth by remember { mutableFloatStateOf(0f) }
    val viewport = scrollState.viewportSize
    val maxScroll = scrollState.maxValue
    LaunchedEffect(highlightIndex, highlightStart, highlightWidth, viewport, maxScroll, direction) {
        if (!hasHighlight || highlightWidth <= 0f || viewport <= 0) return@LaunchedEffect
        val target = (highlightStart - (viewport - highlightWidth) / 2f).coerceIn(0f, maxScroll.toFloat())
        scrollState.animateScrollTo(target.toInt())
    }

    Row(
        modifier =
            modifier
                .horizontalScroll(scrollState)
                .animateContentSize(tween(LevelChangeMillis, easing = LevelChangeEasing))
                .onPlaced { contentCoordinates.value = it }
                .padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEachIndexed { index, item ->
            key(item.path, index) {
                if (index > 0) {
                    MaterialIcon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        modifier = Modifier.padding(horizontal = 2.dp),
                        tint =
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                alpha = if (enabled) 1f else DisabledAlpha,
                            ),
                    )
                }
                val highlighted = hasHighlight && index == highlightIndex
                val appearance = remember { MutableTransitionState(false) }
                appearance.targetState = true
                AnimatedVisibility(
                    visibleState = appearance,
                    enter =
                        fadeIn(tween(LevelChangeMillis, easing = LevelChangeEasing)) +
                            expandHorizontally(
                                animationSpec = tween(LevelChangeMillis, easing = LevelChangeEasing),
                                expandFrom = Alignment.Start,
                            ),
                    exit = ExitTransition.None,
                ) {
                    MaterialBreadcrumbSegment(
                        text = item.text ?: item.path,
                        highlighted = highlighted,
                        enabled = enabled,
                        itemMaxWidth = itemMaxWidth,
                        onPositioned =
                            if (highlighted) {
                                { coordinates ->
                                    contentCoordinates.value?.let { row ->
                                        val x = row.localPositionOf(coordinates, Offset.Zero).x
                                        val width = coordinates.size.width.toFloat()
                                        highlightStart =
                                            if (direction == LayoutDirection.Rtl) {
                                                row.size.width - x - width
                                            } else {
                                                x
                                            }
                                        highlightWidth = width
                                    }
                                }
                            } else {
                                null
                            },
                        onClick = { onItemClick(index) },
                    )
                }
            }
        }
    }
}

@Composable
private fun MaterialBreadcrumbSegment(
    text: String,
    highlighted: Boolean,
    enabled: Boolean,
    itemMaxWidth: Dp,
    onPositioned: ((LayoutCoordinates) -> Unit)?,
    onClick: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val background =
        when {
            !enabled -> colorScheme.surfaceContainerHighest.copy(alpha = DisabledAlpha)
            highlighted -> colorScheme.secondaryContainer
            else -> colorScheme.surfaceContainerHighest
        }
    val content =
        when {
            !enabled -> colorScheme.onSurfaceVariant.copy(alpha = DisabledAlpha)
            highlighted -> colorScheme.onSecondaryContainer
            else -> colorScheme.onSurfaceVariant
        }
    MaterialText(
        text = text,
        modifier =
            Modifier
                .then(
                    if (onPositioned == null) {
                        Modifier
                    } else {
                        Modifier.onGloballyPositioned(onPositioned)
                    },
                ).clip(CircleShape)
                .background(background)
                .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
                .defaultMinSize(minHeight = MeowBreadcrumbBarDefaults.ItemHeight)
                .widthIn(max = itemMaxWidth)
                .padding(MeowBreadcrumbBarDefaults.ItemPadding),
        color = content,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = if (highlighted) FontWeight.Medium else FontWeight.Normal,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

private const val DisabledAlpha = 0.38f
private const val LevelChangeMillis = 200
private val LevelChangeEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
