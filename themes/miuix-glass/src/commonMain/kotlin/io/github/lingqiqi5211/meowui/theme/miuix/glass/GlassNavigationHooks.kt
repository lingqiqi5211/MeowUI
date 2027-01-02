package io.github.lingqiqi5211.meowui.theme.miuix.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.blur.asMiuixBackdrop
import io.github.lingqiqi5211.meowui.blur.asMiuixLayerBackdrop
import io.github.lingqiqi5211.meowui.component.MeowNavigationItem
import io.github.lingqiqi5211.meowui.component.MeowNavigationRailState
import io.github.lingqiqi5211.meowui.component.MeowTabRowStyle
import io.github.lingqiqi5211.meowui.spi.LocalMeowConfig
import io.github.lingqiqi5211.meowui.spi.LocalMeowInsidePersistentRailHost
import io.github.lingqiqi5211.meowui.spi.LocalMeowOverlayBackdropHandle
import io.github.lingqiqi5211.meowui.spi.LocalMeowOverlayBackdropTracker
import io.github.lingqiqi5211.meowui.spi.LocalMeowOverlayRailBackdropHandle
import io.github.lingqiqi5211.meowui.spi.LocalMeowOverlayRailHost
import io.github.lingqiqi5211.meowui.spi.LocalMeowTopLayer
import io.github.lingqiqi5211.meowui.spi.MeowBackdropHandle
import io.github.lingqiqi5211.meowui.spi.MeowOverlayBackdropTracker
import io.github.lingqiqi5211.meowui.spi.MeowOverlayRailHostState
import io.github.lingqiqi5211.meowui.spi.MeowTopLayerHost
import io.github.lingqiqi5211.meowui.spi.MeowTopLayerState
import io.github.lingqiqi5211.meowui.theme.LocalMeowDarkTheme
import io.github.lingqiqi5211.meowui.theme.miuix.navigation.miuixContourIndicatorColor
import top.yukonga.miuix.kmp.basic.Badge as MiuixBadge
import top.yukonga.miuix.kmp.basic.Scaffold as MiuixScaffold
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassNavigationBar
import top.yukonga.miuix.kmp.glass.GlassNavigationBarDefaults
import top.yukonga.miuix.kmp.glass.GlassNavigationItem
import top.yukonga.miuix.kmp.glass.GlassNavigationRail
import top.yukonga.miuix.kmp.glass.GlassNavigationRailDefaults
import top.yukonga.miuix.kmp.glass.GlassSegmentedTabRow
import top.yukonga.miuix.kmp.glass.GlassSegmentedTabRowDefaults
import top.yukonga.miuix.kmp.glass.GlassTabRow
import top.yukonga.miuix.kmp.glass.GlassTabRowDefaults
import top.yukonga.miuix.kmp.glass.glassPanel
import top.yukonga.miuix.kmp.glass.rememberGlassNavigationRailState
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.theme.MiuixTheme

private val FloatingGlassShape = GlassShape(32.dp)

// 选中块 40dp、总高 50dp，与经典 Miuix 的分段标签相同，切换 Glass 时页面不会跳动。
private val SegmentedTabHeight = 40.dp + GlassSegmentedTabRowDefaults.TrackPadding * 2
private val SegmentedTabVerticalPadding = 2.dp

/** 分段标签使用纯色外框，不采样背景；上游组件要求传入非空 backdrop。 */
private object EmptyBackdrop : Backdrop {
    override val isCoordinatesDependent: Boolean = false

    override fun DrawScope.drawBackdrop(
        density: Density,
        coordinates: LayoutCoordinates?,
        layerBlock: (GraphicsLayerScope.() -> Unit)?,
        downscaleFactor: Float,
    ) = Unit
}

