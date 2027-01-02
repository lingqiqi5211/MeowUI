package io.github.lingqiqi5211.meowui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.lingqiqi5211.meowui.core.preference.PreferenceKey
import io.github.lingqiqi5211.meowui.spi.InternalMeowUiApi
import io.github.lingqiqi5211.meowui.spi.LocalMeowThemeSuite

@DslMarker
annotation class MeowPreferenceSectionDsl

@InternalMeowUiApi
data class MeowPreferenceSectionEntry(
    val id: Any,
    val container: Boolean,
    val content: @Composable () -> Unit,
)

@Composable
fun MeowPreferenceSection(
    modifier: Modifier = Modifier,
    title: String? = null,
    content: MeowPreferenceSectionScope.() -> Unit,
) {
    val entries = MeowPreferenceSectionScope().apply(content).build()
    if (entries.isEmpty()) return

    LocalMeowThemeSuite.current.preference.PreferenceSection(
        modifier = modifier,
        title = title,
        entries = entries,
    )
}

@Composable
fun MeowPreferenceSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
) {
    if (title.isBlank()) return
    LocalMeowThemeSuite.current.preference.PreferenceSectionHeader(
        title = title,
        modifier = modifier,
    )
}

@Composable
fun MeowPreferenceItemContainer(
    index: Int,
    count: Int,
    modifier: Modifier = Modifier,
    container: Boolean = true,
    content: @Composable () -> Unit,
) {
    require(count > 0) { "count must be positive" }
    require(index in 0 until count) { "index ($index) must be in 0 until $count" }

    LocalMeowThemeSuite.current.preference.PreferenceItemContainer(
        index = index,
        count = count,
        modifier = modifier,
        container = container,
        content = content,
    )
}

