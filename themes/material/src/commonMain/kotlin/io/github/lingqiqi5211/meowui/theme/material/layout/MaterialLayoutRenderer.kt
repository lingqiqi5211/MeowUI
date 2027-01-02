package io.github.lingqiqi5211.meowui.theme.material

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.Dp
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
import io.github.lingqiqi5211.meowui.spi.LocalMeowScaffoldEffect
import io.github.lingqiqi5211.meowui.spi.LocalMeowScrollContext
import io.github.lingqiqi5211.meowui.spi.MeowBackdropHandle
import io.github.lingqiqi5211.meowui.spi.MeowLayoutRenderer
import io.github.lingqiqi5211.meowui.spi.MeowScrollContext
import io.github.lingqiqi5211.meowui.theme.MeowBlur
import androidx.compose.material3.Icon as MaterialIcon
import androidx.compose.material3.IconButton as MaterialIconButton
import androidx.compose.material3.LargeFlexibleTopAppBar as MaterialLargeFlexibleTopAppBar
import androidx.compose.material3.Scaffold as MaterialScaffold
import androidx.compose.material3.Text as MaterialText
import androidx.compose.material3.TextButton as MaterialTextButton
import androidx.compose.material3.TopAppBarScrollBehavior as MaterialTopAppBarScrollBehavior
import androidx.compose.material3.pulltorefresh.PullToRefreshBox as MaterialPullToRefreshBox

/**
 * Material 3 Expressive 页面外壳、大标题顶栏、锚定菜单与下拉刷新渲染实现。
 */
internal object MaterialLayoutRenderer : MeowLayoutRenderer {
    @OptIn(ExperimentalMaterial3Api::class)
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
        val scrollBehavior =
            TopAppBarDefaults.exitUntilCollapsedScrollBehavior(
                rememberTopAppBarState(),
            )
        CompositionLocalProvider(
            LocalMeowScrollContext provides
                MeowScrollContext(
                    nestedScrollConnection = scrollBehavior.nestedScrollConnection,
                    nativeScrollBehavior = scrollBehavior,
                ),
        ) {
            MaterialScaffold(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                contentWindowInsets = WindowInsets.safeDrawing,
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

    @OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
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
            LocalMeowScrollContext.current.nativeScrollBehavior as? MaterialTopAppBarScrollBehavior
        val backdrop = LocalMeowBackdropHandle.current
        val blurExt = if (MeowBlur.isBlurActive()) LocalMeowConfig.current.blur else null
        val useBlur = blurExt != null && backdrop != null
        val effectModifier = modifier.then(effect.topBarModifier)

        val resolvedNavigationIcon: (@Composable () -> Unit)? =
            navigationIcon
                ?: onBackClick?.let { back ->
                    {
                        MaterialIconButton(onClick = back, modifier = navigationModifier) {
                            MaterialIcon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = backContentDescription,
                            )
                        }
                    }
                }

        val baseColor =
            effect.topBarContainerColor
                ?: MaterialTheme.colorScheme.surfaceContainer
        val containerColor = if (useBlur) Color.Transparent else baseColor
        val colors =
            TopAppBarDefaults.topAppBarColors(
                containerColor = containerColor,
                scrolledContainerColor = containerColor,
            )
        val barModifier =
            if (useBlur) {
                blurExt.drawFrostedSurface(
                    modifier = effectModifier,
                    handle = backdrop,
                    shape = RectangleShape,
                    surfaceColor = baseColor,
                )
            } else {
                effectModifier
            }

        MaterialLargeFlexibleTopAppBar(
            title = { MaterialText(title) },
            modifier = barModifier,
            subtitle =
                normalizedSubtitle.takeIf(String::isNotBlank)?.let { text ->
                    { MaterialText(text) }
                },
            navigationIcon = { resolvedNavigationIcon?.invoke() },
            actions = {
                actionItems.forEach { MaterialTopBarAction(it) }
            },
            colors = colors,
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
        MaterialAnchoredMenu(
            expanded = expanded,
            onDismissRequest = onDismissRequest,
            groups = groups,
            cascade = cascade,
            collapseOnSelection = collapseOnSelection,
        )
    }

    @OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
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
        val state = rememberPullToRefreshState()
        val haptics = rememberMeowHaptics()
        val refreshing by rememberUpdatedState(isRefreshing)
        LaunchedEffect(state) {
            snapshotFlow { state.distanceFraction >= 1f }.collect { reached ->
                if (reached && !refreshing) haptics.thresholdReached()
            }
        }
        MaterialPullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = modifier,
            state = state,
            indicator = {
                PullToRefreshDefaults.LoadingIndicator(
                    state = state,
                    isRefreshing = isRefreshing,
                    modifier =
                        Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = indicatorTopPadding),
                )
            },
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
private fun MaterialTopBarAction(action: MeowTopBarAction) {
    when (action) {
        is MeowTopBarAction.Icon -> {
            MaterialIconButton(
                onClick = action.onClick,
                modifier = action.modifier,
                enabled = action.enabled,
            ) {
                MaterialIcon(
                    painter = action.icon.resolveCurrentRequired().rememberPainter(),
                    contentDescription = action.contentDescription,
                )
            }
        }

        is MeowTopBarAction.Text -> {
            MaterialTextButton(
                onClick = action.onClick,
                modifier = action.modifier,
                enabled = action.enabled,
            ) {
                MaterialText(action.text)
            }
        }

        is MeowTopBarAction.Menu -> {
            var expanded by remember { mutableStateOf(false) }
            val groups = action.resolvedGroups
            val haptics = rememberMeowHaptics()

            MaterialIconButton(
                onClick = {
                    haptics.menuOpened()
                    expanded = true
                },
                modifier = action.modifier,
                enabled = action.enabled && groups.isNotEmpty(),
            ) {
                MaterialIcon(
                    painter = action.icon.resolveCurrentRequired().rememberPainter(),
                    contentDescription = action.contentDescription,
                )
                MaterialAnchoredMenu(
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
