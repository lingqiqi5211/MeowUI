package io.github.lingqiqi5211.meowui.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.lingqiqi5211.meowui.core.preference.PreferenceConnectionState
import io.github.lingqiqi5211.meowui.core.preference.PreferenceKey
import io.github.lingqiqi5211.meowui.preference.rememberMeowPreferenceConnectionState
import io.github.lingqiqi5211.meowui.preference.rememberMeowPreferenceSuspendingWriter
import io.github.lingqiqi5211.meowui.preference.rememberMeowPreferenceValue
import io.github.lingqiqi5211.meowui.preference.rememberMeowPreferenceWriter
import kotlinx.coroutines.launch

@Composable
fun MeowSwitchPreference(
    key: PreferenceKey<Boolean>,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
    icon: MeowIconSpec? = null,
    onCheckedChange: (Boolean) -> Unit = {},
) {
    val checked by rememberMeowPreferenceValue(key)
    val connectionState by rememberMeowPreferenceConnectionState()
    val write = rememberMeowPreferenceWriter(key)

    MeowSwitchPreference(
        title = title,
        checked = checked,
        onCheckedChange = { value ->
            write(value)
            onCheckedChange(value)
        },
        modifier = modifier,
        summary = summary,
        enabled = enabled && connectionState !is PreferenceConnectionState.Disconnected,
        leading = leading,
        icon = icon,
    )
}

@Composable
fun MeowCheckboxPreference(
    key: PreferenceKey<Boolean>,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
    icon: MeowIconSpec? = null,
    onCheckedChange: (Boolean) -> Unit = {},
) {
    val checked by rememberMeowPreferenceValue(key)
    val connectionState by rememberMeowPreferenceConnectionState()
    val write = rememberMeowPreferenceWriter(key)

    MeowCheckboxPreference(
        title = title,
        checked = checked,
        onCheckedChange = { value ->
            write(value)
            onCheckedChange(value)
        },
        modifier = modifier,
        summary = summary,
        enabled = enabled && connectionState !is PreferenceConnectionState.Disconnected,
        leading = leading,
        icon = icon,
    )
}

@Composable
fun MeowSliderPreference(
    key: PreferenceKey<Float>,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    enabled: Boolean = true,
    valueText: (Float) -> String = { it.toString() },
    onValueChange: (Float) -> Unit = {},
    onClick: (() -> Unit)? = null,
    showDefaultValue: Boolean = false,
    snapToDefault: Boolean = true,
    showSteps: Boolean = false,
    defaultText: String? = "Default",
) {
    val storedValue by rememberMeowPreferenceValue(key)
    val connectionState by rememberMeowPreferenceConnectionState()
    val write = rememberMeowPreferenceSuspendingWriter(key)
    val scope = rememberCoroutineScope()

    var draftValue by remember(write) { mutableStateOf<Float?>(null) }
    val editVersion = remember(write) { longArrayOf(0L) }

    MeowSliderPreference(
        title = title,
        value = draftValue ?: storedValue,
        onValueChange = { newValue ->
            editVersion[0]++
            draftValue = newValue
            onValueChange(newValue)
        },
        modifier = modifier,
        summary = summary,
        valueRange = valueRange,
        steps = steps,
        enabled = enabled && connectionState !is PreferenceConnectionState.Disconnected,
        valueText = valueText,
        onValueChangeFinished = {
            draftValue?.let { value ->
                val version = editVersion[0]
                scope.launch {
                    try {
                        write(value)
                    } finally {
                        if (version == editVersion[0]) draftValue = null
                    }
                }
            }
        },
        onClick = onClick,
        defaultValue = if (showDefaultValue) key.defaultValue else null,
        snapToDefault = snapToDefault,
        showSteps = showSteps,
        defaultText = defaultText,
    )
}

@Composable
fun <T : Any> MeowPopupPreference(
    key: PreferenceKey<T>,
    title: String,
    options: List<T>,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
    optionLabel: (T) -> String = { it.toString() },
    leading: (@Composable () -> Unit)? = null,
    icon: MeowIconSpec? = null,
    onValueChange: (T) -> Unit = {},
) {
    val value by rememberMeowPreferenceValue(key)
    val connectionState by rememberMeowPreferenceConnectionState()
    val write = rememberMeowPreferenceWriter(key)

    MeowPopupPreference(
        title = title,
        value = value,
        options = options,
        onValueChange = { newValue ->
            write(newValue)
            onValueChange(newValue)
        },
        modifier = modifier,
        summary = summary,
        enabled = enabled && connectionState !is PreferenceConnectionState.Disconnected,
        optionLabel = optionLabel,
        leading = leading,
        icon = icon,
    )
}

@Composable
fun MeowMultiChoicePreference(
    key: PreferenceKey<Set<String>>,
    title: String,
    options: List<String>,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
    optionLabel: (String) -> String = { it },
    valueText: (Set<String>) -> String = { values ->
        options.filter { it in values }.joinToString(", ", transform = optionLabel)
    },
    confirmText: String = "OK",
    cancelText: String = "Cancel",
    leading: (@Composable () -> Unit)? = null,
    icon: MeowIconSpec? = null,
    onSelectedChange: (Set<String>) -> Unit = {},
) {
    val selected by rememberMeowPreferenceValue(key)
    val connectionState by rememberMeowPreferenceConnectionState()
    val write = rememberMeowPreferenceWriter(key)

    MeowMultiChoicePreference(
        title = title,
        selected = selected,
        options = options,
        onSelectedChange = { newValue ->
            write(newValue)
            onSelectedChange(newValue)
        },
        modifier = modifier,
        summary = summary,
        enabled = enabled && connectionState !is PreferenceConnectionState.Disconnected,
        optionLabel = optionLabel,
        valueText = valueText,
        confirmText = confirmText,
        cancelText = cancelText,
        leading = leading,
        icon = icon,
    )
}

@Composable
fun MeowTextInputPreference(
    key: PreferenceKey<String>,
    title: String,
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
    validator: (String) -> String? = { null },
    leading: (@Composable () -> Unit)? = null,
    icon: MeowIconSpec? = null,
    onValueChange: (String) -> Unit = {},
) {
    val value by rememberMeowPreferenceValue(key)
    val connectionState by rememberMeowPreferenceConnectionState()
    val write = rememberMeowPreferenceWriter(key)

    MeowTextInputPreference(
        title = title,
        value = value,
        onValueChange = { newValue ->
            write(newValue)
            onValueChange(newValue)
        },
        modifier = modifier,
        summary = summary,
        enabled = enabled && connectionState !is PreferenceConnectionState.Disconnected,
        placeholder = placeholder,
        singleLine = singleLine,
        minLines = minLines,
        maxLines = maxLines,
        allowBlank = allowBlank,
        blankErrorText = blankErrorText,
        confirmText = confirmText,
        cancelText = cancelText,
        leading = leading,
        icon = icon,
        validator = validator,
    )
}
