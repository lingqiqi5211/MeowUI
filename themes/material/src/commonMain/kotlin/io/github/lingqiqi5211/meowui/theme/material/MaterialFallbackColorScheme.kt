package io.github.lingqiqi5211.meowui.theme.material

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import io.github.lingqiqi5211.meowui.platform.MeowBoundedCache
import io.github.lingqiqi5211.meowui.spi.MeowTonalPalettes
import kotlin.math.abs

private data class FallbackSchemeCacheKey(
    val seedValue: ULong,
    val isDark: Boolean,
)

private val FallbackColorSchemeCache = MeowBoundedCache<ColorScheme>(maxSize = 64)

internal fun MeowTonalPalettes.toMaterial3ColorScheme(isDark: Boolean): ColorScheme =
    if (isDark) {
        ColorScheme(
            primary = primary(80),
            onPrimary = primary(20),
            primaryContainer = primary(30),
            onPrimaryContainer = primary(90),
            inversePrimary = primary(40),
            secondary = secondary(80),
            onSecondary = secondary(20),
            secondaryContainer = secondary(30),
            onSecondaryContainer = secondary(90),
            tertiary = tertiary(80),
            onTertiary = tertiary(20),
            tertiaryContainer = tertiary(30),
            onTertiaryContainer = tertiary(90),
            background = neutral(6),
            onBackground = neutral(90),
            surface = neutral(6),
            onSurface = neutral(90),
            surfaceVariant = neutralVariant(30),
            onSurfaceVariant = neutralVariant(80),
            surfaceTint = primary(80),
            inverseSurface = neutral(90),
            inverseOnSurface = neutral(20),
            error = error(80),
            onError = error(20),
            errorContainer = error(30),
            onErrorContainer = error(90),
            outline = neutralVariant(60),
            outlineVariant = neutralVariant(30),
            scrim = neutral(0),
            surfaceBright = neutral(24),
            surfaceDim = neutral(6),
            surfaceContainer = neutral(12),
            surfaceContainerHigh = neutral(17),
            surfaceContainerHighest = neutral(22),
            surfaceContainerLow = neutral(10),
            surfaceContainerLowest = neutral(4),
            primaryFixed = primary(90),
            primaryFixedDim = primary(80),
            onPrimaryFixed = primary(10),
            onPrimaryFixedVariant = primary(30),
            secondaryFixed = secondary(90),
            secondaryFixedDim = secondary(80),
            onSecondaryFixed = secondary(10),
            onSecondaryFixedVariant = secondary(30),
            tertiaryFixed = tertiary(90),
            tertiaryFixedDim = tertiary(80),
            onTertiaryFixed = tertiary(10),
            onTertiaryFixedVariant = tertiary(30),
        )
    } else {
        ColorScheme(
            primary = primary(40),
            onPrimary = primary(100),
            primaryContainer = primary(90),
            onPrimaryContainer = primary(10),
            inversePrimary = primary(80),
            secondary = secondary(40),
            onSecondary = secondary(100),
            secondaryContainer = secondary(90),
            onSecondaryContainer = secondary(10),
            tertiary = tertiary(40),
            onTertiary = tertiary(100),
            tertiaryContainer = tertiary(90),
            onTertiaryContainer = tertiary(10),
            background = neutral(98),
            onBackground = neutral(10),
            surface = neutral(98),
            onSurface = neutral(10),
            surfaceVariant = neutralVariant(90),
            onSurfaceVariant = neutralVariant(30),
            surfaceTint = primary(40),
            inverseSurface = neutral(20),
            inverseOnSurface = neutral(95),
            error = error(40),
            onError = error(100),
            errorContainer = error(90),
            onErrorContainer = error(10),
            outline = neutralVariant(50),
            outlineVariant = neutralVariant(80),
            scrim = neutral(0),
            surfaceBright = neutral(98),
            surfaceDim = neutral(87),
            surfaceContainer = neutral(94),
            surfaceContainerHigh = neutral(92),
            surfaceContainerHighest = neutral(90),
            surfaceContainerLow = neutral(96),
            surfaceContainerLowest = neutral(100),
            primaryFixed = primary(90),
            primaryFixedDim = primary(80),
            onPrimaryFixed = primary(10),
            onPrimaryFixedVariant = primary(30),
            secondaryFixed = secondary(90),
            secondaryFixedDim = secondary(80),
            onSecondaryFixed = secondary(10),
            onSecondaryFixedVariant = secondary(30),
            tertiaryFixed = tertiary(90),
            tertiaryFixedDim = tertiary(80),
            onTertiaryFixed = tertiary(10),
            onTertiaryFixedVariant = tertiary(30),
        )
    }

