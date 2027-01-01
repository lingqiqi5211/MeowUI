package io.github.lingqiqi5211.meowui.color

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.dynamiccolor.DynamicScheme
import com.materialkolor.hct.Hct
import com.materialkolor.scheme.SchemeCmf
import com.materialkolor.scheme.SchemeContent
import com.materialkolor.scheme.SchemeExpressive
import com.materialkolor.scheme.SchemeFidelity
import com.materialkolor.scheme.SchemeFruitSalad
import com.materialkolor.scheme.SchemeMonochrome
import com.materialkolor.scheme.SchemeNeutral
import com.materialkolor.scheme.SchemeRainbow
import com.materialkolor.scheme.SchemeTonalSpot
import com.materialkolor.scheme.SchemeVibrant
import io.github.lingqiqi5211.meowui.component.MeowColorPicker
import io.github.lingqiqi5211.meowui.platform.MeowBoundedCache
import io.github.lingqiqi5211.meowui.spi.MeowColorExtension
import io.github.lingqiqi5211.meowui.spi.MeowMaterialRoles
import io.github.lingqiqi5211.meowui.spi.MeowTonalPalettes
import io.github.lingqiqi5211.meowui.theme.MeowAppearance
import io.github.lingqiqi5211.meowui.theme.MeowColorSpec
import io.github.lingqiqi5211.meowui.theme.MeowPaletteStyle
import io.github.lingqiqi5211.meowui.theme.effectiveColorSettings

/**
 * 创建 `:meowui-color` 色彩引擎与取色器扩展实例，供 [io.github.lingqiqi5211.meowui.spi.MeowConfig] 注册。
 */
fun MeowColorExtension(): MeowColorExtension = DefaultMeowColorExtension

@Immutable
private object DefaultMeowColorExtension : MeowColorExtension {
    override fun resolveTonalPalettes(
        seedColor: Color,
        isDark: Boolean,
        paletteStyle: MeowPaletteStyle,
        colorSpec: MeowColorSpec?,
    ): MeowTonalPalettes {
        val settings = effectiveColorSettings(paletteStyle, colorSpec)
        val key =
            TonalPalettesCacheKey(
                seedArgb = seedColor.toArgb(),
                isDark = isDark,
                palette = settings.palette,
                spec = settings.spec,
            )
        tonalPalettesCache.get(key)?.let { return it }
        val scheme =
            buildDynamicScheme(
                seedArgb = key.seedArgb,
                isDark = isDark,
                paletteStyle = settings.palette,
                colorSpec = settings.spec,
            )
        return DynamicSchemeTonalPalettes(
            scheme = scheme,
            materialRoles = scheme.toMeowMaterialRoles(),
        ).also { tonalPalettesCache.put(key, it) }
    }

    @Composable
    override fun RenderAppearanceColorPicker(
        appearance: MeowAppearance,
        onAppearanceChange: (MeowAppearance) -> Unit,
        customColorTitle: String,
        confirmText: String,
        cancelText: String,
    ) {
        MeowColorPicker(
            dynamicColor = appearance.dynamicColor,
            seedColor = appearance.seedColor,
            paletteStyle = appearance.paletteStyle,
            colorSpec = appearance.colorSpec,
            customColorTitle = customColorTitle,
            confirmText = confirmText,
            cancelText = cancelText,
            onDynamicColorChange = { enabled ->
                if (appearance.dynamicColor != enabled) {
                    onAppearanceChange(appearance.copy(dynamicColor = enabled))
                }
            },
            onSeedColorChange = { color ->
                onAppearanceChange(
                    appearance.copy(
                        dynamicColor = false,
                        seedColor = color,
                    ),
                )
            },
        )
    }
}

private data class TonalPalettesCacheKey(
    val seedArgb: Int,
    val isDark: Boolean,
    val palette: MeowPaletteStyle,
    val spec: MeowColorSpec,
)

private val tonalPalettesCache = MeowBoundedCache<MeowTonalPalettes>(128)

private class DynamicSchemeTonalPalettes(
    private val scheme: DynamicScheme,
    override val materialRoles: MeowMaterialRoles,
) : MeowTonalPalettes {
    override fun primary(tone: Int): Color = Color(scheme.primaryPalette.tone(tone))

    override fun secondary(tone: Int): Color = Color(scheme.secondaryPalette.tone(tone))

    override fun tertiary(tone: Int): Color = Color(scheme.tertiaryPalette.tone(tone))

    override fun neutral(tone: Int): Color = Color(scheme.neutralPalette.tone(tone))

    override fun neutralVariant(tone: Int): Color = Color(scheme.neutralVariantPalette.tone(tone))

    override fun error(tone: Int): Color = Color(scheme.errorPalette.tone(tone))
}

