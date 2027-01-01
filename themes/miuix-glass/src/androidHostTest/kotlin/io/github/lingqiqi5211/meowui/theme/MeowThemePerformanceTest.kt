package io.github.lingqiqi5211.meowui.theme

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.lingqiqi5211.meowui.component.MeowAppearanceContent
import io.github.lingqiqi5211.meowui.component.MeowAppearanceOptions
import io.github.lingqiqi5211.meowui.component.MeowAppearancePage
import io.github.lingqiqi5211.meowui.component.MeowNavHost
import io.github.lingqiqi5211.meowui.component.MeowScaffold
import io.github.lingqiqi5211.meowui.component.TestFullMeowConfig
import io.github.lingqiqi5211.meowui.core.MeowUiStyle
import io.github.lingqiqi5211.meowui.spi.LocalMeowBackdropHandle
import io.github.lingqiqi5211.meowui.spi.LocalMeowOverlayBackdropHandle
import io.github.lingqiqi5211.meowui.theme.miuix.currentMiuixActiveGlass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@Composable
private fun activeGlassBackdropPresent(): Boolean =
    currentMiuixActiveGlass() != null && LocalMeowBackdropHandle.current != null

@Composable
private fun activeGlassOverlayBackdropPresent(): Boolean =
    currentMiuixActiveGlass() != null && LocalMeowOverlayBackdropHandle.current != null

