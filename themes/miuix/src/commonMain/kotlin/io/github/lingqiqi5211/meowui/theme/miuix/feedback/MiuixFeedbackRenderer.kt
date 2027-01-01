package io.github.lingqiqi5211.meowui.theme.miuix.feedback

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.lingqiqi5211.meowui.component.MeowSnackbarResult
import io.github.lingqiqi5211.meowui.component.MeowTipStyle
import io.github.lingqiqi5211.meowui.spi.LocalMeowBackdropHandle
import io.github.lingqiqi5211.meowui.spi.MeowFeedbackRenderer
import io.github.lingqiqi5211.meowui.spi.MeowSnackbarDriver
import io.github.lingqiqi5211.meowui.theme.LocalMeowContentColor
import io.github.lingqiqi5211.meowui.theme.LocalMeowTextStyle
import io.github.lingqiqi5211.meowui.theme.MeowTheme
import io.github.lingqiqi5211.meowui.theme.miuix.MiuixIconCatalog
import io.github.lingqiqi5211.meowui.theme.miuix.currentActiveGlass
import io.github.lingqiqi5211.meowui.theme.miuix.meowMiuixCardContainerColor
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.basic.Button as MiuixButton
import top.yukonga.miuix.kmp.basic.ButtonDefaults as MiuixButtonDefaults
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.CardColors as MiuixCardColors
import top.yukonga.miuix.kmp.basic.CardDefaults as MiuixCardDefaults
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator as MiuixCircularProgressIndicator
import top.yukonga.miuix.kmp.basic.FloatingActionButton as MiuixFloatingActionButton
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.IconButton as MiuixIconButton
import top.yukonga.miuix.kmp.basic.SnackbarHost as MiuixSnackbarHost
import top.yukonga.miuix.kmp.basic.SnackbarHostState as MiuixSnackbarHostState
import top.yukonga.miuix.kmp.basic.SnackbarResult as MiuixSnackbarResult
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.basic.TextButton as MiuixTextButton
import top.yukonga.miuix.kmp.theme.LocalContentColor as MiuixLocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme

private val MiuixListGap = 8.dp
private val LoadingIndicatorSize = 40.dp

private val TipPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp)
private val TipContentSpacing = 6.dp
private val TipUntitledBodyTopOffset = 4.dp
private val TipIconSpacing = 12.dp
private val TipIconSize = 20.dp
private val TipCloseButtonSize = 36.dp
private val TipCloseIconSize = 18.dp
private val TipMiuixActionPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)

private val EmptyStateHorizontalPadding = 24.dp
private val EmptyStateVerticalPadding = 32.dp
private val EmptyStateTextSpacing = 6.dp
private val EmptyStateActionSpacing = 16.dp
private val EmptyStateMaxTextWidth = 320.dp

@Stable
internal class MiuixSnackbarDriver : MeowSnackbarDriver {
    var hostState by mutableStateOf(MiuixSnackbarHostState())
        private set

    override suspend fun show(
        message: String,
        actionLabel: String?,
    ): MeowSnackbarResult {
        val host = hostState
        val result =
            try {
                host.showSnackbar(message = message, actionLabel = actionLabel)
            } finally {
                // 上游 showSnackbar 的 await 取消不会自动关闭已插入队列的条目。
                withContext(NonCancellable) { host.newestSnackbarData()?.dismiss() }
            }
        return if (result == MiuixSnackbarResult.ActionPerformed) {
            MeowSnackbarResult.ActionPerformed
        } else {
            MeowSnackbarResult.Dismissed
        }
    }

    override fun onDeactivated() {
        hostState = MiuixSnackbarHostState()
    }

    override val currentMessage: String?
        get() = kotlinx.coroutines.runBlocking { hostState.newestSnackbarData()?.visuals?.message }

    override suspend fun dismissCurrent() {
        hostState.newestSnackbarData()?.dismiss()
    }
}

