package io.github.lingqiqi5211.meowui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.spi.InternalMeowUiApi
import io.github.lingqiqi5211.meowui.spi.LocalMeowBottomBarInset
import io.github.lingqiqi5211.meowui.spi.LocalMeowConfig
import io.github.lingqiqi5211.meowui.spi.LocalMeowMiuixGlassActive
import io.github.lingqiqi5211.meowui.spi.LocalMeowScaffoldEffect
import io.github.lingqiqi5211.meowui.spi.LocalMeowThemeSuite
import io.github.lingqiqi5211.meowui.theme.MeowTheme

enum class MeowTabRowStyle {
    Standard,
    Contour,
}

enum class MeowNavigationBarStyle {
    Standard,
    Floating,
}

/**
 * 底部导航栏与侧边导航栏的单个导航项。
 *
 * - [icon] 接受跨风格 [MeowIconSpec]（只填一侧时自动在两套主题共用）；也可用接收 [ImageVector] 的次构造。
 * - [selectedIcon] 可选，提供选中态图标（如 MD3E 实心图标或 Miuix 加粗/实心符号）；
 *   若当前风格在 [selectedIcon] 中未填，选中态自动沿用同风格的 [icon]，不会跨风格串图。
 * - Miuix Glass 限制（受上游 `GlassNavigationItem` 契约约束）：
 *   [enabled] 为 `false` 时点击仍会被拦截不触发切页，但 Glass 外观与无障碍状态不区分禁用态；
 *   [modifier] 在 Miuix Glass 导航栏与侧栏中不生效；
 *   Glass 底栏的 [selectedIcon] 与 [icon] 不同时，切换选中项会重建对应条目，键盘焦点与颜色过渡不会延续。
 */
@Immutable
data class MeowNavigationItem(
    val label: String,
    val icon: MeowIconSpec,
    val selectedIcon: MeowIconSpec? = null,
    val badge: String? = null,
    val enabled: Boolean = true,
    val modifier: Modifier = Modifier,
    /** 顶栏显示的页面标题；为 null 时沿用 [label]。由 [MeowNavigationScaffold] 读取。 */
    val pageTitle: String? = null,
) {
    constructor(
        label: String,
        icon: ImageVector,
        badge: String? = null,
        enabled: Boolean = true,
        modifier: Modifier = Modifier,
        pageTitle: String? = null,
    ) : this(
        label = label,
        icon = MeowIconSpec.same(icon),
        selectedIcon = null,
        badge = badge,
        enabled = enabled,
        modifier = modifier,
        pageTitle = pageTitle,
    )

    /** 按当前主题与选中态解析应渲染的图标源。 */
    @Composable
    @ReadOnlyComposable
    fun resolveIcon(selected: Boolean): MeowIconSource {
        val style = MeowTheme.style
        val isGlass = LocalMeowMiuixGlassActive.current
        return if (selected) {
            selectedIcon?.resolveOrNull(style, isGlass) ?: icon.resolveRequired(style, isGlass)
        } else {
            icon.resolveRequired(style, isGlass)
        }
    }
}

@InternalMeowUiApi
val MeowFloatingNavigationBarOuterPadding: Dp = 12.dp

@Composable
fun MeowTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    style: MeowTabRowStyle = MeowTabRowStyle.Standard,
) {
    if (tabs.isEmpty()) return
    require(selectedIndex in tabs.indices) {
        "selectedIndex must point to an item in tabs"
    }
    LocalMeowThemeSuite.current.navigation.TabRow(
        tabs = tabs,
        selectedIndex = selectedIndex,
        onTabSelected = onTabSelected,
        modifier = modifier,
        style = style,
    )
}

