package io.github.lingqiqi5211.meowui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.lingqiqi5211.meowui.color.MeowColorExtension
import io.github.lingqiqi5211.meowui.component.MeowAppearanceLabels
import io.github.lingqiqi5211.meowui.component.MeowAppearanceOptions
import io.github.lingqiqi5211.meowui.component.MeowAppearancePage
import io.github.lingqiqi5211.meowui.component.MeowColorPalette
import io.github.lingqiqi5211.meowui.component.MeowColorPaletteMode
import io.github.lingqiqi5211.meowui.core.MeowUiStyle
import io.github.lingqiqi5211.meowui.spi.MeowConfig
import io.github.lingqiqi5211.meowui.spi.MeowMiuixSuite
import io.github.lingqiqi5211.meowui.theme.material.MaterialExpressiveSuite
import io.github.lingqiqi5211.meowui.theme.miuix.MiuixSuite
import io.github.lingqiqi5211.meowui.theme.miuix.glass.GlassSuite
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** 外观页在三种界面下的共同行为：深浅切换、预设色与自定义颜色的提交时机一致。 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [33], qualifiers = "w411dp-h2000dp")
@GraphicsMode(GraphicsMode.Mode.LEGACY)
class MeowAppearancePageTest {
    @get:Rule val compose = createComposeRule()

    private val labels = MeowAppearanceLabels()
    private var appearance by mutableStateOf(MeowAppearance())

    @Test
    fun materialPageCommitsSelections() = verifyPage(MeowUiStyle.MaterialExpressive, MiuixSuite())

    @Test
    fun miuixPageCommitsSelections() = verifyPage(MeowUiStyle.Miuix, MiuixSuite())

    @Test
    fun glassPageCommitsSelections() = verifyPage(MeowUiStyle.Miuix, GlassSuite())

    @Test
    fun glassModeHidesBlurAndFloatingBarSwitches() {
        show(MeowUiStyle.Miuix, GlassSuite())
        assertEquals(0, compose.onAllNodesWithText(labels.blur).fetchSemanticsNodes().size)
        assertEquals(0, compose.onAllNodesWithText(labels.floatingNavigationBar).fetchSemanticsNodes().size)
    }

    @Test
    fun turningMonetOffHidesColorChoices() {
        show(MeowUiStyle.Miuix, MiuixSuite())
        compose.onNodeWithText(labels.customColor).assertIsDisplayed()

        compose.onNodeWithText(labels.miuixMonet).performClick()
        compose.waitForIdle()

        assertFalse(appearance.miuixMonetEnabled)
        assertEquals(0, compose.onAllNodesWithText(labels.customColor).fetchSemanticsNodes().size)
    }

    @Test
    fun hidingPreviewShowsThemeModeHeader() {
        show(
            style = MeowUiStyle.MaterialExpressive,
            miuix = MiuixSuite(),
            options = MeowAppearanceOptions(preview = false),
        )
        compose.onNodeWithText(labels.themeMode).assertIsDisplayed()
    }

    @Test
    fun gridPaletteUpdatesColorAlphaAndSyncsExternalReset() {
        var picked by mutableStateOf(Color(0xFF7B4DFF))
        val config = MeowConfig(material = MaterialExpressiveSuite(), miuix = MiuixSuite(), color = MeowColorExtension())
        compose.setContent {
            MeowTheme(appearance = appearance, config = config) {
                MeowColorPalette(
                    color = picked,
                    onColorChanged = { picked = it },
                    modifier = Modifier.testTag("gridPalette"),
                    mode = MeowColorPaletteMode.Grid,
                    showAlpha = true,
                )
            }
        }
        compose.onNodeWithText("#7B4DFF").assertIsDisplayed()

        // 点击网格左上角区域更换颜色，再点击底部透明度滑条左半区降低透明度。
        compose.onNodeWithTag("gridPalette").performTouchInput {
            click(Offset(width * 0.15f, height * 0.45f))
        }
        val afterGrid = compose.runOnIdle { picked }
        assertNotEquals(Color(0xFF7B4DFF), afterGrid)

        compose.onNodeWithTag("gridPalette").performTouchInput {
            click(Offset(width * 0.3f, height - 10f))
        }
        val afterAlpha = compose.runOnIdle { picked }
        assertTrue(afterAlpha.alpha < 0.9f)

        // 外部重置颜色（例如弹窗重新打开传入新初始值）时，预览条必须立即同步。
        compose.runOnIdle { picked = Color(0xFF3AA0A0) }
        compose.onNodeWithText("#3AA0A0").assertIsDisplayed()
    }

    private fun verifyPage(
        style: MeowUiStyle,
        miuix: MeowMiuixSuite,
    ) {
        show(style, miuix)

        compose.onNodeWithText(labels.darkMode).performClick()
        compose.runOnIdle { assertEquals(MeowThemeMode.Dark, appearance.themeMode) }

        compose.onNode(hasContentDescription("Theme color #B94073")).performClick()
        compose.runOnIdle { assertEquals(Color(0xFFB94073), appearance.seedColor) }

        // 弹窗内未改动颜色时，取消与确认都不应改变种子色。
        compose.onNodeWithText(labels.customColor).performClick()
        compose.onNodeWithText(labels.dialogCancel).performClick()
        compose.runOnIdle { assertEquals(Color(0xFFB94073), appearance.seedColor) }
        compose.waitForIdle()
        compose.onNodeWithText(labels.customColor).performClick()
        compose.onNodeWithText(labels.dialogConfirm).performClick()
        compose.runOnIdle {
            assertEquals(Color(0xFFB94073), appearance.seedColor)
            assertEquals(1f, appearance.seedColor.alpha)
        }
    }

    private fun show(
        style: MeowUiStyle,
        miuix: MeowMiuixSuite,
        options: MeowAppearanceOptions = MeowAppearanceOptions.All,
    ) {
        appearance =
            MeowAppearance(
                style = style,
                themeMode = MeowThemeMode.Light,
                dynamicColor = false,
                seedColor = Color(0xFF7B4DFF),
            )
        val config = MeowConfig(material = MaterialExpressiveSuite(), miuix = miuix, color = MeowColorExtension())
        compose.setContent {
            MeowTheme(appearance = appearance, config = config) {
                MeowAppearancePage(
                    appearance = appearance,
                    onAppearanceChange = { appearance = it },
                    labels = labels,
                    options = options,
                )
            }
        }
        compose.waitForIdle()
    }
}
