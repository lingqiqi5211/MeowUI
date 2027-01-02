package io.github.lingqiqi5211.meowui.component

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import io.github.lingqiqi5211.meowui.spi.LocalMeowThemeSuite

enum class MeowTipStyle {
    Info,
    Success,
    Warning,
    Error,
}

@Composable
fun MeowTip(
    message: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    style: MeowTipStyle = MeowTipStyle.Info,
    icon: MeowIconSpec? = null,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    actionModifier: Modifier = Modifier,
    showIcon: Boolean = true,
    onDismissRequest: (() -> Unit)? = null,
    dismissContentDescription: String? = null,
) {
    MeowTip(
        modifier = modifier,
        title = title,
        style = style,
        icon = icon,
        actionText = actionText,
        onAction = onAction,
        actionModifier = actionModifier,
        showIcon = showIcon,
        onDismissRequest = onDismissRequest,
        dismissContentDescription = dismissContentDescription,
    ) {
        LocalMeowThemeSuite.current.feedback.TipText(message)
    }
}

@Composable
fun MeowTip(
    message: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    style: MeowTipStyle = MeowTipStyle.Info,
    icon: ImageVector?,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    actionModifier: Modifier = Modifier,
    showIcon: Boolean = true,
    onDismissRequest: (() -> Unit)? = null,
    dismissContentDescription: String? = null,
) {
    MeowTip(
        message = message,
        modifier = modifier,
        title = title,
        style = style,
        icon = icon?.let { MeowIconSpec.same(it) },
        actionText = actionText,
        onAction = onAction,
        actionModifier = actionModifier,
        showIcon = showIcon,
        onDismissRequest = onDismissRequest,
        dismissContentDescription = dismissContentDescription,
    )
}

@Composable
fun MeowTip(
    modifier: Modifier = Modifier,
    title: String? = null,
    style: MeowTipStyle = MeowTipStyle.Info,
    icon: MeowIconSpec? = null,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    actionModifier: Modifier = Modifier,
    showIcon: Boolean = true,
    onDismissRequest: (() -> Unit)? = null,
    dismissContentDescription: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    require(actionText == null || onAction != null) {
        "onAction is required when actionText is provided"
    }
    require(onDismissRequest == null || !dismissContentDescription.isNullOrBlank()) {
        "dismissContentDescription is required when onDismissRequest is provided"
    }
    val resolvedIcon =
        when {
            !showIcon -> null
            icon != null -> icon.resolveCurrentOrNull()?.rememberPainter()
            else -> rememberVectorPainter(style.defaultIcon())
        }
    val resolvedTitle = title?.takeIf(String::isNotBlank)

    LocalMeowThemeSuite.current.feedback.Tip(
        modifier = modifier,
        title = resolvedTitle,
        style = style,
        icon = resolvedIcon,
        actionText = actionText,
        onAction = onAction,
        actionModifier = actionModifier,
        onDismissRequest = onDismissRequest,
        dismissContentDescription = dismissContentDescription,
        content = content,
    )
}

@Composable
fun MeowTip(
    modifier: Modifier = Modifier,
    title: String? = null,
    style: MeowTipStyle = MeowTipStyle.Info,
    icon: ImageVector?,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    actionModifier: Modifier = Modifier,
    showIcon: Boolean = true,
    onDismissRequest: (() -> Unit)? = null,
    dismissContentDescription: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    MeowTip(
        modifier = modifier,
        title = title,
        style = style,
        icon = icon?.let { MeowIconSpec.same(it) },
        actionText = actionText,
        onAction = onAction,
        actionModifier = actionModifier,
        showIcon = showIcon,
        onDismissRequest = onDismissRequest,
        dismissContentDescription = dismissContentDescription,
        content = content,
    )
}

@Composable
@ReadOnlyComposable
private fun MeowTipStyle.defaultIcon(): ImageVector {
    val icons = LocalMeowThemeSuite.current.icons
    return when (this) {
        MeowTipStyle.Info -> icons.info
        MeowTipStyle.Success -> icons.success
        MeowTipStyle.Warning -> icons.warning
        MeowTipStyle.Error -> icons.error
    }
}
