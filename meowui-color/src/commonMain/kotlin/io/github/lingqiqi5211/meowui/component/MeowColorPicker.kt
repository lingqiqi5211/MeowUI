package io.github.lingqiqi5211.meowui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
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
import io.github.lingqiqi5211.meowui.spi.MeowSwatchColors
import io.github.lingqiqi5211.meowui.theme.LocalMeowDarkTheme
import io.github.lingqiqi5211.meowui.theme.MeowColorSpec
import io.github.lingqiqi5211.meowui.theme.MeowPaletteStyle
import io.github.lingqiqi5211.meowui.theme.MeowTheme
import io.github.lingqiqi5211.meowui.theme.effectiveColorSettings
import kotlinx.coroutines.Dispatchers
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
 * 每个色块按当前激活主题套件真实的色阶绘制双色圆弧预览。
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
 * 色票会按当前主题套件以及 [paletteStyle] 与 [colorSpec] 生成真实色阶预览；Android 12 以上额外显示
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
    val supportsDynamic = meowHasSystemSeedColor
    val distinctPresets = remember(presetColors) { presetColors.distinct() }
    val cells =
        remember(supportsDynamic, distinctPresets) {
            buildList {
                if (supportsDynamic) add(ColorPickerCell.FollowWallpaper)
                distinctPresets.forEach { add(ColorPickerCell.Preset(it)) }
                add(ColorPickerCell.Custom)
            }
        }
    val customSelected = !dynamicColor && distinctPresets.none { it == seedColor }
    var showCustomDialog by remember { mutableStateOf(false) }
    val haptics = rememberMeowHaptics()

    MeowColorPaletteDialog(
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

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        // 色块尺寸按可用宽度反推：恰好显示 4 个半，露出的半个提示可以左右滑动。
        val swatchSize =
            (
                (maxWidth - SwatchContentPadding - SwatchSpacing * 4) / 4.5f
            ).coerceIn(44.dp, 72.dp)

        LazyRow(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .selectableGroup(),
            contentPadding = PaddingValues(horizontal = SwatchContentPadding),
            horizontalArrangement = Arrangement.spacedBy(SwatchSpacing),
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
                    ColorPickerCell.Custom -> {
                        CustomColorSwatch(
                            selected = customSelected,
                            currentColor = seedColor,
                            size = swatchSize,
                            contentDescription = customColorTitle,
                            onClick = { showCustomDialog = true },
                        )
                    }

                    ColorPickerCell.FollowWallpaper -> {
                        val systemSeed = meowSystemSeedColor()
                        SchemeSwatch(
                            seed = systemSeed,
                            selected = dynamicColor,
                            followWallpaper = true,
                            paletteStyle = paletteStyle,
                            colorSpec = colorSpec,
                            size = swatchSize,
                            contentDescription = "Follow wallpaper colors",
                            onClick = {
                                haptics.picked()
                                onDynamicColorChange(true)
                            },
                        )
                    }

                    is ColorPickerCell.Preset -> {
                        SchemeSwatch(
                            seed = cell.color,
                            selected = !dynamicColor && cell.color == seedColor,
                            followWallpaper = false,
                            paletteStyle = paletteStyle,
                            colorSpec = colorSpec,
                            size = swatchSize,
                            contentDescription =
                                remember(cell.color) {
                                    val rgb = (cell.color.toArgb() and 0xFFFFFF).toString(16).uppercase().padStart(6, '0')
                                    "Theme color #$rgb"
                                },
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
}

private val SwatchContentPadding = 16.dp
private val SwatchSpacing = 14.dp

private sealed interface ColorPickerCell {
    data object FollowWallpaper : ColorPickerCell

    data class Preset(
        val color: Color,
    ) : ColorPickerCell

    data object Custom : ColorPickerCell
}

/** 配色色块，外层卡片与选中反馈均参与动画；内部图形随 [size] 等比缩放。 */
@Composable
private fun SchemeSwatch(
    seed: Color,
    selected: Boolean,
    followWallpaper: Boolean,
    paletteStyle: MeowPaletteStyle,
    colorSpec: MeowColorSpec?,
    size: Dp,
    contentDescription: String,
    onClick: () -> Unit,
) {
    val suite = LocalMeowThemeSuite.current
    val isDark = LocalMeowDarkTheme.current
    val scheme =
        rememberSwatchScheme(
            seed = seed,
            isDark = isDark,
            paletteStyle = paletteStyle,
            colorSpec = colorSpec,
        )

    val selectionScale by animateFloatAsState(
        targetValue = if (selected) 1.1f else 1f,
        label = "meow_color_swatch_scale",
    )

    Box(
        modifier =
            Modifier
                .size(size)
                .clip(RoundedCornerShape(size * 0.28f))
                .background(scheme.surfaceContainer)
                .semantics { this.contentDescription = contentDescription }
                .selectable(
                    selected = selected,
                    role = Role.RadioButton,
                    onClick = onClick,
                ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size * 2f / 3f)) {
            drawArc(
                color = scheme.primaryContainer,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
            )
            drawArc(
                color = scheme.tertiaryContainer,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = true,
            )
        }

        Box(
            modifier =
                Modifier.graphicsLayer {
                    scaleX = selectionScale
                    scaleY = selectionScale
                },
            contentAlignment = Alignment.Center,
        ) {
            AnimatedVisibility(
                visible = selected,
                enter = fadeIn() + scaleIn(initialScale = 0.8f),
                exit = fadeOut() + scaleOut(targetScale = 0.8f),
            ) {
                Box(
                    modifier =
                        Modifier
                            .size(size * 0.78f)
                            .border(2.dp, scheme.primary, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier =
                            Modifier
                                .size(size / 3f)
                                .clip(CircleShape)
                                .background(scheme.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        suite.feedback.Icon(
                            imageVector = suite.icons.confirm,
                            contentDescription = null,
                            modifier = Modifier.size(size * 0.22f),
                            tint = scheme.onPrimary,
                        )
                    }
                }
            }
            AnimatedVisibility(
                visible = !selected,
                enter = fadeIn() + scaleIn(initialScale = 0.8f),
                exit = fadeOut() + scaleOut(targetScale = 0.8f),
            ) {
                if (followWallpaper) {
                    suite.feedback.Icon(
                        imageVector = WallpaperSwatchVector,
                        contentDescription = null,
                        modifier = Modifier.size(size * 0.28f),
                        tint = scheme.primary,
                    )
                } else {
                    Box(
                        modifier =
                            Modifier
                                .size(size * 0.28f)
                                .clip(CircleShape)
                                .background(scheme.primary),
                    )
                }
            }
        }
    }
}

/** 调色盘色块：彩虹渐变圆表示“自选任意颜色”，选中时用当前种子色描边确认。 */
@Composable
private fun CustomColorSwatch(
    selected: Boolean,
    currentColor: Color,
    size: Dp,
    contentDescription: String,
    onClick: () -> Unit,
) {
    val suite = LocalMeowThemeSuite.current
    val selectionScale by animateFloatAsState(
        targetValue = if (selected) 1.1f else 1f,
        label = "meow_color_swatch_scale",
    )
    val rainbow =
        remember {
            Brush.sweepGradient(
                listOf(
                    Color(0xFFE57373),
                    Color(0xFFFFD54F),
                    Color(0xFF81C784),
                    Color(0xFF4DD0E1),
                    Color(0xFF7986CB),
                    Color(0xFFBA68C8),
                    Color(0xFFE57373),
                ),
            )
        }

    Box(
        modifier =
            Modifier
                .size(size)
                .clip(RoundedCornerShape(size * 0.28f))
                .background(MeowTheme.colors.surfaceVariant)
                .semantics { this.contentDescription = contentDescription }
                .selectable(
                    selected = selected,
                    role = Role.RadioButton,
                    onClick = onClick,
                ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier =
                Modifier
                    .size(size * 2f / 3f)
                    .clip(CircleShape)
                    .background(rainbow),
        )
        Box(
            modifier =
                Modifier.graphicsLayer {
                    scaleX = selectionScale
                    scaleY = selectionScale
                },
            contentAlignment = Alignment.Center,
        ) {
            AnimatedVisibility(
                visible = selected,
                enter = fadeIn() + scaleIn(initialScale = 0.8f),
                exit = fadeOut() + scaleOut(targetScale = 0.8f),
            ) {
                Box(
                    modifier =
                        Modifier
                            .size(size * 0.78f)
                            .border(2.dp, MeowTheme.colors.onSurface, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier =
                            Modifier
                                .size(size / 3f)
                                .clip(CircleShape)
                                .background(currentColor),
                        contentAlignment = Alignment.Center,
                    ) {
                        suite.feedback.Icon(
                            imageVector = suite.icons.confirm,
                            contentDescription = null,
                            modifier = Modifier.size(size * 0.22f),
                            tint = if (currentColor.luminance() > 0.5f) Color.Black else Color.White,
                        )
                    }
                }
            }
        }
    }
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
 * 色块配色的生成放到后台线程：tonal palette 展开在 13 个色块首帧同步生成会阻塞主线程；
 * 未生成完成前先用种子色混出近似占位色，命中缓存时首帧直接返回准确色阶。
 */
@Composable
private fun rememberSwatchScheme(
    seed: Color,
    isDark: Boolean,
    paletteStyle: MeowPaletteStyle,
    colorSpec: MeowColorSpec?,
): MeowSwatchColors {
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
