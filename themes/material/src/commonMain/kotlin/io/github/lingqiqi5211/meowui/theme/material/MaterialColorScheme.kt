package io.github.lingqiqi5211.meowui.theme.material

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color
import io.github.lingqiqi5211.meowui.spi.MeowColorExtension
import io.github.lingqiqi5211.meowui.spi.MeowMaterialRoles
import io.github.lingqiqi5211.meowui.theme.MeowColorSpec
import io.github.lingqiqi5211.meowui.theme.MeowPaletteStyle
import io.github.lingqiqi5211.meowui.theme.effectiveColorSettings

/**
 * 解析 Material 3 配色方案：
 * - 当宿主注册了 `:meowui-color`（[colorExtension] 非空）时，100% 展开 utilities 6 的 48 个色角色；
 * - 未引入 `:meowui-color` 时，使用基于 [seedColor] 色相与饱和度派生的零外部依赖 MD3 色表回退。
 */
@Stable
internal fun resolveMaterial3ColorScheme(
    seedColor: Color,
    isDark: Boolean,
    paletteStyle: MeowPaletteStyle,
    colorSpec: MeowColorSpec?,
    isAmoled: Boolean,
    colorExtension: MeowColorExtension?,
): ColorScheme {
    val settings = effectiveColorSettings(paletteStyle, colorSpec)
    val palettes =
        colorExtension?.resolveTonalPalettes(
            seedColor = seedColor,
            isDark = isDark,
            paletteStyle = settings.palette,
            colorSpec = settings.spec,
        )
    val base =
        palettes?.materialRoles?.toMaterial3ColorScheme()
            ?: palettes?.toMaterial3ColorScheme(isDark = isDark)
            ?: fallbackMaterial3ColorScheme(seedColor = seedColor, isDark = isDark)
    return base.amoledBackground(isAmoled && isDark)
}

internal fun MeowMaterialRoles.toMaterial3ColorScheme(): ColorScheme =
    ColorScheme(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        inversePrimary = inversePrimary,
        secondary = secondary,
        onSecondary = onSecondary,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onSecondaryContainer,
        tertiary = tertiary,
        onTertiary = onTertiary,
        tertiaryContainer = tertiaryContainer,
        onTertiaryContainer = onTertiaryContainer,
        background = background,
        onBackground = onBackground,
        surface = surface,
        onSurface = onSurface,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = onSurfaceVariant,
        surfaceTint = surfaceTint,
        inverseSurface = inverseSurface,
        inverseOnSurface = inverseOnSurface,
        error = error,
        onError = onError,
        errorContainer = errorContainer,
        onErrorContainer = onErrorContainer,
        outline = outline,
        outlineVariant = outlineVariant,
        scrim = scrim,
        surfaceBright = surfaceBright,
        surfaceDim = surfaceDim,
        surfaceContainer = surfaceContainer,
        surfaceContainerHigh = surfaceContainerHigh,
        surfaceContainerHighest = surfaceContainerHighest,
        surfaceContainerLow = surfaceContainerLow,
        surfaceContainerLowest = surfaceContainerLowest,
        primaryFixed = primaryFixed,
        primaryFixedDim = primaryFixedDim,
        onPrimaryFixed = onPrimaryFixed,
        onPrimaryFixedVariant = onPrimaryFixedVariant,
        secondaryFixed = secondaryFixed,
        secondaryFixedDim = secondaryFixedDim,
        onSecondaryFixed = onSecondaryFixed,
        onSecondaryFixedVariant = onSecondaryFixedVariant,
        tertiaryFixed = tertiaryFixed,
        tertiaryFixedDim = tertiaryFixedDim,
        onTertiaryFixed = onTertiaryFixed,
        onTertiaryFixedVariant = onTertiaryFixedVariant,
    )

/**
 * AMOLED 纯黑深色：仅将页面底层（background / surface / surfaceDim / surfaceContainer 及以下）压成纯黑，
 * 保留 `surfaceContainerHigh` / `Highest` 与 `surfaceBright` 原值以维持卡片和搜索框层次。
 */
internal fun ColorScheme.amoledBackground(amoled: Boolean): ColorScheme =
    if (!amoled) {
        this
    } else {
        copy(
            background = Color.Black,
            surface = Color.Black,
            surfaceDim = Color.Black,
            surfaceContainerLowest = Color.Black,
            surfaceContainerLow = Color.Black,
            surfaceContainer = Color.Black,
        )
    }
