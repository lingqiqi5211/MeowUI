package io.github.lingqiqi5211.meowui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.theme.MeowTheme
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/** [MeowColorPalette] 的呈现形态。 */
enum class MeowColorPaletteMode {
    /** 滑条式取色（色相/饱和度/明度等三通道渐变滑条，带触觉反馈）。 */
    Sliders,

    /** 网格式取色盘（HSV 色块网格 + 选中圆环指示器）。 */
    Grid,
}

/** [MeowColorPaletteMode.Sliders] 使用的色彩空间。 */
enum class MeowColorPaletteSpace {
    Hsv,
    OkHsv,
    OkLab,
    OkLch,
}

/**
 * 调色盘控件：自选任意颜色，跨主题套件共用纯 Foundation Canvas 实现。
 *
 * @param color 当前颜色。
 * @param onColorChanged 颜色变化回调（点按或拖动过程中持续回调）。
 * @param mode 滑条式或网格式，见 [MeowColorPaletteMode]。
 * @param colorSpace 滑条式使用的色彩空间，网格式忽略。
 * @param showPreview 是否显示当前颜色顶部预览块。
 * @param showAlpha 是否显示透明度滑条。
 */
@Composable
fun MeowColorPalette(
    color: Color,
    onColorChanged: (Color) -> Unit,
    modifier: Modifier = Modifier,
    mode: MeowColorPaletteMode = MeowColorPaletteMode.Sliders,
    colorSpace: MeowColorPaletteSpace = MeowColorPaletteSpace.Hsv,
    showPreview: Boolean = true,
    showAlpha: Boolean = false,
) {
    when (mode) {
        MeowColorPaletteMode.Sliders ->
            SlidersColorPalette(
                color = color,
                onColorChanged = onColorChanged,
                colorSpace = colorSpace,
                showPreview = showPreview,
                showAlpha = showAlpha,
                modifier = modifier,
            )

        MeowColorPaletteMode.Grid ->
            GridColorPalette(
                color = color,
                onColorChanged = onColorChanged,
                showPreview = showPreview,
                showAlpha = showAlpha,
                modifier = modifier,
            )
    }
}

/**
 * 调色盘弹窗：以当前激活主题原生的窗口承载 [MeowColorPalette]，确认后一次性提交，取消丢弃草稿。
 *
 * @param show 是否显示窗口。
 * @param initialColor 打开时的初始颜色。
 * @param onConfirm 点击确认时回调选中的颜色；[keepAlpha] 为 false 时透明度强制为 1。
 * @param onDismissRequest 请求关闭窗口（取消或点击外部）。
 * @param keepAlpha 是否保留透明度分量；作种子色等用途时应保持默认 false。
 */
@Composable
fun MeowColorPaletteDialog(
    show: Boolean,
    initialColor: Color,
    onConfirm: (Color) -> Unit,
    onDismissRequest: () -> Unit,
    title: String = "Custom color",
    confirmText: String = "Done",
    cancelText: String = "Cancel",
    mode: MeowColorPaletteMode = MeowColorPaletteMode.Sliders,
    colorSpace: MeowColorPaletteSpace = MeowColorPaletteSpace.Hsv,
    keepAlpha: Boolean = false,
) {
    var draft by remember(show) { mutableStateOf(initialColor) }
    val displayDraft = rememberDialogValue(show, initialColor) { draft }

    MeowCustomDialog(
        show = show,
        title = title,
        confirmText = confirmText,
        cancelText = cancelText,
        onConfirm = {
            onConfirm(if (keepAlpha) draft else draft.copy(alpha = 1f))
        },
        onCancel = onDismissRequest,
        onDismissRequest = onDismissRequest,
    ) {
        MeowColorPalette(
            color = displayDraft,
            onColorChanged = { if (show) draft = it },
            modifier = Modifier.fillMaxWidth(),
            mode = mode,
            colorSpace = colorSpace,
        )
    }
}

@Composable
private fun ColorPreviewBanner(color: Color) {
    val outlineColor = MeowTheme.colors.outline.copy(alpha = 0.24f)
    val hexText =
        remember(color) {
            val argb = color.toArgb()
            if (color.alpha >= 0.999f) {
                "#${(argb and 0xFFFFFF).toString(16).uppercase().padStart(6, '0')}"
            } else {
                "#${argb.toUInt().toString(16).uppercase().padStart(8, '0')}"
            }
        }
    val surfaceColor = MeowTheme.colors.surface
    val renderedColor = color.compositeOver(surfaceColor)
    val textColor =
        if (renderedColor.luminance() > 0.5f) {
            Color.Black.copy(alpha = 0.82f)
        } else {
            Color.White.copy(alpha = 0.92f)
        }

    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(32.dp)
                .clip(CircleShape)
                .background(renderedColor)
                .border(1.dp, outlineColor, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            text = hexText,
            style = MeowTheme.typography.value.copy(color = textColor),
        )
    }
}