/**
 * 未引入 `:meowui-color` 时的纯净 MD3 配色回退：基于 [seedColor] 的色相与饱和度派生全套 48 个角色，
 * 保持 `surfaceContainer`（页面底）与 `surfaceBright`（分组列表/卡片）之间的明度层级对比。
 */
internal fun fallbackMaterial3ColorScheme(
    seedColor: Color,
    isDark: Boolean,
): ColorScheme {
    val cacheKey = FallbackSchemeCacheKey(seedColor.value, isDark)
    FallbackColorSchemeCache.get(cacheKey)?.let { return it }

    val base = if (isDark) darkColorScheme() else lightColorScheme()
    val (hue, sat, _) = seedColor.toHsl()
    val primarySat = if (sat < 0.04f) 0f else sat.coerceIn(0.32f, 0.82f)
    val secondarySat = (primarySat * 0.36f).coerceAtMost(0.32f)
    val tertiaryHue = (hue + 60f) % 360f
    val tertiarySat = if (primarySat == 0f) 0f else (primarySat * 0.55f).coerceIn(0.24f, 0.56f)
    val neutralSat = (primarySat * 0.08f).coerceAtMost(0.08f)
    val neutralVariantSat = (primarySat * 0.16f).coerceAtMost(0.14f)

    fun p(lightness: Float): Color = hslColor(hue, primarySat, lightness)
    fun s(lightness: Float): Color = hslColor(hue, secondarySat, lightness)
    fun t(lightness: Float): Color = hslColor(tertiaryHue, tertiarySat, lightness)
    fun n(lightness: Float): Color = hslColor(hue, neutralSat, lightness)
    fun nv(lightness: Float): Color = hslColor(hue, neutralVariantSat, lightness)

    val generated =
        if (isDark) {
            base.copy(
                primary = p(0.78f),
                onPrimary = p(0.18f),
                primaryContainer = p(0.28f),
                onPrimaryContainer = p(0.90f),
                inversePrimary = p(0.42f),
                secondary = s(0.78f),
                onSecondary = s(0.20f),
                secondaryContainer = s(0.28f),
                onSecondaryContainer = s(0.90f),
                tertiary = t(0.78f),
                onTertiary = t(0.20f),
                tertiaryContainer = t(0.28f),
                onTertiaryContainer = t(0.90f),
                background = n(0.07f),
                onBackground = n(0.90f),
                surface = n(0.07f),
                onSurface = n(0.90f),
                surfaceVariant = nv(0.28f),
                onSurfaceVariant = nv(0.80f),
                surfaceTint = p(0.78f),
                inverseSurface = n(0.90f),
                inverseOnSurface = n(0.18f),
                outline = nv(0.58f),
                outlineVariant = nv(0.28f),
                scrim = Color.Black,
                surfaceBright = n(0.22f),
                surfaceDim = n(0.07f),
                surfaceContainerLowest = n(0.04f),
                surfaceContainerLow = n(0.10f),
                surfaceContainer = n(0.12f),
                surfaceContainerHigh = n(0.16f),
                surfaceContainerHighest = n(0.20f),
                primaryFixed = p(0.90f),
                primaryFixedDim = p(0.78f),
                onPrimaryFixed = p(0.12f),
                onPrimaryFixedVariant = p(0.28f),
                secondaryFixed = s(0.90f),
                secondaryFixedDim = s(0.78f),
                onSecondaryFixed = s(0.12f),
                onSecondaryFixedVariant = s(0.28f),
                tertiaryFixed = t(0.90f),
                tertiaryFixedDim = t(0.78f),
                onTertiaryFixed = t(0.12f),
                onTertiaryFixedVariant = t(0.28f),
            )
        } else {
            base.copy(
                primary = p(0.40f),
                onPrimary = Color.White,
                primaryContainer = p(0.90f),
                onPrimaryContainer = p(0.14f),
                inversePrimary = p(0.78f),
                secondary = s(0.40f),
                onSecondary = Color.White,
                secondaryContainer = s(0.90f),
                onSecondaryContainer = s(0.16f),
                tertiary = t(0.40f),
                onTertiary = Color.White,
                tertiaryContainer = t(0.90f),
                onTertiaryContainer = t(0.16f),
                background = n(0.98f),
                onBackground = n(0.11f),
                surface = n(0.98f),
                onSurface = n(0.11f),
                surfaceVariant = nv(0.90f),
                onSurfaceVariant = nv(0.30f),
                surfaceTint = p(0.40f),
                inverseSurface = n(0.20f),
                inverseOnSurface = n(0.95f),
                outline = nv(0.50f),
                outlineVariant = nv(0.80f),
                scrim = Color.Black,
                surfaceBright = n(0.99f),
                surfaceDim = n(0.87f),
                surfaceContainerLowest = Color.White,
                surfaceContainerLow = n(0.96f),
                surfaceContainer = n(0.94f),
                surfaceContainerHigh = n(0.92f),
                surfaceContainerHighest = n(0.90f),
                primaryFixed = p(0.90f),
                primaryFixedDim = p(0.78f),
                onPrimaryFixed = p(0.12f),
                onPrimaryFixedVariant = p(0.28f),
                secondaryFixed = s(0.90f),
                secondaryFixedDim = s(0.78f),
                onSecondaryFixed = s(0.12f),
                onSecondaryFixedVariant = s(0.28f),
                tertiaryFixed = t(0.90f),
                tertiaryFixedDim = t(0.78f),
                onTertiaryFixed = t(0.12f),
                onTertiaryFixedVariant = t(0.28f),
            )
        }

    FallbackColorSchemeCache.put(cacheKey, generated)
    return generated
}

