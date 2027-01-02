package io.github.lingqiqi5211.meowui.theme.miuix.navigation

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.gestures.TargetedFlingBehavior
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.component.MeowBreadcrumbItem
import io.github.lingqiqi5211.meowui.component.MeowNavigationItem
import io.github.lingqiqi5211.meowui.component.MeowNavigationRailState
import io.github.lingqiqi5211.meowui.component.MeowTabRowStyle
import io.github.lingqiqi5211.meowui.component.breadcrumbEdgeFade
import io.github.lingqiqi5211.meowui.spi.InternalMeowUiApi
import io.github.lingqiqi5211.meowui.spi.LocalMeowBackdropHandle
import io.github.lingqiqi5211.meowui.spi.LocalMeowInsidePersistentRailHost
import io.github.lingqiqi5211.meowui.spi.LocalMeowOverlayRailBackdropHandle
import io.github.lingqiqi5211.meowui.spi.LocalMeowOverlayRailHost
import io.github.lingqiqi5211.meowui.spi.MeowBackdropHandle
import io.github.lingqiqi5211.meowui.spi.MeowNavigationRenderer
import io.github.lingqiqi5211.meowui.spi.MeowPagerGestureConfig
import io.github.lingqiqi5211.meowui.theme.LocalMeowDarkTheme
import io.github.lingqiqi5211.meowui.theme.miuix.currentActiveGlass
import io.github.lingqiqi5211.meowui.theme.miuix.currentConfiguredGlass
import top.yukonga.miuix.kmp.basic.Badge as MiuixBadge
import top.yukonga.miuix.kmp.basic.BreadcrumbBar as MiuixBreadcrumbBar
import top.yukonga.miuix.kmp.basic.BreadcrumbItem as MiuixBreadcrumbItem
import top.yukonga.miuix.kmp.basic.HorizontalDivider as MiuixHorizontalDivider
import top.yukonga.miuix.kmp.basic.NavigationBar as MiuixNavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarItem as MiuixNavigationBarItem
import top.yukonga.miuix.kmp.basic.NavigationRail as MiuixNavigationRail
import top.yukonga.miuix.kmp.basic.NavigationRailDefaults as MiuixNavigationRailDefaults
import top.yukonga.miuix.kmp.basic.NavigationRailItem as MiuixNavigationRailItem
import top.yukonga.miuix.kmp.basic.NavigationRailValue as MiuixNavigationRailValue
import top.yukonga.miuix.kmp.basic.Scaffold as MiuixScaffold
import top.yukonga.miuix.kmp.basic.TabRow as MiuixTabRow
import top.yukonga.miuix.kmp.basic.TabRowDefaults as MiuixTabRowDefaults
import top.yukonga.miuix.kmp.basic.TabRowWithContour as MiuixTabRowWithContour
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.basic.rememberNavigationRailState as rememberMiuixNavigationRailState
import top.yukonga.miuix.kmp.utils.PagerGestureNestedScrollConnection
import top.yukonga.miuix.kmp.utils.PagerInterceptionMode
import top.yukonga.miuix.kmp.utils.pagerGestureOverride
import top.yukonga.miuix.kmp.nav.core.NavDisplay as MiuixNavDisplay
import top.yukonga.miuix.kmp.nav.core.NavDisplayEffects as MiuixNavDisplayEffects
import top.yukonga.miuix.kmp.nav.core.NavEntryBuilder as MiuixNavEntryBuilder
import top.yukonga.miuix.kmp.nav.core.NavKey as MiuixNavKey
import top.yukonga.miuix.kmp.nav.core.navBackStackOf as miuixNavBackStackOf
import top.yukonga.miuix.kmp.nav.transition.NavMotion as MiuixNavMotion
import top.yukonga.miuix.kmp.nav.transition.NavSettlePhase as MiuixNavSettlePhase
import top.yukonga.miuix.kmp.nav.transition.NavSettleSpec as MiuixNavSettleSpec
import top.yukonga.miuix.kmp.nav.transition.NavSwipeDirection as MiuixNavSwipeDirection
import top.yukonga.miuix.kmp.nav.transition.NavTransition as MiuixNavTransition
import top.yukonga.miuix.kmp.nav.transition.NavTransitionScope as MiuixNavTransitionScope
import top.yukonga.miuix.kmp.nav.transition.NavTransitions as MiuixNavTransitions
import top.yukonga.miuix.kmp.nav.transition.navDirectionalTransition as miuixNavDirectionalTransition
import top.yukonga.miuix.kmp.theme.MiuixTheme

