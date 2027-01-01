package io.github.lingqiqi5211.meowui.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier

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
