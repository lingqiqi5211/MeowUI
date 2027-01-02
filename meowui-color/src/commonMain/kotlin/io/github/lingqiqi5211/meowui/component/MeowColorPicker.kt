package io.github.lingqiqi5211.meowui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.color.MeowColorExtension
import io.github.lingqiqi5211.meowui.core.MeowUiStyle
import io.github.lingqiqi5211.meowui.platform.MeowBoundedCache
import io.github.lingqiqi5211.meowui.platform.meowHasSystemSeedColor
import io.github.lingqiqi5211.meowui.platform.meowSystemSeedColor
import io.github.lingqiqi5211.meowui.spi.LocalMeowConfig
import io.github.lingqiqi5211.meowui.spi.LocalMeowThemeSuite
import io.github.lingqiqi5211.meowui.spi.MeowColorSwatch
import io.github.lingqiqi5211.meowui.spi.MeowColorSwatchKind
import io.github.lingqiqi5211.meowui.spi.MeowSwatchColors
import io.github.lingqiqi5211.meowui.theme.LocalMeowDarkTheme
import io.github.lingqiqi5211.meowui.theme.MeowColorSpec
import io.github.lingqiqi5211.meowui.theme.MeowPaletteStyle
import io.github.lingqiqi5211.meowui.theme.MeowTheme
import io.github.lingqiqi5211.meowui.theme.effectiveColorSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

/** [MeowColorPickerDialog] 的默认值。 */
object MeowColorPickerDefaults {
    /** 默认的自定义种子色列表。 */
    val PresetColors: List<Color> =
        listOf(
            Color(0xFF7B4DFF),
            Color(0xFFB94073),
            Color(0xFFBA1A1A),
            Color(0xFF944A00),
            Color(0xFF795900),
            Color(0xFF006D39),
            Color(0xFF006A64),
            Color(0xFF00639B),
            Color(0xFF335BBC),
            Color(0xFF6750A4),
            Color(0xFF575D7E),
            Color(0xFF5F6162),
        )
}

/**
 * 统一取色窗口：第一个色块表示跟随壁纸（系统动态取色，Android 12+ 显示），其余为自定义种子色；
 * 色票外观由当前主题绘制。
 *
 * 选择立即通过回调生效，窗口用确认按钮关闭。
 *
 * @param show 是否显示窗口。
 * @param dynamicColor 当前是否跟随壁纸取色。
 * @param seedColor 当前自定义种子色。
 * @param onDynamicColorChange 切换跟随壁纸/自定义时回调。
 * @param onSeedColorChange 选中某个自定义种子色时回调（同时会回调 `onDynamicColorChange(false)`）。
 * @param onDismissRequest 请求关闭窗口。
 * @param presetColors 自定义色列表。
 */
@Composable
fun MeowColorPickerDialog(
    show: Boolean,
    dynamicColor: Boolean,
    seedColor: Color,
    onDynamicColorChange: (Boolean) -> Unit,
    onSeedColorChange: (Color) -> Unit,
    onDismissRequest: () -> Unit,
    title: String = "Theme color",
    confirmText: String = "Done",
    presetColors: List<Color> = MeowColorPickerDefaults.PresetColors,
    paletteStyle: MeowPaletteStyle = MeowPaletteStyle.TonalSpot,
    colorSpec: MeowColorSpec? = null,
) {
    MeowCustomDialog(
        show = show,
        title = title,
        confirmText = confirmText,
        cancelText = null,
        onConfirm = onDismissRequest,
        onDismissRequest = onDismissRequest,
    ) {
        ColorPickerContent(
            dynamicColor = dynamicColor,
            seedColor = seedColor,
            presetColors = presetColors,
            paletteStyle = paletteStyle,
            colorSpec = colorSpec,
            onDynamicColorChange = onDynamicColorChange,
            onSeedColorChange = onSeedColorChange,
        )
    }
}

/**
 * 可直接放进页面的横向主题色选择器。
 *
 * 色票外观由当前主题绘制，配色按 [paletteStyle] 与 [colorSpec] 生成；Android 12 以上额外显示
 * 跟随壁纸选项。选择自定义色时会先回调 `onDynamicColorChange(false)`，再回调 [onSeedColorChange]。
 */
