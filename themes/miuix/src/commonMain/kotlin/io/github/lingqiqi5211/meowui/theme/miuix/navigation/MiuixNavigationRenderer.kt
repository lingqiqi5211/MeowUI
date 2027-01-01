package io.github.lingqiqi5211.meowui.theme.miuix.navigation

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.component.MeowBreadcrumbItem
import io.github.lingqiqi5211.meowui.component.MeowNavigationItem
import io.github.lingqiqi5211.meowui.component.MeowNavigationRailState
import io.github.lingqiqi5211.meowui.component.MeowTabRowStyle
import io.github.lingqiqi5211.meowui.component.breadcrumbEdgeFade
import io.github.lingqiqi5211.meowui.spi.LocalMeowContentBackgroundBackdropHandle
import io.github.lingqiqi5211.meowui.spi.MeowBackdropHandle
import io.github.lingqiqi5211.meowui.spi.MeowNavigationRenderer
import io.github.lingqiqi5211.meowui.theme.miuix.currentActiveGlass
import top.yukonga.miuix.kmp.anim.folmeSpring
import top.yukonga.miuix.kmp.basic.Badge as MiuixBadge
import top.yukonga.miuix.kmp.basic.BreadcrumbBar as MiuixBreadcrumbBar
import top.yukonga.miuix.kmp.basic.BreadcrumbItem as MiuixBreadcrumbItem
import top.yukonga.miuix.kmp.basic.NavigationBar as MiuixNavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarItem as MiuixNavigationBarItem
import top.yukonga.miuix.kmp.basic.NavigationRail as MiuixNavigationRail
import top.yukonga.miuix.kmp.basic.NavigationRailDefaults as MiuixNavigationRailDefaults
import top.yukonga.miuix.kmp.basic.NavigationRailItem as MiuixNavigationRailItem
import top.yukonga.miuix.kmp.basic.NavigationRailValue as MiuixNavigationRailValue
import top.yukonga.miuix.kmp.basic.TabRow as MiuixTabRow
import top.yukonga.miuix.kmp.basic.TabRowWithContour as MiuixTabRowWithContour
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.basic.rememberNavigationRailState as rememberMiuixNavigationRailState
import top.yukonga.miuix.kmp.nav.core.NavDisplay as MiuixNavDisplay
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
private const val RailLabelRevealFraction = 0.6f
private const val MiuixRailSpringDamping = 1f
private const val MiuixRailSpringResponse = 0.35f
private const val MiuixRailSpringThreshold = 0.001f

private val NavEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
private val NoPredictiveSettle =
    MiuixNavSettleSpec.Tween(
        durationMillis = 350,
        easing = NavEasing,
    )

internal object MiuixNavigationRenderer : MeowNavigationRenderer {
    override val collapsedRailWidth: Dp
        get() = MiuixNavigationRailDefaults.MinWidth

    override val expandedRailWidth: Dp
        get() = MiuixNavigationRailDefaults.ExpandedWidth

    override val floatingBarShadowHeadroom: Dp
        get() = MiuixFloatingShadowHeadroom

    @Composable
    override fun <T : Any> NavHostDisplay(
        backStack: List<T>,
        modifier: Modifier,
        onBack: (() -> Unit)?,
        predictiveBackEnabled: Boolean,
        pageColor: Color,
        content: @Composable (T) -> Unit,
    ) {
        val routes = backStack.map { page -> MeowNavRoute(page) }
        val navBackStack = remember { miuixNavBackStackOf(*routes.toTypedArray()) }
        if (navBackStack != routes) {
            SideEffect {
                navBackStack.clear()
                navBackStack.addAll(routes)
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
            remember(base, predictiveBackEnabled) {
                if (predictiveBackEnabled) base else navNoPredictiveTransition(base)
            }
        MiuixNavDisplay(
            backStack = navBackStack,
            modifier = modifier,
            onBack = { currentOnBack?.invoke() },
            transition = transition,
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
                contentBackgroundBackdrop = LocalMeowContentBackgroundBackdropHandle.current,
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
                MiuixTabRowWithContour(
                    tabs = tabs,
                    selectedTabIndex = selectedIndex,
                    onTabSelected = onTabSelected,
                    modifier = modifier,
                    minWidth = 72.dp,
                    maxWidth = 120.dp,
                    height = 50.dp,
                    cornerRadius = 10.dp,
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
                MiuixNavigationBarItem(
                    selected = index == selectedIndex,
                    onClick = { onSelectItem(index) },
                    modifier = item.modifier,
                    icon = item.icon,
                    label = item.label,
                    enabled = item.enabled,
                    badge = { MiuixNavigationBadge(item.badge) },
                )
            }
        }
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
    override fun NavigationRail(
        items: List<MeowNavigationItem>,
        selectedIndex: Int,
        onSelectItem: (Int) -> Unit,
        modifier: Modifier,
        state: MeowNavigationRailState?,
        expandContentDescription: String,
        collapseContentDescription: String,
        header: (@Composable ColumnScope.() -> Unit)?,
    ) {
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
        val showExpanded = railState?.isExpanded == true
        val expandSpec =
            remember {
                folmeSpring<Float>(
                    damping = MiuixRailSpringDamping,
                    response = MiuixRailSpringResponse,
                    visibilityThreshold = MiuixRailSpringThreshold,
                )
            }
        val expandProgress =
            animateFloatAsState(
                targetValue = if (showExpanded) 1f else 0f,
                animationSpec = expandSpec,
                label = "meowNavigationRailExpand",
            )
        val showLabel by remember(expandProgress) {
            derivedStateOf { expandProgress.value > RailLabelRevealFraction }
        }
        val railContent: @Composable ColumnScope.() -> Unit = {
            items.forEachIndexed { index, item ->
                MiuixNavigationRailItem(
                    selected = index == selectedIndex,
                    onClick = { onSelectItem(index) },
                    icon = item.icon,
                    label = if (showLabel) item.label else "",
                    modifier =
                        if (showLabel) {
                            item.modifier
                        } else {
                            item.modifier.semantics { contentDescription = item.label }
                        },
                    enabled = item.enabled,
                    badge = { MiuixNavigationBadge(item.badge) },
                )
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