@Composable
internal fun GlassTabRowContent(
    tabs: List<String>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier,
    style: MeowTabRowStyle,
) {
    val isDark = LocalMeowDarkTheme.current
    when (style) {
        MeowTabRowStyle.Standard -> {
            // 纯色正文背景传入 backdrop = null，走上游静息纯色填充，避免对纯色矩形跑多通 GPU 高斯模糊。
            GlassTabRow(
                tabs = tabs,
                selectedIndex = selectedIndex,
                onSelect = onTabSelected,
                backdrop = null,
                modifier = modifier,
                style = GlassDefaults.style(isDark),
                height = GlassTabRowDefaults.Height,
                tabGap = if (tabs.size >= 4) 8.dp else GlassTabRowDefaults.TabGap,
            )
        }

        MeowTabRowStyle.Contour -> {
            // 保留外框，但去掉描边、阴影与玻璃材质，避免外框和选中块看起来像套了两层玻璃。
            GlassSegmentedTabRow(
                tabs = tabs,
                selectedIndex = selectedIndex,
                onSelect = onTabSelected,
                backdrop = EmptyBackdrop,
                modifier = modifier.padding(vertical = SegmentedTabVerticalPadding),
                style = GlassDefaults.style(isDark),
                surfaceAlpha = 0f,
                stroke = null,
                shadow = null,
                material = null,
                height = SegmentedTabHeight,
                trackColor = MiuixTheme.colorScheme.surfaceContainer,
                indicatorColor = miuixContourIndicatorColor(),
            )
        }
    }
}

@Composable
internal fun GlassNavigationBarContent(
    items: List<MeowNavigationItem>,
    selectedIndex: Int,
    onSelectItem: (Int) -> Unit,
    modifier: Modifier,
    showLabels: Boolean,
    backdrop: MeowBackdropHandle?,
) {
    val isDark = LocalMeowDarkTheme.current
    val glassBackdrop = backdrop.asMiuixLayerBackdrop() ?: backdrop.asMiuixBackdrop()
    val resolvedIcons =
        items.mapIndexed { index, item ->
            item.resolveIcon(selected = index == selectedIndex).rememberImageVector()
        }
    val glassItems =
        remember(items, resolvedIcons, showLabels) {
            items.mapIndexed { index, item ->
                GlassNavigationItem(
                    icon = resolvedIcons[index],
                    label = if (showLabels) item.label else null,
                    contentDescription = item.label,
                    badge =
                        item.badge?.takeIf(String::isNotEmpty)?.let { badgeText ->
                            { MiuixBadge { MiuixText(badgeText) } }
                        },
                )
            }
        }
    GlassNavigationBar(
        items = glassItems,
        selectedIndex = selectedIndex,
        onSelect = onSelectItem,
        backdrop = glassBackdrop,
        modifier = modifier.fillMaxWidth().padding(horizontal = 24.dp),
        style = GlassDefaults.style(isDark),
    )
}

@Composable
internal fun glassFloatingBarSurface(
    modifier: Modifier,
    backdrop: MeowBackdropHandle?,
): Modifier? {
    val glass = backdrop.asMiuixLayerBackdrop() ?: backdrop.asMiuixBackdrop() ?: return null
    val isDark = LocalMeowDarkTheme.current
    return modifier.glassPanel(
        backdrop = glass,
        shape = FloatingGlassShape,
        style = GlassDefaults.style(isDark),
        material = GlassNavigationBarDefaults.material(),
        stroke = GlassNavigationBarDefaults.stroke(),
        shadow = null,
        shading = false,
    )
}

/**
 * 对齐上游 `AppContent.kt` 的宽屏持久侧栏宿主：
 * - 固定外层 `MiuixScaffold` + `Row` + `Box` 槽位，无论切换 `Miuix` ↔ `Miuix Glass` 还是动态隐藏侧栏
 *   （如进入独立双栏页或窗口收窄），[content] 始终停留在同一组合槽位，不重建路由栈、不触发 `movableContentOf`；
 * - 仅在 Glass 激活且存在悬浮侧栏或弹窗/菜单打开期间才录制单份 `railBackdrop`。
 */