@Composable
fun MeowColorPicker(
    dynamicColor: Boolean,
    seedColor: Color,
    onDynamicColorChange: (Boolean) -> Unit,
    onSeedColorChange: (Color) -> Unit,
    modifier: Modifier = Modifier,
    presetColors: List<Color> = MeowColorPickerDefaults.PresetColors,
    paletteStyle: MeowPaletteStyle = MeowPaletteStyle.TonalSpot,
    colorSpec: MeowColorSpec? = null,
    customColorTitle: String = "Custom color",
    confirmText: String = "Done",
    cancelText: String = "Cancel",
) {
    ColorPickerContent(
        dynamicColor = dynamicColor,
        seedColor = seedColor,
        presetColors = presetColors,
        paletteStyle = paletteStyle,
        colorSpec = colorSpec,
        onDynamicColorChange = onDynamicColorChange,
        onSeedColorChange = onSeedColorChange,
        modifier = modifier,
        customColorTitle = customColorTitle,
        confirmText = confirmText,
        cancelText = cancelText,
    )
}

@Composable
private fun ColorPickerContent(
    dynamicColor: Boolean,
    seedColor: Color,
    presetColors: List<Color>,
    paletteStyle: MeowPaletteStyle,
    colorSpec: MeowColorSpec?,
    onDynamicColorChange: (Boolean) -> Unit,
    onSeedColorChange: (Color) -> Unit,
    modifier: Modifier = Modifier,
    customColorTitle: String = "Custom color",
    confirmText: String = "Done",
    cancelText: String = "Cancel",
) {
    var showCustomDialog by remember { mutableStateOf(false) }
    SeedColorDialog(
        show = showCustomDialog,
        title = customColorTitle,
        confirmText = confirmText,
        cancelText = cancelText,
        initialColor = seedColor,
        onConfirm = { color ->
            showCustomDialog = false
            onDynamicColorChange(false)
            onSeedColorChange(color)
        },
        onDismissRequest = { showCustomDialog = false },
    )
    ColorSwatchRow(
        dynamicColor = dynamicColor,
        seedColor = seedColor,
        presetColors = presetColors,
        paletteStyle = paletteStyle,
        colorSpec = colorSpec,
        onDynamicColorChange = onDynamicColorChange,
        onSeedColorChange = onSeedColorChange,
        modifier = modifier,
        customColorTitle = customColorTitle,
        onCustomClick = { showCustomDialog = true },
    )
}

/**
 * 自定义种子色弹窗：颜色预览、色块网格与透明度，正文由当前主题提供。
 *
 * 种子色必须不透明，确认时按透明度与当前表面色混合，结果与弹窗内的预览一致。
 */
@Composable
internal fun SeedColorDialog(
    show: Boolean,
    title: String,
    confirmText: String,
    cancelText: String,
    initialColor: Color,
    onConfirm: (Color) -> Unit,
    onDismissRequest: () -> Unit,
) {
    var draft by remember(show) { mutableStateOf(initialColor) }
    val displayDraft = rememberDialogValue(show, initialColor) { draft }
    val surface = MeowTheme.colors.surface
    val onDraftChange: (Color) -> Unit = { if (show) draft = it }

    MeowCustomDialog(
        show = show,
        title = title,
        confirmText = confirmText,
        cancelText = cancelText,
        onConfirm = { onConfirm(draft.compositeOver(surface)) },
        onCancel = onDismissRequest,
        onDismissRequest = onDismissRequest,
    ) {
        LocalMeowThemeSuite.current.appearancePage.SeedColorEditor(
            color = displayDraft,
            onColorChange = onDraftChange,
            modifier = Modifier.fillMaxWidth(),
            fallback = {
                MeowColorPalette(
                    color = displayDraft,
                    onColorChanged = onDraftChange,
                    modifier = Modifier.fillMaxWidth(),
                    mode = MeowColorPaletteMode.Grid,
                    showAlpha = true,
                )
            },
        )
    }
}

