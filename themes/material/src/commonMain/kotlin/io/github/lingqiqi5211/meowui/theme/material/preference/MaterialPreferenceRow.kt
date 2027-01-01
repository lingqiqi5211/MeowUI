package io.github.lingqiqi5211.meowui.theme.material

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import androidx.compose.material3.Icon as MaterialIcon
import androidx.compose.material3.SegmentedListItem as MaterialSegmentedListItem
import androidx.compose.material3.Text as MaterialText

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
internal val LocalMaterialPreferenceItemShapes = staticCompositionLocalOf<ListItemShapes?> { null }

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun MaterialPreferenceRow(
    title: String,
    modifier: Modifier,
    summary: String?,
    value: String? = null,
    enabled: Boolean,
    navigation: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)?,
) {
    val supportingContent: (@Composable () -> Unit)? =
        summary?.takeIf(String::isNotBlank)?.let { text ->
            { MaterialPreferenceSupportingText(text) }
        }
    val headline: @Composable () -> Unit = {
        MaterialPreferenceHeadline(
            text = title,
            hasSupportingContent = !summary.isNullOrBlank(),
        )
    }
    val trailingContent = materialTrailingContent(value, trailing, navigation)
    if (onClick == null) {
        MaterialSegmentedListItem(
            shapes = materialPreferenceItemShapes(),
            modifier = modifier.fillMaxWidth(),
            enabled = enabled,
            leadingContent = leading,
            trailingContent = trailingContent,
            supportingContent = supportingContent,
            verticalAlignment = Alignment.CenterVertically,
            colors = materialPreferenceItemColors(),
            content = headline,
        )
    } else {
        MaterialSegmentedListItem(
            onClick = onClick,
            shapes = materialPreferenceItemShapes(),
            modifier = modifier.fillMaxWidth(),
            enabled = enabled,
            leadingContent = leading,
            trailingContent = trailingContent,
            supportingContent = supportingContent,
            verticalAlignment = Alignment.CenterVertically,
            colors = materialPreferenceItemColors(),
            content = headline,
        )
    }
}

@Composable
internal fun MaterialPreferenceHeadline(
    text: String,
    hasSupportingContent: Boolean,
) {
    val padding = materialPreferenceInternalPadding()
    MaterialText(
        text = text,
        modifier =
            Modifier.padding(
                top = padding,
                bottom = if (hasSupportingContent) 0.dp else padding,
            ),
        style = MaterialTheme.typography.titleMedium,
    )
}

@Composable
internal fun MaterialPreferenceSupportingText(
    text: String,
    bottomPadding: Boolean = true,
) {
    MaterialText(
        text = text,
        modifier =
            Modifier.padding(
                bottom = if (bottomPadding) materialPreferenceInternalPadding() else 0.dp,
            ),
        style = MaterialTheme.typography.bodyMedium,
    )
}

@Composable
internal fun materialPreferenceInternalPadding(): Dp = (4 * LocalDensity.current.fontScale).dp

@Composable
private fun materialTrailingContent(
    value: String?,
    trailing: (@Composable () -> Unit)?,
    navigation: Boolean = false,
): (@Composable () -> Unit)? {
    if (value.isNullOrBlank() && trailing == null && !navigation) return null

    return {
        Row(verticalAlignment = Alignment.CenterVertically) {
            value?.takeIf(String::isNotBlank)?.let {
                MaterialText(
                    text = it,
                    modifier = Modifier.widthAtMostFraction(MaterialValueMaxWidthFraction),
                    style = MaterialTheme.typography.labelLarge,
                    textAlign = TextAlign.End,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (!value.isNullOrBlank() && trailing != null) {
                Spacer(Modifier.width(12.dp))
            }
            trailing?.invoke()
            if (navigation) {
                MaterialIcon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private const val MaterialValueMaxWidthFraction = 0.6f

private fun Modifier.widthAtMostFraction(fraction: Float): Modifier =
    layout { measurable, constraints ->
        val cap =
            if (constraints.hasBoundedWidth) {
                (constraints.maxWidth * fraction).roundToInt()
            } else {
                constraints.maxWidth
            }
        val placeable = measurable.measure(constraints.copy(minWidth = 0, maxWidth = cap))
        layout(placeable.width, placeable.height) { placeable.placeRelative(0, 0) }
    }

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun materialPreferenceItemShapes(): ListItemShapes =
    LocalMaterialPreferenceItemShapes.current ?: meowSegmentedItemShapes(0, 1)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun meowSegmentedItemShapes(
    index: Int,
    count: Int,
): ListItemShapes {
    val shapes = ListItemDefaults.segmentedShapes(index, count)
    if (count != 1) return shapes
    return shapes.copy(shape = MaterialTheme.shapes.large)
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun materialPreferenceItemColors(): ListItemColors =
    ListItemDefaults.segmentedColors(
        containerColor = MaterialTheme.colorScheme.surfaceBright,
        disabledContainerColor = MaterialTheme.colorScheme.surfaceBright,
        supportingContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    )