@Composable
private fun SlidersColorPalette(
    color: Color,
    onColorChanged: (Color) -> Unit,
    colorSpace: MeowColorPaletteSpace,
    showPreview: Boolean,
    showAlpha: Boolean,
    modifier: Modifier = Modifier,
) {
    val currentOnColorChanged by rememberUpdatedState(onColorChanged)
    val currentExternalColor by rememberUpdatedState(color)

    val initialChannels = remember(colorSpace) { colorSpace.decompose(color) }
    var ch0 by remember(colorSpace) { mutableFloatStateOf(initialChannels[0]) }
    var ch1 by remember(colorSpace) { mutableFloatStateOf(initialChannels[1]) }
    var ch2 by remember(colorSpace) { mutableFloatStateOf(initialChannels[2]) }
    var alpha by remember(colorSpace) { mutableFloatStateOf(color.alpha.coerceIn(0f, 1f)) }
    var lastSyncedExternalArgb by remember(colorSpace) { mutableIntStateOf(color.toArgb()) }

    val selectedColor =
        remember(colorSpace, ch0, ch1, ch2, alpha) {
            colorSpace.compose(ch0, ch1, ch2, alpha)
        }

    SideEffect {
        val externalArgb = color.toArgb()
        val internalArgb = selectedColor.toArgb()
        if (externalArgb != lastSyncedExternalArgb && externalArgb != internalArgb) {
            lastSyncedExternalArgb = externalArgb
            val next = colorSpace.decompose(color)
            ch0 = next[0]
            ch1 = next[1]
            ch2 = next[2]
            alpha = color.alpha.coerceIn(0f, 1f)
        }
    }

    val emitChange: (Float, Float, Float) -> Unit = { next0, next1, next2 ->
        ch0 = next0.coerceIn(0f, 1f)
        ch1 = next1.coerceIn(0f, 1f)
        ch2 = next2.coerceIn(0f, 1f)
        val updated = colorSpace.compose(ch0, ch1, ch2, alpha)
        if (updated.toArgb() != currentExternalColor.toArgb()) {
            currentOnColorChanged(updated)
        }
    }

    val track0Colors = remember(colorSpace, ch1, ch2) { colorSpace.gradientChannel0(ch1, ch2) }
    val track1Colors = remember(colorSpace, ch0, ch2) { colorSpace.gradientChannel1(ch0, ch2) }
    val track2Colors = remember(colorSpace, ch0, ch1) { colorSpace.gradientChannel2(ch0, ch1) }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (showPreview) {
            ColorPreviewBanner(color = selectedColor)
        }
        PaletteGradientSlider(
            value = ch0,
            gradientColors = track0Colors,
            onValueChange = { emitChange(it, ch1, ch2) },
        )
        PaletteGradientSlider(
            value = ch1,
            gradientColors = track1Colors,
            onValueChange = { emitChange(ch0, it, ch2) },
        )
        PaletteGradientSlider(
            value = ch2,
            gradientColors = track2Colors,
            onValueChange = { emitChange(ch0, ch1, it) },
        )
        if (showAlpha) {
            PaletteAlphaSlider(
                color = selectedColor,
                onAlphaChange = { next ->
                    alpha = next
                    emitChange(ch0, ch1, ch2)
                },
            )
        }
    }
}

@Composable
private fun PaletteGradientSlider(
    value: Float,
    gradientColors: List<Color>,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    showCheckerboard: Boolean = false,
) {
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val haptics = rememberMeowHaptics()
    val sliderHaptic = rememberSliderHaptic(value, UnitSliderRange)
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val borderColor = MeowTheme.colors.outline.copy(alpha = 0.22f)

    fun updateFromX(
        x: Float,
        widthPx: Float,
        heightPx: Float,
    ) {
        if (widthPx <= 0f) return
        val localX = if (isRtl) widthPx - x else x
        val inset = heightPx / 2f
        val effectiveWidth = widthPx - heightPx
        val fraction =
            if (effectiveWidth <= 0f) {
                (localX / widthPx).coerceIn(0f, 1f)
            } else {
                ((localX - inset) / effectiveWidth).coerceIn(0f, 1f)
            }
        sliderHaptic.onValueChange(
            value = fraction,
            valueRange = UnitSliderRange,
            steps = 0,
            keyPoint = null,
            haptics = haptics,
        )
        currentOnValueChange(fraction)
    }

    Canvas(
        modifier =
            modifier
                .fillMaxWidth()
                .height(SliderTrackHeight)
                .clip(CircleShape)
                .pointerInput(isRtl) {
                    detectTapGestures { offset ->
                        updateFromX(offset.x, size.width.toFloat(), size.height.toFloat())
                    }
                }.pointerInput(isRtl) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            updateFromX(offset.x, size.width.toFloat(), size.height.toFloat())
                        },
                    ) { change, _ ->
                        change.consume()
                        updateFromX(change.position.x, size.width.toFloat(), size.height.toFloat())
                    }
                },
    ) {
        val halfH = size.height / 2f
        val colors = if (isRtl) gradientColors.asReversed() else gradientColors
        val brush =
            Brush.horizontalGradient(
                colors = colors,
                startX = halfH,
                endX = (size.width - halfH).coerceAtLeast(halfH + 1f),
                tileMode = TileMode.Clamp,
            )
        if (showCheckerboard) drawCheckerboard()
        drawRect(brush = brush)
        drawRoundRect(
            color = borderColor,
            cornerRadius = CornerRadius(halfH, halfH),
            style = Stroke(width = 1.dp.toPx()),
        )

        val effectiveWidth = (size.width - size.height).coerceAtLeast(0f)
        val clamped = value.coerceIn(0f, 1f)
        val logicalCenterX = halfH + clamped * effectiveWidth
        val centerX = if (isRtl) size.width - logicalCenterX else logicalCenterX
        drawSelectionRing(
            center = Offset(centerX, halfH),
            indicatorRadiusPx = SliderThumbRadius.toPx(),
        )
    }
}

