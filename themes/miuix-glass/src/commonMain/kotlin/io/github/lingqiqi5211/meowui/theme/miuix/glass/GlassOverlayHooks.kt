package io.github.lingqiqi5211.meowui.theme.miuix.glass

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import androidx.compose.ui.util.lerp
import io.github.lingqiqi5211.meowui.blur.asMiuixBackdrop
import io.github.lingqiqi5211.meowui.component.LocalMeowSearchOverlayContentPadding
import io.github.lingqiqi5211.meowui.component.LocalMeowSearchOverlayGeometry
import io.github.lingqiqi5211.meowui.spi.LocalMeowOnSheet
import io.github.lingqiqi5211.meowui.spi.LocalMeowOverlayRailHost
import io.github.lingqiqi5211.meowui.spi.MeowBackdropHandle
import io.github.lingqiqi5211.meowui.spi.rememberMeowOverlayBackdropActive
import io.github.lingqiqi5211.meowui.theme.LocalMeowDarkTheme
import kotlin.math.roundToInt
import io.github.lingqiqi5211.meowui.theme.MeowBlur
import io.github.lingqiqi5211.meowui.theme.MeowTheme
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.IconButton as MiuixIconButton
import top.yukonga.miuix.kmp.basic.SearchClearButton
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.BlendColorEntry
import top.yukonga.miuix.kmp.blur.BlurDefaults
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.progressiveTextureBlurBand
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassBottomSheet
import top.yukonga.miuix.kmp.glass.GlassCardDefaults
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.glass.GlassDialogDefaults
import top.yukonga.miuix.kmp.glass.GlassSearchOverlayDefaults
import top.yukonga.miuix.kmp.glass.GlassTextField
import top.yukonga.miuix.kmp.glass.GlassTextFieldDefaults
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.glass.glass
import top.yukonga.miuix.kmp.glass.glassDialogSurface
import top.yukonga.miuix.kmp.glass.glassShadow
import top.yukonga.miuix.kmp.layout.DialogMotion
import top.yukonga.miuix.kmp.material.EdgeStroke
import top.yukonga.miuix.kmp.material.GlassCapsule
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassMaterial
import top.yukonga.miuix.kmp.material.GlassShadow
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.material.GlassStyle
import top.yukonga.miuix.kmp.material.internal.InternalGraphicsResourceApi
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.squircle.rememberSquircleShape
import top.yukonga.miuix.kmp.theme.MiuixTheme

private val MiuixGlassIconSize = 28.dp
private val GlassCancelSpace = 54.dp
private val GlassCancelSlide = 66.dp
private val GlassSearchMaterialThreshold = 8.dp
private const val HeaderBandFadeMillis = 100
private const val PillMaterialFadeMillis = 450

@Composable
@ReadOnlyComposable
internal fun glassSheetCardContainerColor(): Color = GlassCardDefaults.color()

@Composable
internal fun GlassDialogTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier,
    placeholder: String,
    isError: Boolean,
    singleLine: Boolean,
    minLines: Int,
    maxLines: Int,
) {
    val defaultColors = GlassTextFieldDefaults.textFieldColors()
    val colors =
        if (isError) {
            defaultColors.copy(
                labelColor = MeowTheme.colors.error,
                borderColor = MeowTheme.colors.error,
            )
        } else {
            defaultColors
        }
    @Suppress("DEPRECATION")
    GlassTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        colors = colors,
        label = placeholder,
        useLabelAsPlaceholder = true,
        singleLine = singleLine,
        minLines = minLines,
        maxLines = maxLines,
    )
}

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
    rememberMeowOverlayBackdropActive(show)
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
    ) {
        CompositionLocalProvider(LocalMeowOnSheet provides true) {
            content()
        }
    }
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
    overlayBackdrop: MeowBackdropHandle?,
    sheetBody: @Composable (PaddingValues) -> Unit,
) {
    val glass = overlayBackdrop?.asMiuixBackdrop()
    rememberMeowOverlayBackdropActive(show && glass != null)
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
    val pillShape = rememberSquircleShape(GlassCapsule)
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(GlassSearchOverlayDefaults.BarHeight)
                .background(colorScheme.surfaceContainerHigh, pillShape)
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
        BasicText(
            text = placeholder,
            style = MiuixTheme.textStyles.body1.copy(color = colorScheme.onSurfaceContainerHigh),
            maxLines = 1,
        )
    }
}