private val MiuixFloatingShadowHeadroom = 24.dp

private val NavEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
private val NoPredictiveSettle =
    MiuixNavSettleSpec.Tween(
        durationMillis = 350,
        easing = NavEasing,
    )
private val InstantSettle =
    MiuixNavSettleSpec.Tween(
        durationMillis = 0,
        easing = NavEasing,
    )
private val InstantNavTransition =
    object : MiuixNavTransition {
        override val opaqueDepth: Float = 1f
        override val dismissDirection: MiuixNavSwipeDirection = MiuixNavSwipeDirection.None
        override val motion: MiuixNavMotion =
            MiuixNavMotion(
                commit = InstantSettle,
                cancel = InstantSettle,
                programmatic = InstantSettle,
            )

        override fun scrimFraction(scope: MiuixNavTransitionScope): Float = 0f

        override fun Modifier.transformEntry(scope: MiuixNavTransitionScope): Modifier = this
    }

/** 分段标签选中块的颜色：浅色与页面同色，深色取更亮一级的容器色，在外框内都能看清。 */
@Composable
@InternalMeowUiApi
fun miuixContourIndicatorColor(): Color =
    if (LocalMeowDarkTheme.current) {
        MiuixTheme.colorScheme.surfaceContainerHighest
    } else {
        MiuixTheme.colorScheme.surface
    }

internal object MiuixNavigationRenderer : MeowNavigationRenderer {
    override val collapsedRailWidth: Dp
        get() = MiuixNavigationRailDefaults.MinWidth

    override val expandedRailWidth: Dp
        get() = MiuixNavigationRailDefaults.ExpandedWidth

    @Composable
    override fun currentExpandedRailWidth(): Dp =
        currentActiveGlass()?.expandedRailWidth ?: expandedRailWidth