@Composable
private fun GridColorPalette(
    color: Color,
    onColorChanged: (Color) -> Unit,
    showPreview: Boolean,
    showAlpha: Boolean,
    modifier: Modifier = Modifier,
    rows: Int = DefaultGridRows,
    hueColumns: Int = DefaultGridHueColumns,
    includeGrayColumn: Boolean = true,
) {
    val totalColumns = hueColumns + if (includeGrayColumn) 1 else 0
    val rowSV = remember(rows) { buildGridRowSV(rows) }
    val grayV = remember(rows) { buildGridGrayV(rows) }
    val precomputedGrid =
        remember(rows, hueColumns, includeGrayColumn, rowSV, grayV) {
            Array(rows) { r ->
                Array(totalColumns) { c ->
                    gridCellColor(c, r, rowSV, grayV, hueColumns, includeGrayColumn)
                }
            }
        }

    val currentOnColorChanged by rememberUpdatedState(onColorChanged)
    val currentExternalColor by rememberUpdatedState(color)
    val haptics = rememberMeowHaptics()
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val borderColor = MeowTheme.colors.outline.copy(alpha = 0.22f)

    val initialCell =
        remember(rows, hueColumns, includeGrayColumn) {
            nearestGridCell(color, rowSV, grayV, hueColumns, includeGrayColumn)
        }
    var selectedRow by remember { mutableIntStateOf(initialCell.first) }
    var selectedCol by remember { mutableIntStateOf(initialCell.second) }
    var alpha by remember { mutableFloatStateOf(color.alpha.coerceIn(0f, 1f)) }
    var lastEmittedColor by remember { mutableStateOf(Color.Unspecified) }
    var lastAcceptedHsv by remember { mutableStateOf<FloatArray?>(null) }
    var lastSyncedColor by remember { mutableStateOf(color) }

    SideEffect {
        if (lastSyncedColor == color) return@SideEffect
        lastSyncedColor = color
        lastEmittedColor = color
        alpha = color.alpha.coerceIn(0f, 1f)

        val currentHsv = ColorSpaceMath.srgbToHsv(color.red, color.green, color.blue)
        val accepted = lastAcceptedHsv
        if (accepted != null && hsvApproxEquals(accepted, currentHsv)) {
            return@SideEffect
        }
        val (r, c) = nearestGridCell(color, rowSV, grayV, hueColumns, includeGrayColumn)
        selectedRow = r
        selectedCol = c
        lastAcceptedHsv = currentHsv
    }

    val displayColor =
        if (lastEmittedColor != Color.Unspecified) {
            lastEmittedColor
        } else {
            currentExternalColor
        }

    fun selectAt(
        offset: Offset,
        widthPx: Float,
        heightPx: Float,
        fromTap: Boolean,
    ) {
        if (widthPx <= 0f || heightPx <= 0f) return
        val x = offset.x.coerceIn(0f, widthPx - 1f)
        val y = offset.y.coerceIn(0f, heightPx - 1f)
        val rawCol = ((x / widthPx) * totalColumns).toInt().coerceIn(0, totalColumns - 1)
        val col = if (isRtl) totalColumns - 1 - rawCol else rawCol
        val row = ((y / heightPx) * rows).toInt().coerceIn(0, rows - 1)
        val changed = row != selectedRow || col != selectedCol
        if (!changed && !fromTap) return

        selectedRow = row
        selectedCol = col
        if (fromTap) {
            haptics.picked()
        } else {
            haptics.tick()
        }

        val nextColor = precomputedGrid[row][col].copy(alpha = alpha)
        lastAcceptedHsv = ColorSpaceMath.srgbToHsv(nextColor.red, nextColor.green, nextColor.blue)
        lastEmittedColor = nextColor
        if (nextColor.toArgb() != currentExternalColor.toArgb()) {
            currentOnColorChanged(nextColor)
        }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (showPreview) {
            ColorPreviewBanner(color = displayColor)
        }

        val gridShape = RoundedCornerShape(GridCornerRadius)
        Canvas(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(GridCanvasHeight)
                    .clip(gridShape)
                    .border(1.dp, borderColor, gridShape)
                    .pointerInput(rows, hueColumns, includeGrayColumn, isRtl) {
                        detectTapGestures { offset ->
                            selectAt(offset, size.width.toFloat(), size.height.toFloat(), fromTap = true)
                        }
                    }.pointerInput(rows, hueColumns, includeGrayColumn, isRtl) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                selectAt(offset, size.width.toFloat(), size.height.toFloat(), fromTap = true)
                            },
                        ) { change, _ ->
                            change.consume()
                            selectAt(change.position, size.width.toFloat(), size.height.toFloat(), fromTap = false)
                        }
                    },
        ) {
            val w = size.width.toInt()
            val h = size.height.toInt()
            if (w <= 0 || h <= 0) return@Canvas

            for (r in 0 until rows) {
                val top = ((r * h) / rows).toFloat()
                val bottom = (((r + 1) * h) / rows).toFloat()
                for (c in 0 until totalColumns) {
                    val start = ((c * w) / totalColumns).toFloat()
                    val end = (((c + 1) * w) / totalColumns).toFloat()
                    val left = if (isRtl) size.width - end else start
                    drawRect(
                        color = precomputedGrid[r][c],
                        topLeft = Offset(left, top),
                        size = Size(end - start, bottom - top),
                    )
                }
            }

            val r = selectedRow.coerceIn(0, rows - 1)
            val c = selectedCol.coerceIn(0, totalColumns - 1)
            val colStart = ((c * w) / totalColumns).toFloat()
            val colEnd = (((c + 1) * w) / totalColumns).toFloat()
            val rowTop = ((r * h) / rows).toFloat()
            val rowBottom = (((r + 1) * h) / rows).toFloat()
            val logicalCx = (colStart + colEnd) / 2f
            val cx = if (isRtl) size.width - logicalCx else logicalCx
            val cy = (rowTop + rowBottom) / 2f
            drawSelectionRing(
                center = Offset(cx, cy),
                indicatorRadiusPx = GridIndicatorRadius.toPx(),
            )
        }

        if (showAlpha) {
            PaletteAlphaSlider(
                color = displayColor.copy(alpha = alpha),
                onAlphaChange = { next ->
                    alpha = next
                    val nextColor = displayColor.copy(alpha = next)
                    lastEmittedColor = nextColor
                    currentOnColorChanged(nextColor)
                },
            )
        }
    }
}

