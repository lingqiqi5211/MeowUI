package io.github.lingqiqi5211.meowui.theme.miuix.overlay

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.component.MeowAlertStyle
import io.github.lingqiqi5211.meowui.component.rememberMeowHaptics
import io.github.lingqiqi5211.meowui.spi.LocalMeowOverlayBackdropHandle
import io.github.lingqiqi5211.meowui.theme.MeowTheme
import io.github.lingqiqi5211.meowui.theme.miuix.currentActiveGlass
import top.yukonga.miuix.kmp.basic.Button as MiuixButton
import top.yukonga.miuix.kmp.basic.ButtonDefaults as MiuixButtonDefaults
import top.yukonga.miuix.kmp.basic.Checkbox as MiuixCheckbox
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator as MiuixCircularProgressIndicator
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.basic.TextField as MiuixTextField
import top.yukonga.miuix.kmp.basic.TextFieldDefaults as MiuixTextFieldDefaults
import top.yukonga.miuix.kmp.layout.DialogDefaults
import top.yukonga.miuix.kmp.preference.RadioButtonPreference as MiuixRadioButtonPreference
import top.yukonga.miuix.kmp.window.WindowDialog

@Composable
internal fun MiuixAlertDialogContent(
    show: Boolean,
    title: String,
    message: String,
    confirmText: String,
    cancelText: String?,
    style: MeowAlertStyle,
    confirmEnabled: Boolean,
    confirmModifier: Modifier,
    cancelModifier: Modifier,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    MeowMiuixDialog(
        show = show,
        title = title,
        titleColor =
            if (style == MeowAlertStyle.Warning) {
                MeowTheme.colors.error
            } else {
                MeowTheme.colors.onSurface
            },
        summary = message,
        onDismissRequest = onDismissRequest,
    ) {
        MiuixDialogButtons(
            confirmText = confirmText,
            cancelText = cancelText,
            onConfirm = onConfirm,
            onCancel = onCancel,
            confirmEnabled = confirmEnabled,
            destructive = style == MeowAlertStyle.Warning,
            confirmModifier = confirmModifier,
            cancelModifier = cancelModifier,
        )
    }
}

@Composable
internal fun <T> MiuixSingleChoiceDialogContent(
    show: Boolean,
    title: String,
    selected: T,
    options: List<T>,
    optionLabel: (T) -> String,
    confirmText: String,
    cancelText: String,
    confirmEnabled: Boolean,
    confirmModifier: Modifier,
    cancelModifier: Modifier,
    onSelected: (T) -> Unit,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    MeowMiuixDialog(
        show = show,
        title = title,
        insideMargin = DpSize(0.dp, 24.dp),
        onDismissRequest = onDismissRequest,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            MiuixChoiceList(
                selected = selected,
                options = options,
                optionLabel = optionLabel,
                onSelected = onSelected,
            )
            Spacer(Modifier.height(12.dp))
            MiuixDialogButtons(
                confirmText = confirmText,
                cancelText = cancelText,
                confirmEnabled = confirmEnabled,
                onConfirm = onConfirm,
                onCancel = onDismissRequest,
                modifier = Modifier.padding(horizontal = 24.dp),
                confirmModifier = confirmModifier,
                cancelModifier = cancelModifier,
            )
        }
    }
}

@Composable
internal fun <T> MiuixMultiChoiceDialogContent(
    show: Boolean,
    title: String,
    selected: Set<T>,
    options: List<T>,
    optionLabel: (T) -> String,
    confirmText: String,
    cancelText: String,
    confirmModifier: Modifier,
    cancelModifier: Modifier,
    onToggled: (T) -> Unit,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    MeowMiuixDialog(
        show = show,
        title = title,
        insideMargin = DpSize(0.dp, 24.dp),
        onDismissRequest = onDismissRequest,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            MiuixCheckboxList(
                selected = selected,
                options = options,
                optionLabel = optionLabel,
                onToggled = onToggled,
            )
            Spacer(Modifier.height(12.dp))
            MiuixDialogButtons(
                confirmText = confirmText,
                cancelText = cancelText,
                onConfirm = onConfirm,
                onCancel = onDismissRequest,
                modifier = Modifier.padding(horizontal = 24.dp),
                confirmModifier = confirmModifier,
                cancelModifier = cancelModifier,
            )
        }
    }
}