@Composable
fun MeowNavigationBar(
    items: List<MeowNavigationItem>,
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    style: MeowNavigationBarStyle = MeowNavigationBarStyle.Standard,
    showFloatingLabels: Boolean = true,
) {
    if (items.isEmpty()) return
    require(selectedIndex in items.indices) {
        "selectedIndex must point to an item in items"
    }

    val suite = LocalMeowThemeSuite.current
    val floatingExt = LocalMeowConfig.current.floatingBar
    val hasNativeFloating = suite.navigation.hasNativeFloatingNavigationBar()
    val forceFloating = suite.navigation.forcesFloatingNavigationBar() && hasNativeFloating
    val effectiveStyle =
        if (forceFloating || (style == MeowNavigationBarStyle.Floating && (hasNativeFloating || floatingExt != null))) {
            MeowNavigationBarStyle.Floating
        } else {
            MeowNavigationBarStyle.Standard
        }

    val effect = LocalMeowScaffoldEffect.current
    val effectModifier = modifier.then(effect.bottomBarModifier)
    val currentItems by rememberUpdatedState(items)
    val currentSelectedIndex by rememberUpdatedState(selectedIndex)
    val currentOnItemSelected by rememberUpdatedState(onItemSelected)
    val selectItem =
        remember {
            { index: Int ->
                val item = currentItems.getOrNull(index)
                if (item?.enabled == true && index != currentSelectedIndex) {
                    currentOnItemSelected(index)
                }
            }
        }

    NavigationBarStyleSwitch(
        style = effectiveStyle,
        floatingShadowHeadroom = if (forceFloating) 0.dp else suite.navigation.floatingBarShadowHeadroom,
        standard = {
            suite.navigation.StandardNavigationBar(
                items = items,
                selectedIndex = selectedIndex,
                onSelectItem = selectItem,
                modifier = effectModifier,
                containerColorOverride = effect.bottomBarContainerColor,
            )
        },
        floating = {
            if (hasNativeFloating) {
                suite.navigation.NativeFloatingNavigationBar(
                    items = items,
                    selectedIndex = selectedIndex,
                    onSelectItem = selectItem,
                    modifier = modifier,
                    containerColorOverride = effect.floatingBottomBarContainerColor,
                    showLabels = showFloatingLabels,
                )
            } else {
                floatingExt?.RenderFloatingBar(
                    items = items,
                    selectedIndex = selectedIndex,
                    onSelectItem = selectItem,
                    modifier = modifier,
                    containerColorOverride = effect.floatingBottomBarContainerColor,
                    showLabels = showFloatingLabels,
                )
            }
        },
    )
}

@Composable
private fun NavigationBarStyleSwitch(
    style: MeowNavigationBarStyle,
    standard: @Composable () -> Unit,
    floating: @Composable () -> Unit,
    floatingShadowHeadroom: Dp = 0.dp,
) {
    val bottomBarInset = LocalMeowBottomBarInset.current
    val deadSpaceTop =
        if (style == MeowNavigationBarStyle.Floating) {
            floatingShadowHeadroom + MeowFloatingNavigationBarOuterPadding
        } else {
            0.dp
        }
    if (bottomBarInset != null) {
        SideEffect { bottomBarInset.deadSpaceTop = deadSpaceTop }
        DisposableEffect(Unit) {
            onDispose { bottomBarInset.deadSpaceTop = 0.dp }
        }
    }

    Box(contentAlignment = Alignment.BottomCenter) {
        AnimatedVisibility(
            visible = style == MeowNavigationBarStyle.Standard,
            enter = fadeIn() + expandVertically(expandFrom = Alignment.Top, clip = false),
            exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Top, clip = false),
        ) {
            standard()
        }
        AnimatedVisibility(
            visible = style == MeowNavigationBarStyle.Floating,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            Box(modifier = Modifier.padding(top = floatingShadowHeadroom)) {
                floating()
            }
        }
    }
}

/**
 * 宽屏侧边导航栏。
 *
 * Miuix Glass 下使用上游悬浮 `GlassNavigationRail`：不支持自定义 [header] 槽位，
 * 且单条 [MeowNavigationItem.modifier] 与禁用视觉样式受上游 `GlassNavigationItem` 限制不生效
 * （[MeowNavigationItem.enabled] 为 `false` 时仍会拦截点击）。
 */