/** 横向色票行，色票外观由当前主题绘制；[onCustomClick] 为 null 时不显示自定义色票。 */
@Composable
internal fun ColorSwatchRow(
    dynamicColor: Boolean,
    seedColor: Color,
    paletteStyle: MeowPaletteStyle,
    colorSpec: MeowColorSpec?,
    onDynamicColorChange: (Boolean) -> Unit,
    onSeedColorChange: (Color) -> Unit,
    modifier: Modifier = Modifier,
    presetColors: List<Color> = MeowColorPickerDefaults.PresetColors,
    customColorTitle: String = "",
    onCustomClick: (() -> Unit)? = null,
) {
    val supportsDynamic = meowHasSystemSeedColor
    val distinctPresets = remember(presetColors) { presetColors.distinct() }
    val showCustom = onCustomClick != null
    val cells =
        remember(supportsDynamic, distinctPresets, showCustom) {
            buildList {
                if (supportsDynamic) add(ColorPickerCell.FollowWallpaper)
                distinctPresets.forEach { add(ColorPickerCell.Preset(it)) }
                if (showCustom) add(ColorPickerCell.Custom)
            }
        }
    val haptics = rememberMeowHaptics()
    val suite = LocalMeowThemeSuite.current
    val layout = suite.appearancePage.swatchLayout
    val isDark = LocalMeowDarkTheme.current
    val systemSeed = if (supportsDynamic) meowSystemSeedColor() else seedColor
    val colorExt = LocalMeowConfig.current.color ?: MeowColorExtension()
    var batchWarmVersion by remember { mutableIntStateOf(0) }
    if (suite.appearancePage.requiresSwatchScheme) {
        // 一次性在后台计算当前深浅色的全部色票后再统一刷新，并顺手预热另一深浅模式，
        // 避免 MD3E 切换深浅时 13 个色票逐个闪回占位色。
        LaunchedEffect(suite, colorExt, distinctPresets, systemSeed, supportsDynamic, isDark, paletteStyle, colorSpec) {
            val seeds =
                buildList {
                    if (supportsDynamic) add(systemSeed)
                    addAll(distinctPresets)
                }
            val settings = effectiveColorSettings(paletteStyle, colorSpec)
            withContext(Dispatchers.Default) {
                for (s in seeds) {
                    val key =
                        SwatchSchemeKey(
                            style = suite.style,
                            seedArgb = s.toArgb(),
                            isDark = isDark,
                            paletteStyle = settings.palette,
                            colorSpec = settings.spec,
                        )
                    if (swatchSchemeCache.get(key) == null) {
                        swatchSchemeCache.put(
                            key,
                            suite.previewSwatchColors(
                                seedColor = s,
                                isDark = isDark,
                                paletteStyle = paletteStyle,
                                colorSpec = colorSpec,
                                colorExtension = colorExt,
                            ),
                        )
                    }
                }
            }
            // 始终递增以触发刷新：旧预热协程可能在首帧后抢先填满缓存，避免色票卡在占位色。
            batchWarmVersion += 1
            withContext(Dispatchers.Default) {
                val oppositeDark = !isDark
                for (s in seeds) {
                    kotlin.coroutines.coroutineContext.ensureActive()
                    val key =
                        SwatchSchemeKey(
                            style = suite.style,
                            seedArgb = s.toArgb(),
                            isDark = oppositeDark,
                            paletteStyle = settings.palette,
                            colorSpec = settings.spec,
                        )
                    if (swatchSchemeCache.get(key) == null) {
                        swatchSchemeCache.put(
                            key,
                            suite.previewSwatchColors(
                                seedColor = s,
                                isDark = oppositeDark,
                                paletteStyle = paletteStyle,
                                colorSpec = colorSpec,
                                colorExtension = colorExt,
                            ),
                        )
                    }
                }
            }
        }
    }
    val density = LocalDensity.current
    val initialWidthPx = LocalWindowInfo.current.containerSize.width
    var rowWidthPx by remember { mutableStateOf<Int?>(null) }
    val resolvedWidth = with(density) { (rowWidthPx ?: initialWidthPx).toDp() }
    val swatchSize =
        ((resolvedWidth - layout.horizontalPadding - layout.spacing * layout.visibleCount.toInt()) / layout.visibleCount)
            .coerceIn(layout.minSize, layout.maxSize)

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .onSizeChanged { size ->
                    if (rowWidthPx != size.width) rowWidthPx = size.width
                },
    ) {
        // 按可用宽度反推色票尺寸，让行尾露出半个色票提示可以左右滑动。
        LazyRow(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .selectableGroup(),
            contentPadding = PaddingValues(horizontal = layout.horizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(layout.spacing),
        ) {
            items(
                items = cells,
                key = { cell ->
                    when (cell) {
                        ColorPickerCell.FollowWallpaper -> "wallpaper"
                        is ColorPickerCell.Preset -> "preset-${cell.color.value}"
                        ColorPickerCell.Custom -> "custom"
                    }
                },
            ) { cell ->
                when (cell) {
                    ColorPickerCell.Custom ->
                        SchemeSwatch(
                            kind = MeowColorSwatchKind.Custom,
                            seed = seedColor,
                            selected = !dynamicColor && seedColor !in distinctPresets,
                            paletteStyle = paletteStyle,
                            colorSpec = colorSpec,
                            size = swatchSize,
                            contentDescription = customColorTitle,
                            batchWarmVersion = batchWarmVersion,
                            onClick = { onCustomClick?.invoke() },
                        )

                    ColorPickerCell.FollowWallpaper ->
                        SchemeSwatch(
                            kind = MeowColorSwatchKind.Wallpaper,
                            seed = systemSeed,
                            selected = dynamicColor,
                            paletteStyle = paletteStyle,
                            colorSpec = colorSpec,
                            size = swatchSize,
                            contentDescription = "Follow wallpaper colors",
                            batchWarmVersion = batchWarmVersion,
                            onClick = {
                                haptics.picked()
                                onDynamicColorChange(true)
                            },
                        )

                    is ColorPickerCell.Preset ->
                        SchemeSwatch(
                            kind = MeowColorSwatchKind.Preset,
                            seed = cell.color,
                            selected = !dynamicColor && cell.color == seedColor,
                            paletteStyle = paletteStyle,
                            colorSpec = colorSpec,
                            size = swatchSize,
                            contentDescription =
                                remember(cell.color) {
                                    val rgb = (cell.color.toArgb() and 0xFFFFFF).toString(16).uppercase().padStart(6, '0')
                                    "Theme color #$rgb"
                                },
                            batchWarmVersion = batchWarmVersion,
                            onClick = {
                                haptics.picked()
                                onDynamicColorChange(false)
                                onSeedColorChange(cell.color)
                            },
                        )
                }
            }
        }
    }
}