@Composable
internal fun MiuixTextInputDialogContent(
    show: Boolean,
    title: String,
    value: String,
    placeholder: String,
    validationError: String?,
    confirmText: String,
    cancelText: String,
    singleLine: Boolean,
    minLines: Int,
    maxLines: Int,
    confirmEnabled: Boolean,
    confirmModifier: Modifier,
    cancelModifier: Modifier,
    fieldModifier: Modifier,
    onValueChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    MeowMiuixDialog(
        show = show,
        title = title,
        onDismissRequest = onDismissRequest,
    ) {
        val glass = currentActiveGlass()
        Column(modifier = Modifier.fillMaxWidth()) {
            if (glass != null) {
                glass.TextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .then(fieldModifier),
                    placeholder = placeholder,
                    isError = validationError != null,
                    singleLine = singleLine,
                    minLines = minLines,
                    maxLines = maxLines,
                )
            } else {
                MiuixTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .then(fieldModifier),
                    colors =
                        MiuixTextFieldDefaults.textFieldColors(
                            labelColor =
                                if (validationError == null) {
                                    MeowTheme.colors.onSurfaceVariant
                                } else {
                                    MeowTheme.colors.error
                                },
                            borderColor =
                                if (validationError == null) {
                                    MeowTheme.colors.primary
                                } else {
                                    MeowTheme.colors.error
                                },
                        ),
                    label = placeholder,
                    useLabelAsPlaceholder = true,
                    singleLine = singleLine,
                    minLines = minLines,
                    maxLines = maxLines,
                )
            }
            validationError?.let {
                Spacer(Modifier.height(8.dp))
                MiuixText(
                    text = it,
                    modifier = Modifier.fillMaxWidth(),
                    color = MeowTheme.colors.error,
                    style = MeowTheme.typography.summary,
                )
            }
            Spacer(Modifier.height(20.dp))
            MiuixDialogButtons(
                confirmText = confirmText,
                cancelText = cancelText,
                confirmEnabled = confirmEnabled,
                onConfirm = onConfirm,
                onCancel = onDismissRequest,
                confirmModifier = confirmModifier,
                cancelModifier = cancelModifier,
            )
        }
    }
}

@Composable
internal fun MiuixLoadingDialogContent(
    show: Boolean,
    title: String?,
    message: String?,
    onDismissRequest: (() -> Unit)?,
) {
    MeowMiuixDialog(
        show = show,
        title = title,
        summary = message?.takeIf { it.isNotBlank() },
        onDismissRequest = onDismissRequest,
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            MiuixCircularProgressIndicator(size = 36.dp)
        }
    }
}

@Composable
internal fun MiuixCustomDialogContent(
    show: Boolean,
    title: String,
    confirmText: String,
    cancelText: String?,
    confirmEnabled: Boolean,
    confirmModifier: Modifier,
    cancelModifier: Modifier,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    onDismissRequest: () -> Unit,
    content: @Composable () -> Unit,
) {
    MeowMiuixDialog(
        show = show,
        title = title,
        onDismissRequest = onDismissRequest,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            content()
            Spacer(Modifier.height(20.dp))
            MiuixDialogButtons(
                confirmText = confirmText,
                cancelText = cancelText,
                confirmEnabled = confirmEnabled,
                onConfirm = onConfirm,
                onCancel = onCancel,
                confirmModifier = confirmModifier,
                cancelModifier = cancelModifier,
            )
        }
    }
}