@Composable
internal fun GlassPersistentRailHost(
    rail: (@Composable () -> Unit)?,
    glassActive: Boolean,
    modifier: Modifier,
    content: @Composable () -> Unit,
) {
    val blurExt = LocalMeowConfig.current.blur
    val surfaceColor = MiuixTheme.colorScheme.surface
    val overlayTracker = remember { MeowOverlayBackdropTracker() }
    val topLayer = remember { MeowTopLayerState() }
    val railBackdrop = if (glassActive) blurExt?.rememberBackdrop(surfaceColor) else null
    val captureBackdrop = glassActive && railBackdrop != null && (rail != null || overlayTracker.isActive)
    val railHost =
        remember {
            MeowOverlayRailHostState().apply { persistentAcrossRoutes = true }
        }
    val hasPlainRail = rail != null && !glassActive
    val hasGlassRail = rail != null && glassActive

    CompositionLocalProvider(
        LocalMeowInsidePersistentRailHost provides true,
        LocalMeowOverlayRailHost provides (if (hasGlassRail) railHost else null),
        LocalMeowOverlayRailBackdropHandle provides railBackdrop,
        LocalMeowOverlayBackdropHandle provides railBackdrop,
        LocalMeowOverlayBackdropTracker provides overlayTracker,
        LocalMeowTopLayer provides topLayer,
    ) {
        MiuixScaffold(
            modifier = modifier.then(if (glassActive) Modifier.background(surfaceColor) else Modifier),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0),
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Row(modifier = Modifier.fillMaxSize()) {
                    if (hasPlainRail) {
                        rail()
                    }
                    Box(
                        modifier =
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .then(
                                    if (hasPlainRail) {
                                        Modifier.consumeWindowInsets(
                                            WindowInsets.safeDrawing.only(WindowInsetsSides.Start),
                                        )
                                    } else {
                                        Modifier
                                    },
                                ).clipToBounds(),
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxSize()
                                    .then(
                                        if (captureBackdrop && blurExt != null) {
                                            blurExt.captureBackdrop(Modifier, railBackdrop)
                                        } else {
                                            Modifier
                                        },
                                    ),
                        ) {
                            content()
                        }
                        if (hasGlassRail) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                rail()
                            }
                        }
                    }
                }
                MeowTopLayerHost(topLayer)
            }
        }
    }
}

