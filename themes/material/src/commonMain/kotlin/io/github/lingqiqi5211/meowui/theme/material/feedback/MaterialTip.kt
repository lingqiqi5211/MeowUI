package io.github.lingqiqi5211.meowui.theme.material

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.component.MeowTipStyle
import io.github.lingqiqi5211.meowui.theme.LocalMeowContentColor
import io.github.lingqiqi5211.meowui.theme.LocalMeowTextStyle
import androidx.compose.material3.ButtonDefaults as MaterialButtonDefaults
import androidx.compose.material3.Icon as MaterialIcon
import androidx.compose.material3.IconButton as MaterialIconButton
import androidx.compose.material3.LocalContentColor as MaterialLocalContentColor
import androidx.compose.material3.Surface as MaterialSurface
import androidx.compose.material3.Text as MaterialText
import androidx.compose.material3.TextButton as MaterialTextButton

@Composable
internal fun MaterialTipImpl(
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
    val (containerColor, contentColor) = materialTipColors(style)
    MaterialSurface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = containerColor,
        contentColor = contentColor,
    ) {
        Row(modifier = Modifier.padding(TipPadding)) {
            icon?.let {
                Box(
                    modifier =
                        Modifier
                            .size(TipMaterialBadgeSize)
                            .clip(CircleShape)
                            .background(contentColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                ) {
                    MaterialIcon(
                        imageVector = it,
                        contentDescription = null,
                        modifier = Modifier.size(TipIconSize),
                        tint = contentColor,
                    )
                }
                Spacer(Modifier.width(TipIconSpacing))
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(TipContentSpacing),
            ) {
                if (title != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MaterialText(
                            text = title,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        if (onDismissRequest != null) {
                            MaterialTipCloseButton(
                                onClick = onDismissRequest,
                                contentDescription = dismissContentDescription!!,
                                tint = contentColor,
                            )
                        }
                    }
                    MaterialTipBody(
                        color = contentColor.copy(alpha = 0.90f),
                        textStyle = MaterialTheme.typography.bodyMedium,
                        content = content,
                    )
                } else if (onDismissRequest != null) {
                    Row(verticalAlignment = Alignment.Top) {
                        Box(
                            modifier =
                                Modifier
                                    .weight(1f)
                                    .padding(top = TipUntitledBodyTopOffset),
                        ) {
                            MaterialTipBody(
                                color = contentColor.copy(alpha = 0.90f),
                                textStyle = MaterialTheme.typography.bodyMedium,
                                content = content,
                            )
                        }
                        MaterialTipCloseButton(
                            onClick = onDismissRequest,
                            contentDescription = dismissContentDescription!!,
                            tint = contentColor,
                        )
                    }
                } else {
                    MaterialTipBody(
                        color = contentColor.copy(alpha = 0.90f),
                        textStyle = MaterialTheme.typography.bodyMedium,
                        content = content,
                    )
                }
                if (actionText != null) {
                    MaterialTextButton(
                        onClick = onAction!!,
                        modifier = actionModifier.align(Alignment.End),
                        colors =
                            MaterialButtonDefaults.textButtonColors(
                                contentColor = contentColor,
                            ),
                    ) {
                        MaterialText(actionText)
                    }
                }
            }
        }
    }
}

@Composable
private fun MaterialTipCloseButton(
    onClick: () -> Unit,
    contentDescription: String,
    tint: Color,
) {
    MaterialIconButton(
        onClick = onClick,
        modifier = Modifier.size(TipCloseButtonSize),
    ) {
        MaterialIcon(
            imageVector = Icons.Rounded.Close,
            contentDescription = contentDescription,
            modifier = Modifier.size(TipCloseIconSize),
            tint = tint.copy(alpha = 0.80f),
        )
    }
}

@Composable
private fun MaterialTipBody(
    color: Color,
    textStyle: TextStyle,
    content: @Composable ColumnScope.() -> Unit,
) {
    val cleanStyle = textStyle.copy(color = Color.Unspecified)
    CompositionLocalProvider(
        MaterialLocalContentColor provides color,
        LocalTextStyle provides cleanStyle,
        LocalMeowContentColor provides color,
        LocalMeowTextStyle provides cleanStyle,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(TipContentSpacing),
            content = content,
        )
    }
}

@Composable
private fun materialTipColors(style: MeowTipStyle): Pair<Color, Color> =
    when (style) {
        MeowTipStyle.Info ->
            MaterialTheme.colorScheme.primaryContainer to
                MaterialTheme.colorScheme.onPrimaryContainer
        MeowTipStyle.Success ->
            MaterialTheme.colorScheme.tertiaryContainer to
                MaterialTheme.colorScheme.onTertiaryContainer
        MeowTipStyle.Warning ->
            MaterialTheme.colorScheme.secondaryContainer to
                MaterialTheme.colorScheme.onSecondaryContainer
        MeowTipStyle.Error ->
            MaterialTheme.colorScheme.errorContainer to
                MaterialTheme.colorScheme.onErrorContainer
    }

private val TipPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp)
private val TipContentSpacing = 6.dp
private val TipUntitledBodyTopOffset = 4.dp
private val TipIconSpacing = 12.dp
private val TipMaterialBadgeSize = 36.dp
private val TipIconSize = 20.dp
private val TipCloseButtonSize = 36.dp
private val TipCloseIconSize = 18.dp
