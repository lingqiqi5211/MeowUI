package io.github.lingqiqi5211.meowui.component

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import io.github.lingqiqi5211.meowui.spi.LocalMeowScaffoldContentPadding
import io.github.lingqiqi5211.meowui.spi.LocalMeowThemeSuite
import io.github.lingqiqi5211.meowui.theme.MeowTheme

object MeowPreferenceScreenDefaults {
    @Composable
    fun contentPadding(): PaddingValues =
        LocalMeowThemeSuite.current.preference.defaultScreenContentPadding(MeowTheme.dimensions)
}

@Composable
fun MeowPreferenceScreen(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = MeowPreferenceScreenDefaults.contentPadding(),
    scaffoldPadding: PaddingValues = LocalMeowScaffoldContentPadding.current,
    content: @Composable ColumnScope.() -> Unit,
) {
    val layoutDirection = LocalLayoutDirection.current
    val mergedPadding =
        PaddingValues(
            start =
                contentPadding.calculateStartPadding(layoutDirection) +
                    scaffoldPadding.calculateStartPadding(layoutDirection),
            top = contentPadding.calculateTopPadding() + scaffoldPadding.calculateTopPadding(),
            end =
                contentPadding.calculateEndPadding(layoutDirection) +
                    scaffoldPadding.calculateEndPadding(layoutDirection),
            bottom = contentPadding.calculateBottomPadding() + scaffoldPadding.calculateBottomPadding(),
        )

    LocalMeowThemeSuite.current.preference.PreferenceScreen(
        modifier = modifier.meowScaffoldScroll(),
        mergedPadding = mergedPadding,
        content = content,
    )
}

@Composable
fun MeowPreferencePage(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String = "",
    onBackClick: (() -> Unit)? = null,
    navigationModifier: Modifier = Modifier,
    navigationIcon: (@Composable () -> Unit)? = null,
    actionItems: List<MeowTopBarAction> = emptyList(),
    bottomBar: @Composable () -> Unit = {},
    navigationRail: (@Composable () -> Unit)? = null,
    floatingActionButton: @Composable () -> Unit = {},
    snackbarState: MeowSnackbarState? = null,
    effect: MeowScaffoldEffect = MeowScaffoldEffect(),
    backContentDescription: String = "Back",
    content: @Composable ColumnScope.() -> Unit,
) {
    MeowScaffold(
        title = title,
        modifier = modifier,
        subtitle = subtitle,
        onBackClick = onBackClick,
        navigationModifier = navigationModifier,
        navigationIcon = navigationIcon,
        actionItems = actionItems,
        bottomBar = bottomBar,
        navigationRail = navigationRail,
        floatingActionButton = floatingActionButton,
        snackbarState = snackbarState,
        effect = effect,
        backContentDescription = backContentDescription,
    ) { _ ->
        MeowPreferenceScreen(content = content)
    }
}