/**
 * 对齐上游 `GlassSearchOverlay` 的样式与双模式动效：
 * - 按钮触发（`MeowSearchOverlay`）：整体按 400ms `SearchModeEasing` 同步淡入淡出并自顶轻落，
 *   搜索栏向右收缩 54dp 让位给 44dp 圆形关闭按钮（滑入、缩放、延迟淡入与去模糊）。
 * - 内联搜索框（`MeowSearchBar`）：不透明纯色 `surfaceContainerHigh` squircle 胶囊从内联位置
 *   平滑飞入顶部并展开，同时右端滑入 44dp 圆形关闭按钮。
 * 两种入口在结果滚动后均平滑过渡为 Glass 材质并淡入顶部渐进模糊带。
 */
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
    content: @Composable ColumnScope.() -> Unit,
) {
    val colorScheme = MiuixTheme.colorScheme
    val isDark = LocalMeowDarkTheme.current
    val hintColor = colorScheme.onSurfaceContainerHigh
    val keyboardController = LocalSoftwareKeyboardController.current
    val direction = LocalLayoutDirection.current
    val density = LocalDensity.current
    val blurActive = MeowBlur.isBlurActive()
    val contentBackdrop = if (blurActive) rememberLayerBackdrop(backgroundColor = colorScheme.surface) else null
    val barSpace =
        GlassSearchOverlayDefaults.BarHeight + GlassSearchOverlayDefaults.VerticalPadding * 2
    val geometry = LocalMeowSearchOverlayGeometry.current
    val isOverlayEntry = geometry != null && !geometry.inline
    val useInlineFlight = geometry != null && geometry.inline && geometry.collapsedWidthPx() > 0
    val railHost = LocalMeowOverlayRailHost.current
    val searchTopPadding: () -> Dp =
        remember(railHost) {
            { railHost?.searchTopDp?.invoke() ?: 0.dp }
        }
    val railHorizontalModifier =
        if (railHost != null) {
            Modifier.windowInsetsPadding(railHost.startInsets)
        } else {
            Modifier
        }

    var scrollOffsetPx by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(expanded, query) {
        scrollOffsetPx = 0f
    }
    val scrollTracker =
        remember {
            object : NestedScrollConnection {
                override fun onPostScroll(
                    consumed: Offset,
                    available: Offset,
                    source: NestedScrollSource,
                ): Offset {
                    if (consumed.y == 0f && available.y > 0f) {
                        scrollOffsetPx = 0f
                    } else if (consumed.y != 0f) {
                        scrollOffsetPx = (scrollOffsetPx - consumed.y).coerceAtLeast(0f)
                    }
                    return Offset.Zero
                }
            }
        }
    val thresholdPx = with(density) { GlassSearchMaterialThreshold.toPx() }
    val contentScrolled by remember { derivedStateOf { scrollOffsetPx > 0.5f } }
    val pillOverlapped by remember(thresholdPx) { derivedStateOf { scrollOffsetPx > thresholdPx } }
    val bandProgress =
        animateFloatAsState(
            targetValue = if (expanded && contentScrolled) 1f else 0f,
            animationSpec = tween(durationMillis = HeaderBandFadeMillis, easing = LinearEasing),
            label = "meowGlassSearchHeaderBand",
        )
    val pillMaterialProgress =
        if (contentBackdrop != null) {
            animateFloatAsState(
                targetValue = if (expanded && pillOverlapped) 1f else 0f,
                animationSpec = tween(durationMillis = PillMaterialFadeMillis, easing = LinearEasing),
                label = "meowGlassSearchPillMaterial",
            )
        } else {
            null
        }
    val pillShape = rememberSquircleShape(GlassCapsule)
    val material = GlassSearchOverlayDefaults.material()
    val stroke = GlassSearchOverlayDefaults.stroke()
    val shadow = GlassSearchOverlayDefaults.shadow()
    val style = GlassDefaults.style(isDark)
    val fallbackPillModifier =
        if (pillMaterialProgress != null) {
            Modifier
        } else {
            Modifier.background(colorScheme.surfaceContainerHigh, pillShape)
        }

    val renderSearchPill: @Composable (Modifier) -> Unit = { pillModifier ->
        Box(
            modifier =
                pillModifier
                    .height(GlassSearchOverlayDefaults.BarHeight)
                    .then(fallbackPillModifier),
        ) {
            if (pillMaterialProgress != null && contentBackdrop != null) {
                ScrollSearchPillBackground(
                    backdrop = contentBackdrop,
                    shape = pillShape,
                    fill = colorScheme.surfaceContainerHigh,
                    style = style,
                    material = material,
                    stroke = stroke,
                    shadow = shadow,
                    progress = { pillMaterialProgress.value },
                    modifier = Modifier.matchParentSize(),
                )
            }
            Row(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MiuixIcon(
                    imageVector = GlassIcons.search,
                    contentDescription = null,
                    tint = hintColor,
                    modifier = Modifier.size(MiuixGlassIconSize),
                )
                MeowSearchTextField(
                    query = query,
                    onQueryChange = onQueryChange,
                    placeholder = placeholder,
                    textStyle = MiuixTheme.textStyles.body1.copy(color = colorScheme.onSurface),
                    placeholderColor = hintColor,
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
        }
    }

    val renderCloseButton: @Composable (Modifier) -> Unit = { buttonModifier ->
        Box(
            modifier =
                buttonModifier.graphicsLayer {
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
            if (pillMaterialProgress != null && contentBackdrop != null) {
                ScrollSearchPillBackground(
                    backdrop = contentBackdrop,
                    shape = pillShape,
                    fill = colorScheme.surfaceContainerHigh,
                    style = style,
                    material = material,
                    stroke = stroke,
                    shadow = shadow,
                    progress = { pillMaterialProgress.value },
                    modifier = Modifier.matchParentSize(),
                )
            }
            MiuixIconButton(
                onClick = onCancel,
                enabled = expanded,
                modifier =
                    Modifier
                        .size(GlassSearchOverlayDefaults.BarHeight)
                        .then(fallbackPillModifier),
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

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .onPreviewKeyEvent {
                    if (it.key == Key.Escape && it.type == KeyEventType.KeyUp) {
                        onCancel()
                        true
                    } else {
                        false
                    }
                },
    ) {
        Box(
            modifier =
                Modifier
                    .matchParentSize()
                    .drawBehind { drawRect(colorScheme.surface.copy(alpha = progress().coerceIn(0f, 1f))) }
                    .clickable(interactionSource = null, indication = null) {
                        keyboardController?.hide()
                    },
        )
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = progress().coerceIn(0f, 1f) },
        ) {
            val resolvedSearchTop = searchTopPadding()
            val overlayContentPadding =
                PaddingValues(
                    start = GlassSearchOverlayDefaults.HorizontalPadding,
                    top = topInset + resolvedSearchTop + barSpace,
                    end = GlassSearchOverlayDefaults.HorizontalPadding,
                    bottom = 8.dp,
                )
            CompositionLocalProvider(
                LocalMeowSearchOverlayContentPadding provides
                    if (isOverlayEntry) overlayContentPadding else PaddingValues(0.dp),
            ) {
                Column(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .then(if (contentBackdrop != null) Modifier.layerBackdrop(contentBackdrop) else Modifier)
                            .background(colorScheme.surface)
                            .nestedScroll(scrollTracker)
                            .then(railHorizontalModifier)
                            .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                            .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Horizontal))
                            .navigationBarsPadding()
                            .imePadding()
                            .then(
                                if (isOverlayEntry) {
                                    Modifier
                                } else {
                                    Modifier.padding(overlayContentPadding)
                                },
                            ),
                    content = content,
                )
            }

            val baseBandHeight = barSpace + GlassSearchOverlayDefaults.ProgressiveBlurOverhang
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .layout { measurable, constraints ->
                            val bandHeightPx =
                                (topInset + searchTopPadding() + baseBandHeight)
                                    .roundToPx()
                                    .coerceIn(0, constraints.maxHeight)
                            val placeable =
                                measurable.measure(
                                    constraints.copy(minHeight = bandHeightPx, maxHeight = bandHeightPx),
                                )
                            layout(placeable.width, bandHeightPx) { placeable.placeRelative(0, 0) }
                        }
                        .graphicsLayer { alpha = bandProgress.value }
                        .then(
                            if (contentBackdrop != null) {
                                val blendColors =
                                    remember(colorScheme.surface) {
                                        listOf(BlendColorEntry(colorScheme.surface.copy(alpha = 0.3f)))
                                    }
                                val bandActive by remember { derivedStateOf { bandProgress.value > 0.001f } }
                                @OptIn(InternalGraphicsResourceApi::class)
                                Modifier.progressiveTextureBlurBand(
                                    backdrop = contentBackdrop,
                                    shape = RectangleShape,
                                    blurRadius = GlassTopAppBarDefaults.ProgressiveBlurRadius.value,
                                    colors = BlurDefaults.blurColors(blendColors = blendColors),
                                    enabled = bandActive,
                                )
                            } else {
                                Modifier.drawWithCache {
                                    val insetFraction =
                                        (topInset.toPx() / size.height.coerceAtLeast(1f)).coerceIn(0f, 0.8f)
                                    val fadeBrush =
                                        Brush.verticalGradient(
                                            0f to colorScheme.surface,
                                            insetFraction to colorScheme.surface,
                                            0.82f to colorScheme.surface.copy(alpha = 0.85f),
                                            1f to Color.Transparent,
                                        )
                                    onDrawBehind { drawRect(fadeBrush) }
                                }
                            },
                        ),
            )

            if (!useInlineFlight) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .then(railHorizontalModifier)
                            .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                            .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Horizontal))
                            .padding(top = topInset)
                            .layout { measurable, constraints ->
                                val top = searchTopPadding().roundToPx().coerceIn(0, constraints.maxHeight)
                                val placeable = measurable.measure(constraints.offset(vertical = -top))
                                layout(placeable.width, placeable.height + top) {
                                    placeable.placeRelative(0, top)
                                }
                            }
                            .padding(
                                horizontal = GlassSearchOverlayDefaults.HorizontalPadding,
                                vertical = GlassSearchOverlayDefaults.VerticalPadding,
                            ).graphicsLayer {
                                translationY = -topInset.toPx() * (1f - progress().coerceIn(0f, 1f))
                            },
                ) {
                    renderSearchPill(
                        Modifier
                            .fillMaxWidth()
                            .layout { measurable, constraints ->
                                val endSpace = (GlassCancelSpace.toPx() * progress().coerceIn(0f, 1f)).toInt()
                                val width = (constraints.maxWidth - endSpace).coerceAtLeast(0)
                                val placeable =
                                    measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
                                layout(constraints.maxWidth, placeable.height) {
                                    placeable.placeRelative(0, 0)
                                }
                            },
                    )
                    renderCloseButton(Modifier.align(Alignment.CenterEnd))
                }
            }
        }

        if (useInlineFlight) {
            val safeHorizontalInsets = WindowInsets.displayCutout.union(WindowInsets.navigationBars)
            Layout(
                modifier = Modifier.fillMaxSize(),
                content = {
                    renderSearchPill(Modifier)
                    renderCloseButton(Modifier)
                },
            ) { measurables, constraints ->
                val p = progress().coerceIn(0f, 1f)
                val totalWidth = constraints.maxWidth
                val railStartLeft = railHost?.startInsets?.getLeft(this, layoutDirection)?.toFloat() ?: 0f
                val railStartRight = railHost?.startInsets?.getRight(this, layoutDirection)?.toFloat() ?: 0f
                val safeLeft = safeHorizontalInsets.getLeft(this, layoutDirection).toFloat() + railStartLeft
                val safeRight = safeHorizontalInsets.getRight(this, layoutDirection).toFloat() + railStartRight
                val horizontalPad = GlassSearchOverlayDefaults.HorizontalPadding.toPx()
                val expandedLeft = safeLeft + horizontalPad
                val expandedRight = (totalWidth - safeRight - horizontalPad).coerceAtLeast(expandedLeft)
                val expandedRowWidth = (expandedRight - expandedLeft).coerceAtLeast(0f)
                val cancelSpace = GlassCancelSpace.toPx()
                val barHeightPx = GlassSearchOverlayDefaults.BarHeight.roundToPx()

                val collapsedLeft = geometry.collapsedLeftRelPx().coerceIn(0f, totalWidth.toFloat())
                val collapsedWidth = geometry.collapsedWidthPx().toFloat().coerceIn(0f, totalWidth.toFloat())
                val collapsedTop = geometry.collapsedStartTop().toPx()
                val expandedTop = (topInset + searchTopPadding() + GlassSearchOverlayDefaults.VerticalPadding).toPx()

                val targetPillWidth = (expandedRowWidth - cancelSpace).coerceAtLeast(0f)
                val targetPillLeft =
                    if (layoutDirection == LayoutDirection.Ltr) {
                        expandedLeft
                    } else {
                        (expandedRight - targetPillWidth).coerceAtLeast(expandedLeft)
                    }

                val pillWidth = lerp(collapsedWidth, targetPillWidth, p).roundToInt().coerceAtLeast(0)
                val pillLeft = lerp(collapsedLeft, targetPillLeft, p).roundToInt()
                val topY = lerp(collapsedTop, expandedTop, p).roundToInt()

                val pillPlaceable =
                    measurables[0].measure(
                        Constraints.fixed(width = pillWidth, height = barHeightPx),
                    )
                val closePlaceable =
                    measurables[1].measure(
                        Constraints(maxWidth = totalWidth, maxHeight = barHeightPx),
                    )
                val closeLeft =
                    if (layoutDirection == LayoutDirection.Ltr) {
                        (expandedRight - closePlaceable.width).roundToInt()
                    } else {
                        expandedLeft.roundToInt()
                    }

                layout(totalWidth, constraints.maxHeight) {
                    pillPlaceable.place(pillLeft, topY)
                    closePlaceable.place(closeLeft, topY)
                }
            }
        }
    }
}

@Composable
private fun ScrollSearchPillBackground(
    backdrop: Backdrop,
    shape: GlassShape,
    fill: Color,
    style: GlassStyle,
    material: GlassMaterial,
    stroke: EdgeStroke?,
    shadow: GlassShadow?,
    progress: () -> Float,
    modifier: Modifier = Modifier,
) {
    val currentProgress by rememberUpdatedState(progress)
    val active by remember { derivedStateOf { currentProgress() > 0.001f } }
    Box(
        modifier =
            modifier
                .then(
                    if (active) {
                        Modifier.glassShadow(shape, shadow, alpha = currentProgress().coerceIn(0f, 1f))
                    } else {
                        Modifier
                    },
                )
                .background(fill, shape),
    ) {
        if (active) {
            Box(
                modifier =
                    Modifier
                        .matchParentSize()
                        .graphicsLayer { alpha = currentProgress().coerceIn(0f, 1f) }
                        .glass(
                            backdrop = backdrop,
                            shape = shape,
                            style = style,
                            material = material,
                            stroke = stroke,
                            shading = false,
                        ),
            )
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