internal object MiuixFeedbackRenderer : MeowFeedbackRenderer {
    @Composable
    override fun Card(
        modifier: Modifier,
        index: Int,
        count: Int,
        containerColor: Color,
        contentColor: Color,
        contentPadding: PaddingValues,
        onClick: (() -> Unit)?,
        onLongClick: (() -> Unit)?,
        content: @Composable ColumnScope.() -> Unit,
    ) {
        val spacing = if (index < count - 1) MiuixListGap else 0.dp
        val outerModifier =
            modifier
                .fillMaxWidth()
                .padding(bottom = spacing)
        val colors =
            MiuixCardDefaults.defaultColors(
                color = containerColor.takeOrElse { meowMiuixCardContainerColor() },
            )
        val resolvedContentColor =
            contentColor.takeOrElse { MiuixTheme.colorScheme.onSurface }
        MiuixCard(
            modifier = outerModifier,
            insideMargin = contentPadding,
            colors = colors,
            onClick = onClick,
            onLongPress = onLongClick,
        ) {
            CompositionLocalProvider(
                MiuixLocalContentColor provides resolvedContentColor,
                LocalMeowContentColor provides resolvedContentColor,
            ) {
                Column(content = content)
            }
        }
    }

    @Composable
    override fun TipText(message: String) {
        MiuixText(
            text = message,
            style = MeowTheme.typography.summary,
        )
    }

    @Composable
    override fun Tip(
        modifier: Modifier,
        title: String?,
        style: MeowTipStyle,
        icon: ImageVector?,
        actionText: String?,
        onAction: (() -> Unit)?,
        actionModifier: Modifier,
        onDismissRequest: (() -> Unit)?,
        dismissContentDescription: String?,
        content: @Composable ColumnScope.() -> Unit,
    ) {
        val colors = miuixTipColors(style)
        MiuixCard(
            modifier = modifier.fillMaxWidth(),
            insideMargin = TipPadding,
            colors =
                MiuixCardColors(
                    color = colors.container,
                    contentColor = colors.content,
                ),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(TipContentSpacing)) {
                if (icon != null || title != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        icon?.let {
                            MiuixIcon(
                                imageVector = it,
                                contentDescription = null,
                                modifier = Modifier.size(TipIconSize),
                                tint = colors.accent,
                            )
                            Spacer(Modifier.width(TipIconSpacing))
                        }
                        if (title != null) {
                            MiuixText(
                                text = title,
                                modifier = Modifier.weight(1f),
                                color = colors.content,
                                style = MeowTheme.typography.title,
                            )
                        } else {
                            Spacer(Modifier.weight(1f))
                        }
                        if (onDismissRequest != null && dismissContentDescription != null) {
                            MiuixTipCloseButton(
                                onClick = onDismissRequest,
                                contentDescription = dismissContentDescription,
                                tint = colors.content,
                            )
                        }
                    }
                    MiuixTipBody(
                        color = colors.body,
                        content = content,
                    )
                } else if (onDismissRequest != null && dismissContentDescription != null) {
                    Row(verticalAlignment = Alignment.Top) {
                        Box(
                            modifier =
                                Modifier
                                    .weight(1f)
                                    .padding(top = TipUntitledBodyTopOffset),
                        ) {
                            MiuixTipBody(
                                color = colors.body,
                                content = content,
                            )
                        }
                        MiuixTipCloseButton(
                            onClick = onDismissRequest,
                            contentDescription = dismissContentDescription,
                            tint = colors.content,
                        )
                    }
                } else {
                    MiuixTipBody(
                        color = colors.body,
                        content = content,
                    )
                }
                if (actionText != null && onAction != null) {
                    MiuixTextButton(
                        text = actionText,
                        onClick = onAction,
                        modifier = actionModifier.align(Alignment.End),
                        cornerRadius = 8.dp,
                        minWidth = 0.dp,
                        minHeight = 32.dp,
                        insideMargin = TipMiuixActionPadding,
                        colors =
                            MiuixButtonDefaults.textButtonColors(
                                color = Color.Transparent,
                                disabledColor = Color.Transparent,
                                textColor = colors.accent,
                            ),
                        textStyle = MeowTheme.typography.title.copy(fontSize = 14.sp),
                    )
                }
            }
        }
    }

    @Composable
    override fun EmptyState(
        title: String,
        modifier: Modifier,
        message: String?,
        icon: ImageVector?,
        actionText: String?,
        onAction: (() -> Unit)?,
        actionModifier: Modifier,
    ) {
        Column(
            modifier =
                modifier
                    .fillMaxWidth()
                    .padding(horizontal = EmptyStateHorizontalPadding, vertical = EmptyStateVerticalPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            MiuixText(
                text = title,
                modifier = Modifier.widthIn(max = EmptyStateMaxTextWidth),
                color = MiuixTheme.colorScheme.onSurface,
                style = MeowTheme.typography.title,
                textAlign = TextAlign.Center,
            )
            message?.let {
                Spacer(Modifier.height(EmptyStateTextSpacing))
                MiuixText(
                    text = it,
                    modifier = Modifier.widthIn(max = EmptyStateMaxTextWidth),
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    style = MeowTheme.typography.summary,
                    textAlign = TextAlign.Center,
                )
            }
            if (actionText != null && onAction != null) {
                Spacer(Modifier.height(EmptyStateActionSpacing))
                MiuixButton(
                    onClick = onAction,
                    modifier = actionModifier,
                ) {
                    MiuixText(
                        text = actionText,
                        style = MeowTheme.typography.button,
                    )
                }
            }
        }
    }

    @Composable
    override fun Fab(
        icon: ImageVector,
        contentDescription: String,
        onClick: () -> Unit,
        modifier: Modifier,
    ) {
        val glass = currentActiveGlass()
        val backdrop = LocalMeowBackdropHandle.current
        if (glass != null && backdrop != null && glass.hasLayerBackdrop(backdrop)) {
            glass.Fab(
                icon = icon,
                contentDescription = contentDescription,
                onClick = onClick,
                modifier = modifier,
                backdrop = backdrop,
            )
            return
        }
        MiuixFloatingActionButton(
            onClick = onClick,
            modifier = modifier,
        ) {
            MiuixIcon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = MeowTheme.colors.onPrimary,
            )
        }
    }

    @Composable
    override fun LoadingIndicator(modifier: Modifier) {
        MiuixCircularProgressIndicator(
            modifier = modifier,
            size = LoadingIndicatorSize,
        )
    }

    @Composable
    override fun Icon(
        imageVector: ImageVector,
        contentDescription: String?,
        modifier: Modifier,
        tint: Color,
    ) {
        MiuixIcon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            modifier = modifier,
            tint = tint.takeIf { it != Color.Unspecified } ?: MiuixLocalContentColor.current,
        )
    }

    @Composable
    override fun SnackbarHost(driver: MeowSnackbarDriver) {
        val miuixDriver = driver as? MiuixSnackbarDriver ?: return
        MiuixSnackbarHost(state = miuixDriver.hostState)
    }
}

