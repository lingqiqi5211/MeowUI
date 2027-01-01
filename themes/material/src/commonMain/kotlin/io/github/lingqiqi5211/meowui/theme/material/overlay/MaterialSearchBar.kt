package io.github.lingqiqi5211.meowui.theme.material

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.component.MeowSearchClearAction
import io.github.lingqiqi5211.meowui.component.MeowSearchOverlayFrame
import io.github.lingqiqi5211.meowui.component.MeowSearchOverlayHorizontalPadding
import androidx.compose.material3.Icon as MaterialIcon
import androidx.compose.material3.IconButton as MaterialIconButton
import androidx.compose.material3.IconButtonDefaults as MaterialIconButtonDefaults
import androidx.compose.material3.Surface as MaterialSurface

@Composable
internal fun MaterialCollapsedSearchBar(placeholder: String) {
    val colorScheme = MaterialTheme.colorScheme
    MaterialSurface(
        modifier = Modifier.fillMaxWidth(),
        shape = CircleShape,
        color = colorScheme.surfaceContainerHigh,
        contentColor = colorScheme.onSurface,
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = MaterialBarHeight)
                    .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.size(MaterialSlotSize), contentAlignment = Alignment.Center) {
                MaterialIcon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = colorScheme.onSurfaceVariant,
                )
            }
            BasicText(
                text = placeholder,
                style =
                    MaterialTheme.typography.bodyLarge
                        .copy(color = colorScheme.onSurfaceVariant),
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
        }
    }
}

@Composable
internal fun MaterialExpandedSearchOverlay(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    cancelText: String,
    clearContentDescription: String,
    expanded: Boolean,
    focusRequester: FocusRequester,
    onSubmit: () -> Unit,
    onCancel: () -> Unit,
    barTop: () -> Dp,
    surfaceAlpha: () -> Float,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    MeowSearchOverlayFrame(
        surfaceColor = colorScheme.surfaceContainer,
        surfaceAlpha = surfaceAlpha,
        barTop = barTop,
        expanded = expanded,
        content = content,
    ) {
        MaterialSurface(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MeowSearchOverlayHorizontalPadding),
            shape = CircleShape,
            color = colorScheme.surfaceContainerHigh,
            contentColor = colorScheme.onSurface,
        ) {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = MaterialBarHeight)
                        .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AnimatedContent(
                    targetState = expanded,
                    transitionSpec = {
                        fadeIn(tween(LeadingFadeMillis)) togetherWith
                            fadeOut(tween(LeadingFadeMillis))
                    },
                    label = "MeowSearchBarLeading",
                ) { showBack ->
                    if (showBack) {
                        MaterialIconButton(
                            onClick = onCancel,
                            colors =
                                MaterialIconButtonDefaults.iconButtonColors(
                                    containerColor = colorScheme.surfaceContainerHighest,
                                    contentColor = colorScheme.onSurfaceVariant,
                                ),
                        ) {
                            MaterialIcon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = cancelText,
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier.size(MaterialSlotSize),
                            contentAlignment = Alignment.Center,
                        ) {
                            MaterialIcon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                MaterialSearchTextField(
                    query = query,
                    onQueryChange = onQueryChange,
                    placeholder = placeholder,
                    textStyle =
                        MaterialTheme.typography.bodyLarge
                            .copy(color = colorScheme.onSurface),
                    placeholderColor = colorScheme.onSurfaceVariant,
                    cursorColor = colorScheme.primary,
                    focusRequester = focusRequester,
                    onSubmit = onSubmit,
                    modifier =
                        Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp),
                )
                MeowSearchClearAction(visible = query.isNotEmpty()) {
                    MaterialIconButton(onClick = { onQueryChange("") }) {
                        MaterialIcon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = clearContentDescription,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MaterialSearchTextField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    textStyle: TextStyle,
    placeholderColor: Color,
    cursorColor: Color,
    focusRequester: FocusRequester,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var fieldValue by remember {
        mutableStateOf(TextFieldValue(query, TextRange(query.length)))
    }
    LaunchedEffect(query) {
        if (fieldValue.text != query) {
            fieldValue = TextFieldValue(query, TextRange(query.length))
        }
    }

    BasicTextField(
        value = fieldValue,
        onValueChange = { value ->
            fieldValue = value
            if (value.text != query) onQueryChange(value.text)
        },
        modifier = modifier.focusRequester(focusRequester),
        singleLine = true,
        textStyle = textStyle,
        cursorBrush = SolidColor(cursorColor),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
        decorationBox = { innerTextField ->
            Box(contentAlignment = Alignment.CenterStart) {
                if (fieldValue.text.isEmpty()) {
                    BasicText(
                        text = placeholder,
                        style = textStyle.copy(color = placeholderColor),
                        maxLines = 1,
                    )
                }
                innerTextField()
            }
        },
    )
}

private const val LeadingFadeMillis = 120
private val MaterialBarHeight = 56.dp
private val MaterialSlotSize = 48.dp
