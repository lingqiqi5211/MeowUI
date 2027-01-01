package io.github.lingqiqi5211.meowui.core

import io.github.lingqiqi5211.meowui.core.preference.PreferenceKey
import kotlin.test.Test
import kotlin.test.assertEquals

class MeowSuiteOptionTest {
    @Test
    fun suiteValuesReturnDefaultAndUpdateImmutably() {
        val contrast =
            MeowSuiteOption(
                key = PreferenceKey("material_contrast", "Standard"),
                style = MeowUiStyle.MaterialExpressive,
            )
        val bounce =
            MeowSuiteOption(
                key = PreferenceKey("miuix_bounce", true),
                style = MeowUiStyle.Miuix,
            )

        val initial = MeowSuiteValues.Empty
        assertEquals("Standard", initial[contrast])
        assertEquals(true, initial[bounce])

        val updated = initial.with(contrast, "High").with(bounce, false)
        assertEquals("Standard", initial[contrast])
        assertEquals("High", updated[contrast])
        assertEquals(false, updated[bounce])

        val restored = updated.with(contrast, "Standard").with(bounce, true)
        assertEquals(MeowSuiteValues.Empty, restored)
    }
}