@RunWith(AndroidJUnit4::class)
@Config(sdk = [33])
@GraphicsMode(GraphicsMode.Mode.LEGACY)
class MeowThemePerformanceTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun modernColorsRenderInBothStylesAndKeepContentAlive() {
        var appearance by mutableStateOf(MeowAppearance(dynamicColor = false))
        var primary = Color.Unspecified
        var mounts = 0
        compose.setContent {
            MeowTheme(config = TestFullMeowConfig, appearance = appearance) {
                DisposableEffect(Unit) {
                    mounts++
                    onDispose { mounts-- }
                }
                val color = MeowTheme.colors.primary
                SideEffect { primary = color }
            }
        }
        for (style in MeowUiStyle.entries) {
            for (mode in listOf(MeowThemeMode.Light, MeowThemeMode.Dark)) {
                for (palette in listOf(MeowPaletteStyle.TonalSpot, MeowPaletteStyle.Cmf)) {
                    compose.runOnIdle {
                        appearance =
                            appearance.copy(style = style, themeMode = mode, paletteStyle = palette, colorSpec = MeowColorSpec.Spec2026)
                    }
                    compose.waitForIdle()
                    compose.runOnIdle {
                        val expected =
                            TestFullMeowConfig
                                .resolveSuite(style)
                                .previewSwatchColors(
                                    seedColor = appearance.seedColor,
                                    isDark = mode == MeowThemeMode.Dark,
                                    paletteStyle = palette,
                                    colorSpec = MeowColorSpec.Spec2026,
                                    colorExtension = TestFullMeowConfig.color,
                                ).primary
                        assertEquals(expected, primary)
                        assertEquals(1, mounts)
                    }
                }
            }
        }
    }

    @Test
    fun appearancePageUpdatesMaterialColorsInsideNavigation() {
        var appearance by mutableStateOf(
            MeowAppearance(style = MeowUiStyle.MaterialExpressive, themeMode = MeowThemeMode.Light, dynamicColor = false),
        )
        var pageColor = Color.Unspecified
        compose.setContent {
            MeowTheme(config = TestFullMeowConfig, appearance = appearance) {
                MeowNavHost(listOf("appearance")) {
                    val color = MeowTheme.colors.page
                    SideEffect { pageColor = color }
                    MeowAppearancePage(
                        appearance = appearance,
                        onAppearanceChange = { appearance = it },
                        options = MeowAppearanceOptions.None.copy(themeMode = true),
                    )
                }
            }
        }
        for (mode in listOf(MeowThemeMode.Dark, MeowThemeMode.Light)) {
            compose.onNodeWithText(mode.name).performClick()
            compose.waitForIdle()
            compose.runOnIdle {
                assertEquals(mode, appearance.themeMode)
                val expectedSurfaceContainer =
                    TestFullMeowConfig.color!!
                        .resolveTonalPalettes(
                            seedColor = appearance.seedColor,
                            isDark = mode == MeowThemeMode.Dark,
                            paletteStyle = appearance.paletteStyle,
                            colorSpec = appearance.colorSpec,
                        ).materialRoles!!
                        .surfaceContainer
                assertEquals(expectedSurfaceContainer, pageColor)
            }
        }
    }

    @Test
    @Config(sdk = [33], qualifiers = "w411dp-h891dp")
    fun glassSwitchUpdatesMiuixSurfacesAndKeepsPageAndBackButtonInPlace() {
        var appearance by mutableStateOf(MeowAppearance(style = MeowUiStyle.Miuix, dynamicColor = false))
        var page: Any? = null
        var overlaySamplesPage = false
        var barSamplesBody = false
        var backClicks = 0
        compose.setContent {
            MeowTheme(config = TestFullMeowConfig, appearance = appearance) {
                check(!activeGlassBackdropPresent() && !activeGlassOverlayBackdropPresent())
                MeowScaffold(
                    title = "Appearance",
                    onBackClick = { backClicks++ },
                    bottomBar = {
                        val hasBackdrop = activeGlassBackdropPresent()
                        SideEffect { barSamplesBody = hasBackdrop }
                    },
                ) { padding ->
                    val identity = remember { Any() }
                    val hasOverlayBackdrop = activeGlassOverlayBackdropPresent()
                    check(!activeGlassBackdropPresent())
                    SideEffect {
                        page = identity
                        overlaySamplesPage = hasOverlayBackdrop
                    }
                    Column(Modifier.padding(padding)) {
                        MeowAppearanceContent(
                            appearance = appearance,
                            onAppearanceChange = { appearance = it },
                            options = MeowAppearanceOptions.None.copy(blur = true, miuixGlass = true),
                        )
                    }
                }
            }
        }
        val original = compose.runOnIdle { page }
        val back = compose.onNodeWithContentDescription("Back")
        val originalBounds = back.fetchSemanticsNode().boundsInRoot
        val toggle = compose.onNodeWithText("Miuix Glass")
        toggle.assertIsEnabled().performClick()
        back.performClick()
        compose.runOnIdle {
            assertEquals(1, backClicks)
            assertTrue(appearance.miuixGlassEnabled && overlaySamplesPage && barSamplesBody)
            assertSame(original, page)
        }
        assertEquals(originalBounds, back.fetchSemanticsNode().boundsInRoot)
        compose.runOnIdle { appearance = appearance.copy(blurEnabled = false) }
        toggle.assertIsNotEnabled()
        compose.runOnIdle {
            assertTrue(appearance.miuixGlassEnabled && !overlaySamplesPage && !barSamplesBody)
            assertSame(original, page)
            appearance = appearance.copy(blurEnabled = true)
        }
        toggle.assertIsEnabled().performClick()
        compose.runOnIdle {
            assertTrue(!appearance.miuixGlassEnabled && !overlaySamplesPage && !barSamplesBody)
            appearance = appearance.copy(style = MeowUiStyle.MaterialExpressive, miuixGlassEnabled = true)
        }
        toggle.assertDoesNotExist()
        compose.runOnIdle { assertTrue(!overlaySamplesPage && !barSamplesBody) }
    }

    @Config(sdk = [26])
    @Test
    fun glassPreferenceFallsBackOnAndroidEight() {
        val appearance = MeowAppearance(style = MeowUiStyle.Miuix, miuixGlassEnabled = true)
        var clicks = 0
        compose.setContent {
            MeowTheme(config = TestFullMeowConfig, appearance = appearance) {
                MeowScaffold(title = "Appearance", onBackClick = { clicks++ }) { padding ->
                    check(!activeGlassOverlayBackdropPresent())
                    Column(Modifier.padding(padding)) {
                        MeowAppearanceContent(
                            appearance = appearance,
                            onAppearanceChange = {},
                            options = MeowAppearanceOptions.None.copy(miuixGlass = true),
                        )
                    }
                }
            }
        }
        compose.onNodeWithText("Miuix Glass").assertDoesNotExist()
        compose.onNodeWithContentDescription("Back").performClick()
        compose.runOnIdle { assertEquals(1, clicks) }
    }

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    @Test
    fun colorAnimationKeepsTheSameMotionScheme() {
        var dark by mutableStateOf(false)
        val frames = mutableListOf<Pair<Color, MotionScheme>>()
        compose.setContent {
            MeowTheme(config = TestFullMeowConfig, style = MeowUiStyle.MaterialExpressive, darkTheme = dark, dynamicColor = false) {
                val frame = MeowTheme.colors.primary to MaterialTheme.motionScheme
                SideEffect { frames += frame }
                Text("Theme", color = frame.first)
            }
        }
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        compose.runOnIdle { dark = true }
        repeat(12) {
            compose.mainClock.advanceTimeBy(32)
            compose.waitForIdle()
        }
        compose.runOnIdle {
            assertTrue(frames.map { it.first }.distinct().size > 1)
            val motion = frames.first().second
            frames.forEach { assertSame(motion, it.second) }
        }
        compose.mainClock.autoAdvance = true
    }
}
