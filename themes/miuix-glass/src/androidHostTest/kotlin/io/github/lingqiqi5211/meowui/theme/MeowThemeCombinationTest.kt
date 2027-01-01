package io.github.lingqiqi5211.meowui.theme

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.lingqiqi5211.meowui.component.MeowAppearanceContent
import io.github.lingqiqi5211.meowui.component.MeowAppearanceLabels
import io.github.lingqiqi5211.meowui.component.MeowAppearanceOptions
import io.github.lingqiqi5211.meowui.core.MeowUiStyle
import io.github.lingqiqi5211.meowui.spi.MeowConfig
import io.github.lingqiqi5211.meowui.spi.MeowMiuixSuite
import io.github.lingqiqi5211.meowui.theme.material.MaterialExpressiveSuite
import io.github.lingqiqi5211.meowui.theme.miuix.MiuixSuite
import io.github.lingqiqi5211.meowui.theme.miuix.currentMiuixActiveGlass
import io.github.lingqiqi5211.meowui.theme.miuix.glass.GlassSuite
import io.github.lingqiqi5211.meowui.theme.miuix.glass.MiuixGlassSuite
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** 三种主题组合各自的可选范围；所有组合都不显式传入 `blur`。 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [33], qualifiers = "w411dp-h2000dp")
@GraphicsMode(GraphicsMode.Mode.LEGACY)
class MeowThemeCombinationTest {
    @get:Rule val compose = createComposeRule()

    private val labels = MeowAppearanceLabels()
    private var appearance by mutableStateOf(MeowAppearance(style = MeowUiStyle.Miuix, dynamicColor = false))
    private var glassActive = false

    @Test
    fun miuixNeverUsesGlassEvenIfTheStoredSwitchIsOn() {
        val config = show(MiuixSuite())

        assertNull(config.blur)
        assertEquals(listOf("Material 3 Expressive", "Miuix"), config.suites.map { it.displayName })
        assertGlass(active = false, switchShown = false)
        compose.runOnIdle { appearance = appearance.copy(miuixGlassEnabled = true) }
        assertGlass(active = false, switchShown = false)
    }

    @Test
    fun alwaysOnGlassNeedsNoSwitchAndFollowsBlur() {
        val config = show(GlassSuite())

        assertNotNull(config.blur)
        assertEquals(listOf("Material 3 Expressive", "Miuix Glass"), config.suites.map { it.displayName })
        assertGlass(active = true, switchShown = false)
        compose.runOnIdle { appearance = appearance.copy(blurEnabled = false) }
        assertGlass(active = false, switchShown = false)
    }

    @Test
    fun switchableGlassFollowsTheStoredSwitch() {
        val config = show(MiuixGlassSuite())

        assertNotNull(config.blur)
        assertEquals(listOf("Material 3 Expressive", "Miuix"), config.suites.map { it.displayName })
        assertGlass(active = false, switchShown = true)
        compose.runOnIdle { appearance = appearance.copy(miuixGlassEnabled = true) }
        assertGlass(active = true, switchShown = true)
    }

    private fun show(miuix: MeowMiuixSuite): MeowConfig {
        val config = MeowConfig(material = MaterialExpressiveSuite(), miuix = miuix)
        compose.setContent {
            MeowTheme(appearance = appearance, config = config) {
                glassActive = currentMiuixActiveGlass() != null
                Column {
                    MeowAppearanceContent(
                        appearance = appearance,
                        onAppearanceChange = { appearance = it },
                        labels = labels,
                        options = MeowAppearanceOptions(preview = false),
                    )
                }
            }
        }
        return config
    }

    private fun assertGlass(
        active: Boolean,
        switchShown: Boolean,
    ) {
        compose.waitForIdle()
        assertEquals(active, glassActive)
        val switches = compose.onAllNodesWithText(labels.miuixGlassSummary).fetchSemanticsNodes().size
        assertEquals(if (switchShown) 1 else 0, switches)
    }
}
