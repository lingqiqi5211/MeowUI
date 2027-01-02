package io.github.lingqiqi5211.meowui.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import io.github.lingqiqi5211.meowui.spi.LocalMeowDeferRailStartInset
import io.github.lingqiqi5211.meowui.spi.LocalMeowOverlayRailHost
import io.github.lingqiqi5211.meowui.spi.LocalMeowScaffoldScrollPageKey
import io.github.lingqiqi5211.meowui.theme.MeowNavigationTransition

@Composable
fun MeowNavigationScaffold(
    items: List<MeowNavigationItem>,
    modifier: Modifier = Modifier,
    subtitle: (page: Int) -> String = { "" },
    actionItems: (page: Int) -> List<MeowTopBarAction> = { emptyList() },
    navigationBarStyle: MeowNavigationBarStyle = MeowNavigationBarStyle.Standard,
    showFloatingLabels: Boolean = true,
    navigationRail: (@Composable (selectedIndex: Int, onItemSelected: (Int) -> Unit) -> Unit)? = null,
    floatingActionButton: @Composable (page: Int) -> Unit = {},
    keepPagesAlive: Boolean = true,
    snackbarState: MeowSnackbarState? = null,
    effect: MeowScaffoldEffect = MeowScaffoldEffect(),
    onPageSettled: (Int) -> Unit = {},
    overlayContent: @Composable () -> Unit = {},
    selection: MeowNavigationSelection? = null,
    showBottomBar: Boolean = navigationRail == null && LocalMeowOverlayRailHost.current == null,
    transition: MeowNavigationTransition? = null,
    content: @Composable (page: Int, padding: PaddingValues) -> Unit,
) {
    require(items.isNotEmpty()) { "items must not be empty" }

    val resolvedSelection =
        selection
            ?: run {
                val pagerState = rememberPagerState(pageCount = { items.size })
                rememberMeowNavigationSelection(pagerState, onPageSettled, transition = transition)
            }
    if (selection != null) {
        val currentOnPageSettled by rememberUpdatedState(onPageSettled)
        SideEffect {
            selection.overrideTransition = transition
        }
        DisposableEffect(selection) {
            onDispose {
                selection.overrideTransition = null
            }
        }
        LaunchedEffect(selection) {
            val state = selection.pagerState
            var settled = state.currentPage
            snapshotFlow { (selection.selecting || state.isScrollInProgress) to state.currentPage }
                .collect { (scrolling, page) ->
                    if (scrolling) return@collect
                    if (page != settled) {
                        settled = page
                        currentOnPageSettled(page)
                    }
                }
        }
    }
    val selectPage =
        remember(resolvedSelection) {
            { index: Int -> resolvedSelection.select(index) }
        }
    val selectedIndex = resolvedSelection.index.coerceIn(items.indices)
    val activeItem = items[selectedIndex]

    // 悬浮侧栏起始边距交由内层 MeowNavigationPager 按可见页独立施加，避免侧栏变形期间压缩 HorizontalPager 视口触发整页 SubcomposeLayout 重排。
    CompositionLocalProvider(
        LocalMeowDeferRailStartInset provides true,
        LocalMeowScaffoldScrollPageKey provides selectedIndex,
    ) {
        MeowScaffold(
            title = activeItem.pageTitle ?: activeItem.label,
            subtitle = subtitle(selectedIndex),
            modifier = modifier,
            actionItems = actionItems(selectedIndex),
            bottomBar = {
                if (showBottomBar) {
                    MeowNavigationBar(
                        items = items,
                        selectedIndex = selectedIndex,
                        onItemSelected = selectPage,
                        style = navigationBarStyle,
                        showFloatingLabels = showFloatingLabels,
                    )
                }
            },
            navigationRail =
                navigationRail?.let { rail ->
                    { rail(selectedIndex, selectPage) }
                },
            floatingActionButton = { floatingActionButton(selectedIndex) },
            snackbarState = snackbarState,
            effect = effect,
        ) { padding ->
            MeowNavigationPager(
                selection = resolvedSelection,
                keepPagesAlive = keepPagesAlive,
            ) { page ->
                content(page, padding)
            }
            overlayContent()
        }
    }
}
