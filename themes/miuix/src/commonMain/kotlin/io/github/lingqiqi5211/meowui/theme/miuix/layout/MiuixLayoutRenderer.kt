package io.github.lingqiqi5211.meowui.theme.miuix.layout

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.component.MeowMenuCascade
import io.github.lingqiqi5211.meowui.component.MeowMenuItem
import io.github.lingqiqi5211.meowui.component.MeowScaffoldEffect
import io.github.lingqiqi5211.meowui.component.MeowTopBar
import io.github.lingqiqi5211.meowui.component.MeowTopBarAction
import io.github.lingqiqi5211.meowui.component.meowScaffoldScroll
import io.github.lingqiqi5211.meowui.component.rememberMeowHaptics
import io.github.lingqiqi5211.meowui.component.resolveCurrentRequired
import io.github.lingqiqi5211.meowui.component.resolvedGroups
import io.github.lingqiqi5211.meowui.spi.LocalMeowBackdropHandle
import io.github.lingqiqi5211.meowui.spi.LocalMeowConfig
import io.github.lingqiqi5211.meowui.spi.LocalMeowInsidePersistentRailHost
import io.github.lingqiqi5211.meowui.spi.LocalMeowOverlayBackdropHandle
import io.github.lingqiqi5211.meowui.spi.LocalMeowOverlayBackdropTracker
import io.github.lingqiqi5211.meowui.spi.LocalMeowOverlayRailBackdropHandle
import io.github.lingqiqi5211.meowui.spi.LocalMeowScaffoldEffect
import io.github.lingqiqi5211.meowui.spi.LocalMeowScaffoldScrollPageKey
import io.github.lingqiqi5211.meowui.spi.LocalMeowScrollContext
import io.github.lingqiqi5211.meowui.spi.LocalMeowTopLayer
import io.github.lingqiqi5211.meowui.spi.MeowBackdropHandle
import io.github.lingqiqi5211.meowui.spi.MeowLayoutRenderer
import io.github.lingqiqi5211.meowui.spi.MeowOverlayBackdropTracker
import io.github.lingqiqi5211.meowui.spi.MeowScrollContext
import io.github.lingqiqi5211.meowui.spi.MeowTopLayerHost
import io.github.lingqiqi5211.meowui.spi.MeowTopLayerState
import io.github.lingqiqi5211.meowui.theme.MeowBlur
import io.github.lingqiqi5211.meowui.theme.miuix.MiuixIconCatalog
import io.github.lingqiqi5211.meowui.theme.miuix.currentActiveGlass
import io.github.lingqiqi5211.meowui.theme.miuix.currentConfiguredGlass
import io.github.lingqiqi5211.meowui.theme.miuix.toMiuixDropdownEntries
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.IconButton as MiuixIconButton
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.PullToRefresh as MiuixPullToRefresh
import top.yukonga.miuix.kmp.basic.Scaffold as MiuixScaffold
import top.yukonga.miuix.kmp.basic.ScrollBehavior as MiuixTopAppBarScrollBehavior
import top.yukonga.miuix.kmp.basic.TextButton as MiuixTextButton
import top.yukonga.miuix.kmp.basic.TopAppBar as MiuixTopAppBar
import top.yukonga.miuix.kmp.overlay.OverlayCascadingListPopup
import top.yukonga.miuix.kmp.theme.MiuixTheme

private const val ClassicBlurSurfaceAlpha = 0.65f
private val ClassicBlurRadius = 25.dp
private val LocalMiuixGlassSearchExpanded = compositionLocalOf { false }