@Composable
private fun PaletteAlphaSlider(
    color: Color,
    onAlphaChange: (Float) -> Unit,
) {
    val opaque = color.copy(alpha = 1f)
    PaletteGradientSlider(
        value = color.alpha,
        gradientColors = remember(opaque) { listOf(opaque.copy(alpha = 0f), opaque) },
        onValueChange = onAlphaChange,
        showCheckerboard = true,
    )
}

private fun DrawScope.drawCheckerboard() {
    val cell = CheckerboardCell.toPx()
    drawRect(Color.White)
    var row = 0
    while (row * cell < size.height) {
        var column = row % 2
        while (column * cell < size.width) {
            drawRect(CheckerboardColor, topLeft = Offset(column * cell, row * cell), size = Size(cell, cell))
            column += 2
        }
        row++
    }
}

private val CheckerboardCell = 6.dp
private val CheckerboardColor = Color(0xFFD0D0D0)

private fun DrawScope.drawSelectionRing(
    center: Offset,
    indicatorRadiusPx: Float,
) {
    val strokeWidth = 5.5.dp.toPx()
    val halfStroke = strokeWidth / 2f
    val glowSpread = 2.dp.toPx()
    val ringCenterRadius = (indicatorRadiusPx - halfStroke).coerceAtLeast(1f)
    val gradientRadius = ringCenterRadius + halfStroke + glowSpread
    val glowColor = Color.Black.copy(alpha = 0.28f)
    val glowBrush =
        Brush.radialGradient(
            colorStops =
                arrayOf(
                    ((ringCenterRadius - halfStroke - glowSpread).coerceAtLeast(0f) / gradientRadius) to Color.Transparent,
                    ((ringCenterRadius - halfStroke).coerceAtLeast(0f) / gradientRadius) to glowColor,
                    ((ringCenterRadius + halfStroke) / gradientRadius) to glowColor,
                    1f to Color.Transparent,
                ),
            center = center,
            radius = gradientRadius,
        )
    drawCircle(
        brush = glowBrush,
        radius = gradientRadius,
        center = center,
    )
    drawCircle(
        color = Color.White,
        radius = ringCenterRadius,
        center = center,
        style = Stroke(width = strokeWidth),
    )
}

private fun MeowColorPaletteSpace.decompose(color: Color): FloatArray =
    when (this) {
        MeowColorPaletteSpace.Hsv -> {
            val hsv = ColorSpaceMath.srgbToHsv(color.red, color.green, color.blue)
            floatArrayOf((hsv[0] / 360f).coerceIn(0f, 1f), hsv[1], hsv[2])
        }

        MeowColorPaletteSpace.OkHsv -> ColorSpaceMath.srgbToOkHsv(color.red, color.green, color.blue)

        MeowColorPaletteSpace.OkLab -> {
            val lab = ColorSpaceMath.srgbToOkLab(color.red, color.green, color.blue)
            floatArrayOf(
                lab[0].coerceIn(0f, 1f),
                ((lab[1] + 0.3f) / 0.6f).coerceIn(0f, 1f),
                ((lab[2] + 0.3f) / 0.6f).coerceIn(0f, 1f),
            )
        }

        MeowColorPaletteSpace.OkLch -> {
            val lch = ColorSpaceMath.srgbToOkLch(color.red, color.green, color.blue)
            // 顺序对齐滑条：Hue (0..1), Lightness (0..1), Chroma (0..1 映射到 0..0.4)
            floatArrayOf(
                (lch[2] / 360f).coerceIn(0f, 1f),
                lch[0].coerceIn(0f, 1f),
                (lch[1] / 0.4f).coerceIn(0f, 1f),
            )
        }
    }

private fun MeowColorPaletteSpace.compose(
    ch0: Float,
    ch1: Float,
    ch2: Float,
    alpha: Float,
): Color =
    when (this) {
        MeowColorPaletteSpace.Hsv ->
            Color.hsv(
                hue = (ch0.coerceIn(0f, 1f) * 360f) % 360f,
                saturation = ch1.coerceIn(0f, 1f),
                value = ch2.coerceIn(0f, 1f),
                alpha = alpha.coerceIn(0f, 1f),
            )

        MeowColorPaletteSpace.OkHsv ->
            ColorSpaceMath.okHsvToColor(
                h = ch0.coerceIn(0f, 1f),
                s = ch1.coerceIn(0f, 1f),
                v = ch2.coerceIn(0f, 1f),
                alpha = alpha,
            )

        MeowColorPaletteSpace.OkLab ->
            ColorSpaceMath.okLabToColor(
                l = ch0.coerceIn(0f, 1f),
                a = ch1.coerceIn(0f, 1f) * 0.6f - 0.3f,
                b = ch2.coerceIn(0f, 1f) * 0.6f - 0.3f,
                alpha = alpha,
            )

        MeowColorPaletteSpace.OkLch ->
            ColorSpaceMath.okLchToColor(
                l = ch1.coerceIn(0f, 1f),
                c = ch2.coerceIn(0f, 1f) * 0.4f,
                hDeg = ch0.coerceIn(0f, 1f) * 360f,
                alpha = alpha,
            )
    }

