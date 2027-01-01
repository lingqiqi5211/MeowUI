package io.github.lingqiqi5211.meowui.theme.miuix.preference

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.component.MeowPreferenceSectionEntry
import io.github.lingqiqi5211.meowui.spi.MeowPreferenceRenderer
import io.github.lingqiqi5211.meowui.theme.MeowDimensions
import io.github.lingqiqi5211.meowui.theme.MeowTheme
import io.github.lingqiqi5211.meowui.theme.miuix.currentOverscrollBounce
import io.github.lingqiqi5211.meowui.theme.miuix.meowMiuixCardContainerColor
import top.yukonga.miuix.kmp.basic.Button as MiuixButton
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.CardDefaults as MiuixCardDefaults
import top.yukonga.miuix.kmp.basic.Checkbox as MiuixCheckbox
import top.yukonga.miuix.kmp.basic.SmallTitle as MiuixSmallTitle
import top.yukonga.miuix.kmp.basic.Switch as MiuixSwitch
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.scrollEndHaptic

private const val UnmeasuredSectionHeight = -1

private val SectionTitleMargin =
    PaddingValues(
        start = 12.dp,
        top = 8.dp,
        end = 12.dp,
        bottom = 12.dp,
    )

internal object MiuixPreferenceRenderer : MeowPreferenceRenderer {
    override fun defaultScreenContentPadding(dimensions: MeowDimensions): PaddingValues =
        PaddingValues(
            horizontal = dimensions.pageHorizontalPadding,
            vertical = dimensions.pageVerticalPadding,
        )

