package io.github.lingqiqi5211.meowui.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier

/**
 * A small-page-count top-level navigation shell.
 *
 * This combines [MeowScaffold], [MeowNavigationBar] (or [navigationRail] on wider layouts) and
 * [MeowNavigationPager] without introducing another navigation state or animation implementation.
 * [content] receives the page index and the scaffold padding. Pages are identified by their index;
 * use this for a stable set of tabs, not dynamically reordered pages.
 *
 * Each item's [MeowNavigationItem.pageTitle] overrides its [MeowNavigationItem.label] in the top
 * bar (for example, an app name on the home page). [subtitle] and [actionItems] receive the active
 * page index so pages can provide different top-bar actions or subtitles. When [navigationRail] is
 * provided, it replaces the bottom bar and receives the active index and selection callback.
 * [overlayContent] is composed once inside the scaffold, outside the pager, for sheets and overlays.
 * [keepPagesAlive] retains all pages by default; turn it off for heavier pages. This does not pause
 * background work inside retained pages. Item enabled flags only control navigation-bar actions.
 */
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
    content: @Composable (page: Int, padding: PaddingValues) -> Unit,
) {
    require(items.isNotEmpty()) { "items must not be empty" }

    val pagerState = rememberPagerState(pageCount = { items.size })
    val selection = rememberMeowNavigationSelection(pagerState, onPageSettled)
    val selectPage =
        remember(selection) {
            { index: Int -> selection.select(index) }
        }
    // A shrinking page list can briefly leave the restored selection at its old index.
    val selectedIndex = selection.index.coerceIn(items.indices)
    val activeItem = items[selectedIndex]

    MeowScaffold(
        title = activeItem.pageTitle ?: activeItem.label,
        subtitle = subtitle(selectedIndex),
        modifier = modifier,
        actionItems = actionItems(selectedIndex),
        bottomBar = {
            if (navigationRail == null) {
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
            selection = selection,
            keepPagesAlive = keepPagesAlive,
        ) { page ->
            content(page, padding)
        }
        overlayContent()
    }
}