@Composable
fun MeowNavigationRail(
    items: List<MeowNavigationItem>,
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    state: MeowNavigationRailState? = null,
    expandContentDescription: String = MeowNavigationRailDefaults.ExpandContentDescription,
    collapseContentDescription: String = MeowNavigationRailDefaults.CollapseContentDescription,
    header: (@Composable ColumnScope.() -> Unit)? = null,
    secondaryItems: List<MeowNavigationItem> = emptyList(),
    selectedSecondaryIndex: Int = -1,
    onSecondaryItemSelected: ((Int) -> Unit)? = null,
) {
    if (items.isEmpty()) return
    require(selectedIndex == -1 || selectedIndex in items.indices) {
        "selectedIndex must be -1 or point to an item in items"
    }
    require(selectedSecondaryIndex == -1 || selectedSecondaryIndex in secondaryItems.indices) {
        "selectedSecondaryIndex must be -1 or point to an item in secondaryItems"
    }

    val currentItems by rememberUpdatedState(items)
    val currentSelectedIndex by rememberUpdatedState(selectedIndex)
    val currentOnItemSelected by rememberUpdatedState(onItemSelected)
    val selectItem =
        remember {
            { index: Int ->
                val item = currentItems.getOrNull(index)
                if (item?.enabled == true && index != currentSelectedIndex) {
                    currentOnItemSelected(index)
                }
            }
        }
    val currentSecondaryItems by rememberUpdatedState(secondaryItems)
    val currentSelectedSecondaryIndex by rememberUpdatedState(selectedSecondaryIndex)
    val currentOnSecondaryItemSelected by rememberUpdatedState(onSecondaryItemSelected)
    val selectSecondaryItem: ((Int) -> Unit)? =
        if (onSecondaryItemSelected != null) {
            remember {
                { index: Int ->
                    val item = currentSecondaryItems.getOrNull(index)
                    if (item?.enabled == true && index != currentSelectedSecondaryIndex) {
                        currentOnSecondaryItemSelected?.invoke(index)
                    }
                }
            }
        } else {
            null
        }

    LocalMeowThemeSuite.current.navigation.NavigationRail(
        items = items,
        selectedIndex = selectedIndex,
        onSelectItem = selectItem,
        modifier = modifier,
        state = state,
        expandContentDescription = expandContentDescription,
        collapseContentDescription = collapseContentDescription,
        header = header,
        secondaryItems = secondaryItems,
        selectedSecondaryIndex = selectedSecondaryIndex,
        onSelectSecondaryItem = selectSecondaryItem,
    )
}

/**
 * 宽屏持久导航轨宿主，置于 [MeowNavHost] 外层以跨路由保留导航轨。
 *
 * - Material 3 Expressive 与经典 Miuix：侧栏与内容横向排布；
 * - Miuix Glass：外层录制单份整页 `LayerBackdrop`，上方叠加悬浮 `GlassNavigationRail`（展开为左侧悬浮栏，
 *   收起为顶部居中文字胶囊），弹窗与菜单统一浮在侧栏之上。
 */
@Composable
fun MeowPersistentRailHost(
    rail: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    LocalMeowThemeSuite.current.navigation.PersistentRailHost(
        rail = rail,
        modifier = modifier,
        content = content,
    )
}

@Stable
class MeowNavigationRailState internal constructor(
    expanded: Boolean,
) {
    var isExpanded: Boolean by mutableStateOf(expanded)
        private set

    @InternalMeowUiApi
    fun syncExpanded(expanded: Boolean) {
        isExpanded = expanded
    }

    fun expand() {
        isExpanded = true
    }

    fun collapse() {
        isExpanded = false
    }

    fun toggle() {
        isExpanded = !isExpanded
    }

    internal companion object {
        val Saver: Saver<MeowNavigationRailState, Boolean> =
            Saver(
                save = { it.isExpanded },
                restore = { MeowNavigationRailState(it) },
            )
    }
}

@Composable
fun rememberMeowNavigationRailState(initiallyExpanded: Boolean = false): MeowNavigationRailState =
    rememberSaveable(saver = MeowNavigationRailState.Saver) {
        MeowNavigationRailState(initiallyExpanded)
    }

object MeowNavigationRailDefaults {
    const val ExpandContentDescription: String = "Expand navigation rail"
    const val CollapseContentDescription: String = "Collapse navigation rail"

    val CollapsedWidth: Dp
        @Composable get() = LocalMeowThemeSuite.current.navigation.collapsedRailWidth

    val ExpandedWidth: Dp
        @Composable get() = LocalMeowThemeSuite.current.navigation.currentExpandedRailWidth()
}
