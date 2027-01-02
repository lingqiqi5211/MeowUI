package io.github.lingqiqi5211.meowui.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.lingqiqi5211.meowui.spi.InternalMeowUiApi
import io.github.lingqiqi5211.meowui.spi.LocalMeowThemeSuite

internal const val MeowDefaultBlankErrorText = "Value cannot be empty"

@Composable
fun MeowInfoPreference(
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    value: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    icon: MeowIconSpec? = null,
) {
    LocalMeowThemeSuite.current.preference.InfoPreference(
        title = title,
        modifier = modifier,
        summary = summary,
        value = value,
        leading = resolvePreferenceLeading(icon, leading),
        trailing = trailing,
    )
}

@Composable
fun MeowActionPreference(
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    value: String? = null,
    enabled: Boolean = true,
    navigation: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    icon: MeowIconSpec? = null,
    onClick: () -> Unit,
) {
    LocalMeowThemeSuite.current.preference.ActionPreference(
        title = title,
        modifier = modifier,
        summary = summary,
        value = value,
        enabled = enabled,
        navigation = navigation,
        leading = resolvePreferenceLeading(icon, leading),
        trailing = trailing,
        onClick = onClick,
    )
}

@Composable
fun MeowSwitchPreference(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
    icon: MeowIconSpec? = null,
) {
    LocalMeowThemeSuite.current.preference.SwitchPreference(
        title = title,
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        summary = summary,
        enabled = enabled,
        leading = resolvePreferenceLeading(icon, leading),
    )
}

@Composable
fun MeowCheckboxPreference(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
    icon: MeowIconSpec? = null,
) {
    LocalMeowThemeSuite.current.preference.CheckboxPreference(
        title = title,
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        summary = summary,
        enabled = enabled,
        leading = resolvePreferenceLeading(icon, leading),
    )
}

@Composable
fun MeowSliderPreference(
    title: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    enabled: Boolean = true,
    valueText: (Float) -> String = { it.toString() },
    onValueChangeFinished: (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    defaultValue: Float? = null,
    snapToDefault: Boolean = true,
    showSteps: Boolean = false,
    defaultText: String? = "Default",
) {
    val marker =
        defaultValue?.takeIf {
            it in valueRange && it != valueRange.start && it != valueRange.endInclusive
        }
    val keyPoints =
        remember(valueRange, steps, showSteps, marker) {
            meowSliderKeyPoints(valueRange, steps, showSteps, marker)
        }
    val displayText =
        if (defaultText != null && defaultValue != null && value == defaultValue) {
            defaultText
        } else {
            valueText(value)
        }
    LocalMeowThemeSuite.current.preference.SliderPreference(
        title = title,
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        summary = summary,
        valueRange = valueRange,
        steps = steps,
        enabled = enabled,
        displayText = displayText,
        onValueChangeFinished = onValueChangeFinished,
        onClick = onClick,
        marker = marker,
        keyPoints = keyPoints,
        snapToDefault = snapToDefault,
        showSteps = showSteps,
    )
}

@InternalMeowUiApi
fun meowSliderKeyPoints(
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    showSteps: Boolean,
    defaultValue: Float?,
): List<Float> {
    val points = mutableListOf<Float>()
    if (showSteps && steps > 0) {
        val span = valueRange.endInclusive - valueRange.start
        for (index in 0..steps + 1) {
            points += valueRange.start + span * index / (steps + 1)
        }
    }
    if (defaultValue != null && defaultValue in valueRange && points.none { it == defaultValue }) {
        points += defaultValue
    }
    return points
}

@Composable
fun <T> MeowPopupPreference(
    title: String,
    value: T,
    options: List<T>,
    onValueChange: (T) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
    optionLabel: (T) -> String = { it.toString() },
    optionSummary: ((T) -> String?)? = null,
    optionEnabled: ((T) -> Boolean)? = null,
    optionLeading: (@Composable (T) -> Unit)? = null,
    groups: List<List<T>> = emptyList(),
    collapseOnSelection: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
    icon: MeowIconSpec? = null,
) {
    val resolvedGroups = groups.filter { it.isNotEmpty() }.ifEmpty { listOf(options) }
    require(resolvedGroups.any { it.isNotEmpty() }) { "options must not be empty" }

    LocalMeowThemeSuite.current.preference.PopupPreference(
        title = title,
        value = value,
        groups = resolvedGroups,
        onValueChange = onValueChange,
        modifier = modifier,
        summary = summary,
        enabled = enabled,
        optionLabel = optionLabel,
        optionSummary = optionSummary,
        optionEnabled = optionEnabled,
        optionLeading = optionLeading,
        collapseOnSelection = collapseOnSelection,
        leading = resolvePreferenceLeading(icon, leading),
    )
}

@Composable
fun <T> MeowMultiChoicePreference(
    title: String,
    selected: Set<T>,
    options: List<T>,
    onSelectedChange: (Set<T>) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
    optionLabel: (T) -> String = { it.toString() },
    valueText: (Set<T>) -> String = { values ->
        options.filter { it in values }.joinToString(", ", transform = optionLabel)
    },
    confirmText: String = "OK",
    cancelText: String = "Cancel",
    leading: (@Composable () -> Unit)? = null,
    icon: MeowIconSpec? = null,
) {
    require(options.isNotEmpty()) { "options must not be empty" }
    var showDialog by remember { mutableStateOf(false) }

    MeowActionPreference(
        title = title,
        modifier = modifier,
        summary = summary,
        value = valueText(selected),
        enabled = enabled,
        leading = leading,
        icon = icon,
        onClick = { showDialog = true },
    )
    MeowMultiChoiceDialog(
        show = showDialog,
        title = title,
        selected = selected,
        options = options,
        onConfirmed = {
            onSelectedChange(it)
            showDialog = false
        },
        onDismissRequest = { showDialog = false },
        optionLabel = optionLabel,
        confirmText = confirmText,
        cancelText = cancelText,
    )
}

@Composable
fun MeowTextInputPreference(
    title: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
    placeholder: String = "",
    singleLine: Boolean = true,
    minLines: Int = if (singleLine) 1 else 3,
    maxLines: Int = if (singleLine) 1 else 6,
    allowBlank: Boolean = true,
    blankErrorText: String = MeowDefaultBlankErrorText,
    confirmText: String = "OK",
    cancelText: String = "Cancel",
    leading: (@Composable () -> Unit)? = null,
    icon: MeowIconSpec? = null,
    validator: (String) -> String? = { null },
) {
    var showDialog by remember { mutableStateOf(false) }
    MeowActionPreference(
        title = title,
        modifier = modifier,
        summary = summary,
        value = value,
        enabled = enabled,
        leading = leading,
        icon = icon,
        onClick = { showDialog = true },
    )
    MeowTextInputDialog(
        show = showDialog,
        title = title,
        initialValue = value,
        placeholder = placeholder,
        singleLine = singleLine,
        minLines = minLines,
        maxLines = maxLines,
        allowBlank = allowBlank,
        blankErrorText = blankErrorText,
        confirmText = confirmText,
        cancelText = cancelText,
        validator = validator,
        onConfirm = {
            onValueChange(it)
            showDialog = false
        },
        onDismissRequest = { showDialog = false },
    )
}

@Composable
fun MeowButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    LocalMeowThemeSuite.current.preference.Button(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
    )
}
