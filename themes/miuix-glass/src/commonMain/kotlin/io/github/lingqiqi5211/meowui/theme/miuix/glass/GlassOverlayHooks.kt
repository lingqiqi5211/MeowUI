package io.github.lingqiqi5211.meowui.theme.miuix.glass

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.blur.asMiuixBackdrop
import io.github.lingqiqi5211.meowui.component.LocalMeowSearchOverlayGeometry
import io.github.lingqiqi5211.meowui.component.MeowSearchOverlayHorizontalPadding
import io.github.lingqiqi5211.meowui.spi.LocalMeowContentBackgroundBackdropHandle
import io.github.lingqiqi5211.meowui.spi.MeowBackdropHandle
import io.github.lingqiqi5211.meowui.theme.MeowBlur
import io.github.lingqiqi5211.meowui.theme.MeowTheme
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.IconButton as MiuixIconButton
import top.yukonga.miuix.kmp.basic.SearchClearButton
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassBottomSheet
import top.yukonga.miuix.kmp.glass.GlassCardDefaults
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.glass.GlassDialogDefaults
import top.yukonga.miuix.kmp.glass.GlassSearchOverlayDefaults
import top.yukonga.miuix.kmp.glass.glassDialogSurface
import top.yukonga.miuix.kmp.glass.glassPanel
import top.yukonga.miuix.kmp.glass.glassShadow
import top.yukonga.miuix.kmp.layout.DialogMotion
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.math.roundToInt

private val MiuixGlassIconSize = 28.dp
private val GlassCancelSpace = 54.dp
private val GlassCancelSlide = 66.dp

@Composable
@ReadOnlyComposable
internal fun glassSheetCardContainerColor(): Color = GlassCardDefaults.color()

@Composable
internal fun GlassDialogShell(
    show: Boolean,
    title: String?,
    titleColor: Color,
    summary: String?,
    insideMargin: DpSize,
    onDismissRequest: (() -> Unit)?,
    overlayBackdrop: MeowBackdropHandle,
    content: @Composable () -> Unit,
) {
    val glass = overlayBackdrop.asMiuixBackdrop() ?: return
    OverlayDialog(
        show = show,
        title = title,
        titleColor = titleColor,
        summary = summary,
        backgroundColor = GlassDialogDefaults.containerColor(),
        insideMargin = insideMargin,
        onDismissRequest = onDismissRequest,
        dimColor = GlassDialogDefaults.ScrimColor,
        motion = DialogMotion.Glass,
        surface = glassDialogSurface(glass),
        content = content,
    )
}

@Composable
internal fun GlassDialogButtons(
    confirmText: String,
    cancelText: String?,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier,
    confirmEnabled: Boolean,
    destructive: Boolean,
    confirmModifier: Modifier,
    cancelModifier: Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        cancelText?.let {
            GlassDialogButton(
                onClick = onCancel,
                modifier =
                    Modifier
                        .weight(1f)
                        .then(cancelModifier),
                role = GlassDialogButtonRole.Normal,
            ) {
                MiuixText(
                    text = it,
                    style = MeowTheme.typography.button,
                )
            }
        }
        GlassDialogButton(
            onClick = onConfirm,
            modifier =
                Modifier
                    .weight(1f)
                    .then(confirmModifier),
            enabled = confirmEnabled,
            role =
                if (destructive) {
                    GlassDialogButtonRole.Destructive
                } else {
                    GlassDialogButtonRole.Primary
                },
        ) {
            MiuixText(
                text = confirmText,
                style = MeowTheme.typography.button,
            )
        }
    }
}

@Composable
internal fun GlassBottomSheetContent(
    show: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier,
    title: String?,
    startAction: (@Composable () -> Unit)?,
    endAction: (@Composable () -> Unit)?,
    fullHeight: Boolean,
    scrollState: ScrollState,
    overlayBackdrop: MeowBackdropHandle,
    sheetBody: @Composable (PaddingValues) -> Unit,
) {
    val glass = overlayBackdrop.asMiuixBackdrop() ?: return
    val hasHeader = title != null || startAction != null || endAction != null
    GlassBottomSheet(
        onDismissRequest = onDismissRequest,
        show = show,
        backdrop = glass,
        modifier = modifier,
        renderInRootScaffold = true,
        progressiveBlur = !fullHeight && hasHeader,
        title = title,
        startAction = startAction,
        endAction = endAction,
        scrollOffset = if (!fullHeight) ({ scrollState.value.toFloat() }) else null,
        content = sheetBody,
    )
}