private fun buildDynamicScheme(
    seedArgb: Int,
    isDark: Boolean,
    paletteStyle: MeowPaletteStyle,
    colorSpec: MeowColorSpec,
): DynamicScheme {
    val internalSpec =
        when (colorSpec) {
            MeowColorSpec.Spec2021 -> ColorSpec.SpecVersion.SPEC_2021
            MeowColorSpec.Spec2025 -> ColorSpec.SpecVersion.SPEC_2025
            MeowColorSpec.Spec2026 -> ColorSpec.SpecVersion.SPEC_2026
        }
    val hctColor = Hct.fromInt(seedArgb)
    return when (paletteStyle) {
        MeowPaletteStyle.TonalSpot ->
            SchemeTonalSpot(
                sourceColorHct = hctColor,
                isDark = isDark,
                contrastLevel = 0.0,
                specVersion = internalSpec,
                platform = DynamicScheme.Platform.PHONE,
            )

        MeowPaletteStyle.Neutral ->
            SchemeNeutral(
                sourceColorHct = hctColor,
                isDark = isDark,
                contrastLevel = 0.0,
                specVersion = internalSpec,
                platform = DynamicScheme.Platform.PHONE,
            )

        MeowPaletteStyle.Vibrant ->
            SchemeVibrant(
                sourceColorHct = hctColor,
                isDark = isDark,
                contrastLevel = 0.0,
                specVersion = internalSpec,
                platform = DynamicScheme.Platform.PHONE,
            )

        MeowPaletteStyle.Expressive ->
            SchemeExpressive(
                sourceColorHct = hctColor,
                isDark = isDark,
                contrastLevel = 0.0,
                specVersion = internalSpec,
                platform = DynamicScheme.Platform.PHONE,
            )

        MeowPaletteStyle.Rainbow ->
            SchemeRainbow(
                sourceColorHct = hctColor,
                isDark = isDark,
                contrastLevel = 0.0,
                specVersion = internalSpec,
                platform = DynamicScheme.Platform.PHONE,
            )

        MeowPaletteStyle.FruitSalad ->
            SchemeFruitSalad(
                sourceColorHct = hctColor,
                isDark = isDark,
                contrastLevel = 0.0,
                specVersion = internalSpec,
                platform = DynamicScheme.Platform.PHONE,
            )

        MeowPaletteStyle.Monochrome ->
            SchemeMonochrome(
                sourceColorHct = hctColor,
                isDark = isDark,
                contrastLevel = 0.0,
                specVersion = internalSpec,
                platform = DynamicScheme.Platform.PHONE,
            )

        MeowPaletteStyle.Fidelity ->
            SchemeFidelity(
                sourceColorHct = hctColor,
                isDark = isDark,
                contrastLevel = 0.0,
                specVersion = internalSpec,
                platform = DynamicScheme.Platform.PHONE,
            )

        MeowPaletteStyle.Content ->
            SchemeContent(
                sourceColorHct = hctColor,
                isDark = isDark,
                contrastLevel = 0.0,
                specVersion = internalSpec,
                platform = DynamicScheme.Platform.PHONE,
            )

        MeowPaletteStyle.Cmf ->
            SchemeCmf(
                sourceColorHct = hctColor,
                isDark = isDark,
                contrastLevel = 0.0,
                specVersion = internalSpec,
                platform = DynamicScheme.Platform.PHONE,
            )
    }
}

private fun DynamicScheme.toMeowMaterialRoles(): MeowMaterialRoles =
    MeowMaterialRoles(
        primary = Color(primary),
        onPrimary = Color(onPrimary),
        primaryContainer = Color(primaryContainer),
        onPrimaryContainer = Color(onPrimaryContainer),
        inversePrimary = Color(inversePrimary),
        secondary = Color(secondary),
        onSecondary = Color(onSecondary),
        secondaryContainer = Color(secondaryContainer),
        onSecondaryContainer = Color(onSecondaryContainer),
        tertiary = Color(tertiary),
        onTertiary = Color(onTertiary),
        tertiaryContainer = Color(tertiaryContainer),
        onTertiaryContainer = Color(onTertiaryContainer),
        background = Color(background),
        onBackground = Color(onBackground),
        surface = Color(surface),
        onSurface = Color(onSurface),
        surfaceVariant = Color(surfaceVariant),
        onSurfaceVariant = Color(onSurfaceVariant),
        surfaceTint = Color(surfaceTint),
        inverseSurface = Color(inverseSurface),
        inverseOnSurface = Color(inverseOnSurface),
        error = Color(error),
        onError = Color(onError),
        errorContainer = Color(errorContainer),
        onErrorContainer = Color(onErrorContainer),
        outline = Color(outline),
        outlineVariant = Color(outlineVariant),
        scrim = Color(scrim),
        surfaceBright = Color(surfaceBright),
        surfaceDim = Color(surfaceDim),
        surfaceContainer = Color(surfaceContainer),
        surfaceContainerHigh = Color(surfaceContainerHigh),
        surfaceContainerHighest = Color(surfaceContainerHighest),
        surfaceContainerLow = Color(surfaceContainerLow),
        surfaceContainerLowest = Color(surfaceContainerLowest),
        primaryFixed = Color(primaryFixed),
        primaryFixedDim = Color(primaryFixedDim),
        onPrimaryFixed = Color(onPrimaryFixed),
        onPrimaryFixedVariant = Color(onPrimaryFixedVariant),
        secondaryFixed = Color(secondaryFixed),
        secondaryFixedDim = Color(secondaryFixedDim),
        onSecondaryFixed = Color(onSecondaryFixed),
        onSecondaryFixedVariant = Color(onSecondaryFixedVariant),
        tertiaryFixed = Color(tertiaryFixed),
        tertiaryFixedDim = Color(tertiaryFixedDim),
        onTertiaryFixed = Color(onTertiaryFixed),
        onTertiaryFixedVariant = Color(onTertiaryFixedVariant),
    )
