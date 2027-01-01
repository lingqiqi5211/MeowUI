package io.github.lingqiqi5211.meowui.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MeowColorPolicyTest {
    @Test
    fun everyPaletteAndSpecResolvesValidAvailableSettings() {
        for (palette in MeowPaletteStyle.entries) {
            for (spec in listOf(null) + MeowColorSpec.entries) {
                val settings = effectiveColorSettings(palette, spec)
                assertTrue(settings.palette in availablePaletteStyles)
                assertTrue(settings.spec in availableColorSpecs(settings.palette))
                assertEquals(settings, effectiveColorSettings(settings.palette, settings.spec))
            }
        }
    }

    @Test
    fun modernSpecsAndCmfFollowTheSelectedDependencyPath() {
        assertEquals(MeowColorSpec.Spec2021, effectiveColorSettings(MeowPaletteStyle.Fidelity, MeowColorSpec.Spec2026).spec)
        assertEquals(MeowColorSpec.Spec2025, effectiveColorSettings(MeowPaletteStyle.TonalSpot, null).spec)
        for (palette in MeowPaletteStyle.entries.filter { it.supportsSpec2025 }) {
            assertEquals(MeowColorSpec.Spec2025, effectiveColorSettings(palette, MeowColorSpec.Spec2026).spec)
            assertEquals(listOf(MeowColorSpec.Spec2021, MeowColorSpec.Spec2025), availableColorSpecs(palette))
        }
        if (supportsColorSpec2026) {
            assertEquals(
                MeowColorSettings(MeowPaletteStyle.Cmf, MeowColorSpec.Spec2026),
                effectiveColorSettings(MeowPaletteStyle.Cmf, MeowColorSpec.Spec2021),
            )
        } else {
            assertEquals(
                MeowColorSettings(MeowPaletteStyle.TonalSpot, MeowColorSpec.Spec2025),
                effectiveColorSettings(MeowPaletteStyle.Cmf, MeowColorSpec.Spec2026),
            )
            assertFalse(MeowPaletteStyle.Cmf in availablePaletteStyles)
            assertFalse(MeowColorSpec.Spec2026 in availableColorSpecs(MeowPaletteStyle.TonalSpot))
        }
    }
}