    override val floatingBarShadowHeadroom: Dp
        get() = MiuixFloatingShadowHeadroom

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
        val routes = backStack.map { page -> MeowNavRoute(page) }
        val navBackStack = remember { miuixNavBackStackOf(*routes.toTypedArray()) }
        // 仅按最长公共前缀做增量 pop/push，禁止 clear() 整栈重建导致底层主页面和分页状态反复销毁。
        var common = 0
        while (common < navBackStack.size && common < routes.size && navBackStack[common] == routes[common]) {
            common++
        }
        if (common < navBackStack.size || common < routes.size) {
            while (navBackStack.size > common) {
                navBackStack.removeAt(navBackStack.lastIndex)
            }
            for (i in common until routes.size) {
                navBackStack.add(routes[i])
            }
        }
        val currentContent by rememberUpdatedState(content)
        val currentPageColor by rememberUpdatedState(pageColor)
        val currentOnBack by rememberUpdatedState(onBack)
        val entries: MiuixNavEntryBuilder.() -> Unit =
            remember {
                {
                    entry<MeowNavRoute> { route ->
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxSize()
                                    .drawBehind { drawRect(currentPageColor) },
                        ) {
                            @Suppress("UNCHECKED_CAST")
                            currentContent(route.value as T)
                        }
                    }
                }
            }
        val base = MiuixNavTransitions.MiuixDefault
        val transition =
            remember(base, predictiveBackEnabled, instantTransition) {
                when {
                    instantTransition -> InstantNavTransition
                    predictiveBackEnabled -> base
                    else -> navNoPredictiveTransition(base)
                }
            }
        val effects =
            remember(pageColor) {
                MiuixNavDisplayEffects(backdropColor = pageColor)
            }
        MiuixNavDisplay(
            backStack = navBackStack,
            modifier = modifier,
            onBack = { currentOnBack?.invoke() },
            transition = transition,
            effects = effects,
            content = entries,
        )
    }

    @Composable
    override fun TabRow(
        tabs: List<String>,
        selectedIndex: Int,
        onTabSelected: (Int) -> Unit,
        modifier: Modifier,
        style: MeowTabRowStyle,
    ) {
        val glass = currentActiveGlass()
        if (glass != null) {
            glass.TabRow(
                tabs = tabs,
                selectedIndex = selectedIndex,
                onTabSelected = onTabSelected,
                modifier = modifier,
                style = style,
            )
            return
        }

        when (style) {
            MeowTabRowStyle.Standard -> {
                MiuixTabRow(
                    tabs = tabs,
                    selectedTabIndex = selectedIndex,
                    onTabSelected = onTabSelected,
                    modifier = modifier,
                    minWidth = 84.dp,
                    maxWidth = 132.dp,
                    height = 48.dp,
                    cornerRadius = 14.dp,
                )
            }

            MeowTabRowStyle.Contour -> {
                val colors = MiuixTheme.colorScheme
                // 上游外框默认与页面底色相同，直接放在页面上看不见，这里改用卡片底色。
                MiuixTabRowWithContour(
                    tabs = tabs,
                    selectedTabIndex = selectedIndex,
                    onTabSelected = onTabSelected,
                    modifier = modifier,
                    minWidth = 72.dp,
                    maxWidth = 140.dp,
                    height = 50.dp,
                    cornerRadius = 10.dp,
                    colors =
                        MiuixTabRowDefaults.tabRowColors(
                            backgroundColor = colors.surfaceContainer,
                            selectedBackgroundColor = miuixContourIndicatorColor(),
                        ),
                )
            }
        }
    }

    @Composable
    override fun StandardNavigationBar(
        items: List<MeowNavigationItem>,
        selectedIndex: Int,
        onSelectItem: (Int) -> Unit,
        modifier: Modifier,
        containerColorOverride: Color?,
    ) {
        MiuixNavigationBar(
            modifier = modifier,
            color = containerColorOverride ?: MiuixTheme.colorScheme.surface,
        ) {
            items.forEachIndexed { index, item ->
                val isSelected = index == selectedIndex
                MiuixNavigationBarItem(
                    selected = isSelected,
                    onClick = { onSelectItem(index) },
                    modifier = item.modifier,
                    icon = item.resolveIcon(isSelected).rememberImageVector(),
                    label = item.label,
                    enabled = item.enabled,
                    badge = { MiuixNavigationBadge(item.badge) },
                )
            }
        }
    }

    @Composable
    override fun hasNativeFloatingNavigationBar(): Boolean = currentActiveGlass() != null

    @Composable
    override fun forcesFloatingNavigationBar(): Boolean = currentActiveGlass() != null

    @Composable
    override fun NativeFloatingNavigationBar(
        items: List<MeowNavigationItem>,
        selectedIndex: Int,
        onSelectItem: (Int) -> Unit,
        modifier: Modifier,
        containerColorOverride: Color?,
        showLabels: Boolean,
    ) {
        val glass = currentActiveGlass() ?: return
        glass.NavigationBar(
            items = items,
            selectedIndex = selectedIndex,
            onSelectItem = onSelectItem,
            modifier = modifier,
            showLabels = showLabels,
            backdrop = LocalMeowBackdropHandle.current,
        )
    }

    @Composable
    override fun decorateFloatingBarSurface(
        modifier: Modifier,
        backdrop: MeowBackdropHandle?,
        shape: Shape,
    ): Modifier? =
        currentActiveGlass()?.decorateFloatingBarSurface(
            modifier = modifier,
            backdrop = backdrop,
            shape = shape,
        )

    @Composable
    override fun usesOverlayNavigationRail(): Boolean = currentActiveGlass() != null

    @Composable
    override fun PersistentRailHost(
        rail: (@Composable () -> Unit)?,
        modifier: Modifier,
        content: @Composable () -> Unit,
    ) {
        val configuredGlass = currentConfiguredGlass()
        if (configuredGlass != null) {
            configuredGlass.PersistentRailHost(
                rail = rail,
                glassActive = currentActiveGlass() != null,
                modifier = modifier,
                content = content,
            )
        } else {
            // 纯经典 Miuix 同样在外层提供根 MiuixScaffold，确保 BottomSheet 与顶栏菜单的全屏遮罩一并覆盖侧栏。
            CompositionLocalProvider(LocalMeowInsidePersistentRailHost provides true) {
                MiuixScaffold(
                    modifier = modifier,
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets(0),
                ) {
                    super.PersistentRailHost(
                        rail = rail,
                        modifier = Modifier.fillMaxSize(),
                        content = content,
                    )
                }
            }
        }
    }

    @Composable
    override fun navigationPagerGestureConfig(
        modifier: Modifier,
        pagerState: PagerState,
        flingBehavior: TargetedFlingBehavior,
    ): MeowPagerGestureConfig =
        MeowPagerGestureConfig(
            modifier =
                modifier.pagerGestureOverride(
                    pagerState = pagerState,
                    flingBehavior = flingBehavior,
                    mode = PagerInterceptionMode.CrossAxis,
                ),
            userScrollEnabled = false,
            pageNestedScrollConnection = PagerGestureNestedScrollConnection,
        )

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
        val glass = currentActiveGlass()
        if (glass != null && LocalMeowOverlayRailHost.current != null) {
            glass.NavigationRail(
                items = items,
                selectedIndex = selectedIndex,
                onSelectItem = onSelectItem,
                modifier = modifier,
                state = state,
                expandContentDescription = expandContentDescription,
                collapseContentDescription = collapseContentDescription,
                railBackdrop = LocalMeowOverlayRailBackdropHandle.current,
                secondaryItems = secondaryItems,
                selectedSecondaryIndex = selectedSecondaryIndex,
                onSelectSecondaryItem = onSelectSecondaryItem,
            )
            return
        }

        val railState =
            state?.let {
                rememberMiuixNavigationRailState(
                    initialValue =
                        if (it.isExpanded) {
                            MiuixNavigationRailValue.Expanded
                        } else {
                            MiuixNavigationRailValue.Collapsed
                        },
                )
            }
        if (state != null && railState != null) {
            LaunchedEffect(state, railState) {
                snapshotFlow { railState.isExpanded }.collect { state.syncExpanded(it) }
            }
            LaunchedEffect(state, railState) {
                snapshotFlow { state.isExpanded }.collect {
                    if (it) railState.expand() else railState.collapse()
                }
            }
        }
        val railContent: @Composable ColumnScope.() -> Unit = {
            items.forEachIndexed { index, item ->
                val isSelected = index == selectedIndex
                MiuixNavigationRailItem(
                    selected = isSelected,
                    onClick = { onSelectItem(index) },
                    icon = item.resolveIcon(isSelected).rememberImageVector(),
                    label = item.label,
                    modifier = item.modifier,
                    enabled = item.enabled,
                    badge = { MiuixNavigationBadge(item.badge) },
                )
            }
            if (secondaryItems.isNotEmpty()) {
                MiuixHorizontalDivider(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                secondaryItems.forEachIndexed { index, item ->
                    val isSelected = index == selectedSecondaryIndex
                    MiuixNavigationRailItem(
                        selected = isSelected,
                        onClick = { onSelectSecondaryItem?.invoke(index) },
                        icon = item.resolveIcon(isSelected).rememberImageVector(),
                        label = item.label,
                        modifier = item.modifier,
                        enabled = item.enabled,
                        badge = { MiuixNavigationBadge(item.badge) },
                    )
                }
            }
        }
        if (railState == null) {
            MiuixNavigationRail(
                modifier = modifier,
                header = header,
                content = railContent,
            )
        } else {
            MiuixNavigationRail(
                state = railState,
                modifier = modifier,
                header = header,
                expandContentDescription = expandContentDescription,
                collapseContentDescription = collapseContentDescription,
                content = railContent,
            )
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
        val miuixItems =
            remember(items) {
                items.map { item -> MiuixBreadcrumbItem(item.path, item.text) }
            }
        MiuixBreadcrumbContent(
            items = miuixItems,
            onItemClick = onItemClick,
            modifier = modifier,
            highlightIndex = highlightIndex,
            enabled = enabled,
            itemMaxWidth = itemMaxWidth,
            contentPadding = contentPadding,
            edgeFadeWidth = edgeFadeWidth,
            edgeFadeInset = edgeFadeInset,
        )
    }
}