private sealed interface ColorPickerCell {
    data object FollowWallpaper : ColorPickerCell

    data class Preset(
        val color: Color,
    ) : ColorPickerCell

    data object Custom : ColorPickerCell
}

@Composable
private fun SchemeSwatch(
    kind: MeowColorSwatchKind,
    seed: Color,
    selected: Boolean,
    paletteStyle: MeowPaletteStyle,
    colorSpec: MeowColorSpec?,
    size: Dp,
    contentDescription: String,
    batchWarmVersion: Int,
    onClick: () -> Unit,
) {
    val appearancePage = LocalMeowThemeSuite.current.appearancePage
    val isDark = LocalMeowDarkTheme.current
    val colors =
        if (appearancePage.requiresSwatchScheme && kind != MeowColorSwatchKind.Custom) {
            rememberSwatchScheme(
                seed = seed,
                isDark = isDark,
                paletteStyle = paletteStyle,
                colorSpec = colorSpec,
                batchWarmVersion = batchWarmVersion,
                batchManaged = true,
            )
        } else {
            remember(seed, isDark) { placeholderSwatchScheme(seed, isDark) }
        }
    appearancePage.ColorSwatch(
        swatch =
            MeowColorSwatch(
                kind = kind,
                seed = seed,
                colors = colors,
                selected = selected,
                icon = if (kind == MeowColorSwatchKind.Wallpaper) WallpaperSwatchVector else null,
            ),
        modifier =
            Modifier
                .size(size)
                .clip(CircleShape)
                .semantics { this.contentDescription = contentDescription }
                .selectable(
                    selected = selected,
                    role = Role.RadioButton,
                    onClick = onClick,
                ),
    )
}

private data class SwatchSchemeKey(
    val style: MeowUiStyle,
    val seedArgb: Int,
    val isDark: Boolean,
    val paletteStyle: MeowPaletteStyle,
    val colorSpec: MeowColorSpec,
)

