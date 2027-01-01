package io.github.lingqiqi5211.meowui.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.lingqiqi5211.meowui.spi.InternalMeowUiApi
import io.github.lingqiqi5211.meowui.spi.LocalMeowThemeSuite

enum class MeowAlertStyle {
    Standard,
    Warning,
}

@Composable
fun MeowAlertDialog(
    show: Boolean,
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
    confirmText: String = "OK",
    cancelText: String? = "Cancel",
    style: MeowAlertStyle = MeowAlertStyle.Standard,
    confirmEnabled: Boolean = true,
    onCancel: (() -> Unit)? = null,
    confirmModifier: Modifier = Modifier,
    cancelModifier: Modifier = Modifier,
) {
    val (displayTitle, displayMessage) = rememberDialogValue(show, title to message) { title to message }
    val cancelAction = onCancel ?: onDismissRequest
    LocalMeowThemeSuite.current.overlay.AlertDialog(
        show = show,
        title = displayTitle,
        message = displayMessage,
        confirmText = confirmText,
        cancelText = cancelText,
        style = style,
        confirmEnabled = confirmEnabled,
        confirmModifier = confirmModifier,
        cancelModifier = cancelModifier,
        onConfirm = { if (show && confirmEnabled) onConfirm() },
        onCancel = { if (show) cancelAction() },
        onDismissRequest = { if (show) onDismissRequest() },
    )
}

@Composable
fun <T> MeowSingleChoiceDialog(
    show: Boolean,
    title: String,
    selected: T,
    options: List<T>,
    onSelected: (T) -> Unit,
    onDismissRequest: () -> Unit,
    optionLabel: (T) -> String = { it.toString() },
    cancelText: String = "Cancel",
    confirmText: String = "OK",
    confirmModifier: Modifier = Modifier,
    cancelModifier: Modifier = Modifier,
) {
    var draft by remember(show) { mutableStateOf(selected) }
    val (displayDraft, confirmEnabled) =
        rememberDialogValue(show, selected to false) { draft to (draft in options) }

    LocalMeowThemeSuite.current.overlay.SingleChoiceDialog(
        show = show,
        title = title,
        selected = displayDraft,
        options = options,
        optionLabel = optionLabel,
        confirmText = confirmText,
        cancelText = cancelText,
        confirmEnabled = confirmEnabled,
        confirmModifier = confirmModifier,
        cancelModifier = cancelModifier,
        onSelected = { if (show) draft = it },
        onConfirm = { if (show && confirmEnabled) onSelected(draft) },
        onDismissRequest = { if (show) onDismissRequest() },
    )
}

@Composable
fun <T> MeowMultiChoiceDialog(
    show: Boolean,
    title: String,
    selected: Set<T>,
    options: List<T>,
    onConfirmed: (Set<T>) -> Unit,
    onDismissRequest: () -> Unit,
    optionLabel: (T) -> String = { it.toString() },
    cancelText: String = "Cancel",
    confirmText: String = "OK",
    confirmModifier: Modifier = Modifier,
    cancelModifier: Modifier = Modifier,
) {
    var draft by remember(show) { mutableStateOf(selected) }
    val displayDraft = rememberDialogValue(show, selected) { draft }
    val toggle: (T) -> Unit = { option ->
        if (show) draft = if (option in draft) draft - option else draft + option
    }

    LocalMeowThemeSuite.current.overlay.MultiChoiceDialog(
        show = show,
        title = title,
        selected = displayDraft,
        options = options,
        optionLabel = optionLabel,
        confirmText = confirmText,
        cancelText = cancelText,
        confirmModifier = confirmModifier,
        cancelModifier = cancelModifier,
        onToggled = toggle,
        onConfirm = { if (show) onConfirmed(draft) },
        onDismissRequest = { if (show) onDismissRequest() },
    )
}

