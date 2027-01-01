package io.github.lingqiqi5211.meowui.theme.material

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.component.MeowSnackbarResult
import io.github.lingqiqi5211.meowui.component.MeowTipStyle
import io.github.lingqiqi5211.meowui.spi.MeowFeedbackRenderer
import io.github.lingqiqi5211.meowui.spi.MeowSnackbarDriver
import io.github.lingqiqi5211.meowui.theme.LocalMeowContentColor
import io.github.lingqiqi5211.meowui.theme.MeowTheme
import androidx.compose.material3.FilledTonalButton as MaterialFilledTonalButton
import androidx.compose.material3.FloatingActionButton as MaterialFloatingActionButton
import androidx.compose.material3.Icon as MaterialIcon
import androidx.compose.material3.LoadingIndicator as MaterialLoadingIndicator
import androidx.compose.material3.LocalContentColor as MaterialLocalContentColor
import androidx.compose.material3.SnackbarHost as MaterialSnackbarHost
import androidx.compose.material3.SnackbarHostState as MaterialSnackbarHostState
import androidx.compose.material3.SnackbarResult as MaterialSnackbarResult
import androidx.compose.material3.Surface as MaterialSurface
import androidx.compose.material3.Text as MaterialText

internal class MaterialSnackbarDriver : MeowSnackbarDriver {
    val hostState = MaterialSnackbarHostState()

    override suspend fun show(
        message: String,
        actionLabel: String?,
    ): MeowSnackbarResult {
        val result = hostState.showSnackbar(message = message, actionLabel = actionLabel)
        return if (result == MaterialSnackbarResult.ActionPerformed) {
            MeowSnackbarResult.ActionPerformed
        } else {
            MeowSnackbarResult.Dismissed
        }
    }

    override fun onDeactivated() = Unit

    override val currentMessage: String?
        get() = hostState.currentSnackbarData?.visuals?.message

    override suspend fun dismissCurrent() {
        hostState.currentSnackbarData?.dismiss()
    }
}

/**
 * Material 3 Expressive 卡片、提示条、空状态、悬浮操作按钮、形变加载指示器、图标与 Snackbar 宿主渲染实现。
 */
internal object MaterialFeedbackRenderer : MeowFeedbackRenderer {
    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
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
        val spacing = if (index < count - 1) ListItemDefaults.SegmentedGap else 0.dp
        val outerModifier =
            modifier
                .fillMaxWidth()
                .padding(bottom = spacing)
        val color = containerColor.takeOrElse { MaterialTheme.colorScheme.surfaceBright }
        val resolvedContentColor = contentColor.takeOrElse { MaterialTheme.colorScheme.onSurface }
        val shape =
            if (count == 1) {
                MaterialTheme.shapes.extraLarge
            } else {
                ListItemDefaults.segmentedShapes(index, count).shape
            }
        val body: @Composable () -> Unit = {
            CompositionLocalProvider(LocalMeowContentColor provides resolvedContentColor) {
                if (onLongClick != null) {
                    Column(
                        modifier =
                            Modifier
                                .combinedClickable(
                                    onClick = { onClick?.invoke() },
                                    onLongClick = onLongClick,
                                ).padding(contentPadding),
                        content = content,
                    )
                } else {
                    Column(modifier = Modifier.padding(contentPadding), content = content)
                }
            }
        }
        when {
            onLongClick != null -> {
                MaterialSurface(
                    modifier = outerModifier.minimumInteractiveComponentSize(),
                    shape = shape,
                    color = color,
                    contentColor = resolvedContentColor,
                    content = body,
                )
            }

            onClick != null -> {
                MaterialSurface(
                    onClick = onClick,
                    modifier = outerModifier,
                    shape = shape,
                    color = color,
                    contentColor = resolvedContentColor,
                    content = body,
                )
            }

            else -> {
                MaterialSurface(
                    modifier = outerModifier,
                    shape = shape,
                    color = color,
                    contentColor = resolvedContentColor,
                    content = body,
                )
            }
        }
    }

    @Composable
    override fun TipText(message: String) {
        MaterialText(message)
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
        MaterialTipImpl(
            modifier = modifier,
            title = title,
            style = style,
            icon = icon,
            actionText = actionText,
            onAction = onAction,
            actionModifier = actionModifier,
            onDismissRequest = onDismissRequest,
            dismissContentDescription = dismissContentDescription,
            content = content,
        )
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
                    .padding(
                        horizontal = EmptyStateHorizontalPadding,
                        vertical = EmptyStateVerticalPadding,
                    ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            icon?.let {
                Box(
                    modifier =
                        Modifier
                            .size(EmptyStateBadgeSize)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    MaterialIcon(
                        imageVector = it,
                        contentDescription = null,
                        modifier = Modifier.size(EmptyStateIconSize),
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
                Spacer(Modifier.height(EmptyStateIconSpacing))
            }
            MaterialText(
                text = title,
                modifier = Modifier.widthIn(max = EmptyStateMaxTextWidth),
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
            message?.let {
                Spacer(Modifier.height(EmptyStateTextSpacing))
                MaterialText(
                    text = it,
                    modifier = Modifier.widthIn(max = EmptyStateMaxTextWidth),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
            }
            if (actionText != null) {
                Spacer(Modifier.height(EmptyStateActionSpacing))
                MaterialFilledTonalButton(
                    onClick = onAction!!,
                    modifier = actionModifier,
                ) {
                    MaterialText(actionText)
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
        MaterialFloatingActionButton(
            onClick = onClick,
            modifier = modifier,
            containerColor = MeowTheme.colors.primary,
            contentColor = MeowTheme.colors.onPrimary,
        ) {
            MaterialIcon(imageVector = icon, contentDescription = contentDescription)
        }
    }

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    @Composable
    override fun LoadingIndicator(modifier: Modifier) {
        MaterialLoadingIndicator(modifier = modifier.size(LoadingIndicatorSize))
    }

    @Composable
    override fun Icon(
        imageVector: ImageVector,
        contentDescription: String?,
        modifier: Modifier,
        tint: Color,
    ) {
        MaterialIcon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            modifier = modifier,
            tint = tint.takeIf { it != Color.Unspecified } ?: MaterialLocalContentColor.current,
        )
    }

    @Composable
    override fun SnackbarHost(driver: MeowSnackbarDriver) {
        val materialDriver = driver as? MaterialSnackbarDriver ?: return
        MaterialSnackbarHost(hostState = materialDriver.hostState)
    }
}

private val LoadingIndicatorSize = 40.dp

private val EmptyStateHorizontalPadding = 24.dp
private val EmptyStateVerticalPadding = 32.dp
private val EmptyStateBadgeSize = 72.dp
private val EmptyStateIconSize = 32.dp
private val EmptyStateIconSpacing = 16.dp
private val EmptyStateTextSpacing = 6.dp
private val EmptyStateActionSpacing = 16.dp
private val EmptyStateMaxTextWidth = 320.dp