@Composable
private fun MeowMiuixDialog(
    show: Boolean,
    title: String?,
    onDismissRequest: (() -> Unit)?,
    summary: String? = null,
    titleColor: Color = DialogDefaults.titleColor(),
    insideMargin: DpSize = DialogDefaults.insideMargin,
    content: @Composable () -> Unit,
) {
    val glass = currentActiveGlass()
    val overlayBackdrop = LocalMeowOverlayBackdropHandle.current
    if (glass != null && overlayBackdrop != null && glass.hasOverlayBackdrop(overlayBackdrop)) {
        glass.DialogShell(
            show = show,
            title = title,
            titleColor = titleColor,
            summary = summary,
            insideMargin = insideMargin,
            onDismissRequest = onDismissRequest,
            overlayBackdrop = overlayBackdrop,
            content = content,
        )
    } else {
        // 未处于 MeowScaffold 内（overlayBackdrop == null）或未启用 Glass 时统一退回独立窗口 WindowDialog，避免空白或崩溃。
        WindowDialog(
            show = show,
            title = title,
            titleColor = titleColor,
            summary = summary,
            insideMargin = insideMargin,
            onDismissRequest = onDismissRequest,
            content = content,
        )
    }
}

@Composable
private fun MiuixDialogButtons(
    confirmText: String,
    cancelText: String?,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    confirmEnabled: Boolean = true,
    destructive: Boolean = false,
    confirmModifier: Modifier = Modifier,
    cancelModifier: Modifier = Modifier,
) {
    val glass = currentActiveGlass()
    val overlayBackdrop = LocalMeowOverlayBackdropHandle.current
    if (glass != null && overlayBackdrop != null && glass.hasOverlayBackdrop(overlayBackdrop)) {
        glass.DialogButtons(
            confirmText = confirmText,
            cancelText = cancelText,
            onConfirm = onConfirm,
            onCancel = onCancel,
            modifier = modifier,
            confirmEnabled = confirmEnabled,
            destructive = destructive,
            confirmModifier = confirmModifier,
            cancelModifier = cancelModifier,
        )
        return
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        cancelText?.let {
            MiuixButton(
                onClick = onCancel,
                modifier =
                    Modifier
                        .weight(1f)
                        .then(cancelModifier),
            ) {
                MiuixText(
                    text = it,
                    style = MeowTheme.typography.button,
                )
            }
        }
        MiuixButton(
            onClick = onConfirm,
            modifier =
                Modifier
                    .weight(1f)
                    .then(confirmModifier),
            enabled = confirmEnabled,
            colors = MiuixButtonDefaults.buttonColorsPrimary(),
        ) {
            MiuixText(
                text = confirmText,
                style = MeowTheme.typography.button,
            )
        }
    }
}

@Composable
private fun <T> MiuixChoiceList(
    selected: T,
    options: List<T>,
    optionLabel: (T) -> String,
    onSelected: (T) -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(max = 360.dp)
                .verticalScroll(rememberScrollState())
                .selectableGroup(),
    ) {
        options.forEachIndexed { index, option ->
            key(index, option) {
                MiuixRadioButtonPreference(
                    title = optionLabel(option),
                    selected = option == selected,
                    onClick = { onSelected(option) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun <T> MiuixCheckboxList(
    selected: Set<T>,
    options: List<T>,
    optionLabel: (T) -> String,
    onToggled: (T) -> Unit,
) {
    val haptics = rememberMeowHaptics()
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(max = 360.dp)
                .verticalScroll(rememberScrollState()),
    ) {
        options.forEachIndexed { index, option ->
            key(index, option) {
                val isChecked = option in selected
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .toggleable(
                                value = isChecked,
                                role = Role.Checkbox,
                                onValueChange = { checked ->
                                    haptics.toggled(checked)
                                    onToggled(option)
                                },
                            ).padding(horizontal = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MiuixCheckbox(
                        state = if (isChecked) ToggleableState.On else ToggleableState.Off,
                        onClick = null,
                    )
                    Spacer(Modifier.width(12.dp))
                    MiuixText(text = optionLabel(option), modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
