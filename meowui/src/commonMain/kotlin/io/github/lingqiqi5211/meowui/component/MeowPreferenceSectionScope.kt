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
 * 的写法仍要求单独给 id，`key` 只表示设置项绑定到哪个 key。
 *
 * 简单行用 [action]、[switch]、[checkbox]、[slider]、[choice]、[textInput]；参数表覆盖不到的高级
 * 参数用 [item] 直接放顶层组件。
 */
@MeowPreferenceSectionDsl
class MeowPreferenceSectionScope internal constructor() {
    private val entries = mutableListOf<MeowPreferenceSectionEntry>()

    /**
     * 自定义条目。
     *
     * [container] 为 true（默认）时由分区负责绘制该条目的容器：Material 分支给它一层与相邻
     * 条目一致的分组卡片（分段圆角 + 卡片色），Miuix 分支不需要额外处理——整个分区本来就是
     * 一张卡片。库内的 MeowXxxPreference 自己就是带容器的 ListItem，因此都传 false。自绘容器
     * 的内容（例如自带选中态色块的选项卡）也应传 false。
     */
    fun item(
        id: Any,
        container: Boolean = true,
        content: @Composable () -> Unit,
    ) {
        entries += MeowPreferenceSectionEntry(id = id, container = container, content = content)
    }

    internal fun build(): List<MeowPreferenceSectionEntry> {
        val duplicated =
            entries
                .groupingBy(MeowPreferenceSectionEntry::id)
                .eachCount()
                .filterValues { it > 1 }
                .keys
        require(duplicated.isEmpty()) {
            "MeowPreferenceSection 里出现了重复的可见条目 id: " +
                duplicated.joinToString() +
                "。每个可见条目需要唯一的 id。"
        }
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
    ) = item(id = id, container = false) {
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
    ) = item(id = id, container = false) {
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
        id: Any,
        key: PreferenceKey<Boolean>,
        title: String,
        modifier: Modifier = Modifier,
        summary: String? = null,
        enabled: Boolean = true,
        leading: (@Composable () -> Unit)? = null,
        onCheckedChange: (Boolean) -> Unit = {},
    ) = item(id = id, container = false) {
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
    ) = item(id = id, container = false) {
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
        id: Any,
        key: PreferenceKey<Boolean>,
        title: String,
        modifier: Modifier = Modifier,
        summary: String? = null,
        enabled: Boolean = true,
        leading: (@Composable () -> Unit)? = null,
        onCheckedChange: (Boolean) -> Unit = {},
    ) = item(id = id, container = false) {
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
    ) = item(id = id, container = false) {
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
        id: Any,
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
    ) = item(id = id, container = false) {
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
    ) = item(id = id, container = false) {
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
        id: Any,
        key: PreferenceKey<T>,
        title: String,
        options: List<T>,
        modifier: Modifier = Modifier,
        summary: String? = null,
        enabled: Boolean = true,
        optionLabel: (T) -> String = { it.toString() },
        onValueChange: (T) -> Unit = {},
    ) = item(id = id, container = false) {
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
        validator: (String) -> String? = { null },
    ) = item(id = id, container = false) {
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
            validator = validator,
        )
    }

    fun textInput(
        id: Any,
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
        validator: (String) -> String? = { null },
        onValueChange: (String) -> Unit = {},
    ) = item(id = id, container = false) {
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
            validator = validator,
            onValueChange = onValueChange,
        )
    }
}