@MeowPreferenceSectionDsl
class MeowPreferenceSectionScope
    @InternalMeowUiApi
    constructor() {
    private val entries = mutableListOf<MeowPreferenceSectionEntry>()
    private var built = false

    fun item(
        id: Any,
        container: Boolean = true,
        content: @Composable () -> Unit,
    ) {
        check(!built) {
            "MeowPreferenceSection 的条目只能在 builder 中声明，不能在行内容组合时追加。"
        }
        entries += MeowPreferenceSectionEntry(id = id, container = container, content = content)
    }

    fun preference(
        id: Any,
        content: @Composable () -> Unit,
    ) = item(id = id, container = false, content = content)

    fun info(
        id: Any,
        title: String,
        modifier: Modifier = Modifier,
        summary: String? = null,
        value: String? = null,
        leading: (@Composable () -> Unit)? = null,
        trailing: (@Composable () -> Unit)? = null,
        icon: MeowIconSpec? = null,
    ) = preference(id) {
        MeowInfoPreference(
            title = title,
            modifier = modifier,
            summary = summary,
            value = value,
            leading = leading,
            trailing = trailing,
            icon = icon,
        )
    }

    @InternalMeowUiApi
    fun build(): List<MeowPreferenceSectionEntry> {
        val ids = HashSet<Any>(entries.size)
        for (entry in entries) {
            require(ids.add(entry.id)) {
                "MeowPreferenceSection 里出现了重复的可见条目 id: ${entry.id}。每个可见条目需要唯一的 id。"
            }
        }
        built = true
        return entries.toList()
    }

    fun action(
        id: Any,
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
    ) = preference(id) {
        MeowActionPreference(
            title = title,
            modifier = modifier,
            summary = summary,
            value = value,
            enabled = enabled,
            navigation = navigation,
            leading = leading,
            trailing = trailing,
            icon = icon,
            onClick = onClick,
        )
    }

    fun switch(
        id: Any,
        title: String,
        checked: Boolean,
        onCheckedChange: (Boolean) -> Unit,
        modifier: Modifier = Modifier,
        summary: String? = null,
        enabled: Boolean = true,
        leading: (@Composable () -> Unit)? = null,
        icon: MeowIconSpec? = null,
    ) = preference(id) {
        MeowSwitchPreference(
            title = title,
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier,
            summary = summary,
            enabled = enabled,
            leading = leading,
            icon = icon,
        )
    }

    fun switch(
        key: PreferenceKey<Boolean>,
        title: String,
        id: Any = key.name,
        modifier: Modifier = Modifier,
        summary: String? = null,
        enabled: Boolean = true,
        leading: (@Composable () -> Unit)? = null,
        icon: MeowIconSpec? = null,
        onCheckedChange: (Boolean) -> Unit = {},
    ) = preference(id) {
        MeowSwitchPreference(
            key = key,
            title = title,
            modifier = modifier,
            summary = summary,
            enabled = enabled,
            leading = leading,
            icon = icon,
            onCheckedChange = onCheckedChange,
        )
    }

    fun checkbox(
        id: Any,
        title: String,
        checked: Boolean,
        onCheckedChange: (Boolean) -> Unit,
        modifier: Modifier = Modifier,
        summary: String? = null,
        enabled: Boolean = true,
        leading: (@Composable () -> Unit)? = null,
        icon: MeowIconSpec? = null,
    ) = preference(id) {
        MeowCheckboxPreference(
            title = title,
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier,
            summary = summary,
            enabled = enabled,
            leading = leading,
            icon = icon,
        )
    }

    fun checkbox(
        key: PreferenceKey<Boolean>,
        title: String,
        id: Any = key.name,
        modifier: Modifier = Modifier,
        summary: String? = null,
        enabled: Boolean = true,
        leading: (@Composable () -> Unit)? = null,
        icon: MeowIconSpec? = null,
        onCheckedChange: (Boolean) -> Unit = {},
    ) = preference(id) {
        MeowCheckboxPreference(
            key = key,
            title = title,
            modifier = modifier,
            summary = summary,
            enabled = enabled,
            leading = leading,
            icon = icon,
            onCheckedChange = onCheckedChange,
        )
    }

    fun slider(
        id: Any,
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
    ) = preference(id) {
        MeowSliderPreference(
            title = title,
            value = value,
            onValueChange = onValueChange,
            modifier = modifier,
            summary = summary,
            valueRange = valueRange,
            steps = steps,
            enabled = enabled,
            valueText = valueText,
            onValueChangeFinished = onValueChangeFinished,
            onClick = onClick,
            defaultValue = defaultValue,
            snapToDefault = snapToDefault,
            showSteps = showSteps,
            defaultText = defaultText,
        )
    }

    fun slider(
        key: PreferenceKey<Float>,
        title: String,
        id: Any = key.name,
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
    ) = preference(id) {
        MeowSliderPreference(
            key = key,
            title = title,
            modifier = modifier,
            summary = summary,
            valueRange = valueRange,
            steps = steps,
            enabled = enabled,
            valueText = valueText,
            onValueChange = onValueChange,
            onClick = onClick,
            showDefaultValue = showDefaultValue,
            snapToDefault = snapToDefault,
            showSteps = showSteps,
            defaultText = defaultText,
        )
    }

    fun <T> choice(
        id: Any,
        title: String,
        value: T,
        options: List<T>,
        onValueChange: (T) -> Unit,
        modifier: Modifier = Modifier,
        summary: String? = null,
        enabled: Boolean = true,
        optionLabel: (T) -> String = { it.toString() },
        leading: (@Composable () -> Unit)? = null,
        icon: MeowIconSpec? = null,
    ) = preference(id) {
        MeowPopupPreference(
            title = title,
            value = value,
            options = options,
            onValueChange = onValueChange,
            modifier = modifier,
            summary = summary,
            enabled = enabled,
            optionLabel = optionLabel,
            leading = leading,
            icon = icon,
        )
    }

    fun <T : Any> choice(
        key: PreferenceKey<T>,
        title: String,
        options: List<T>,
        id: Any = key.name,
        modifier: Modifier = Modifier,
        summary: String? = null,
        enabled: Boolean = true,
        optionLabel: (T) -> String = { it.toString() },
        leading: (@Composable () -> Unit)? = null,
        icon: MeowIconSpec? = null,
        onValueChange: (T) -> Unit = {},
    ) = preference(id) {
        MeowPopupPreference(
            key = key,
            title = title,
            options = options,
            modifier = modifier,
            summary = summary,
            enabled = enabled,
            optionLabel = optionLabel,
            leading = leading,
            icon = icon,
            onValueChange = onValueChange,
        )
    }

    fun <T> multiChoice(
        id: Any,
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
    ) = preference(id) {
        MeowMultiChoicePreference(
            title = title,
            selected = selected,
            options = options,
            onSelectedChange = onSelectedChange,
            modifier = modifier,
            summary = summary,
            enabled = enabled,
            optionLabel = optionLabel,
            valueText = valueText,
            confirmText = confirmText,
            cancelText = cancelText,
            leading = leading,
            icon = icon,
        )
    }

    fun multiChoice(
        key: PreferenceKey<Set<String>>,
        title: String,
        options: List<String>,
        id: Any = key.name,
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
    ) = preference(id) {
        MeowMultiChoicePreference(
            key = key,
            title = title,
            options = options,
            modifier = modifier,
            summary = summary,
            enabled = enabled,
            optionLabel = optionLabel,
            valueText = valueText,
            confirmText = confirmText,
            cancelText = cancelText,
            leading = leading,
            icon = icon,
            onSelectedChange = onSelectedChange,
        )
    }

    fun textInput(
        id: Any,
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
    ) = preference(id) {
        MeowTextInputPreference(
            title = title,
            value = value,
            onValueChange = onValueChange,
            modifier = modifier,
            summary = summary,
            enabled = enabled,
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

    fun textInput(
        key: PreferenceKey<String>,
        title: String,
        id: Any = key.name,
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
    ) = preference(id) {
        MeowTextInputPreference(
            key = key,
            title = title,
            modifier = modifier,
            summary = summary,
            enabled = enabled,
            placeholder = placeholder,
            singleLine = singleLine,
            minLines = minLines,
            maxLines = maxLines,
            allowBlank = allowBlank,
            blankErrorText = blankErrorText,
            confirmText = confirmText,
            cancelText = cancelText,
            validator = validator,
            leading = leading,
            icon = icon,
            onValueChange = onValueChange,
        )
    }
}
