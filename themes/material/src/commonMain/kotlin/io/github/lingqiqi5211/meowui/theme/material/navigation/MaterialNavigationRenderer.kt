package io.github.lingqiqi5211.meowui.theme.material

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuOpen
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ShortNavigationBarDefaults
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.material3.WideNavigationRail
import androidx.compose.material3.WideNavigationRailDefaults
import androidx.compose.material3.WideNavigationRailItem
import androidx.compose.material3.WideNavigationRailValue
import androidx.compose.material3.rememberWideNavigationRailState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.component.MeowBreadcrumbItem
import io.github.lingqiqi5211.meowui.component.MeowNavigationItem
import io.github.lingqiqi5211.meowui.component.MeowNavigationRailState
import io.github.lingqiqi5211.meowui.component.MeowTabRowStyle
import io.github.lingqiqi5211.meowui.component.breadcrumbEdgeFade
import io.github.lingqiqi5211.meowui.spi.MeowNavigationRenderer
import kotlinx.coroutines.launch
import androidx.compose.material3.Badge as MaterialBadge
import androidx.compose.material3.BadgedBox as MaterialBadgedBox
import androidx.compose.material3.Icon as MaterialIcon
import androidx.compose.material3.IconButton as MaterialIconButton
import androidx.compose.material3.ShortNavigationBar as MaterialShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem as MaterialShortNavigationBarItem
import androidx.compose.material3.Text as MaterialText
import androidx.compose.material3.ToggleButton as MaterialToggleButton

/**
 * Material 3 Expressive 导航套件渲染器（页面栈、连接按钮组 TabRow、ShortNavigationBar、WideNavigationRail 与胶囊面包屑）。
 */
internal object MaterialNavigationRenderer : MeowNavigationRenderer {
    override val collapsedRailWidth: Dp = 96.dp
    override val expandedRailWidth: Dp = 220.dp