internal object MiuixLayoutRenderer : MeowLayoutRenderer {
    @Composable
    override fun Scaffold(
        title: String,
        subtitle: String,
        onBackClick: (() -> Unit)?,
        navigationModifier: Modifier,
        navigationIcon: (@Composable () -> Unit)?,
        actionItems: List<MeowTopBarAction>,
        bottomBar: @Composable () -> Unit,
        floatingActionButton: @Composable () -> Unit,
        snackbarHost: @Composable () -> Unit,
        effect: MeowScaffoldEffect,
        backContentDescription: String,
        backdrop: MeowBackdropHandle?,
        glassSearchExpanded: Boolean,
        overlayNavigationRail: (@Composable () -> Unit)?,
        content: @Composable (PaddingValues) -> Unit,
    ) {
        val scrollBehavior = MiuixScrollBehavior()
        val scrollPageKey = LocalMeowScaffoldScrollPageKey.current
        // 仅在多页外壳切换稳定页面键（如 Tab 索引）时独立保存与恢复各页滚动偏移；
        // 普通页面标题动态变化时不触动滚动状态，且避免同名标题串台或 map 无限增长。
        val scrollOffsetsByPage = remember { mutableMapOf<Any, Pair<Float, Float>>() }
        var lastScrollPageKey by remember { mutableStateOf(scrollPageKey) }
        LaunchedEffect(scrollPageKey) {
            if (lastScrollPageKey != scrollPageKey) {
                lastScrollPageKey?.let { previous ->
                    scrollOffsetsByPage[previous] =
                        scrollBehavior.state.heightOffset to scrollBehavior.state.contentOffset
                }
                if (scrollPageKey != null) {
                    val restored = scrollOffsetsByPage[scrollPageKey]
                    scrollBehavior.state.heightOffset = restored?.first ?: 0f
                    scrollBehavior.state.contentOffset = restored?.second ?: 0f
                    scrollBehavior.state.overscrollOffset = 0f
                }
                lastScrollPageKey = scrollPageKey
            }
        }
        val glass = currentActiveGlass()
        val hasGlassHooks = currentConfiguredGlass() != null
        val insidePersistentHost = LocalMeowInsidePersistentRailHost.current
        val blurExt = LocalMeowConfig.current.blur
        val ancestorRailBackdrop = LocalMeowOverlayRailBackdropHandle.current
        val hasLocalOverlayRail = overlayNavigationRail != null
        val surfaceColor = MiuixTheme.colorScheme.surface
        val needsStandaloneOuterHost = hasGlassHooks && !insidePersistentHost && ancestorRailBackdrop == null
        val overlayTracker =
            if (needsStandaloneOuterHost) {
                remember { MeowOverlayBackdropTracker() }
            } else {
                null
            }
        val localTopLayer =
            if (needsStandaloneOuterHost) {
                remember { MeowTopLayerState() }
            } else {
                null
            }
        val localOuterBackdrop =
            if (glass != null && needsStandaloneOuterHost && blurExt != null) {
                blurExt.rememberBackdrop(surfaceColor)
            } else {
                null
            }
        val overlayBackdrop = ancestorRailBackdrop ?: localOuterBackdrop
        val captureOuterBackdrop =
            localOuterBackdrop != null &&
                (hasLocalOverlayRail || overlayTracker?.isActive == true)

        val innerScaffold: @Composable () -> Unit = {
            CompositionLocalProvider(
                LocalMeowOverlayBackdropHandle provides overlayBackdrop,
                LocalMeowOverlayBackdropTracker provides
                    (LocalMeowOverlayBackdropTracker.current ?: overlayTracker),
                LocalMeowTopLayer provides (LocalMeowTopLayer.current ?: localTopLayer),
                LocalMiuixGlassSearchExpanded provides glassSearchExpanded,
                LocalMeowScrollContext provides
                    MeowScrollContext(
                        nestedScrollConnection = scrollBehavior.nestedScrollConnection,
                        nativeScrollBehavior = scrollBehavior,
                    ),
            ) {
                MiuixScaffold(
                    modifier =
                        if (glass != null) {
                            glass.searchScaffoldModifier(Modifier, glassSearchExpanded)
                        } else {
                            Modifier
                        },
                    topBar = {
                        MeowTopBar(
                            title = title,
                            subtitle = subtitle,
                            onBackClick = onBackClick,
                            navigationModifier = navigationModifier,
                            navigationIcon = navigationIcon,
                            actionItems = actionItems,
                            backContentDescription = backContentDescription,
                        )
                    },
                    bottomBar = bottomBar,
                    floatingActionButton = floatingActionButton,
                    snackbarHost = snackbarHost,
                    content = content,
                )
            }
        }

        // 纯经典 Miuix 或已在持久导航轨宿主内（外层已有根 MiuixScaffold 与 railBackdrop）时直接渲染单层 Scaffold；
        // 配置了 Glass 套件但无外层宿主时保持固定外层壳结构，避免在 Miuix 与 Miuix Glass 之间切换时重建页面内部状态或跨 SubcomposeLayout 移动内容。
        if (!needsStandaloneOuterHost) {
            innerScaffold()
            return
        }

        // 外层 MiuixScaffold 持有根 OverlayHost，确保 Dialog、BottomSheet 与菜单盖在悬浮玻璃侧栏和顶底栏之上；
        // 仅在 Glass 激活且存在本地悬浮侧栏或弹窗/菜单实际打开期间才录制单层 outerBackdrop，平时零额外离屏开销。
        MiuixScaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0),
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .then(
                                if (captureOuterBackdrop && blurExt != null) {
                                    blurExt.captureBackdrop(Modifier, localOuterBackdrop)
                                } else {
                                    Modifier
                                },
                            ),
                ) {
                    innerScaffold()
                }
                if (glass != null && overlayNavigationRail != null) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        CompositionLocalProvider(LocalMeowOverlayRailBackdropHandle provides localOuterBackdrop) {
                            overlayNavigationRail()
                        }
                    }
                }
                if (localTopLayer != null) {
                    MeowTopLayerHost(localTopLayer)
                }
            }
        }
    }

    @Composable
    override fun TopBar(
        title: String,
        modifier: Modifier,
        subtitle: String,
        onBackClick: (() -> Unit)?,
        navigationModifier: Modifier,
        navigationIcon: (@Composable () -> Unit)?,
        actionItems: List<MeowTopBarAction>,
        backContentDescription: String,
    ) {
        val normalizedSubtitle = subtitle.replace('\n', ' ').trim()
        val effect = LocalMeowScaffoldEffect.current
        val scrollBehavior =
            LocalMeowScrollContext.current.nativeScrollBehavior as? MiuixTopAppBarScrollBehavior
        val backdrop = LocalMeowBackdropHandle.current
        val effectModifier = modifier.then(effect.topBarModifier)
        val baseColor = effect.topBarContainerColor ?: MiuixTheme.colorScheme.surface
        val glass = currentActiveGlass()

        if (glass != null && backdrop != null && glass.hasLayerBackdrop(backdrop)) {
            glass.TopBar(
                title = title,
                subtitle = normalizedSubtitle,
                modifier = effectModifier,
                baseColor = baseColor,
                backdrop = backdrop,
                scrollBehavior = scrollBehavior,
                glassSearchExpanded = LocalMiuixGlassSearchExpanded.current,
                onBackClick = onBackClick,
                navigationModifier = navigationModifier,
                navigationIcon = navigationIcon,
                actionItems = actionItems,
                backContentDescription = backContentDescription,
            )
            return
        }

        val blurExt = if (MeowBlur.isBlurActive()) LocalMeowConfig.current.blur else null
        val useBlur = blurExt != null && backdrop != null
        val barModifier =
            if (useBlur) {
                // 让顶栏自身绘制半透明底色以跟随主题重组刷新，底层只做纯模糊。
                blurExt.drawFrostedSurface(
                    modifier = effectModifier,
                    handle = backdrop,
                    shape = RectangleShape,
                    blurRadius = ClassicBlurRadius,
                    surfaceColor = baseColor,
                    surfaceAlpha = 0f,
                )
            } else {
                effectModifier
            }
        val resolvedNavigationIcon: (@Composable () -> Unit)? =
            navigationIcon
                ?: onBackClick?.let { back ->
                    {
                        ClassicTopBarIconButton(
                            onClick = back,
                            modifier = navigationModifier,
                        ) {
                            MiuixIcon(
                                imageVector = MiuixIconCatalog.back,
                                contentDescription = backContentDescription,
                                tint = MiuixTheme.colorScheme.onBackground,
                            )
                        }
                    }
                }

        MiuixTopAppBar(
            title = title,
            modifier = barModifier,
            color =
                if (useBlur) {
                    baseColor.copy(alpha = ClassicBlurSurfaceAlpha)
                } else {
                    baseColor
                },
            subtitle = normalizedSubtitle,
            navigationIcon = { resolvedNavigationIcon?.invoke() },
            actions = {
                actionItems.forEach { ClassicTopBarAction(it) }
            },
            scrollBehavior = scrollBehavior,
        )
    }

    @Composable
    override fun AnchoredMenu(
        expanded: Boolean,
        onDismissRequest: () -> Unit,
        groups: List<List<MeowMenuItem>>,
        cascade: MeowMenuCascade,
        collapseOnSelection: Boolean,
    ) {
        val haptics = rememberMeowHaptics()
        val glass = currentActiveGlass()
        val isGlass = glass != null
        val entries = remember(groups, haptics, isGlass) { groups.toMiuixDropdownEntries(haptics, isGlass = isGlass) }
        val overlayBackdrop = LocalMeowOverlayBackdropHandle.current

        if (glass != null && overlayBackdrop != null && glass.hasOverlayBackdrop(overlayBackdrop)) {
            glass.AnchoredMenu(
                expanded = expanded,
                onDismissRequest = onDismissRequest,
                entries = entries,
                collapseOnSelection = collapseOnSelection,
                overlayBackdrop = overlayBackdrop,
            )
        } else {
            OverlayCascadingListPopup(
                show = expanded,
                surface = null,
                entries = entries,
                onDismissRequest = onDismissRequest,
                renderInRootScaffold = true,
                collapseOnSelection = collapseOnSelection,
            )
        }
    }

    @Composable
    override fun PullToRefresh(
        isRefreshing: Boolean,
        onRefresh: () -> Unit,
        modifier: Modifier,
        contentPadding: PaddingValues,
        indicatorTopPadding: Dp,
        refreshTexts: List<String>,
        content: @Composable () -> Unit,
    ) {
        val scrollBehavior =
            LocalMeowScrollContext.current.nativeScrollBehavior as? MiuixTopAppBarScrollBehavior
        MiuixPullToRefresh(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = modifier,
            contentPadding = PaddingValues(top = indicatorTopPadding),
            refreshTexts = refreshTexts,
            topAppBarScrollBehavior = scrollBehavior,
        ) {
            Box(
                modifier =
                    Modifier
                        .padding(contentPadding)
                        .meowScaffoldScroll(),
            ) {
                content()
            }
        }
    }
}

