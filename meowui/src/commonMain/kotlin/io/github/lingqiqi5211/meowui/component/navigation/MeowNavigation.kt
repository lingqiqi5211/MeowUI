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
import io.github.lingqiqi5211.meowui.spi.LocalMeowScaffoldEffect
import io.github.lingqiqi5211.meowui.spi.LocalMeowThemeSuite

enum class MeowTabRowStyle {
    Standard,
    Contour,
}

enum class MeowNavigationBarStyle {
    Standard,
    Floating,
}

@Immutable
data class MeowNavigationItem(
    val label: String,
    val icon: ImageVector,
    val badge: String? = null,
    val enabled: Boolean = true,
    val modifier: Modifier = Modifier,
    /** 顶栏显示的页面标题；为 null 时沿用 [label]。由 [MeowNavigationScaffold] 读取。 */
    val pageTitle: String? = null,
)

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
    val effectiveStyle =
        if (style == MeowNavigationBarStyle.Floating && (hasNativeFloating || floatingExt != null)) {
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
        floatingShadowHeadroom = suite.navigation.floatingBarShadowHeadroom,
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
) {
    if (items.isEmpty()) return
    require(selectedIndex in items.indices) {
        "selectedIndex must point to an item in items"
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

    LocalMeowThemeSuite.current.navigation.NavigationRail(
        items = items,
        selectedIndex = selectedIndex,
        onSelectItem = selectItem,
        modifier = modifier,
        state = state,
        expandContentDescription = expandContentDescription,
        collapseContentDescription = collapseContentDescription,
        header = header,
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
        @Composable get() = LocalMeowThemeSuite.current.navigation.expandedRailWidth
}