    @Composable
    override fun <T : Any> NavHostDisplay(
        backStack: List<T>,
        modifier: Modifier,
        onBack: (() -> Unit)?,
        predictiveBackEnabled: Boolean,
        pageColor: Color,
        instantTransition: Boolean,
        content: @Composable (T) -> Unit,
    ) {
        MaterialNavHostDisplay(
            backStack = backStack,
            modifier = modifier,
            onBack = onBack,
            predictiveBackEnabled = predictiveBackEnabled,
            pageColor = pageColor,
            instantTransition = instantTransition,
            content = content,
        )
    }

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    @Composable
    override fun TabRow(
        tabs: List<String>,
        selectedIndex: Int,
        onTabSelected: (Int) -> Unit,
        modifier: Modifier,
        style: MeowTabRowStyle,
    ) {
        Row(
            modifier = modifier.selectableGroup(),
            horizontalArrangement =
                Arrangement.spacedBy(
                    ButtonGroupDefaults.ConnectedSpaceBetween,
                ),
        ) {
            tabs.forEachIndexed { index, title ->
                MaterialToggleButton(
                    checked = index == selectedIndex,
                    onCheckedChange = { checked ->
                        if (checked) onTabSelected(index)
                    },
                    modifier =
                        Modifier
                            .height(48.dp)
                            .weight(1f)
                            .semantics { role = Role.RadioButton },
                    shapes =
                        when {
                            tabs.size == 1 ->
                                ToggleButtonShapes(
                                    shape = ToggleButtonDefaults.shape,
                                    pressedShape = ToggleButtonDefaults.pressedShape,
                                    checkedShape = ToggleButtonDefaults.checkedShape,
                                )
                            index == 0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                            index == tabs.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                            else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                        },
                ) {
                    MaterialText(title)
                }
            }
        }
    }

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    @Composable
    override fun StandardNavigationBar(
        items: List<MeowNavigationItem>,
        selectedIndex: Int,
        onSelectItem: (Int) -> Unit,
        modifier: Modifier,
        containerColorOverride: Color?,
    ) {
        MaterialShortNavigationBar(
            modifier = modifier,
            containerColor = containerColorOverride ?: ShortNavigationBarDefaults.containerColor,
        ) {
            items.forEachIndexed { index, item ->
                val isSelected = index == selectedIndex
                MaterialShortNavigationBarItem(
                    selected = isSelected,
                    onClick = { onSelectItem(index) },
                    modifier = item.modifier,
                    enabled = item.enabled,
                    icon = { MaterialNavigationIcon(item.resolveIcon(isSelected).rememberPainter(), item.badge) },
                    label = { MaterialText(item.label) },
                )
            }
        }
    }

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    @Composable
    override fun NavigationRail(
        items: List<MeowNavigationItem>,
        selectedIndex: Int,
        onSelectItem: (Int) -> Unit,
        modifier: Modifier,
        state: MeowNavigationRailState?,
        expandContentDescription: String,
        collapseContentDescription: String,
        header: (@Composable ColumnScope.() -> Unit)?,
        secondaryItems: List<MeowNavigationItem>,
        selectedSecondaryIndex: Int,
        onSelectSecondaryItem: ((Int) -> Unit)?,
    ) {
        val expanded = state?.isExpanded == true
        val railState =
            rememberWideNavigationRailState(
                initialValue =
                    if (expanded) {
                        WideNavigationRailValue.Expanded
                    } else {
                        WideNavigationRailValue.Collapsed
                    },
            )
        val scope = rememberCoroutineScope()
        val showExpanded = railState.targetValue == WideNavigationRailValue.Expanded
        if (state != null) {
            LaunchedEffect(state, railState) {
                snapshotFlow { railState.targetValue == WideNavigationRailValue.Expanded }
                    .collect { state.syncExpanded(it) }
            }
            LaunchedEffect(state, railState) {
                snapshotFlow { state.isExpanded }.collect {
                    if (it) railState.expand() else railState.collapse()
                }
            }
        }
        val defaultRailColors = WideNavigationRailDefaults.colors()
        val railContainerColor = MaterialTheme.colorScheme.surfaceContainer
        val railColors =
            remember(defaultRailColors, railContainerColor) {
                defaultRailColors.copy(containerColor = railContainerColor)
            }
        WideNavigationRail(
            modifier = modifier,
            state = railState,
            colors = railColors,
            windowInsets = RailInsets(),
            contentPadding = PaddingValues(vertical = RailVerticalPadding),
            header =
                if (state != null || header != null) {
                    {
                        Column {
                            state?.let {
                                MaterialIconButton(
                                    onClick = { scope.launch { railState.toggle() } },
                                    modifier = Modifier.padding(start = RailHeaderStartPadding),
                                ) {
                                    MaterialIcon(
                                        imageVector =
                                            if (showExpanded) {
                                                Icons.AutoMirrored.Rounded.MenuOpen
                                            } else {
                                                Icons.Rounded.Menu
                                            },
                                        contentDescription =
                                            if (showExpanded) {
                                                collapseContentDescription
                                            } else {
                                                expandContentDescription
                                            },
                                    )
                                }
                            }
                            header?.invoke(this)
                        }
                    }
                } else {
                    null
                },
        ) {
            items.forEachIndexed { index, item ->
                val isSelected = index == selectedIndex
                WideNavigationRailItem(
                    railExpanded = showExpanded,
                    selected = isSelected,
                    onClick = { onSelectItem(index) },
                    icon = { MaterialNavigationIcon(item.resolveIcon(isSelected).rememberPainter(), item.badge) },
                    label = { MaterialText(item.label) },
                    modifier = item.modifier,
                    enabled = item.enabled,
                )
            }
            if (secondaryItems.isNotEmpty()) {
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                secondaryItems.forEachIndexed { index, item ->
                    val isSelected = index == selectedSecondaryIndex
                    WideNavigationRailItem(
                        railExpanded = showExpanded,
                        selected = isSelected,
                        onClick = { onSelectSecondaryItem?.invoke(index) },
                        icon = { MaterialNavigationIcon(item.resolveIcon(isSelected).rememberPainter(), item.badge) },
                        label = { MaterialText(item.label) },
                        modifier = item.modifier,
                        enabled = item.enabled,
                    )
                }
            }
        }
    }

    @Composable
    override fun BreadcrumbBar(
        items: List<MeowBreadcrumbItem>,
        onItemClick: (Int) -> Unit,
        modifier: Modifier,
        highlightIndex: Int,
        enabled: Boolean,
        itemMaxWidth: Dp,
        contentPadding: PaddingValues,
        edgeFadeWidth: Dp,
        edgeFadeInset: Dp,
    ) {
        val scrollState = rememberScrollState()
        MaterialBreadcrumbBar(
            items = items,
            onItemClick = onItemClick,
            scrollState = scrollState,
            modifier = modifier.breadcrumbEdgeFade(scrollState, edgeFadeWidth, edgeFadeInset),
            highlightIndex = highlightIndex,
            enabled = enabled,
            itemMaxWidth = itemMaxWidth,
            contentPadding = contentPadding,
        )
    }
}

@Composable
private fun MaterialNavigationIcon(
    icon: Painter,
    badge: String?,
) {
    // ShortNavigationBarItem 与 WideNavigationRailItem 始终显示 label 文本，图标不再重复声明同名 contentDescription。
    val content = @Composable {
        MaterialIcon(painter = icon, contentDescription = null)
    }
    if (badge.isNullOrEmpty()) {
        content()
        return
    }
    MaterialBadgedBox(badge = { MaterialBadge { MaterialText(badge) } }) { content() }
}

@Composable
private fun RailInsets(): WindowInsets =
    WindowInsets.systemBars
        .union(WindowInsets.displayCutout)
        .only(WindowInsetsSides.Start + WindowInsetsSides.Vertical)

private val RailVerticalPadding = 20.dp
private val RailHeaderStartPadding = 24.dp