/** 缓存最近使用的色票预览色，避免任意自定义种子色在进程内无限积累。 */
private val swatchSchemeCache = MeowBoundedCache<MeowSwatchColors>(128)

/**
 * 色块配色的生成放到后台线程：命中缓存时首帧直接返回准确色阶，避免主线程同步展开 tonal palette。
 */
@Composable
private fun rememberSwatchScheme(
    seed: Color,
    isDark: Boolean,
    paletteStyle: MeowPaletteStyle,
    colorSpec: MeowColorSpec?,
    batchWarmVersion: Int = 0,
    batchManaged: Boolean = false,
): MeowSwatchColors {
    @Suppress("UNUSED_EXPRESSION")
    batchWarmVersion
    val suite = LocalMeowThemeSuite.current
    val colorExt = LocalMeowConfig.current.color ?: MeowColorExtension()
    val settings = effectiveColorSettings(paletteStyle, colorSpec)
    val key =
        SwatchSchemeKey(
            style = suite.style,
            seedArgb = seed.toArgb(),
            isDark = isDark,
            paletteStyle = settings.palette,
            colorSpec = settings.spec,
        )
    swatchSchemeCache.get(key)?.let { return it }
    if (batchManaged) return placeholderSwatchScheme(seed, isDark)

    var generated by remember(key) { mutableStateOf(swatchSchemeCache.get(key)) }
    LaunchedEffect(key, suite, colorExt) {
        generated =
            withContext(Dispatchers.Default) {
                swatchSchemeCache.get(key)
                    ?: suite
                        .previewSwatchColors(
                            seedColor = seed,
                            isDark = isDark,
                            paletteStyle = paletteStyle,
                            colorSpec = colorSpec,
                            colorExtension = colorExt,
                        ).also { swatchSchemeCache.put(key, it) }
            }
    }
    return generated ?: placeholderSwatchScheme(seed, isDark)
}

private fun placeholderSwatchScheme(
    seed: Color,
    isDark: Boolean,
): MeowSwatchColors {
    val base = if (isDark) Color.Black else Color.White
    val container = lerp(seed, base, 0.6f)
    return MeowSwatchColors(
        surfaceContainer = lerp(seed, base, 0.85f),
        primaryContainer = container,
        tertiaryContainer = container,
        primary = seed,
        onPrimary = base,
    )
}

/** 轻量内置 24dp 动态壁纸色票矢量（圆角画框 + 山峰与太阳轮廓），零 `material-icons-extended` 依赖。 */
private val WallpaperSwatchVector: ImageVector by lazy {
    val ink = SolidColor(Color.Black)
    ImageVector
        .Builder(
            name = "MeowWallpaperSwatch",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).path(
            stroke = ink,
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            // 四角画框
            moveTo(3.5f, 9.5f)
            lineTo(3.5f, 6.0f)
            quadTo(3.5f, 3.5f, 6.0f, 3.5f)
            lineTo(9.5f, 3.5f)

            moveTo(14.5f, 3.5f)
            lineTo(18.0f, 3.5f)
            quadTo(20.5f, 3.5f, 20.5f, 6.0f)
            lineTo(20.5f, 9.5f)

            moveTo(20.5f, 14.5f)
            lineTo(20.5f, 18.0f)
            quadTo(20.5f, 20.5f, 18.0f, 20.5f)
            lineTo(14.5f, 20.5f)

            moveTo(9.5f, 20.5f)
            lineTo(6.0f, 20.5f)
            quadTo(3.5f, 20.5f, 3.5f, 18.0f)
            lineTo(3.5f, 14.5f)

            // 太阳圆环轮廓
            moveTo(10.0f, 8.5f)
            arcTo(1.5f, 1.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, 7.0f, 8.5f)
            arcTo(1.5f, 1.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, 10.0f, 8.5f)
            close()

            // 双山峰轮廓
            moveTo(6.0f, 17.0f)
            lineTo(9.5f, 13.4f)
            lineTo(12.2f, 15.8f)
            lineTo(15.2f, 11.8f)
            lineTo(18.2f, 17.0f)
            close()
        }.build()
}