@Composable
internal fun GlassSearchBarCollapsed(placeholder: String) {
    val colorScheme = MiuixTheme.colorScheme
    val backdrop =
        if (MeowBlur.isBlurActive()) {
            LocalMeowContentBackgroundBackdropHandle.current?.asMiuixBackdrop()
        } else {
            null
        }
    val pillShape = remember { GlassShape(GlassSearchOverlayDefaults.BarHeight / 2) }
    val material = GlassSearchOverlayDefaults.material()
    val stroke = GlassSearchOverlayDefaults.stroke()
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(GlassSearchOverlayDefaults.BarHeight)
                .glassPanel(
                    backdrop = backdrop,
                    shape = pillShape,
                    material = material,
                    stroke = stroke,
                    shadow = null,
                    shading = false,
                    fallback = Modifier.background(colorScheme.surfaceContainerHigh, CircleShape),
                ).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        MiuixIcon(
            imageVector = GlassIcons.search,
            contentDescription = null,
            tint = colorScheme.onSurfaceContainerHigh,
            modifier = Modifier.size(MiuixGlassIconSize),
        )
        BasicText(
            text = placeholder,
            style = MiuixTheme.textStyles.body1.copy(color = colorScheme.onSurfaceContainerHigh),
            maxLines = 1,
        )
    }
}