private fun MeowColorPaletteSpace.gradientChannel0(
    ch1: Float,
    ch2: Float,
): List<Color> =
    when (this) {
        MeowColorPaletteSpace.Hsv -> HsvHueStops
        MeowColorPaletteSpace.OkHsv -> OkHsvHueStops
        MeowColorPaletteSpace.OkLab -> {
            val a = ch1 * 0.6f - 0.3f
            val b = ch2 * 0.6f - 0.3f
            (0..8).map { i -> ColorSpaceMath.okLabToColor(i / 8f, a, b) }
        }

        MeowColorPaletteSpace.OkLch -> {
            val l = ch1.coerceIn(0f, 1f)
            val c = (ch2 * 0.4f).coerceIn(0f, 0.4f)
            val displayL = if (c <= 0.008f) l.coerceIn(0.35f, 0.78f) else l
            val displayC = if (c <= 0.008f) 0.12f else c
            (0..36).map { i -> ColorSpaceMath.okLchToColor(displayL, displayC, (i * 10f) % 360f) }
        }
    }

private fun MeowColorPaletteSpace.gradientChannel1(
    ch0: Float,
    ch2: Float,
): List<Color> =
    when (this) {
        MeowColorPaletteSpace.Hsv -> {
            val hue = (ch0 * 360f) % 360f
            listOf(Color.hsv(hue, 0f, 1f), Color.hsv(hue, 1f, 1f))
        }

        MeowColorPaletteSpace.OkHsv ->
            listOf(
                ColorSpaceMath.okHsvToColor(ch0, 0f, 1f),
                ColorSpaceMath.okHsvToColor(ch0, 1f, 1f),
            )

        MeowColorPaletteSpace.OkLab -> {
            val b = ch2 * 0.6f - 0.3f
            (0..8).map { i -> ColorSpaceMath.okLabToColor(ch0, -0.3f + 0.6f * (i / 8f), b) }
        }

        MeowColorPaletteSpace.OkLch -> {
            val hDeg = ch0 * 360f
            val c = ch2 * 0.4f
            (0..8).map { i -> ColorSpaceMath.okLchToColor(i / 8f, c, hDeg) }
        }
    }

private fun MeowColorPaletteSpace.gradientChannel2(
    ch0: Float,
    ch1: Float,
): List<Color> =
    when (this) {
        MeowColorPaletteSpace.Hsv -> {
            val hue = (ch0 * 360f) % 360f
            listOf(Color.Black, Color.hsv(hue, ch1.coerceIn(0f, 1f), 1f))
        }

        MeowColorPaletteSpace.OkHsv ->
            listOf(
                Color.Black,
                ColorSpaceMath.okHsvToColor(ch0, ch1.coerceIn(0f, 1f), 1f),
            )

        MeowColorPaletteSpace.OkLab -> {
            val a = ch1 * 0.6f - 0.3f
            (0..8).map { i -> ColorSpaceMath.okLabToColor(ch0, a, -0.3f + 0.6f * (i / 8f)) }
        }

        MeowColorPaletteSpace.OkLch -> {
            val hDeg = ch0 * 360f
            (0..8).map { i -> ColorSpaceMath.okLchToColor(ch1, 0.4f * (i / 8f), hDeg) }
        }
    }

private val HsvHueStops: List<Color> by lazy {
    (0..36).map { i -> Color.hsv((i * 10f) % 360f, 1f, 1f) }
}

private val OkHsvHueStops: List<Color> by lazy {
    (0..36).map { i -> ColorSpaceMath.okHsvToColor(i / 36f, 1f, 1f) }
}

private fun buildGridRowSV(rows: Int): List<Pair<Float, Float>> {
    if (rows <= 1) return listOf(1f to 1f)
    if (rows == 7) {
        val sArr = floatArrayOf(0.10f, 0.35f, 0.70f, 1.00f, 1.00f, 1.00f, 1.00f)
        val vArr = floatArrayOf(1.00f, 1.00f, 1.00f, 0.85f, 0.65f, 0.45f, 0.20f)
        return List(7) { i -> sArr[i] to vArr[i] }
    }
    val topBrightCut = minOf(0.34f, 2f / (rows - 1f))
    return List(rows) { i ->
        val t = i / (rows - 1f)
        val sRamp = (t / 0.35f).coerceIn(0f, 1f)
        val s = (0.10f + 0.90f * sRamp).coerceIn(0f, 1f)
        val v =
            if (t <= topBrightCut) {
                1f
            } else {
                val k = ((t - topBrightCut) / (1f - topBrightCut)).coerceIn(0f, 1f)
                1f + (0.20f - 1f) * k
            }
        s to v
    }
}

private fun buildGridGrayV(rows: Int): List<Float> {
    if (rows <= 1) return listOf(1f)
    return List(rows) { i -> 1f - (i / (rows - 1f)) }
}