private fun Color.toHsl(): Triple<Float, Float, Float> {
    val r = red.coerceIn(0f, 1f)
    val g = green.coerceIn(0f, 1f)
    val b = blue.coerceIn(0f, 1f)
    val max = maxOf(r, g, b)
    val min = minOf(r, g, b)
    val delta = max - min
    val l = (max + min) / 2f
    if (delta < 1e-5f) return Triple(0f, 0f, l)
    val s = delta / (1f - abs(2f * l - 1f)).coerceAtLeast(1e-5f)
    val rawHue =
        when (max) {
            r -> 60f * (((g - b) / delta) % 6f)
            g -> 60f * (((b - r) / delta) + 2f)
            else -> 60f * (((r - g) / delta) + 4f)
        }
    val h = (rawHue + 360f) % 360f
    return Triple(h, s.coerceIn(0f, 1f), l.coerceIn(0f, 1f))
}

private fun hslColor(
    hue: Float,
    saturation: Float,
    lightness: Float,
): Color {
    val h = ((hue % 360f) + 360f) % 360f
    val s = saturation.coerceIn(0f, 1f)
    val l = lightness.coerceIn(0f, 1f)
    val c = (1f - abs(2f * l - 1f)) * s
    val x = c * (1f - abs((h / 60f) % 2f - 1f))
    val m = l - c / 2f
    val (r1, g1, b1) =
        when {
            h < 60f -> Triple(c, x, 0f)
            h < 120f -> Triple(x, c, 0f)
            h < 180f -> Triple(0f, c, x)
            h < 240f -> Triple(0f, x, c)
            h < 300f -> Triple(x, 0f, c)
            else -> Triple(c, 0f, x)
        }
    return Color(
        red = (r1 + m).coerceIn(0f, 1f),
        green = (g1 + m).coerceIn(0f, 1f),
        blue = (b1 + m).coerceIn(0f, 1f),
        alpha = 1f,
    )
}
