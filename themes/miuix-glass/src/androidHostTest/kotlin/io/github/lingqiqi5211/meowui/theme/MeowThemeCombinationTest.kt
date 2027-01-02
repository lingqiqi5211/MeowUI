package io.github.lingqiqi5211.meowui.theme

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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
        assertEquals(
            listOf("Material 3 Expressive", "Miuix"),
            styleLabels(config),
        )
        assertGlass(active = false)
        compose.runOnIdle { appearance = appearance.copy(miuixGlassEnabled = true) }
        assertGlass(active = false)
    }

    @Test
    fun alwaysOnGlassStaysActiveAndHidesConflictingSwitches() {
        val config = show(GlassSuite())

        assertNotNull(config.blur)
        assertEquals(
            listOf("Material 3 Expressive", "Miuix Glass"),
            styleLabels(config),
        )
        assertGlass(active = true)
        assertEquals(0, compose.onAllNodesWithText(labels.blur).fetchSemanticsNodes().size)
        assertEquals(0, compose.onAllNodesWithText(labels.floatingNavigationBar).fetchSemanticsNodes().size)
        // 即使持久化历史里 blurEnabled 为 false，固定 Glass 组合在支持模糊的设备上仍保持激活。
        compose.runOnIdle { appearance = appearance.copy(blurEnabled = false) }
        assertGlass(active = true)
    }

    @Test
    fun switchableGlassMergesIntoInterfaceStyleWithoutStandaloneSwitch() {
        val config = show(MiuixGlassSuite())

        assertNotNull(config.blur)
        assertEquals(
            listOf("Material 3 Expressive", "Miuix", "Miuix Glass"),
            styleLabels(config),
        )
        assertGlass(active = false)

        // 即使持久化历史里 blurEnabled 为 false，切到 Miuix Glass 时仍借由 requiresBlur 立刻生效，
        // 且不覆写用户的 blurEnabled 选择，切回经典 Miuix 后保持原状。
        compose.runOnIdle { appearance = appearance.copy(blurEnabled = false) }
        compose.waitForIdle()
        val choices =
            config.suites.flatMap { it.styleChoices(appearance, labels, MeowAppearanceOptions(preview = false)) }
        val glassChoice = choices.first { it.label == labels.miuixGlass }
        val miuixChoice = choices.first { it.label == "Miuix" }

        compose.runOnIdle { appearance = glassChoice.onSelect(appearance) }
        compose.waitForIdle()
        assertTrue(appearance.miuixGlassEnabled)
        assertFalse(appearance.blurEnabled)
        assertGlass(active = true)
        compose.onNodeWithText(labels.miuixGlass).assertExists()

        compose.runOnIdle { appearance = miuixChoice.onSelect(appearance) }
        compose.waitForIdle()
        assertFalse(appearance.miuixGlassEnabled)
        assertFalse(appearance.blurEnabled)
        assertGlass(active = false)
    }

    private fun styleLabels(config: MeowConfig): List<String> =
        config.suites.flatMap {
            it.styleChoices(appearance, labels, MeowAppearanceOptions(preview = false))
        }.map { it.label }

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

    private fun assertGlass(active: Boolean) {
        compose.waitForIdle()
        assertEquals(active, glassActive)
        // 三种组合均不再展示独立的 Miuix Glass 开关。
        assertEquals(0, compose.onAllNodesWithText(labels.miuixGlassSummary).fetchSemanticsNodes().size)
    }
}
