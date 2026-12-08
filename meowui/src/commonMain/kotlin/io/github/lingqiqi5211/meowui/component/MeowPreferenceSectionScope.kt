package io.github.lingqiqi5211.meowui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.lingqiqi5211.meowui.core.preference.PreferenceKey

@DslMarker
annotation class MeowPreferenceSectionDsl

internal data class MeowPreferenceSectionEntry(
    val id: Any,
    val container: Boolean,
    val content: @Composable () -> Unit,
)

/**
 * 一个分组的条目清单。
 *
 * [MeowPreferenceSection] 每次组合都会新建一个 scope、跑一趟 content、立刻取走结果，所以这里是
 * 普通构建器：不持有 Compose 状态，也不缓存上一轮的列表。content 里写的 `if`、`for` 就是最终
 * 可见的行，数量在绘制前已经确定。
 *
 * 每个条目必须有唯一 `id`：它决定重排时的状态归属，也用于定位重复声明。绑定 `PreferenceKey`
 * 的行默认以 `key.name` 作为 `id`，同一分组内复用同一个 key 时可显式传入不同 `id` 区分。
 *
 * 简单行用 [info]、[action]、[switch]、[checkbox]、[slider]、[choice]、[textInput]；需要组合调用
 * 或高级参数时用 [preference] 放一个设置行，[item] 用于需要分组补容器的自定义内容。
 */
@MeowPreferenceSectionDsl
class MeowPreferenceSectionScope internal constructor() {
    private val entries = mutableListOf<MeowPreferenceSectionEntry>()
    private var built = false

    /**
     * 自定义条目。
     *
     * [container] 为 true（默认）时由分区负责绘制该条目的容器：Material 分支给它一层与相邻
     * 条目一致的分组卡片（分段圆角 + 卡片色），Miuix 分支不需要额外处理——整个分区本来就是
     * 一张卡片。库内的 MeowXxxPreference 自带容器，推荐通过 [preference] 放入；自绘容器
     * 的内容（例如自带选中态色块的选项卡）可以传 false。
     */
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

    /**
     * 放入一个自带容器的设置行，可在 [content] 中使用 stringResource、remember 等组合调用。
     *
     * 一次声明对应一个始终存在的行；是否显示、循环与排序在外层 builder 中决定。
     * 不要在 [content] 内隐藏整行或追加分组条目，否则声明的数量与实际内容不一致。
     */
    fun preference(
        id: Any,
        content: @Composable () -> Unit,
    ) = item(id = id, container = false, content = content)

    /** 只读信息，不提供点击或导航语义。展示槽位不应放交互控件。 */
    fun info(
        id: Any,
        title: String,
        modifier: Modifier = Modifier,
        summary: String? = null,
        value: String? = null,
        leading: (@Composable () -> Unit)? = null,
        trailing: (@Composable () -> Unit)? = null,
    ) = preference(id) {
        MeowInfoPreference(
            title = title,
            modifier = modifier,
            summary = summary,
            value = value,
            leading = leading,
            trailing = trailing,
        )
    }

    internal fun build(): List<MeowPreferenceSectionEntry> {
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
    ) = preference(id) {
        MeowSwitchPreference(
            title = title,
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier,
            summary = summary,
            enabled = enabled,
            leading = leading,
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
        onCheckedChange: (Boolean) -> Unit = {},
    ) = preference(id) {
        MeowSwitchPreference(
            key = key,
            title = title,
            modifier = modifier,
            summary = summary,
            enabled = enabled,
            leading = leading,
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
    ) = preference(id) {
        MeowCheckboxPreference(
            title = title,
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier,
            summary = summary,
            enabled = enabled,
            leading = leading,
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
        onCheckedChange: (Boolean) -> Unit = {},
    ) = preference(id) {
        MeowCheckboxPreference(
            key = key,
            title = title,
            modifier = modifier,
            summary = summary,
            enabled = enabled,
            leading = leading,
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
            onValueChange = onValueChange,
        )
    }
}
