package io.github.lingqiqi5211.meowui.theme.miuix.overlay

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.component.MeowAlertStyle
import io.github.lingqiqi5211.meowui.component.MeowSearchClearAction
import io.github.lingqiqi5211.meowui.component.MeowSearchOverlayFrame
import io.github.lingqiqi5211.meowui.component.MeowSearchOverlayHorizontalPadding
import io.github.lingqiqi5211.meowui.spi.LocalMeowOnSheet
import io.github.lingqiqi5211.meowui.spi.LocalMeowOverlayBackdropHandle
import io.github.lingqiqi5211.meowui.spi.MeowOverlayRenderer
import io.github.lingqiqi5211.meowui.theme.miuix.MiuixIconCatalog
import io.github.lingqiqi5211.meowui.theme.miuix.currentActiveGlass
import io.github.lingqiqi5211.meowui.theme.miuix.currentOverscrollBounce
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.InputField
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.overlay.OverlayBottomSheet as MiuixOverlayBottomSheet
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.scrollEndHaptic

private val MiuixSearchSlotSize = 44.dp

internal object MiuixOverlayRenderer : MeowOverlayRenderer {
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
        MiuixAlertDialogContent(
            show = show,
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
        MiuixSingleChoiceDialogContent(
            show = show,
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
        MiuixMultiChoiceDialogContent(
            show = show,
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
        MiuixTextInputDialogContent(
            show = show,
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
        MiuixLoadingDialogContent(
            show = show,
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
        MiuixCustomDialogContent(
            show = show,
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
        val glass = currentActiveGlass()
        val overlayBackdrop = LocalMeowOverlayBackdropHandle.current
        val resolvedTitle = title.takeIf(String::isNotBlank)
        val resolvedStartAction: (@Composable () -> Unit)? = startAction?.let { action -> { action() } }
        val resolvedEndAction: (@Composable () -> Unit)? = endAction?.let { action -> { action() } }
        val scrollState = rememberScrollState()
        val bounce = currentOverscrollBounce()
        val bottomInsets =
            WindowInsets.navigationBars
                .union(WindowInsets.captionBar)
                .only(WindowInsetsSides.Bottom)
        val sheetBody: @Composable (PaddingValues) -> Unit = { headerPadding ->
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .then(
                            if (fullHeight) {
                                Modifier.fillMaxHeight().padding(headerPadding)
                            } else {
                                Modifier
                                    .scrollEndHaptic()
                                    .then(if (bounce) Modifier.overScrollVertical() else Modifier)
                                    .then(
                                        if (bounce) {
                                            Modifier.verticalScroll(scrollState, overscrollEffect = null)
                                        } else {
                                            Modifier.verticalScroll(scrollState)
                                        },
                                    ).padding(headerPadding)
                            },
                        ).windowInsetsPadding(bottomInsets)
                        .padding(bottom = 16.dp),
            ) {
                CompositionLocalProvider(LocalMeowOnSheet provides true) {
                    content()
                }
            }
        }

        if (glass != null) {
            glass.BottomSheet(
                show = show,
                onDismissRequest = onDismissRequest,
                modifier = modifier,
                title = resolvedTitle,
                startAction = resolvedStartAction,
                endAction = resolvedEndAction,
                fullHeight = fullHeight,
                scrollState = scrollState,
                overlayBackdrop = overlayBackdrop?.takeIf { glass.hasOverlayBackdrop(it) },
                sheetBody = sheetBody,
            )
        } else {
            MiuixOverlayBottomSheet(
                show = show,
                modifier = modifier,
                title = resolvedTitle,
                startAction = resolvedStartAction,
                endAction = resolvedEndAction,
                renderInRootScaffold = true,
                onDismissRequest = onDismissRequest,
                content = { sheetBody(PaddingValues(0.dp)) },
            )
        }
    }

    @Composable
    override fun usesGlassSearchTransition(): Boolean = currentActiveGlass() != null

    @Composable
    override fun searchOverlayManagesOwnFocus(): Boolean = currentActiveGlass() == null

    @Composable
    override fun SearchBarCollapsed(placeholder: String) {
        val glass = currentActiveGlass()
        if (glass != null) {
            glass.SearchBarCollapsed(placeholder = placeholder)
            return
        }
        InputField(
            query = "",
            onQueryChange = {},
            onSearch = {},
            expanded = false,
            onExpandedChange = {},
            label = placeholder,
            enabled = false,
            leadingIcon = { ClassicSearchLeadingIcon() },
            modifier = Modifier.fillMaxWidth(),
        )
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
        content: @Composable ColumnScope.() -> Unit,
    ) {
        val glass = currentActiveGlass()
        if (glass != null) {
            glass.SearchBarExpandedOverlay(
                query = query,
                onQueryChange = onQueryChange,
                placeholder = placeholder,
                cancelText = cancelText,
                clearContentDescription = clearContentDescription,
                expanded = expanded,
                focusRequester = focusRequester,
                onSubmit = onSubmit,
                onCancel = onCancel,
                topInset = topInset,
                glassProgress = glassProgress,
                glassCancelAlpha = glassCancelAlpha,
                content = content,
            )
            return
        }

        val colorScheme = MiuixTheme.colorScheme
        MeowSearchOverlayFrame(
            surfaceColor = colorScheme.surface,
            surfaceAlpha = surfaceAlpha,
            barTop = barTop,
            expanded = expanded,
            content = content,
        ) {
            var fieldExpanded by remember { mutableStateOf(false) }
            LaunchedEffect(expanded) { fieldExpanded = expanded }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                InputField(
                    query = query,
                    onQueryChange = onQueryChange,
                    onSearch = { onSubmit() },
                    expanded = fieldExpanded,
                    onExpandedChange = { if (it) fieldExpanded = true },
                    label = placeholder,
                    leadingIcon = { ClassicSearchLeadingIcon() },
                    trailingIcon = {
                        MeowSearchClearAction(visible = query.isNotEmpty()) {
                            MiuixIcon(
                                imageVector = MiuixIconCatalog.searchClear,
                                contentDescription = clearContentDescription,
                                tint = colorScheme.onSurface,
                                modifier =
                                    Modifier
                                        .size(MiuixSearchSlotSize)
                                        .padding(start = 8.dp, end = 16.dp)
                                        .clickable(
                                            interactionSource = null,
                                            indication = null,
                                        ) { onQueryChange("") },
                            )
                        }
                    },
                    modifier =
                        Modifier
                            .weight(1f)
                            .padding(horizontal = MeowSearchOverlayHorizontalPadding),
                )
                AnimatedVisibility(
                    visible = expanded,
                    enter = expandHorizontally() + slideInHorizontally { it },
                    exit = shrinkHorizontally() + slideOutHorizontally { it },
                ) {
                    MiuixText(
                        text = cancelText,
                        color = colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier =
                            Modifier
                                .padding(start = 4.dp, end = 16.dp)
                                .clickable(
                                    interactionSource = null,
                                    enabled = expanded,
                                    indication = null,
                                    onClick = onCancel,
                                ),
                    )
                }
            }
        }
    }
}

@Composable
private fun ClassicSearchLeadingIcon() {
    MiuixIcon(
        imageVector = MiuixIconCatalog.search,
        contentDescription = null,
        tint = MiuixTheme.colorScheme.onSurfaceContainerHigh,
        modifier =
            Modifier
                .size(MiuixSearchSlotSize)
                .padding(start = 16.dp, end = 8.dp),
    )
}
