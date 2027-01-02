package io.github.lingqiqi5211.meowui.theme.material

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.component.rememberMeowHaptics
import io.github.lingqiqi5211.meowui.component.rememberSliderHaptic
import kotlin.math.abs
import androidx.compose.material3.Checkbox as MaterialCheckbox
import androidx.compose.material3.DropdownMenuGroup as MaterialDropdownMenuGroup
import androidx.compose.material3.Icon as MaterialIcon
import androidx.compose.material3.SegmentedListItem as MaterialSegmentedListItem
import androidx.compose.material3.SelectableDropdownMenuItem as MaterialDropdownMenuItem
import androidx.compose.material3.SliderDefaults as MaterialSliderDefaults
import androidx.compose.material3.Switch as MaterialSwitch
import androidx.compose.material3.Text as MaterialText

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun MaterialSwitchPreferenceImpl(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier,
    summary: String?,
    enabled: Boolean,
    leading: (@Composable () -> Unit)?,
) {
    val haptics = rememberMeowHaptics()
    val interactionSource = remember { MutableInteractionSource() }
    val movableLeading = rememberMovableOptionalSlot(leading)
    val updateChecked: (Boolean) -> Unit = { newValue ->
        haptics.toggled(newValue)
        onCheckedChange(newValue)
    }

    MaterialSegmentedThemeSyncScope {
        MaterialSegmentedListItem(
            onClick = { updateChecked(!checked) },
            shapes = materialPreferenceItemShapes(),
            modifier =
                modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) {
                        role = Role.Switch
                        toggleableState = if (checked) ToggleableState.On else ToggleableState.Off
                    },
            enabled = enabled,
            leadingContent = movableLeading,
            interactionSource = interactionSource,
            trailingContent = {
                MaterialSwitch(
                    checked = checked,
                    onCheckedChange = null,
                    modifier = Modifier.clearAndSetSemantics {},
                    enabled = enabled,
                    interactionSource = interactionSource,
                    colors =
                        SwitchDefaults.colors(
                            checkedIconColor = MaterialTheme.colorScheme.primary,
                            uncheckedIconColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            disabledCheckedThumbColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.38f),
                            disabledCheckedTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                            disabledCheckedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                            disabledUncheckedThumbColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.38f),
                            disabledUncheckedTrackColor =
                                MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.12f),
                            disabledUncheckedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                            disabledUncheckedIconColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        ),
                    thumbContent =
                        if (checked || enabled) {
                            {
                                MaterialIcon(
                                    imageVector = if (checked) Icons.Filled.Check else Icons.Filled.Close,
                                    contentDescription = null,
                                    modifier = Modifier.size(SwitchDefaults.IconSize),
                                )
                            }
                        } else {
                            null
                        },
                )
            },
            supportingContent =
                summary?.takeIf(String::isNotBlank)?.let { text ->
                    { MaterialPreferenceSupportingText(text) }
                },
            verticalAlignment = Alignment.CenterVertically,
            colors = materialPreferenceItemColors(),
        ) {
            MaterialPreferenceHeadline(
                text = title,
                hasSupportingContent = !summary.isNullOrBlank(),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun MaterialCheckboxPreferenceImpl(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier,
    summary: String?,
    enabled: Boolean,
    leading: (@Composable () -> Unit)?,
) {
    val haptics = rememberMeowHaptics()
    val movableLeading = rememberMovableOptionalSlot(leading)
    MaterialSegmentedThemeSyncScope {
        MaterialSegmentedListItem(
            checked = checked,
            onCheckedChange = { newValue ->
                haptics.toggled(newValue)
                onCheckedChange(newValue)
            },
            shapes = materialPreferenceItemShapes(),
            modifier = modifier.fillMaxWidth(),
            enabled = enabled,
            leadingContent = movableLeading,
            trailingContent = {
                MaterialCheckbox(
                    checked = checked,
                    onCheckedChange = null,
                    enabled = enabled,
                )
            },
            supportingContent =
                summary?.takeIf(String::isNotBlank)?.let { text ->
                    { MaterialPreferenceSupportingText(text) }
                },
            verticalAlignment = Alignment.CenterVertically,
            colors = materialPreferenceItemColors(),
        ) {
            MaterialPreferenceHeadline(
                text = title,
                hasSupportingContent = !summary.isNullOrBlank(),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun MaterialSliderPreferenceImpl(
    title: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier,
    summary: String?,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    enabled: Boolean,
    valueText: String,
    onValueChangeFinished: (() -> Unit)?,
    onClick: (() -> Unit)?,
    defaultValue: Float?,
    snapToDefault: Boolean,
    showSteps: Boolean,
) {
    val haptics = rememberMeowHaptics()
    val sliderHaptic = rememberSliderHaptic(value, valueRange)
    val sliderState = rememberMeowSliderState(value, steps, valueRange)
    sliderState.value = value
    val snap: (Float) -> Float = { newValue ->
        val span = valueRange.endInclusive - valueRange.start
        if (snapToDefault && defaultValue != null && steps == 0 &&
            abs(newValue - defaultValue) <= span * SliderMagnetThreshold
        ) {
            defaultValue
        } else {
            newValue
        }
    }
    val defaultColors = MaterialSliderDefaults.colors()
    val sliderColors =
        if (showSteps) {
            defaultColors
        } else {
            defaultColors.copy(
                activeTickColor = Color.Transparent,
                inactiveTickColor = Color.Transparent,
                disabledActiveTickColor = Color.Transparent,
                disabledInactiveTickColor = Color.Transparent,
            )
        }
    val supportingContent: @Composable () -> Unit = {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = materialPreferenceInternalPadding()),
        ) {
            summary?.takeIf(String::isNotBlank)?.let {
                MaterialPreferenceSupportingText(it, bottomPadding = false)
            }
            Spacer(Modifier.height(12.dp))
            MeowMaterialSlider(
                state = sliderState,
                onValueChange = { rawValue ->
                    val newValue = snap(rawValue)
                    sliderHaptic.onValueChange(newValue, valueRange, steps, defaultValue, haptics)
                    onValueChange(newValue)
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = enabled,
                onValueChangeFinished = onValueChangeFinished,
                colors = sliderColors,
                track = { state: SliderState ->
                    MaterialSliderDefaults.Track(
                        sliderState = state,
                        modifier =
                            if (defaultValue != null) {
                                Modifier.drawDefaultValueMarker(
                                    fraction =
                                        (defaultValue - valueRange.start) /
                                            (valueRange.endInclusive - valueRange.start),
                                    valueFraction = { state.coercedValueAsFraction },
                                    activeColor =
                                        if (enabled) {
                                            defaultColors.activeTickColor
                                        } else {
                                            defaultColors.disabledActiveTickColor
                                        },
                                    inactiveColor =
                                        if (enabled) {
                                            defaultColors.inactiveTickColor
                                        } else {
                                            defaultColors.disabledInactiveTickColor
                                        },
                                )
                            } else {
                                Modifier
                            },
                        enabled = enabled,
                        colors = sliderColors,
                    )
                },
            )
        }
    }
    val headline: @Composable () -> Unit = {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.weight(1f)) {
                MaterialPreferenceHeadline(
                    text = title,
                    hasSupportingContent = true,
                )
            }
            MaterialText(
                text = valueText,
                modifier = Modifier.padding(top = materialPreferenceInternalPadding()),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
    MaterialSegmentedThemeSyncScope {
        if (onClick != null) {
            MaterialSegmentedListItem(
                onClick = onClick,
                shapes = materialPreferenceItemShapes(),
                modifier = modifier.fillMaxWidth(),
                enabled = enabled,
                supportingContent = supportingContent,
                colors = materialPreferenceItemColors(),
                content = headline,
            )
        } else {
            MaterialSegmentedListItem(
                shapes = materialPreferenceItemShapes(),
                modifier = modifier.fillMaxWidth(),
                enabled = enabled,
                supportingContent = supportingContent,
                colors = materialPreferenceItemColors(),
                content = headline,
            )
        }
    }
}

private fun Modifier.drawDefaultValueMarker(
    fraction: Float,
    valueFraction: () -> Float,
    activeColor: Color,
    inactiveColor: Color,
): Modifier =
    drawWithContent {
        drawContent()
        val rtl = layoutDirection == LayoutDirection.Rtl
        val x = (if (rtl) 1f - fraction else fraction) * size.width
        val covered = fraction <= valueFraction()
        drawCircle(
            color = if (covered) activeColor else inactiveColor,
            radius = 2.dp.toPx(),
            center = Offset(x, size.height / 2f),
        )
    }

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun <T> MaterialChoicePreferenceImpl(
    title: String,
    value: T,
    groups: List<List<T>>,
    onValueChange: (T) -> Unit,
    modifier: Modifier,
    summary: String?,
    enabled: Boolean,
    leading: (@Composable () -> Unit)?,
    optionLabel: (T) -> String,
    optionSummary: ((T) -> String?)?,
    optionEnabled: ((T) -> Boolean)?,
    optionLeading: (@Composable (T) -> Unit)?,
    collapseOnSelection: Boolean,
) {
    var expanded by remember { mutableStateOf(false) }
    val haptics = rememberMeowHaptics()

    MaterialPreferenceRow(
        title = title,
        modifier = modifier,
        summary = summary,
        value = optionLabel(value),
        enabled = enabled,
        leading = leading,
        trailing = {
            Box {
                MaterialIcon(
                    imageVector = Icons.Filled.ArrowDropDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                MeowMaterialMenuPopup(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                ) {
                    groups.forEachIndexed { groupIndex, groupOptions ->
                        if (groupIndex > 0) {
                            Spacer(Modifier.height(MenuDefaults.GroupSpacing))
                        }
                        MaterialDropdownMenuGroup(
                            shapes = MenuDefaults.groupShapes(),
                        ) {
                            groupOptions.forEachIndexed { index, option ->
                                key(index, option) {
                                    if (index > 0) {
                                        Spacer(Modifier.height(ListItemDefaults.SegmentedGap))
                                    }
                                    MaterialDropdownMenuItem(
                                        text = { MaterialText(optionLabel(option)) },
                                        supportingText =
                                            optionSummary
                                                ?.invoke(option)
                                                ?.takeIf(String::isNotBlank)
                                                ?.let { text -> { MaterialText(text) } },
                                        onClick = {
                                            haptics.picked()
                                            onValueChange(option)
                                            if (collapseOnSelection) expanded = false
                                        },
                                        enabled =
                                            enabled &&
                                                (optionEnabled?.invoke(option) ?: true),
                                        selected = option == value,
                                        leadingIcon =
                                            optionLeading?.let { leading ->
                                                { leading(option) }
                                            },
                                        shapes =
                                            MenuDefaults.itemShape(
                                                index = index,
                                                count = groupOptions.size,
                                            ),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        onClick = {
            haptics.menuOpened()
            expanded = true
        },
    )
}

private const val SliderMagnetThreshold = 0.02f