@Composable
fun MeowTextInputDialog(
    show: Boolean,
    title: String,
    initialValue: String,
    onConfirm: (String) -> Unit,
    onDismissRequest: () -> Unit,
    placeholder: String = "",
    confirmText: String = "OK",
    cancelText: String = "Cancel",
    singleLine: Boolean = true,
    minLines: Int = if (singleLine) 1 else 3,
    maxLines: Int = if (singleLine) 1 else 6,
    allowBlank: Boolean = true,
    blankErrorText: String = MeowDefaultBlankErrorText,
    validator: (String) -> String? = { null },
    confirmModifier: Modifier = Modifier,
    cancelModifier: Modifier = Modifier,
    fieldModifier: Modifier = Modifier,
) {
    var draft by remember(show) { mutableStateOf(initialValue) }
    val resolvedMinLines = if (singleLine) 1 else minLines.coerceAtLeast(1)
    val resolvedMaxLines = if (singleLine) 1 else maxLines.coerceAtLeast(resolvedMinLines)
    val (displayDraft, validationError) =
        rememberDialogValue<Pair<String, String?>>(show, initialValue to null) {
            draft to
                validateTextInput(
                    value = draft,
                    allowBlank = allowBlank,
                    blankErrorText = blankErrorText,
                    validator = validator,
                )
        }
    val confirmEnabled = validationError == null

    LocalMeowThemeSuite.current.overlay.TextInputDialog(
        show = show,
        title = title,
        value = displayDraft,
        placeholder = placeholder,
        validationError = validationError,
        confirmText = confirmText,
        cancelText = cancelText,
        singleLine = singleLine,
        minLines = resolvedMinLines,
        maxLines = resolvedMaxLines,
        confirmEnabled = confirmEnabled,
        confirmModifier = confirmModifier,
        cancelModifier = cancelModifier,
        fieldModifier = fieldModifier,
        onValueChange = { if (show) draft = it },
        onConfirm = { if (show && confirmEnabled) onConfirm(draft) },
        onDismissRequest = { if (show) onDismissRequest() },
    )
}

@Composable
fun MeowLoadingDialog(
    show: Boolean,
    title: String? = null,
    message: String? = null,
    onDismissRequest: (() -> Unit)? = null,
) {
    val (displayTitle, displayMessage) = rememberDialogValue(show, title to message) { title to message }
    val dismiss = onDismissRequest?.let { action -> { if (show) action() } }
    LocalMeowThemeSuite.current.overlay.LoadingDialog(
        show = show,
        title = displayTitle,
        message = displayMessage,
        onDismissRequest = dismiss,
    )
}

/**
 * 供 `:meowui-color` 等扩展模块复用当前主题原生弹窗外壳的内部自定义弹窗。
 */
@Composable
@InternalMeowUiApi
fun MeowCustomDialog(
    show: Boolean,
    title: String,
    confirmText: String,
    cancelText: String?,
    confirmEnabled: Boolean = true,
    confirmModifier: Modifier = Modifier,
    cancelModifier: Modifier = Modifier,
    onConfirm: () -> Unit,
    onCancel: (() -> Unit)? = null,
    onDismissRequest: () -> Unit,
    content: @Composable () -> Unit,
) {
    val displayTitle = rememberDialogValue(show, title) { title }
    val cancelAction = onCancel ?: onDismissRequest
    LocalMeowThemeSuite.current.overlay.CustomDialog(
        show = show,
        title = displayTitle,
        confirmText = confirmText,
        cancelText = cancelText,
        confirmEnabled = confirmEnabled,
        confirmModifier = confirmModifier,
        cancelModifier = cancelModifier,
        onConfirm = { if (show && confirmEnabled) onConfirm() },
        onCancel = { if (show) cancelAction() },
        onDismissRequest = { if (show) onDismissRequest() },
        content = content,
    )
}

@Composable
@InternalMeowUiApi
fun <T> rememberDialogValue(
    show: Boolean,
    initialValue: T,
    value: () -> T,
): T {
    val lastVisible = remember { mutableStateOf(initialValue) }
    val current = if (show) value() else lastVisible.value
    SideEffect {
        if (show) lastVisible.value = current
    }
    return current
}

private fun validateTextInput(
    value: String,
    allowBlank: Boolean,
    blankErrorText: String,
    validator: (String) -> String?,
): String? =
    when {
        !allowBlank && value.isBlank() -> blankErrorText
        else -> validator(value)
    }
