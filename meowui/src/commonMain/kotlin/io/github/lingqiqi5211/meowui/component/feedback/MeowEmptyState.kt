package io.github.lingqiqi5211.meowui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import io.github.lingqiqi5211.meowui.spi.LocalMeowThemeSuite

@Composable
fun MeowEmptyState(
    title: String,
    modifier: Modifier = Modifier,
    message: String? = null,
    icon: MeowIconSpec? = null,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    actionModifier: Modifier = Modifier,
) {
    require(actionText == null || onAction != null) {
        "onAction is required when actionText is provided"
    }
    val resolvedMessage = message?.takeIf(String::isNotBlank)
    val resolvedIcon = icon?.resolveCurrentOrNull()?.rememberPainter()
    LocalMeowThemeSuite.current.feedback.EmptyState(
        title = title,
        modifier = modifier,
        message = resolvedMessage,
        icon = resolvedIcon,
        actionText = actionText,
        onAction = onAction,
        actionModifier = actionModifier,
    )
}

@Composable
fun MeowEmptyState(
    title: String,
    modifier: Modifier = Modifier,
    message: String? = null,
    icon: ImageVector?,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    actionModifier: Modifier = Modifier,
) {
    MeowEmptyState(
        title = title,
        modifier = modifier,
        message = message,
        icon = icon?.let { MeowIconSpec.same(it) },
        actionText = actionText,
        onAction = onAction,
        actionModifier = actionModifier,
    )
}