@Composable
private fun ClassicTopBarIconButton(
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val buttonModifier =
        if (enabled) {
            modifier
        } else {
            modifier.semantics(mergeDescendants = true) {
                role = Role.Button
                disabled()
            }
        }
    MiuixIconButton(
        onClick = onClick,
        modifier = buttonModifier,
        enabled = enabled,
    ) {
        content()
    }
}

@Composable
private fun ClassicTopBarAction(action: MeowTopBarAction) {
    when (action) {
        is MeowTopBarAction.Icon -> {
            ClassicTopBarIconButton(
                onClick = action.onClick,
                modifier = action.modifier,
                enabled = action.enabled,
            ) {
                MiuixIcon(
                    painter = action.icon.resolveCurrentRequired().rememberPainter(),
                    contentDescription = action.contentDescription,
                )
            }
        }

        is MeowTopBarAction.Text -> {
            MiuixTextButton(
                text = action.text,
                onClick = action.onClick,
                modifier = action.modifier,
                enabled = action.enabled,
            )
        }

        is MeowTopBarAction.Menu -> {
            val groups = action.resolvedGroups
            val haptics = rememberMeowHaptics()
            var expanded by remember { mutableStateOf(false) }
            ClassicTopBarIconButton(
                onClick = {
                    haptics.menuOpened()
                    expanded = true
                },
                modifier = action.modifier,
                enabled = action.enabled && groups.isNotEmpty(),
            ) {
                MiuixIcon(
                    painter = action.icon.resolveCurrentRequired().rememberPainter(),
                    contentDescription = action.contentDescription,
                )
                MiuixLayoutRenderer.AnchoredMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    groups = groups,
                    cascade = action.cascade,
                    collapseOnSelection = action.collapseOnSelection,
                )
            }
        }
    }
}