@Composable
private fun MiuixTipCloseButton(
    onClick: () -> Unit,
    contentDescription: String,
    tint: Color,
) {
    MiuixIconButton(
        onClick = onClick,
        modifier = Modifier.size(TipCloseButtonSize),
    ) {
        MiuixIcon(
            imageVector = MiuixIconCatalog.close,
            contentDescription = contentDescription,
            modifier = Modifier.size(TipCloseIconSize),
            tint = tint.copy(alpha = 0.80f),
        )
    }
}

@Composable
private fun MiuixTipBody(
    color: Color,
    content: @Composable ColumnScope.() -> Unit,
) {
    CompositionLocalProvider(
        MiuixLocalContentColor provides color,
        LocalMeowContentColor provides color,
        LocalMeowTextStyle provides MeowTheme.typography.summary.copy(color = Color.Unspecified),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(TipContentSpacing),
            content = content,
        )
    }
}

private data class MiuixTipColors(
    val container: Color,
    val content: Color,
    val body: Color,
    val accent: Color,
)

@Composable
private fun miuixTipColors(style: MeowTipStyle): MiuixTipColors {
    val colors = MiuixTheme.colorScheme
    return when (style) {
        MeowTipStyle.Info -> {
            MiuixTipColors(
                container = colors.surfaceContainer,
                content = colors.onSurface,
                body = colors.onSurfaceVariantSummary,
                accent = colors.primary,
            )
        }

        MeowTipStyle.Success -> {
            MiuixTipColors(
                container = colors.primaryContainer,
                content = colors.onPrimaryContainer,
                body = colors.onPrimaryContainer,
                accent = colors.onPrimaryContainer,
            )
        }

        MeowTipStyle.Warning -> {
            MiuixTipColors(
                container = colors.secondaryVariant,
                content = colors.onSecondaryVariant,
                body = colors.onSecondaryVariant,
                accent = colors.onSecondaryVariant,
            )
        }

        MeowTipStyle.Error -> {
            MiuixTipColors(
                container = colors.errorContainer,
                content = colors.onErrorContainer,
                body = colors.onErrorContainer,
                accent = colors.onErrorContainer,
            )
        }
    }
}