@Composable
internal fun MiuixGlassSearchOverlay(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    cancelText: String,
    clearContentDescription: String,
    focusRequester: FocusRequester,
    onSubmit: () -> Unit,
    onCancel: () -> Unit,
    expanded: Boolean,
    topInset: Dp,
    progress: () -> Float,
    cancelAlpha: () -> Float,
    coverAlpha: () -> Float,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colorScheme = MiuixTheme.colorScheme
    val keyboardController = LocalSoftwareKeyboardController.current
    val direction = LocalLayoutDirection.current
    val geometry = LocalMeowSearchOverlayGeometry.current
    val blurActive = MeowBlur.isBlurActive()
    val contentBackdrop = if (blurActive) rememberLayerBackdrop() else null
    val barSpace =
        GlassSearchOverlayDefaults.BarHeight + GlassSearchOverlayDefaults.VerticalPadding * 2

    Box(modifier = Modifier.fillMaxSize()) {
        // 底面与结果列表随 coverAlpha / resultsAlpha 渐隐渐显（保持最小 1/255 alpha 让 contentBackdrop 首帧即录制完整页面底色，
        // 杜绝浅色模式首帧采样空白黑底），而搜索胶囊自身始终保持 100% 不透明，从行内原位平滑飞升至顶部并原路飞回。
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = coverAlpha().coerceIn(0.004f, 1f) }
                    .clickable(interactionSource = null, indication = null) {
                        keyboardController?.hide()
                    },
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .then(
                            if (contentBackdrop != null) {
                                Modifier.layerBackdrop(contentBackdrop)
                            } else {
                                Modifier
                            },
                        ).background(colorScheme.surface),
            ) {
                Column(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .graphicsLayer { alpha = geometry.resultsAlpha().coerceIn(0f, 1f) }
                            .imePadding()
                            .navigationBarsPadding()
                            .padding(
                                start = MeowSearchOverlayHorizontalPadding,
                                top = topInset + barSpace + 8.dp,
                                end = MeowSearchOverlayHorizontalPadding,
                                bottom = 8.dp,
                            ),
                    content = content,
                )
            }
        }

        val pillShape = remember { GlassShape(GlassSearchOverlayDefaults.BarHeight / 2) }
        val material = GlassSearchOverlayDefaults.material()
        val stroke = GlassSearchOverlayDefaults.stroke()
        val shadow = GlassSearchOverlayDefaults.shadow()
        val shadowStrength = progress().coerceIn(0f, 1f)
        val glassPillBodyModifier =
            Modifier.glassPanel(
                backdrop = contentBackdrop,
                shape = pillShape,
                material = material,
                stroke = stroke,
                shadow = null,
                shading = false,
                fallback = Modifier.background(colorScheme.surfaceContainerHigh, CircleShape),
            )

        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .layout { measurable, constraints ->
                        val fraction = progress().coerceIn(0f, 1f)
                        val targetPadPx = GlassSearchOverlayDefaults.HorizontalPadding.toPx()
                        val startWidth = geometry.collapsedWidthPx()
                        val startLeft = geometry.collapsedLeftRelPx()
                        val leftPx =
                            if (startWidth > 0) {
                                startLeft + (targetPadPx - startLeft) * fraction
                            } else {
                                targetPadPx
                            }
                        val rightPx =
                            if (startWidth > 0) {
                                val startRight = startLeft + startWidth
                                val targetRight = constraints.maxWidth - targetPadPx
                                startRight + (targetRight - startRight) * fraction
                            } else {
                                constraints.maxWidth - targetPadPx
                            }
                        val boxWidth = (rightPx - leftPx).roundToInt().coerceIn(0, constraints.maxWidth)
                        val topPx = geometry.glassBarTop().roundToPx().coerceIn(0, constraints.maxHeight)
                        val placeable =
                            measurable.measure(
                                constraints.copy(
                                    minWidth = boxWidth,
                                    maxWidth = boxWidth,
                                ),
                            )
                        val placedX = leftPx.roundToInt().coerceIn(0, (constraints.maxWidth - boxWidth).coerceAtLeast(0))
                        layout(constraints.maxWidth, (topPx + placeable.height).coerceAtMost(constraints.maxHeight)) {
                            placeable.place(placedX, topPx)
                        }
                    },
        ) {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .layout { measurable, constraints ->
                            val endSpace = (GlassCancelSpace.toPx() * progress().coerceIn(0f, 1f)).toInt()
                            val width = (constraints.maxWidth - endSpace).coerceAtLeast(0)
                            val placeable =
                                measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
                            layout(constraints.maxWidth, placeable.height) { placeable.placeRelative(0, 0) }
                        }.height(GlassSearchOverlayDefaults.BarHeight)
                        .glassShadow(pillShape, shadow, alpha = shadowStrength)
                        .then(glassPillBodyModifier)
                        .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MiuixIcon(
                    imageVector = GlassIcons.search,
                    contentDescription = null,
                    tint = colorScheme.onSurfaceContainerHigh,
                    modifier = Modifier.size(MiuixGlassIconSize),
                )
                MeowSearchTextField(
                    query = query,
                    onQueryChange = onQueryChange,
                    placeholder = placeholder,
                    textStyle = MiuixTheme.textStyles.body1.copy(color = colorScheme.onSurface),
                    placeholderColor = colorScheme.onSurfaceContainerHigh,
                    cursorColor = colorScheme.primary,
                    focusRequester = focusRequester,
                    onSubmit = onSubmit,
                    modifier = Modifier.weight(1f),
                )
                if (query.isNotEmpty()) {
                    SearchClearButton(
                        onClick = {
                            onQueryChange("")
                            focusRequester.requestFocus()
                        },
                        modifier = Modifier.size(24.dp),
                        contentDescription = clearContentDescription,
                    )
                }
            }
            Box(
                modifier =
                    Modifier
                        .align(Alignment.CenterEnd)
                        .graphicsLayer {
                            val fraction = progress().coerceIn(0f, 1f)
                            val sign = if (direction == LayoutDirection.Ltr) 1f else -1f
                            translationX = GlassCancelSlide.toPx() * (1f - fraction) * sign
                            scaleX = fraction
                            scaleY = fraction
                            val materialAlpha = cancelAlpha().coerceIn(0f, 1f)
                            alpha = materialAlpha
                            val blur = GlassSearchBlurRadius * (1f - materialAlpha)
                            renderEffect =
                                if (blurActive && blur > 0.5f) {
                                    BlurEffect(blur, blur, TileMode.Decal)
                                } else {
                                    null
                                }
                        },
            ) {
                MiuixIconButton(
                    onClick = onCancel,
                    enabled = expanded,
                    modifier =
                        Modifier
                            .size(GlassSearchOverlayDefaults.BarHeight)
                            .glassShadow(pillShape, shadow, alpha = shadowStrength)
                            .then(glassPillBodyModifier),
                    minWidth = GlassSearchOverlayDefaults.BarHeight,
                    minHeight = GlassSearchOverlayDefaults.BarHeight,
                    cornerRadius = GlassSearchOverlayDefaults.BarHeight / 2,
                ) {
                    MiuixIcon(
                        imageVector = GlassIcons.close,
                        contentDescription = cancelText,
                        tint = colorScheme.onSurface,
                        modifier = Modifier.size(MiuixGlassIconSize),
                    )
                }
            }
        }
    }
}

@Composable
private fun MeowSearchTextField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    textStyle: TextStyle,
    placeholderColor: Color,
    cursorColor: Color,
    focusRequester: FocusRequester,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var fieldValue by remember {
        mutableStateOf(TextFieldValue(query, TextRange(query.length)))
    }
    LaunchedEffect(query) {
        if (fieldValue.text != query) {
            fieldValue = TextFieldValue(query, TextRange(query.length))
        }
    }

    BasicTextField(
        value = fieldValue,
        onValueChange = { value ->
            fieldValue = value
            if (value.text != query) onQueryChange(value.text)
        },
        modifier = modifier.focusRequester(focusRequester),
        singleLine = true,
        textStyle = textStyle,
        cursorBrush = SolidColor(cursorColor),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
        decorationBox = { innerTextField ->
            Box(contentAlignment = Alignment.CenterStart) {
                if (fieldValue.text.isEmpty()) {
                    BasicText(
                        text = placeholder,
                        style = textStyle.copy(color = placeholderColor),
                        maxLines = 1,
                    )
                }
                innerTextField()
            }
        },
    )
}