    @Composable
    override fun PreferenceScreen(
        modifier: Modifier,
        mergedPadding: PaddingValues,
        content: @Composable ColumnScope.() -> Unit,
    ) {
        val scrollState = rememberScrollState()
        val bounce = currentOverscrollBounce()
        Column(
            modifier =
                modifier
                    .scrollEndHaptic()
                    .then(if (bounce) Modifier.overScrollVertical() else Modifier)
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(mergedPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
    }

    @Composable
    override fun PreferenceSection(
        modifier: Modifier,
        title: String?,
        entries: List<MeowPreferenceSectionEntry>,
    ) {
        Column(modifier = modifier.fillMaxWidth()) {
            title?.takeIf(String::isNotBlank)?.let {
                MiuixSmallTitle(
                    text = it,
                    insideMargin = SectionTitleMargin,
                )
            }
            val cardColors = MiuixCardDefaults.defaultColors(color = meowMiuixCardContainerColor())
            MiuixCard(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .animateSectionHeight(),
                insideMargin = PaddingValues(0.dp),
                colors = cardColors,
            ) {
                entries.forEach { entry ->
                    key(entry.id) { entry.content() }
                }
            }
        }
    }

    @Composable
    override fun PreferenceSectionHeader(
        title: String,
        modifier: Modifier,
    ) {
        MiuixSmallTitle(
            text = title,
            modifier = modifier,
            insideMargin = SectionTitleMargin,
        )
    }

    @Composable
    override fun PreferenceItemContainer(
        index: Int,
        count: Int,
        modifier: Modifier,
        container: Boolean,
        content: @Composable () -> Unit,
    ) {
        val topCorner = if (index == 0) MiuixCardDefaults.CornerRadius else 0.dp
        val bottomCorner = if (index == count - 1) MiuixCardDefaults.CornerRadius else 0.dp
        val shape =
            RoundedCornerShape(
                topStart = topCorner,
                topEnd = topCorner,
                bottomStart = bottomCorner,
                bottomEnd = bottomCorner,
            )
        val backgroundColor = meowMiuixCardContainerColor()
        Box(
            modifier =
                modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(backgroundColor),
        ) {
            content()
        }
    }

    @Composable
    override fun InfoPreference(
        title: String,
        modifier: Modifier,
        summary: String?,
        value: String?,
        leading: (@Composable () -> Unit)?,
        trailing: (@Composable () -> Unit)?,
    ) {
        MiuixPreferenceRow(
            title = title,
            modifier = modifier,
            summary = summary,
            value = value,
            enabled = true,
            navigation = false,
            leading = leading,
            trailing = trailing,
            onClick = null,
        )
    }

    @Composable
    override fun ActionPreference(
        title: String,
        modifier: Modifier,
        summary: String?,
        value: String?,
        enabled: Boolean,
        navigation: Boolean,
        leading: (@Composable () -> Unit)?,
        trailing: (@Composable () -> Unit)?,
        onClick: () -> Unit,
    ) {
        MiuixPreferenceRow(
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

    @Composable
    override fun SwitchPreference(
        title: String,
        checked: Boolean,
        onCheckedChange: (Boolean) -> Unit,
        modifier: Modifier,
        summary: String?,
        enabled: Boolean,
        leading: (@Composable () -> Unit)?,
    ) {
        MiuixTogglePreferenceRow(
            title = title,
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier,
            summary = summary,
            enabled = enabled,
            leading = leading,
            controlRole = Role.Switch,
        ) {
            MiuixSwitch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
        }
    }

    @Composable
    override fun CheckboxPreference(
        title: String,
        checked: Boolean,
        onCheckedChange: (Boolean) -> Unit,
        modifier: Modifier,
        summary: String?,
        enabled: Boolean,
        leading: (@Composable () -> Unit)?,
    ) {
        MiuixTogglePreferenceRow(
            title = title,
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier,
            summary = summary,
            enabled = enabled,
            leading = leading,
            controlRole = Role.Checkbox,
        ) {
            MiuixCheckbox(state = ToggleableState(checked), onClick = null, enabled = enabled)
        }
    }

    @Composable
    override fun SliderPreference(
        title: String,
        value: Float,
        onValueChange: (Float) -> Unit,
        modifier: Modifier,
        summary: String?,
        valueRange: ClosedFloatingPointRange<Float>,
        steps: Int,
        enabled: Boolean,
        displayText: String,
        onValueChangeFinished: (() -> Unit)?,
        onClick: (() -> Unit)?,
        marker: Float?,
        keyPoints: List<Float>,
        snapToDefault: Boolean,
        showSteps: Boolean,
    ) {
        MiuixSliderRowContent(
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
            keyPoints = keyPoints,
            snapToDefault = snapToDefault,
        )
    }

    @Composable
    override fun <T> PopupPreference(
        title: String,
        value: T,
        groups: List<List<T>>,
        onValueChange: (T) -> Unit,
        modifier: Modifier,
        summary: String?,
        enabled: Boolean,
        optionLabel: (T) -> String,
        optionSummary: ((T) -> String?)?,
        optionEnabled: ((T) -> Boolean)?,
        optionLeading: (@Composable (T) -> Unit)?,
        collapseOnSelection: Boolean,
    ) {
        MiuixPopupPreferenceContent(
            title = title,
            value = value,
            groups = groups,
            onValueChange = onValueChange,
            modifier = modifier,
            summary = summary,
            enabled = enabled,
            optionLabel = optionLabel,
            optionSummary = optionSummary,
            optionEnabled = optionEnabled,
            optionLeading = optionLeading,
            collapseOnSelection = collapseOnSelection,
        )
    }

    @Composable
    override fun Button(
        text: String,
        onClick: () -> Unit,
        modifier: Modifier,
        enabled: Boolean,
    ) {
        MiuixButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
        ) {
            MiuixText(
                text = text,
                style = MeowTheme.typography.button,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun Modifier.animateSectionHeight(): Modifier {
    var measured by remember { mutableIntStateOf(UnmeasuredSectionHeight) }
    val height = remember { Animatable(UnmeasuredSectionHeight, Int.VectorConverter) }
    LaunchedEffect(measured) {
        if (measured == UnmeasuredSectionHeight) return@LaunchedEffect
        if (height.value == UnmeasuredSectionHeight) {
            height.snapTo(measured)
        } else {
            height.animateTo(measured)
        }
    }
    return this
        .clipToBounds()
        .layout { measurable, constraints ->
            val placeable = measurable.measure(constraints)
            if (measured != placeable.height) measured = placeable.height
            val resolved =
                height.value.takeIf { it != UnmeasuredSectionHeight }
                    ?: placeable.height
            layout(placeable.width, resolved) { placeable.place(0, 0) }
        }
}
