package io.github.lingqiqi5211.meowui.color

import androidx.compose.ui.graphics.Color
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.lingqiqi5211.meowui.spi.MeowMaterialRoles
import io.github.lingqiqi5211.meowui.theme.MeowColorSettings
import io.github.lingqiqi5211.meowui.theme.MeowColorSpec
import io.github.lingqiqi5211.meowui.theme.MeowPaletteStyle
import io.github.lingqiqi5211.meowui.theme.availableColorSpecs
import io.github.lingqiqi5211.meowui.theme.availablePaletteStyles
import io.github.lingqiqi5211.meowui.theme.effectiveColorSettings
import io.github.lingqiqi5211.meowui.theme.supportsColorSpec2026
import io.github.lingqiqi5211.meowui.theme.supportsSpec2025
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [33])
class MeowColorPolicySchemeTest {
    @Test
    fun everyPaletteAndSpecGeneratesOpaqueNormalizedPalettesAndMaterialRoles() {
        val extension = MeowColorExtension()
        val seed = Color(0xFF6750A4)
        assertEquals(10, MeowPaletteStyle.entries.size)

        for (palette in MeowPaletteStyle.entries) {
            for (spec in listOf(null) + MeowColorSpec.entries) {
                val settings = effectiveColorSettings(palette, spec)
                assertTrue(settings.palette in availablePaletteStyles)
                assertTrue(settings.spec in availableColorSpecs(settings.palette))

                for (dark in listOf(false, true)) {
                    val palettes = extension.resolveTonalPalettes(seed, dark, palette, spec)
                    val roles = palettes.materialRoles
                    assertNotNull(roles)
                    roles!!

                    for (color in roles.allColors()) {
                        assertEquals(1f, color.alpha)
                    }
                    assertFalse(roles.primary == roles.onPrimary)
                    assertFalse(roles.secondary == roles.onSecondary)
                    assertFalse(roles.error == roles.onError)

                    for (tone in listOf(0, 15, 40, 80, 94, 100)) {
                        assertEquals(1f, palettes.primary(tone).alpha)
                        assertEquals(1f, palettes.secondary(tone).alpha)
                        assertEquals(1f, palettes.tertiary(tone).alpha)
                        assertEquals(1f, palettes.neutral(tone).alpha)
                        assertEquals(1f, palettes.neutralVariant(tone).alpha)
                        assertEquals(1f, palettes.error(tone).alpha)
                    }
                    assertFalse(palettes.primary(0) == palettes.primary(100))

                    // 同一归一化有效设置必须返回完全一致的 48 项 materialRoles 与 6 组色阶。
                    val normalized =
                        extension.resolveTonalPalettes(
                            seedColor = seed,
                            isDark = dark,
                            paletteStyle = settings.palette,
                            colorSpec = settings.spec,
                        )
                    assertEquals(roles, normalized.materialRoles)
                    assertEquals(palettes.primary(42), normalized.primary(42))
                    assertEquals(palettes.secondary(60), normalized.secondary(60))
                    assertEquals(palettes.tertiary(29), normalized.tertiary(29))
                    assertEquals(palettes.neutral(94), normalized.neutral(94))
                    assertEquals(palettes.neutralVariant(50), normalized.neutralVariant(50))
                    assertEquals(palettes.error(40), normalized.error(40))
                }
            }
        }
    }

    @Test
    fun modernSpecsAndCmfFollowEffectiveColorPolicy() {
        val extension = MeowColorExtension()
        val seed = Color(0xFF006D39)

        assertEquals(
            MeowColorSpec.Spec2021,
            effectiveColorSettings(MeowPaletteStyle.Fidelity, MeowColorSpec.Spec2026).spec,
        )
        assertEquals(
            MeowColorSpec.Spec2025,
            effectiveColorSettings(MeowPaletteStyle.TonalSpot, null).spec,
        )
        for (palette in MeowPaletteStyle.entries.filter { it.supportsSpec2025 }) {
            assertEquals(MeowColorSpec.Spec2025, effectiveColorSettings(palette, MeowColorSpec.Spec2026).spec)
            assertEquals(listOf(MeowColorSpec.Spec2021, MeowColorSpec.Spec2025), availableColorSpecs(palette))

            val spec2025 = extension.resolveTonalPalettes(seed, false, palette, MeowColorSpec.Spec2025)
            val downgradedFrom2026 = extension.resolveTonalPalettes(seed, false, palette, MeowColorSpec.Spec2026)
            assertEquals(spec2025.materialRoles, downgradedFrom2026.materialRoles)
        }

        if (supportsColorSpec2026) {
            assertEquals(
                MeowColorSettings(MeowPaletteStyle.Cmf, MeowColorSpec.Spec2026),
                effectiveColorSettings(MeowPaletteStyle.Cmf, MeowColorSpec.Spec2021),
            )
            val cmfFrom2021 = extension.resolveTonalPalettes(seed, true, MeowPaletteStyle.Cmf, MeowColorSpec.Spec2021)
            val cmfFrom2026 = extension.resolveTonalPalettes(seed, true, MeowPaletteStyle.Cmf, MeowColorSpec.Spec2026)
            assertEquals(cmfFrom2026.materialRoles, cmfFrom2021.materialRoles)
        } else {
            assertEquals(
                MeowColorSettings(MeowPaletteStyle.TonalSpot, MeowColorSpec.Spec2025),
                effectiveColorSettings(MeowPaletteStyle.Cmf, MeowColorSpec.Spec2026),
            )
            assertFalse(MeowPaletteStyle.Cmf in availablePaletteStyles)
            assertFalse(MeowColorSpec.Spec2026 in availableColorSpecs(MeowPaletteStyle.TonalSpot))
        }
    }

    private fun MeowMaterialRoles.allColors(): List<Color> =
        listOf(
            primary,
            onPrimary,
            primaryContainer,
            onPrimaryContainer,
            inversePrimary,
            secondary,
            onSecondary,
            secondaryContainer,
            onSecondaryContainer,
            tertiary,
            onTertiary,
            tertiaryContainer,
            onTertiaryContainer,
            background,
            onBackground,
            surface,
            onSurface,
            surfaceVariant,
            onSurfaceVariant,
            surfaceTint,
            inverseSurface,
            inverseOnSurface,
            error,
            onError,
            errorContainer,
            onErrorContainer,
            outline,
            outlineVariant,
            scrim,
            surfaceBright,
            surfaceDim,
            surfaceContainer,
            surfaceContainerHigh,
            surfaceContainerHighest,
            surfaceContainerLow,
            surfaceContainerLowest,
            primaryFixed,
            primaryFixedDim,
            onPrimaryFixed,
            onPrimaryFixedVariant,
            secondaryFixed,
            secondaryFixedDim,
            onSecondaryFixed,
            onSecondaryFixedVariant,
            tertiaryFixed,
            tertiaryFixedDim,
            onTertiaryFixed,
            onTertiaryFixedVariant,
        )
}