@Composable
internal fun MiuixBreadcrumbContent(
    items: List<MiuixBreadcrumbItem>,
    onItemClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    highlightIndex: Int,
    enabled: Boolean,
    itemMaxWidth: Dp,
    contentPadding: PaddingValues,
    edgeFadeWidth: Dp,
    edgeFadeInset: Dp,
) {
    val state = rememberLazyListState()
    MiuixBreadcrumbBar(
        items = items,
        onItemClick = onItemClick,
        modifier = modifier.breadcrumbEdgeFade(state, edgeFadeWidth, edgeFadeInset),
        highlightIndex = highlightIndex,
        enabled = enabled,
        itemMaxWidth = itemMaxWidth,
        insideMargin = contentPadding,
        listState = state,
    )
}

@Composable
private fun MiuixNavigationBadge(badge: String?) {
    badge?.takeIf(String::isNotEmpty)?.let {
        MiuixBadge {
            MiuixText(it)
        }
    }
}

private data class MeowNavRoute(
    val value: Any,
) : MiuixNavKey

internal fun navNoPredictiveTransition(base: MiuixNavTransition): MiuixNavTransition =
    miuixNavDirectionalTransition(
        push = base,
        pop = base,
        predictivePop =
            object : MiuixNavTransition {
                override val opaqueDepth: Float = base.opaqueDepth
                override val dismissDirection: MiuixNavSwipeDirection = MiuixNavSwipeDirection.None
                override val motion: MiuixNavMotion =
                    MiuixNavMotion(
                        commit = NoPredictiveSettle,
                        cancel = NoPredictiveSettle,
                    )

                override fun scrimFraction(scope: MiuixNavTransitionScope): Float =
                    base.scrimFraction(scope.withFrozenGestureDepth())

                override fun Modifier.transformEntry(scope: MiuixNavTransitionScope): Modifier {
                    val outer = this
                    return with(base) { outer.transformEntry(scope.withFrozenGestureDepth()) }
                }
            },
    )

private fun MiuixNavTransitionScope.withFrozenGestureDepth(): MiuixNavTransitionScope =
    FrozenDepthScope(this)

private class FrozenDepthScope(
    private val delegate: MiuixNavTransitionScope,
) : MiuixNavTransitionScope by delegate {
    override val relativeDepth: Float
        get() {
            val depth = delegate.relativeDepth
            val gesture = delegate.gesture ?: return depth
            val settle = delegate.settle
            val remaining =
                if (settle == null || settle.phase == MiuixNavSettlePhase.Programmatic) {
                    1f
                } else {
                    val played = (settle.elapsedMillis / NoPredictiveSettle.durationMillis).coerceIn(0f, 1f)
                    1f - NoPredictiveSettle.easing.transform(played)
                }
            return depth + gesture.progress * remaining
        }
}
