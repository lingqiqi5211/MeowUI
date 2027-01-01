package io.github.lingqiqi5211.meowui.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.spi.LocalMeowScaffoldContentPadding
import io.github.lingqiqi5211.meowui.spi.LocalMeowThemeSuite

@Composable
fun MeowPullToRefresh(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    refreshTexts: List<String> = emptyList(),
    scaffoldPadding: PaddingValues = LocalMeowScaffoldContentPadding.current,
    content: @Composable () -> Unit,
) {
    val indicatorTopPadding =
        scaffoldPadding.calculateTopPadding() + contentPadding.calculateTopPadding()
    LocalMeowThemeSuite.current.layout.PullToRefresh(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier,
        contentPadding = contentPadding,
        indicatorTopPadding = indicatorTopPadding,
        refreshTexts = refreshTexts,
        content = content,
    )
}
