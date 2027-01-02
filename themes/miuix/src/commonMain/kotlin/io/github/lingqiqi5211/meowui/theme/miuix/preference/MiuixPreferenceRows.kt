package io.github.lingqiqi5211.meowui.theme.miuix.preference

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.component.rememberMeowHaptics
import io.github.lingqiqi5211.meowui.spi.InternalMeowUiApi
import io.github.lingqiqi5211.meowui.spi.LocalMeowOverlayBackdropHandle
import io.github.lingqiqi5211.meowui.theme.MeowTheme
import io.github.lingqiqi5211.meowui.theme.miuix.currentActiveGlass
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.Slider as MiuixSlider
import top.yukonga.miuix.kmp.basic.SliderDefaults as MiuixSliderDefaults
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.preference.ArrowPreference as MiuixArrowPreference
import top.yukonga.miuix.kmp.preference.WindowSpinnerPreference as MiuixWindowSpinnerPreference
import top.yukonga.miuix.kmp.theme.LocalContentColor as MiuixLocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme

private const val SliderMagnetThreshold = 0.02f

@Composable
internal fun MiuixPreferenceRow(
    title: String,
    modifier: Modifier,
    summary: String?,
    value: String?,
    enabled: Boolean,
    navigation: Boolean,
    leading: (@Composable () -> Unit)?,
    trailing: (@Composable () -> Unit)?,
    onClick: (() -> Unit)?,
) {
    val rowModifier =
        if (onClick == null) {
            modifier
        } else {
            modifier.semantics(mergeDescendants = true) {
                role = Role.Button
                if (!enabled) disabled()
            }
        }
    val endActions: (@Composable RowScope.() -> Unit)? =
        if (value.isNullOrBlank() && trailing == null) {
            null
        } else {
            {
                value?.takeIf(String::isNotBlank)?.let {
                    MiuixText(
                        text = it,
                        color =
                            if (enabled) {
                                MiuixTheme.colorScheme.onSurfaceVariantActions
                            } else {
                                MiuixTheme.colorScheme.disabledOnSecondaryVariant
                            },
                        style = MeowTheme.typography.value,
                        maxLines = 1,
                        textAlign = TextAlign.End,
                    )
                }
                trailing?.invoke()
            }
        }
    if (navigation) {
        MiuixArrowPreference(
            title = title,
            modifier = rowModifier,
            summary = summary,
            startAction = miuixStartAction(leading, enabled),
            endActions = { endActions?.invoke(this) },
            onClick = onClick,
            enabled = enabled,
        )
    } else {
        BasicComponent(
            title = title,
            modifier = rowModifier,
            summary = summary,
            startAction = miuixStartAction(leading, enabled),
            endActions = endActions,
            onClick = onClick,
            enabled = enabled,
        )
    }
}

@Composable
internal fun MiuixTogglePreferenceRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier,
    summary: String?,
    enabled: Boolean,
    leading: (@Composable () -> Unit)?,
    controlRole: Role,
    control: @Composable () -> Unit,
) {
    val haptics = rememberMeowHaptics()
    BasicComponent(
        title = title,
        summary = summary,
        modifier =
            modifier.semantics(mergeDescendants = true) {
                role = controlRole
                toggleableState = ToggleableState(checked)
                if (!enabled) disabled()
            },
        enabled = enabled,
        startAction = miuixStartAction(leading, enabled),
        endActions = {
            Box(
                Modifier
                    .focusProperties { canFocus = false }
                    .clearAndSetSemantics {},
            ) {
                control()
            }
        },
        onClick = {
            haptics.toggled(!checked)
            onCheckedChange(!checked)
        },
    )
}

@Composable
internal fun MiuixSliderRowContent(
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
    keyPoints: List<Float>,
    snapToDefault: Boolean,
) {
    val resolvedKeyPoints = keyPoints.takeIf { it.isNotEmpty() }
    BasicComponent(
        modifier = modifier,
        title = title,
        summary = summary,
        endActions = {
            MiuixText(
                text = displayText,
                modifier =
                    Modifier
                        .padding(end = 8.dp)
                        .align(Alignment.CenterVertically)
                        .weight(1f, fill = false),
                color =
                    if (enabled) {
                        MiuixTheme.colorScheme.onSurfaceVariantActions
                    } else {
                        MiuixTheme.colorScheme.disabledOnSecondaryVariant
                    },
                style = MeowTheme.typography.value,
            )
        },
        bottomAction = {
            MiuixSlider(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                enabled = enabled,
                valueRange = valueRange,
                steps = steps,
                onValueChangeFinished = onValueChangeFinished,
                hapticEffect =
                    if (steps > 0 || resolvedKeyPoints != null) {
                        MiuixSliderDefaults.SliderHapticEffect.Step
                    } else {
                        MiuixSliderDefaults.SliderHapticEffect.Edge
                    },
                showKeyPoints = resolvedKeyPoints != null,
                keyPoints = resolvedKeyPoints,
                magnetThreshold = if (snapToDefault) SliderMagnetThreshold else 0f,
            )
        },
        onClick = onClick,
        enabled = enabled,
    )
}

@Composable
internal fun <T> MiuixPopupPreferenceContent(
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
    val glass = currentActiveGlass()
    val overlayBackdrop = LocalMeowOverlayBackdropHandle.current
    if (glass != null && overlayBackdrop != null && glass.hasOverlayBackdrop(overlayBackdrop)) {
        glass.PopupPreference(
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
            overlayBackdrop = overlayBackdrop,
        )
        return
    }

    fun item(option: T): DropdownItem =
        DropdownItem(
            text = optionLabel(option),
            summary = optionSummary?.invoke(option),
            enabled = enabled && (optionEnabled?.invoke(option) ?: true),
            selected = option == value,
            onClick = { if (enabled) onValueChange(option) },
            icon =
                optionLeading?.let { leading ->
                    { iconModifier -> Box(modifier = iconModifier) { leading(option) } }
                },
        )

    MiuixWindowSpinnerPreference(
        entries = groups.map { group -> DropdownEntry(items = group.map(::item)) },
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = miuixStartAction(leading, enabled),
        enabled = enabled,
        collapseOnSelection = collapseOnSelection,
    )
}

@InternalMeowUiApi
fun miuixStartAction(
    leading: (@Composable () -> Unit)?,
    enabled: Boolean = true,
): (@Composable () -> Unit)? =
    leading?.let { icon ->
        {
            val contentColor =
                if (enabled) {
                    MiuixTheme.colorScheme.onSurface
                } else {
                    MiuixTheme.colorScheme.disabledOnSecondaryVariant
                }
            CompositionLocalProvider(MiuixLocalContentColor provides contentColor) {
                Box(modifier = Modifier.padding(end = 6.dp)) {
                    icon()
                }
            }
        }
    }