@Composable
internal fun GlassNavigationRailContent(
    items: List<MeowNavigationItem>,
    selectedIndex: Int,
    onSelectItem: (Int) -> Unit,
    modifier: Modifier,
    state: MeowNavigationRailState?,
    expandContentDescription: String,
    collapseContentDescription: String,
    railBackdrop: MeowBackdropHandle?,
    secondaryItems: List<MeowNavigationItem>,
    selectedSecondaryIndex: Int,
    onSelectSecondaryItem: ((Int) -> Unit)?,
) {
    val isDark = LocalMeowDarkTheme.current
    val glassBackdrop = railBackdrop.asMiuixLayerBackdrop() ?: railBackdrop.asMiuixBackdrop()
    val initialExpanded = remember { state?.isExpanded ?: false }
    val glassState = rememberGlassNavigationRailState(initialExpanded = initialExpanded)
    if (state != null) {
        LaunchedEffect(state, glassState) {
            snapshotFlow { glassState.expanded }.collect { state.syncExpanded(it) }
        }
        LaunchedEffect(state, glassState) {
            snapshotFlow { state.isExpanded }.collect { expanded ->
                if (glassState.expanded != expanded) {
                    glassState.expanded = expanded
                }
            }
        }
    }

    val safeTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val railHost = LocalMeowOverlayRailHost.current
    if (railHost != null) {
        val startProvider =
            remember(glassState) {
                {
                    (GlassNavigationRailDefaults.Margin + GlassNavigationRailDefaults.ExpandedWidth) *
                        glassState.progress
                }
            }
        val titleAlphaProvider = remember(glassState) { { glassState.progress } }
        val collapsedStartProvider =
            remember(glassState) {
                {
                    if (!glassState.expanded && glassState.collapsedWidth > 0.dp) {
                        glassState.collapsedStart
                    } else {
                        Dp.Unspecified
                    }
                }
            }
        val searchTopProvider =
            remember(glassState, safeTop) {
                {
                    val railInset = (GlassNavigationRailDefaults.MinTopInset - safeTop).coerceAtLeast(0.dp)
                    val capsuleBottom =
                        railInset +
                            GlassNavigationRailDefaults.CollapsedTop +
                            GlassNavigationRailDefaults.CollapsedHeight
                    (capsuleBottom + 4.dp) * (1f - glassState.progress)
                }
            }
        val isExpanded = glassState.expanded
        SideEffect {
            if (railHost.overlayStartDp !== startProvider) {
                railHost.overlayStartDp = startProvider
            }
            if (railHost.titleAlpha !== titleAlphaProvider) {
                railHost.titleAlpha = titleAlphaProvider
            }
            if (railHost.collapsedStart !== collapsedStartProvider) {
                railHost.collapsedStart = collapsedStartProvider
            }
            if (railHost.searchTopDp !== searchTopProvider) {
                railHost.searchTopDp = searchTopProvider
            }
            if (railHost.isExpanded != isExpanded) {
                railHost.isExpanded = isExpanded
            }
        }
        DisposableEffect(railHost) {
            onDispose {
                railHost.overlayStartDp = { 0.dp }
                railHost.titleAlpha = { 1f }
                railHost.collapsedStart = { Dp.Unspecified }
                railHost.searchTopDp = { 0.dp }
                railHost.isExpanded = false
            }
        }
    }

    val resolvedPrimaryIcons =
        items.mapIndexed { index, item ->
            item.resolveIcon(selected = index == selectedIndex).rememberImageVector()
        }
    val glassItems =
        remember(items, resolvedPrimaryIcons) {
            items.mapIndexed { index, item ->
                GlassNavigationItem(
                    icon = resolvedPrimaryIcons[index],
                    label = item.label,
                    contentDescription = item.label,
                    badge =
                        item.badge?.takeIf(String::isNotEmpty)?.let { badgeText ->
                            { MiuixBadge { MiuixText(badgeText) } }
                        },
                )
            }
        }
    val resolvedSecondaryIcons =
        secondaryItems.mapIndexed { index, item ->
            item.resolveIcon(selected = index == selectedSecondaryIndex).rememberImageVector()
        }
    val glassSecondaryItems =
        remember(secondaryItems, resolvedSecondaryIcons) {
            secondaryItems.mapIndexed { index, item ->
                GlassNavigationItem(
                    icon = resolvedSecondaryIcons[index],
                    label = item.label,
                    contentDescription = item.label,
                    badge =
                        item.badge?.takeIf(String::isNotEmpty)?.let { badgeText ->
                            { MiuixBadge { MiuixText(badgeText) } }
                        },
                )
            }
        }
    val combinedSelectedIndex =
        when {
            selectedIndex in items.indices -> selectedIndex
            selectedSecondaryIndex in secondaryItems.indices -> items.size + selectedSecondaryIndex
            else -> -1
        }

    GlassNavigationRail(
        items = glassItems,
        selectedIndex = combinedSelectedIndex,
        onSelect = { index ->
            if (index < items.size) {
                onSelectItem(index)
            } else {
                onSelectSecondaryItem?.invoke(index - items.size)
            }
        },
        backdrop = glassBackdrop,
        modifier = modifier,
        state = glassState,
        secondaryItems = glassSecondaryItems,
        showToggle = state != null,
        style = GlassDefaults.style(isDark),
        expandContentDescription = expandContentDescription,
        collapseContentDescription = collapseContentDescription,
    )
}
