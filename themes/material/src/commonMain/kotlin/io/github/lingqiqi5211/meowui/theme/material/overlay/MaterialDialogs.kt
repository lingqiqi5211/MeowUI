package io.github.lingqiqi5211.meowui.theme.material

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import io.github.lingqiqi5211.meowui.component.MeowAlertStyle
import io.github.lingqiqi5211.meowui.component.rememberMeowHaptics
import androidx.compose.material3.Button as MaterialButton
import androidx.compose.material3.ButtonDefaults as MaterialButtonDefaults
import androidx.compose.material3.Checkbox as MaterialCheckbox
import androidx.compose.material3.CircularProgressIndicator as MaterialCircularProgressIndicator
import androidx.compose.material3.RadioButton as MaterialRadioButton
import androidx.compose.material3.Text as MaterialText
import androidx.compose.material3.TextButton as MaterialTextButton
import androidx.compose.material3.TextField as MaterialTextField

@Composable
internal fun MaterialAlertDialogImpl(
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
    val isWarning = style == MeowAlertStyle.Warning

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = {
            MaterialText(
                text = title,
                color =
                    if (isWarning) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
            )
        },
        text = {
            MaterialText(message)
        },
        confirmButton = {
            MaterialButton(
                onClick = onConfirm,
                modifier = confirmModifier,
                enabled = confirmEnabled,
                colors =
                    if (isWarning) {
                        MaterialButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError,
                        )
                    } else {
                        MaterialButtonDefaults.buttonColors()
                    },
            ) {
                MaterialText(confirmText)
            }
        },
        dismissButton = {
            cancelText?.let {
                MaterialTextButton(onClick = onCancel, modifier = cancelModifier) {
                    MaterialText(it)
                }
            }
        },
    )
}

@Composable
internal fun <T> MaterialSingleChoiceDialogImpl(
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
    val haptics = rememberMeowHaptics()
    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { MaterialText(title) },
        text = {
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
                        val isSelected = option == selected
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .selectable(
                                        selected = isSelected,
                                        role = Role.RadioButton,
                                        onClick = {
                                            haptics.toggled(!isSelected)
                                            onSelected(option)
                                        },
                                    ).padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            MaterialRadioButton(
                                selected = isSelected,
                                onClick = null,
                            )
                            Spacer(Modifier.width(12.dp))
                            MaterialText(
                                text = optionLabel(option),
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodyLarge,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            MaterialButton(
                onClick = onConfirm,
                modifier = confirmModifier,
                enabled = confirmEnabled,
            ) {
                MaterialText(confirmText)
            }
        },
        dismissButton = {
            MaterialTextButton(onClick = onDismissRequest, modifier = cancelModifier) {
                MaterialText(cancelText)
            }
        },
    )
}

@Composable
internal fun <T> MaterialMultiChoiceDialogImpl(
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
    val haptics = rememberMeowHaptics()
    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { MaterialText(title) },
        text = {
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
                                    ).padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            MaterialCheckbox(checked = isChecked, onCheckedChange = null)
                            Spacer(Modifier.width(12.dp))
                            MaterialText(
                                text = optionLabel(option),
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodyLarge,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            MaterialButton(onClick = onConfirm, modifier = confirmModifier) {
                MaterialText(confirmText)
            }
        },
        dismissButton = {
            MaterialTextButton(onClick = onDismissRequest, modifier = cancelModifier) {
                MaterialText(cancelText)
            }
        },
    )
}

@Composable
internal fun MaterialTextInputDialogImpl(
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
    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { MaterialText(title) },
        text = {
            MaterialTextField(
                value = value,
                onValueChange = onValueChange,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .then(fieldModifier),
                placeholder =
                    placeholder.takeIf { it.isNotBlank() }?.let { hint ->
                        { MaterialText(hint) }
                    },
                supportingText =
                    validationError?.let { error ->
                        { MaterialText(error) }
                    },
                isError = validationError != null,
                singleLine = singleLine,
                minLines = minLines,
                maxLines = maxLines,
            )
        },
        confirmButton = {
            MaterialButton(
                onClick = onConfirm,
                modifier = confirmModifier,
                enabled = confirmEnabled,
            ) {
                MaterialText(confirmText)
            }
        },
        dismissButton = {
            MaterialTextButton(onClick = onDismissRequest, modifier = cancelModifier) {
                MaterialText(cancelText)
            }
        },
    )
}

@Composable
internal fun MaterialLoadingDialogImpl(
    title: String?,
    message: String?,
    onDismissRequest: (() -> Unit)?,
) {
    val dismissible = onDismissRequest != null

    AlertDialog(
        onDismissRequest = { onDismissRequest?.invoke() },
        title =
            title?.let { dialogTitle ->
                { MaterialText(dialogTitle) }
            },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                message?.takeIf { it.isNotBlank() }?.let {
                    MaterialText(
                        text = it,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(20.dp))
                }
                MaterialCircularProgressIndicator(
                    modifier = Modifier.size(36.dp),
                )
            }
        },
        confirmButton = {},
        properties =
            DialogProperties(
                dismissOnBackPress = dismissible,
                dismissOnClickOutside = dismissible,
            ),
    )
}

@Composable
internal fun MaterialCustomDialogImpl(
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
    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { MaterialText(title) },
        text = content,
        confirmButton = {
            MaterialTextButton(
                onClick = onConfirm,
                modifier = confirmModifier,
                enabled = confirmEnabled,
            ) {
                MaterialText(confirmText)
            }
        },
        dismissButton = {
            cancelText?.let {
                MaterialTextButton(onClick = onCancel, modifier = cancelModifier) {
                    MaterialText(it)
                }
            }
        },
    )
}
