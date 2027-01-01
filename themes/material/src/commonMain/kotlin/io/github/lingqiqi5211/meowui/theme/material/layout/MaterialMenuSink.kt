package io.github.lingqiqi5211.meowui.theme.material

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MenuDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import io.github.lingqiqi5211.meowui.component.MeowMenuItem
import kotlin.math.roundToInt
import androidx.compose.material3.DropdownMenuGroup as MaterialDropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem as MaterialDropdownMenuItem
import androidx.compose.material3.Icon as MaterialIcon
import androidx.compose.material3.Text as MaterialText

/**
 * 下沉堆叠级联菜单：一级原地下沉压暗，二级从父项所在行的矩形裁剪展开覆盖于同层卡片之上。
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun MaterialMenuSinkContent(
    groups: List<List<MeowMenuItem>>,
    submenuKey: String?,
    collapseOnSelection: Boolean,
    onSubmenuKeyChange: (String?) -> Unit,
    onCollapsePopup: () -> Unit,
) {
    var displayedKey by remember { mutableStateOf<String?>(null) }
    if (submenuKey != null && submenuKey != displayedKey) displayedKey = submenuKey
    val expanded = submenuKey != null
    val expandFraction by animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec =
            spring(
                dampingRatio = SinkSpringDamping,
                stiffness = if (expanded) SinkExpandStiffness else SinkCollapseStiffness,
                visibilityThreshold = SinkSpringThreshold,
            ),
        label = "MeowTopBarMenuSink",
    )
    val arrowFraction by animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec =
            spring(
                dampingRatio = SinkSpringDamping,
                stiffness = if (expanded) SinkArrowExpandStiffness else SinkArrowCollapseStiffness,
                visibilityThreshold = SinkSpringThreshold,
            ),
        label = "MeowTopBarMenuSinkArrow",
    )
    if (expandFraction == 0f && !expanded && displayedKey != null) displayedKey = null

    val anchors = remember { mutableStateMapOf<String, SinkAnchor>() }
    var primaryTop by remember { mutableIntStateOf(0) }
    var headerOffset by remember { mutableIntStateOf(0) }
    val parent = submenuParent(groups, displayedKey)
    val anchor = displayedKey?.let { anchors[it] }
    val firstNonEmptyGroup = remember(groups) { groups.indexOfFirst { it.isNotEmpty() } }
    val anchorIsPopupFirst = displayedKey != null && displayedKey == "$firstNonEmptyGroup:0"
    val sinkFraction = if (anchorIsPopupFirst) 0f else expandFraction
    val anchorTop = anchor?.top ?: 0
    val anchorHeight = anchor?.height ?: 0
    val cornerPx = with(LocalDensity.current) { SinkCornerRadius.toPx() }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    Layout(
        content = {
            Box {
                MaterialMenuGroups(
                    groups = groups,
                    collapseOnSelection = collapseOnSelection,
                    onOpenSubmenu = { groupIndex, itemIndex ->
                        val key = "$groupIndex:$itemIndex"
                        onSubmenuKeyChange(if (key == submenuKey) null else key)
                    },
                    onCollapsePopup = onCollapsePopup,
                    modifier =
                        Modifier
                            .onGloballyPositioned { primaryTop = it.positionInWindow().y.roundToInt() }
                            .graphicsLayer {
                                transformOrigin = TransformOrigin(if (rtl) 0f else 1f, 0f)
                                val sink = 1f - (1f - SinkShrunkScale) * sinkFraction
                                scaleX = sink
                                scaleY = sink
                            }.drawWithContent {
                                drawContent()
                                drawRect(
                                    color = Color.Black,
                                    alpha = SinkDarkenAmount * sinkFraction,
                                    blendMode = BlendMode.SrcAtop,
                                )
                            },
                    itemArrowRotation = { groupIndex, itemIndex ->
                        if ("$groupIndex:$itemIndex" == displayedKey) {
                            -SinkArrowDegrees * arrowFraction
                        } else {
                            0f
                        }
                    },
                    itemModifier = { groupIndex, itemIndex ->
                        val key = "$groupIndex:$itemIndex"
                        Modifier.onGloballyPositioned { coordinates ->
                            val measuredAnchor =
                                SinkAnchor(
                                    top = coordinates.positionInWindow().y.roundToInt() - primaryTop,
                                    height = coordinates.size.height,
                                    index = itemIndex,
                                    count = groups[groupIndex].size,
                                )
                            if (anchors[key] != measuredAnchor) anchors[key] = measuredAnchor
                        }
                    },
                )
                if (expandFraction > 0f) {
                    Box(
                        modifier =
                            Modifier
                                .matchParentSize()
                                .clickable(
                                    interactionSource = null,
                                    indication = null,
                                    onClick = { onSubmenuKeyChange(null) },
                                ),
                    )
                }
            }
            if (parent != null && anchor != null) {
                Box(
                    modifier =
                        Modifier
                            .graphicsLayer {
                                alpha = (expandFraction / SinkFadeOutHead).coerceAtMost(1f)
                            }.drawWithCache {
                                val path = Path()
                                onDrawWithContent {
                                    val fraction = expandFraction
                                    val top = lerp(headerOffset.toFloat(), 0f, fraction)
                                    val bottom =
                                        lerp(
                                            (headerOffset + anchorHeight).toFloat(),
                                            size.height,
                                            fraction,
                                        )
                                    val radius = CornerRadius(cornerPx * fraction, cornerPx * fraction)
                                    path.rewind()
                                    path.addRoundRect(
                                        RoundRect(
                                            left = 0f,
                                            top = top,
                                            right = size.width,
                                            bottom = bottom,
                                            topLeftCornerRadius = radius,
                                            topRightCornerRadius = radius,
                                            bottomRightCornerRadius = radius,
                                            bottomLeftCornerRadius = radius,
                                        ),
                                    )
                                    clipPath(path) { this@onDrawWithContent.drawContent() }
                                }
                            },
                ) {
                    MaterialDropdownMenuGroup(shapes = MenuDefaults.groupShapes()) {
                        val count = parent.children.size + 1
                        MaterialDropdownMenuItem(
                            onClick = { onSubmenuKeyChange(null) },
                            text = {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    MaterialText(
                                        text = parent.text,
                                        modifier = Modifier.weight(1f, fill = false),
                                    )
                                    MaterialIcon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = null,
                                        modifier =
                                            Modifier
                                                .padding(start = 12.dp)
                                                .graphicsLayer {
                                                    rotationZ = -SinkArrowDegrees * arrowFraction
                                                },
                                    )
                                }
                            },
                            modifier =
                                Modifier.onGloballyPositioned { coordinates ->
                                    headerOffset = coordinates.positionInParent().y.roundToInt()
                                },
                            shape =
                                MenuDefaults
                                    .itemShape(
                                        index = anchor.index,
                                        count = anchor.count,
                                    ).shape,
                        )
                        parent.children.forEachIndexed { index, child ->
                            Spacer(Modifier.height(ListItemDefaults.SegmentedGap))
                            MaterialTopBarMenuItem(
                                item = child,
                                shapes = MenuDefaults.itemShape(index = index + 1, count = count),
                                onOpenSubmenu = {},
                                onPicked = {
                                    if (collapseOnSelection) onCollapsePopup()
                                    child.onClick()
                                },
                            )
                        }
                    }
                }
            }
        },
    ) { measurables, constraints ->
        val primary = measurables[0].measure(constraints)
        val secondary =
            measurables.getOrNull(1)?.measure(
                constraints.copy(
                    minWidth = primary.width,
                    maxWidth = primary.width,
                    minHeight =
                        if (anchorIsPopupFirst) {
                            primary.height.coerceAtMost(constraints.maxHeight)
                        } else {
                            constraints.minHeight
                        },
                ),
            )
        val secondaryY = (anchorTop - headerOffset).coerceAtLeast(0)
        val secondaryBottom = if (secondary == null) 0 else secondaryY + secondary.height
        layout(primary.width, maxOf(primary.height, secondaryBottom)) {
            primary.place(0, 0)
            secondary?.place(0, secondaryY)
        }
    }
}

private data class SinkAnchor(
    val top: Int,
    val height: Int,
    val index: Int,
    val count: Int,
)

private const val SinkShrunkScale = 0.95f
private const val SinkDarkenAmount = 0.14f
private const val SinkArrowDegrees = 90f
private const val SinkSpringDamping = 0.99f
private const val SinkExpandStiffness = 195f
private const val SinkCollapseStiffness = 987f
private const val SinkArrowExpandStiffness = 987f
private const val SinkArrowCollapseStiffness = 439f
private const val SinkSpringThreshold = 0.001f
private const val SinkFadeOutHead = 0.25f
private val SinkCornerRadius = 16.dp
