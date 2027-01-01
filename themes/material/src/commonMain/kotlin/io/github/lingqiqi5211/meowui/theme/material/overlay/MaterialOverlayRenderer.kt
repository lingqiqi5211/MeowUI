package io.github.lingqiqi5211.meowui.theme.material

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.component.MeowAlertStyle
import io.github.lingqiqi5211.meowui.spi.MeowOverlayRenderer
import io.github.lingqiqi5211.meowui.theme.MeowTheme
import androidx.compose.material3.ModalBottomSheet as MaterialModalBottomSheet
import androidx.compose.material3.Text as MaterialText

/**
 * Material 3 Expressive 弹窗、底部抽屉与全屏展开式搜索框渲染实现。
 */
internal object MaterialOverlayRenderer : MeowOverlayRenderer {
    @Composable
    override fun AlertDialog(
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
        if (!show) return
        MaterialAlertDialogImpl(
            title = title,
            message = message,
            confirmText = confirmText,
            cancelText = cancelText,
            style = style,
            confirmEnabled = confirmEnabled,
            confirmModifier = confirmModifier,
            cancelModifier = cancelModifier,
            onConfirm = onConfirm,
            onCancel = onCancel,
            onDismissRequest = onDismissRequest,
        )
    }

    @Composable
    override fun <T> SingleChoiceDialog(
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
        if (!show) return
        MaterialSingleChoiceDialogImpl(
            title = title,
            selected = selected,
            options = options,
            optionLabel = optionLabel,
            confirmText = confirmText,
            cancelText = cancelText,
            confirmEnabled = confirmEnabled,
            confirmModifier = confirmModifier,
            cancelModifier = cancelModifier,
            onSelected = onSelected,
            onConfirm = onConfirm,
            onDismissRequest = onDismissRequest,
        )
    }

    @Composable
    override fun <T> MultiChoiceDialog(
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
        if (!show) return
        MaterialMultiChoiceDialogImpl(
            title = title,
            selected = selected,
            options = options,
            optionLabel = optionLabel,
            confirmText = confirmText,
            cancelText = cancelText,
            confirmModifier = confirmModifier,
            cancelModifier = cancelModifier,
            onToggled = onToggled,
            onConfirm = onConfirm,
            onDismissRequest = onDismissRequest,
        )
    }

    @Composable
    override fun TextInputDialog(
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
        if (!show) return
        MaterialTextInputDialogImpl(
            title = title,
            value = value,
            placeholder = placeholder,
            validationError = validationError,
            confirmText = confirmText,
            cancelText = cancelText,
            singleLine = singleLine,
            minLines = minLines,
            maxLines = maxLines,
            confirmEnabled = confirmEnabled,
            confirmModifier = confirmModifier,
            cancelModifier = cancelModifier,
            fieldModifier = fieldModifier,
            onValueChange = onValueChange,
            onConfirm = onConfirm,
            onDismissRequest = onDismissRequest,
        )
    }

    @Composable
    override fun LoadingDialog(
        show: Boolean,
        title: String?,
        message: String?,
        onDismissRequest: (() -> Unit)?,
    ) {
        if (!show) return
        MaterialLoadingDialogImpl(
            title = title,
            message = message,
            onDismissRequest = onDismissRequest,
        )
    }

    @Composable
    override fun CustomDialog(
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
        if (!show) return
        MaterialCustomDialogImpl(
            title = title,
            confirmText = confirmText,
            cancelText = cancelText,
            confirmEnabled = confirmEnabled,
            confirmModifier = confirmModifier,
            cancelModifier = cancelModifier,
            onConfirm = onConfirm,
            onCancel = onCancel,
            onDismissRequest = onDismissRequest,
            content = content,
        )
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun BottomSheet(
        show: Boolean,
        onDismissRequest: () -> Unit,
        modifier: Modifier,
        title: String,
        startAction: (@Composable () -> Unit)?,
        endAction: (@Composable () -> Unit)?,
        fullHeight: Boolean,
        content: @Composable ColumnScope.() -> Unit,
    ) {
        val sheetState =
            rememberBottomSheetState(
                initialValue = SheetValue.Hidden,
                enabledValues =
                    if (fullHeight) {
                        setOf(SheetValue.Hidden, SheetValue.Expanded)
                    } else {
                        SheetValue.entries.toSet()
                    },
            )
        var visible by remember { mutableStateOf(show) }
        LaunchedEffect(show) {
            if (show) {
                visible = true
            } else if (visible) {
                sheetState.hide()
                visible = false
            }
        }
        if (visible) {
            MaterialModalBottomSheet(
                onDismissRequest = onDismissRequest,
                modifier = modifier,
                sheetState = sheetState,
            ) {
                MaterialBottomSheetHeader(
                    title = title,
                    startAction = startAction,
                    endAction = endAction,
                )
                Column(
                    modifier =
                        Modifier
                            .then(if (fullHeight) Modifier.weight(1f) else Modifier)
                            .padding(
                                start = MeowTheme.dimensions.pageHorizontalPadding,
                                end = MeowTheme.dimensions.pageHorizontalPadding,
                                bottom = MeowTheme.dimensions.pageHorizontalPadding,
                            ),
                    content = content,
                )
            }
        }
    }

    @Composable
    override fun SearchBarCollapsed(placeholder: String) {
        MaterialCollapsedSearchBar(placeholder = placeholder)
    }

    @Composable
    override fun SearchBarExpandedOverlay(
        query: String,
        onQueryChange: (String) -> Unit,
        placeholder: String,
        cancelText: String,
        clearContentDescription: String,
        expanded: Boolean,
        focusRequester: FocusRequester,
        onSubmit: () -> Unit,
        onCancel: () -> Unit,
        topInset: Dp,
        barTop: () -> Dp,
        surfaceAlpha: () -> Float,
        glassProgress: () -> Float,
        glassCancelAlpha: () -> Float,
        glassCoverAlpha: () -> Float,
        content: @Composable ColumnScope.() -> Unit,
    ) {
        MaterialExpandedSearchOverlay(
            query = query,
            onQueryChange = onQueryChange,
            placeholder = placeholder,
            cancelText = cancelText,
            clearContentDescription = clearContentDescription,
            expanded = expanded,
            focusRequester = focusRequester,
            onSubmit = onSubmit,
            onCancel = onCancel,
            barTop = barTop,
            surfaceAlpha = surfaceAlpha,
            content = content,
        )
    }
}

@Composable
private fun MaterialBottomSheetHeader(
    title: String,
    startAction: (@Composable () -> Unit)?,
    endAction: (@Composable () -> Unit)?,
) {
    if (title.isBlank() && startAction == null && endAction == null) return

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart,
        ) {
            startAction?.invoke()
        }
        if (title.isBlank()) {
            Spacer(Modifier.weight(2f))
        } else {
            MaterialText(
                text = title,
                modifier = Modifier.weight(2f),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterEnd,
        ) {
            endAction?.invoke()
        }
    }
}