private fun gridCellColor(
    col: Int,
    row: Int,
    rowSV: List<Pair<Float, Float>>,
    grayV: List<Float>,
    hueColumns: Int,
    includeGrayColumn: Boolean,
): Color {
    val totalColumns = hueColumns + if (includeGrayColumn) 1 else 0
    return if (includeGrayColumn && col == totalColumns - 1) {
        val v = grayV[row].coerceIn(0f, 1f)
        Color(v, v, v, 1f)
    } else {
        val (s, v) = rowSV[row]
        val h = ((col * (360f / hueColumns)) % 360f + 360f) % 360f
        Color.hsv(h, s.coerceIn(0f, 1f), v.coerceIn(0f, 1f))
    }
}

private fun nearestGridCell(
    color: Color,
    rowSV: List<Pair<Float, Float>>,
    grayV: List<Float>,
    hueColumns: Int,
    includeGrayColumn: Boolean,
): Pair<Int, Int> {
    val totalColumns = hueColumns + if (includeGrayColumn) 1 else 0
    val hsv = ColorSpaceMath.srgbToHsv(color.red, color.green, color.blue)
    val h = hsv[0]
    val s = hsv[1]
    val v = hsv[2]
    val isGray = includeGrayColumn && s < 0.05f
    val col =
        if (isGray) {
            totalColumns - 1
        } else {
            (((h % 360f) / 360f) * hueColumns).roundToInt() % hueColumns
        }.coerceIn(0, totalColumns - 1)
    val row =
        if (isGray) {
            var bestIdx = 0
            var bestDist = Float.POSITIVE_INFINITY
            for (i in grayV.indices) {
                val d = (v - grayV[i]) * (v - grayV[i])
                if (d < bestDist) {
                    bestDist = d
                    bestIdx = i
                }
            }
            bestIdx
        } else {
            var bestIdx = 0
            var bestDist = Float.POSITIVE_INFINITY
            for (i in rowSV.indices) {
                val ds = s - rowSV[i].first
                val dv = v - rowSV[i].second
                val d = ds * ds + dv * dv
                if (d < bestDist) {
                    bestDist = d
                    bestIdx = i
                }
            }
            bestIdx
        }
    return row to col
}

private fun hsvApproxEquals(
    a: FloatArray,
    b: FloatArray,
    epsHue: Float = 1.5f,
    epsSv: Float = 0.02f,
): Boolean {
    val dhRaw = abs(a[0] - b[0])
    val dh = min(dhRaw, 360f - dhRaw)
    return dh <= epsHue && abs(a[1] - b[1]) <= epsSv && abs(a[2] - b[2]) <= epsSv
}

/**
 * 纯 Kotlin 色彩空间转换（HSV / OkHSV / OkLab / OkLch），基于 Björn Ottosson OkLab/OkHSV 标准算法。
 */
private object ColorSpaceMath {
    private const val TWO_PI_F = (2.0 * PI).toFloat()

    fun srgbToHsv(
        r: Float,
        g: Float,
        b: Float,
    ): FloatArray {
        val rf = r.coerceIn(0f, 1f)
        val gf = g.coerceIn(0f, 1f)
        val bf = b.coerceIn(0f, 1f)
        val max = maxOf(rf, gf, bf)
        val min = minOf(rf, gf, bf)
        val delta = max - min
        val hue =
            when {
                delta <= 1e-6f -> 0f
                max == rf -> (60f * ((gf - bf) / delta) + 360f) % 360f
                max == gf -> (60f * ((bf - rf) / delta) + 120f) % 360f
                else -> (60f * ((rf - gf) / delta) + 240f) % 360f
            }
        val sat = if (max > 1e-6f) (delta / max).coerceIn(0f, 1f) else 0f
        return floatArrayOf(hue.coerceIn(0f, 360f), sat, max.coerceIn(0f, 1f))
    }

    fun srgbToOkLab(
        r: Float,
        g: Float,
        b: Float,
    ): FloatArray =
        linearSrgbToOklab(
            srgbToLinear(r.coerceIn(0f, 1f)),
            srgbToLinear(g.coerceIn(0f, 1f)),
            srgbToLinear(b.coerceIn(0f, 1f)),
        )

    fun okLabToColor(
        l: Float,
        a: Float,
        b: Float,
        alpha: Float = 1f,
    ): Color {
        val linear = oklabToLinearSrgb(l, a, b)
        return Color(
            red = linearToSrgb(linear[0]),
            green = linearToSrgb(linear[1]),
            blue = linearToSrgb(linear[2]),
            alpha = alpha.coerceIn(0f, 1f),
        )
    }

    fun srgbToOkLch(
        r: Float,
        g: Float,
        b: Float,
    ): FloatArray {
        val lab = srgbToOkLab(r, g, b)
        val c = sqrt(lab[1] * lab[1] + lab[2] * lab[2]).coerceIn(0f, 0.4f)
        var h = (atan2(lab[2].toDouble(), lab[1].toDouble()) * 180.0 / PI).toFloat()
        if (h < 0f || !h.isFinite()) h = (h + 360f).takeIf(Float::isFinite) ?: 0f
        return floatArrayOf(lab[0].coerceIn(0f, 1f), c, h % 360f)
    }

