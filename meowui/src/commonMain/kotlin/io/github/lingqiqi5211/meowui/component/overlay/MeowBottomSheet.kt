package io.github.lingqiqi5211.meowui.component

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import io.github.lingqiqi5211.meowui.spi.LocalMeowOnSheet
import io.github.lingqiqi5211.meowui.spi.LocalMeowThemeSuite

@Composable
fun MeowBottomSheet(
    show: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "",
    startAction: (@Composable () -> Unit)? = null,
    endAction: (@Composable () -> Unit)? = null,
    fullHeight: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    LocalMeowThemeSuite.current.overlay.BottomSheet(
        show = show,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        title = title,
        startAction = startAction,
        endAction = endAction,
        fullHeight = fullHeight,
    ) {
        CompositionLocalProvider(LocalMeowOnSheet provides true) {
            content()
        }
    }
}
