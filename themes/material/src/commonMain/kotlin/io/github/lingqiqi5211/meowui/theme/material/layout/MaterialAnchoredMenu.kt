package io.github.lingqiqi5211.meowui.theme.material

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.MenuItemShapes
import androidx.compose.material3.SelectableDropdownMenuItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.component.MeowMenuCascade
import io.github.lingqiqi5211.meowui.component.MeowMenuItem
import io.github.lingqiqi5211.meowui.component.rememberMeowHaptics
import io.github.lingqiqi5211.meowui.component.resolveCurrentOrNull
import androidx.compose.material3.DropdownMenuGroup as MaterialDropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem as MaterialDropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup as MaterialDropdownMenuPopup
import androidx.compose.material3.Icon as MaterialIcon
import androidx.compose.material3.Text as MaterialText

/**
 * Material 3 Expressive 菜单弹窗的共享外壳：收起时先播放内容层的缩放淡出动画再卸载弹窗。
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun MeowMaterialMenuPopup(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val exitState = remember { MutableTransitionState(false) }
    exitState.targetState = expanded
    val popupVisible = expanded || exitState.currentState || !exitState.isIdle
    MaterialDropdownMenuPopup(
        expanded = popupVisible,
        onDismissRequest = onDismissRequest,
    ) {
        AnimatedVisibility(
            visibleState = exitState,
            enter = EnterTransition.None,
            exit =
                fadeOut(tween(MenuDismissMillis)) +
                    scaleOut(targetScale = 0.92f, animationSpec = tween(MenuDismissMillis)),
        ) {
            Column { content() }
        }
    }
}

/**
 * Material 3 Expressive 锚定菜单主体：支持分组容器、分段形状以及 [MeowMenuCascade.Drill] 与 [MeowMenuCascade.Sink] 两种级联形态。
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun MaterialAnchoredMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    groups: List<List<MeowMenuItem>>,
    cascade: MeowMenuCascade,
    collapseOnSelection: Boolean,
) {
    var submenuKey by remember { mutableStateOf<String?>(null) }
    var wasExpanded by remember { mutableStateOf(expanded) }
    if (expanded != wasExpanded) {
        wasExpanded = expanded
        if (expanded) submenuKey = null
    }
    MeowMaterialMenuPopup(
        expanded = expanded,
        onDismissRequest = {
            if (cascade == MeowMenuCascade.Sink && submenuKey != null) {
                submenuKey = null
            } else {
                onDismissRequest()
            }
        },
    ) {
        when (cascade) {
            MeowMenuCascade.Drill -> {
                MaterialMenuDrillContent(
                    groups = groups,
                    submenuKey = submenuKey,
                    collapseOnSelection = collapseOnSelection,
                    onSubmenuKeyChange = { submenuKey = it },
                    onCollapsePopup = onDismissRequest,
                )
            }

            MeowMenuCascade.Sink -> {
                MaterialMenuSinkContent(
                    groups = groups,
                    submenuKey = submenuKey,
                    collapseOnSelection = collapseOnSelection,
                    onSubmenuKeyChange = { submenuKey = it },
                    onCollapsePopup = onDismissRequest,
                )
            }
        }
    }
}

internal fun submenuParent(
    groups: List<List<MeowMenuItem>>,
    key: String?,
): MeowMenuItem? {
    val indices =
        key?.split(':')?.mapNotNull(String::toIntOrNull)?.takeIf { it.size == 2 }
            ?: return null
    return groups.getOrNull(indices[0])?.getOrNull(indices[1])?.takeIf { it.children.isNotEmpty() }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun MaterialMenuGroups(
    groups: List<List<MeowMenuItem>>,
    collapseOnSelection: Boolean,
    onOpenSubmenu: (groupIndex: Int, itemIndex: Int) -> Unit,
    onCollapsePopup: () -> Unit,
    modifier: Modifier = Modifier,
    header: (@Composable (shape: Shape) -> Unit)? = null,
    itemModifier: (groupIndex: Int, itemIndex: Int) -> Modifier = { _, _ -> Modifier },
    itemArrowRotation: (groupIndex: Int, itemIndex: Int) -> Float = { _, _ -> 0f },
) {
    Column(modifier = modifier) {
        groups.forEachIndexed { groupIndex, groupItems ->
            if (groupIndex > 0) {
                Spacer(Modifier.height(MenuDefaults.GroupSpacing))
            }
            MaterialDropdownMenuGroup(shapes = MenuDefaults.groupShapes()) {
                val headerCount = if (groupIndex == 0 && header != null) 1 else 0
                val count = groupItems.size + headerCount
                if (headerCount == 1 && header != null) {
                    header(MenuDefaults.itemShape(index = 0, count = count).shape)
                }
                groupItems.forEachIndexed { index, item ->
                    if (index + headerCount > 0) {
                        Spacer(Modifier.height(ListItemDefaults.SegmentedGap))
                    }
                    MaterialTopBarMenuItem(
                        item = item,
                        shapes =
                            MenuDefaults.itemShape(
                                index = index + headerCount,
                                count = count,
                            ),
                        modifier = itemModifier(groupIndex, index),
                        arrowRotation = { itemArrowRotation(groupIndex, index) },
                        onOpenSubmenu = { onOpenSubmenu(groupIndex, index) },
                        onPicked = {
                            if (collapseOnSelection) onCollapsePopup()
                            item.onClick()
                        },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MaterialMenuDrillContent(
    groups: List<List<MeowMenuItem>>,
    submenuKey: String?,
    collapseOnSelection: Boolean,
    onSubmenuKeyChange: (String?) -> Unit,
    onCollapsePopup: () -> Unit,
) {
    val density = LocalDensity.current
    var menuWidthPx by remember { mutableStateOf(0) }
    AnimatedContent(
        targetState = submenuKey,
        transitionSpec = {
            val forward = targetState != null
            val slide = if (forward) 1 else -1
            (
                slideInHorizontally { it / 4 * slide } + fadeIn(tween(MenuDrillFadeMillis))
            ) togetherWith (
                slideOutHorizontally { -it / 4 * slide } + fadeOut(tween(MenuDrillFadeMillis))
            ) using SizeTransform(clip = false)
        },
        label = "MeowTopBarMenuDrill",
    ) { drillKey ->
        val parent = submenuParent(groups, drillKey)
        MaterialMenuGroups(
            groups = parent?.let { listOf(it.children) } ?: groups,
            collapseOnSelection = collapseOnSelection,
            onOpenSubmenu = { groupIndex, itemIndex ->
                if (parent == null) onSubmenuKeyChange("$groupIndex:$itemIndex")
            },
            onCollapsePopup = onCollapsePopup,
            modifier =
                if (menuWidthPx > 0) {
                    Modifier.width(with(density) { menuWidthPx.toDp() })
                } else {
                    Modifier.onSizeChanged { size ->
                        if (drillKey == null) menuWidthPx = size.width
                    }
                },
            header =
                parent?.let { item ->
                    { shape ->
                        MaterialDropdownMenuItem(
                            onClick = { onSubmenuKeyChange(null) },
                            text = { MaterialText(item.text) },
                            shape = shape,
                            leadingIcon = {
                                MaterialIcon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                    contentDescription = null,
                                )
                            },
                        )
                    }
                },
        )
    }
}

private val CheckMarkAnimationSpec = tween<Float>(durationMillis = 150, easing = EaseOutCubic)
private const val CheckMarkScaleFrom = 0.7f

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun MaterialTopBarMenuItem(
    item: MeowMenuItem,
    shapes: MenuItemShapes,
    onOpenSubmenu: () -> Unit,
    onPicked: () -> Unit,
    modifier: Modifier = Modifier,
    arrowRotation: () -> Float = { 0f },
) {
    val haptics = rememberMeowHaptics()
    SelectableDropdownMenuItem(
        selected = item.selected == true,
        modifier = modifier,
        onClick = {
            if (item.children.isNotEmpty()) {
                onOpenSubmenu()
            } else {
                haptics.picked()
                onPicked()
            }
        },
        text = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f, fill = false)) {
                    MaterialText(item.text)
                    item.summary?.takeIf(String::isNotBlank)?.let { summary ->
                        MaterialText(
                            text = summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                when {
                    item.children.isNotEmpty() -> {
                        MaterialIcon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            modifier =
                                Modifier
                                    .padding(start = 12.dp)
                                    .graphicsLayer { rotationZ = arrowRotation() },
                        )
                    }

                    item.selected != null -> {
                        val selectedProgress by animateFloatAsState(
                            targetValue = if (item.selected == true) 1f else 0f,
                            animationSpec = CheckMarkAnimationSpec,
                            label = "menuItemCheck",
                        )
                        MaterialIcon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier =
                                Modifier
                                    .padding(start = 12.dp)
                                    .graphicsLayer {
                                        alpha = selectedProgress
                                        val scale =
                                            CheckMarkScaleFrom +
                                                (1f - CheckMarkScaleFrom) * selectedProgress
                                        scaleX = scale
                                        scaleY = scale
                                    },
                        )
                    }
                }
            }
        },
        shapes = shapes,
        enabled = item.enabled,
        leadingIcon =
            item.icon?.resolveCurrentOrNull()?.let { source ->
                {
                    MaterialIcon(
                        painter = source.rememberPainter(),
                        contentDescription = null,
                    )
                }
            },
    )
}

private const val MenuDrillFadeMillis = 120
private const val MenuDismissMillis = 220
