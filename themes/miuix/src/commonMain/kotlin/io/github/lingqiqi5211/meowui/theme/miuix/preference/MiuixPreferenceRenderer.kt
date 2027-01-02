package io.github.lingqiqi5211.meowui.theme.miuix.preference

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
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.component.MeowPreferenceSectionEntry
import io.github.lingqiqi5211.meowui.component.meowScaffoldScroll
import io.github.lingqiqi5211.meowui.spi.LocalMeowScrollContext
import io.github.lingqiqi5211.meowui.spi.MeowPreferenceRenderer
import io.github.lingqiqi5211.meowui.theme.MeowDimensions
import io.github.lingqiqi5211.meowui.theme.MeowTheme
import io.github.lingqiqi5211.meowui.theme.miuix.currentOverscrollBounce
import io.github.lingqiqi5211.meowui.theme.miuix.meowMiuixCardContainerColor
import top.yukonga.miuix.kmp.basic.Button as MiuixButton
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.CardDefaults as MiuixCardDefaults
import top.yukonga.miuix.kmp.basic.Checkbox as MiuixCheckbox
import top.yukonga.miuix.kmp.basic.ScrollBehavior as MiuixTopAppBarScrollBehavior
import top.yukonga.miuix.kmp.basic.SmallTitle as MiuixSmallTitle
import top.yukonga.miuix.kmp.basic.Switch as MiuixSwitch
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.scrollEndHaptic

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
        val scrollBehavior =
            LocalMeowScrollContext.current.nativeScrollBehavior as? MiuixTopAppBarScrollBehavior
        val onOverscrollChanged: ((Float) -> Unit)? =
            remember(scrollBehavior) {
                scrollBehavior?.let { behavior ->
                    { offset: Float -> behavior.state.overscrollOffset = offset }
                }
            }
        Column(
            modifier =
                modifier
                    .scrollEndHaptic()
                    .then(
                        if (bounce) {
                            Modifier.overScrollVertical(onOffsetChanged = onOverscrollChanged)
                        } else {
                            Modifier
                        },
                    )
                    .meowScaffoldScroll()
                    .fillMaxSize()
                    .then(
                        if (bounce) {
                            Modifier.verticalScroll(scrollState, overscrollEffect = null)
                        } else {
                            Modifier.verticalScroll(scrollState)
                        },
                    )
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
                modifier = Modifier.fillMaxWidth(),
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
            remember(topCorner, bottomCorner) {
                RoundedCornerShape(
                    topStart = topCorner,
                    topEnd = topCorner,
                    bottomStart = bottomCorner,
                    bottomEnd = bottomCorner,
                )
            }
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
        leading: (@Composable () -> Unit)?,
    ) {
        MiuixPopupPreferenceContent(
            title = title,
            value = value,
            groups = groups,
            onValueChange = onValueChange,
            modifier = modifier,
            summary = summary,
            enabled = enabled,
            leading = leading,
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
