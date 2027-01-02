package io.github.lingqiqi5211.meowui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import io.github.lingqiqi5211.meowui.spi.LocalMeowThemeSuite

@Composable
fun MeowFab(
    icon: MeowIconSpec,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LocalMeowThemeSuite.current.feedback.Fab(
        icon = icon.resolveCurrentRequired().rememberPainter(),
        contentDescription = contentDescription,
        onClick = onClick,
        modifier = modifier,
    )
}

@Composable
fun MeowFab(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MeowFab(
        icon = MeowIconSpec.same(icon),
        contentDescription = contentDescription,
        onClick = onClick,
        modifier = modifier,
    )
}