    fun okLchToColor(
        l: Float,
        c: Float,
        hDeg: Float,
        alpha: Float = 1f,
    ): Color {
        val ln = l.coerceIn(0f, 1f)
        val cn = c.coerceIn(0f, 0.4f)
        val hRad = ((hDeg % 360f) * PI / 180.0).toFloat()
        return okLabToColor(ln, cn * cos(hRad), cn * sin(hRad), alpha)
    }

    fun srgbToOkHsv(
        r: Float,
        g: Float,
        b: Float,
    ): FloatArray {
        val lab = srgbToOkLab(r, g, b)
        val l = lab[0]
        if (l <= 1e-6f) return floatArrayOf(0f, 0f, 0f)

        val c = sqrt(lab[1] * lab[1] + lab[2] * lab[2])
        if (c <= 1e-5f) {
            return floatArrayOf(0f, 0f, toe(l).coerceIn(0f, 1f))
        }

        val a = lab[1] / c
        val bUnit = lab[2] / c
        val h = (0.5f + 0.5f * atan2(-lab[2], -lab[1]) / PI.toFloat()).coerceIn(0f, 1f)

        val stMax = getSTMax(a, bUnit)
        val sMax = stMax[0]
        val s0 = 0.5f
        val tMax = stMax[1]
        if (sMax <= 1e-6f || tMax <= 1e-6f) {
            return floatArrayOf(h, 0f, toe(l).coerceIn(0f, 1f))
        }
        val k = 1f - s0 / sMax

        val denom = c + l * tMax
        if (denom <= 1e-6f) return floatArrayOf(h, 0f, 0f)
        val t = tMax / denom
        val lv = t * l
        val cv = t * c
        if (lv <= 1e-6f) return floatArrayOf(h, 0f, 0f)

        val lvt = toeInv(lv)
        val cvt = (cv * lvt) / lv

        val rgbScale = oklabToLinearSrgb(lvt, a * cvt, bUnit * cvt)
        val maxRgb = maxOf(rgbScale[0], rgbScale[1], rgbScale[2], 1e-6f)
        val scaleL = cbrt(1f / maxRgb)

        val l2 = toe(l / scaleL)
        val v = (l2 / lv).takeIf(Float::isFinite)?.coerceIn(0f, 1f) ?: 0f
        val sDenom = tMax * s0 + tMax * k * cv
        val s =
            if (sDenom > 1e-6f) {
                (((s0 + tMax) * cv) / sDenom).takeIf(Float::isFinite)?.coerceIn(0f, 1f) ?: 0f
            } else {
                0f
            }
        return floatArrayOf(h, s, v)
    }

    fun okHsvToColor(
        h: Float,
        s: Float,
        v: Float,
        alpha: Float = 1f,
    ): Color {
        val alphaClamped = alpha.coerceIn(0f, 1f)
        val vClamped = v.coerceIn(0f, 1f)
        if (vClamped <= 1e-6f) {
            return Color(0f, 0f, 0f, alphaClamped)
        }
        val sClamped = s.coerceIn(0f, 1f)
        if (sClamped <= 1e-6f) {
            val l = toeInv(vClamped)
            return okLabToColor(l, 0f, 0f, alphaClamped)
        }

        val angle = TWO_PI_F * h.coerceIn(0f, 1f)
        val a = cos(angle)
        val b = sin(angle)

        val stMax = getSTMax(a, b)
        val sMax = stMax[0].coerceAtLeast(1e-6f)
        val s0 = 0.5f
        val tMax = stMax[1].coerceAtLeast(1e-6f)
        val k = 1f - s0 / sMax

        val denom = (s0 + tMax - tMax * k * sClamped).coerceAtLeast(1e-6f)
        val lv = (1f - (sClamped * s0) / denom).coerceAtLeast(1e-6f)
        val cv = (sClamped * tMax * s0) / denom

        var l = (vClamped * lv).coerceAtLeast(1e-6f)
        var c = vClamped * cv

        val lvt = toeInv(lv)
        val cvt = (cv * lvt) / lv

        val lNew = toeInv(l)
        c = (c * lNew) / l
        l = lNew

        val rgbScale = oklabToLinearSrgb(lvt, a * cvt, b * cvt)
        val maxRgb = maxOf(rgbScale[0], rgbScale[1], rgbScale[2], 1e-6f)
        val scaleL = cbrt(1f / maxRgb)

        l *= scaleL
        c *= scaleL

        val linear = oklabToLinearSrgb(l, c * a, c * b)
        return Color(
            red = linearToSrgb(linear[0]),
            green = linearToSrgb(linear[1]),
            blue = linearToSrgb(linear[2]),
            alpha = alphaClamped,
        )
    }

    private fun linearToSrgb(x: Float): Float {
        val clamped = x.coerceIn(0f, 1f)
        val encoded =
            if (clamped <= 0.0031308f) {
                12.92f * clamped
            } else {
                1.055f * clamped.pow(1f / 2.4f) - 0.055f
            }
        return encoded.takeIf(Float::isFinite)?.coerceIn(0f, 1f) ?: 0f
    }

    private fun srgbToLinear(x: Float): Float {
        val clamped = x.coerceIn(0f, 1f)
        return if (clamped > 0.04045f) {
            ((clamped + 0.055f) / 1.055f).pow(2.4f)
        } else {
            clamped / 12.92f
        }
    }

    private fun linearSrgbToOklab(
        r: Float,
        g: Float,
        b: Float,
    ): FloatArray {
        val l = cbrt(0.4122214708f * r + 0.5363325363f * g + 0.0514459929f * b)
        val m = cbrt(0.2119034982f * r + 0.6806995451f * g + 0.1073969566f * b)
        val s = cbrt(0.0883024619f * r + 0.2817188376f * g + 0.6299787005f * b)
        return floatArrayOf(
            0.2104542553f * l + 0.7936177850f * m - 0.0040720468f * s,
            1.9779984951f * l - 2.4285922050f * m + 0.4505937099f * s,
            0.0259040371f * l + 0.7827717662f * m - 0.8086757660f * s,
        )
    }

    private fun oklabToLinearSrgb(
        l: Float,
        a: Float,
        b: Float,
    ): FloatArray {
        val lCbrt = l + 0.3963377774f * a + 0.2158037573f * b
        val mCbrt = l - 0.1055613458f * a - 0.0638541728f * b
        val sCbrt = l - 0.0894841775f * a - 1.2914855480f * b

        val lLin = lCbrt * lCbrt * lCbrt
        val mLin = mCbrt * mCbrt * mCbrt
        val sLin = sCbrt * sCbrt * sCbrt

        return floatArrayOf(
            4.0767416621f * lLin - 3.3077115913f * mLin + 0.2309699292f * sLin,
            -1.2684380046f * lLin + 2.6097574011f * mLin - 0.3413193965f * sLin,
            -0.0041960863f * lLin - 0.7034186147f * mLin + 1.7076147010f * sLin,
        )
    }

    private fun toe(x: Float): Float {
        val k1 = 0.206f
        val k2 = 0.03f
        val k3 = (1f + k1) / (1f + k2)
        val term = k3 * x - k1
        return 0.5f * (term + sqrt((term * term + 4f * k2 * k3 * x).coerceAtLeast(0f)))
    }

    private fun toeInv(x: Float): Float {
        val k1 = 0.206f
        val k2 = 0.03f
        val k3 = (1f + k1) / (1f + k2)
        return (x * x + k1 * x) / (k3 * (x + k2))
    }

    private fun computeMaxSaturation(
        a: Float,
        b: Float,
    ): Float {
        val k0: Float
        val k1: Float
        val k2: Float
        val k3: Float
        val k4: Float
        val wl: Float
        val wm: Float
        val ws: Float

        if (-1.88170328f * a - 0.80936493f * b > 1f) {
            k0 = 1.19086277f
            k1 = 1.76576728f
            k2 = 0.59662641f
            k3 = 0.75515197f
            k4 = 0.56771245f
            wl = 4.0767416621f
            wm = -3.3077115913f
            ws = 0.2309699292f
        } else if (1.81444104f * a - 1.19445276f * b > 1f) {
            k0 = 0.73956515f
            k1 = -0.45954404f
            k2 = 0.08285427f
            k3 = 0.1254107f
            k4 = 0.14503204f
            wl = -1.2684380046f
            wm = 2.6097574011f
            ws = -0.3413193965f
        } else {
            k0 = 1.35733652f
            k1 = -0.00915799f
            k2 = -1.1513021f
            k3 = -0.50559606f
            k4 = 0.00692167f
            wl = -0.0041960863f
            wm = -0.7034186147f
            ws = 1.7076147010f
        }

        var s = k0 + k1 * a + k2 * b + k3 * a * a + k4 * a * b

        val kL = 0.3963377774f * a + 0.2158037573f * b
        val kM = -0.1055613458f * a - 0.0638541728f * b
        val kS = -0.0894841775f * a - 1.2914855480f * b

        val lCbrt = 1f + s * kL
        val mCbrt = 1f + s * kM
        val sCbrt = 1f + s * kS

        val lLin = lCbrt * lCbrt * lCbrt
        val mLin = mCbrt * mCbrt * mCbrt
        val sLin = sCbrt * sCbrt * sCbrt

        val lDs = 3f * kL * lCbrt * lCbrt
        val mDs = 3f * kM * mCbrt * mCbrt
        val sDs = 3f * kS * sCbrt * sCbrt

        val lDs2 = 6f * kL * kL * lCbrt
        val mDs2 = 6f * kM * kM * mCbrt
        val sDs2 = 6f * kS * kS * sCbrt

        val f = wl * lLin + wm * mLin + ws * sLin
        val f1 = wl * lDs + wm * mDs + ws * sDs
        val f2 = wl * lDs2 + wm * mDs2 + ws * sDs2

        val denom = f1 * f1 - 0.5f * f * f2
        if (abs(denom) > 1e-8f) {
            s -= (f * f1) / denom
        }
        return s
    }

    private fun getSTMax(
        a: Float,
        b: Float,
    ): FloatArray {
        val sCusp = computeMaxSaturation(a, b)
        val rgbAtMax = oklabToLinearSrgb(1f, sCusp * a, sCusp * b)
        val maxRgb = maxOf(rgbAtMax[0], rgbAtMax[1], rgbAtMax[2], 1e-6f)
        val lCusp = cbrt(1f / maxRgb).coerceIn(1e-5f, 1f - 1e-5f)
        val cCusp = lCusp * sCusp
        return floatArrayOf(cCusp / lCusp, cCusp / (1f - lCusp))
    }
}

private val UnitSliderRange = 0f..1f
private val SliderTrackHeight = 28.dp
private val SliderThumbRadius = 10.dp
private const val DefaultGridRows = 7
private const val DefaultGridHueColumns = 12
private val GridCanvasHeight = 180.dp
private val GridCornerRadius = 16.dp
private val GridIndicatorRadius = 10.dp
