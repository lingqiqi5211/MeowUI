package io.github.lingqiqi5211.meowui.preference

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.lingqiqi5211.meowui.component.MeowAppearanceContent
import io.github.lingqiqi5211.meowui.component.MeowAppearanceOptions
import io.github.lingqiqi5211.meowui.core.MeowSuiteOption
import io.github.lingqiqi5211.meowui.core.MeowUiStyle
import io.github.lingqiqi5211.meowui.core.preference.InMemoryPreferenceStore
import io.github.lingqiqi5211.meowui.core.preference.PreferenceConnectionState
import io.github.lingqiqi5211.meowui.core.preference.PreferenceKey
import io.github.lingqiqi5211.meowui.core.preference.PreferenceStore
import io.github.lingqiqi5211.meowui.core.preference.PreferenceWriteResult
import io.github.lingqiqi5211.meowui.spi.MeowConfig
import io.github.lingqiqi5211.meowui.theme.MeowAppearance
import io.github.lingqiqi5211.meowui.theme.MeowColorSpec
import io.github.lingqiqi5211.meowui.theme.MeowNavigationTransition
import io.github.lingqiqi5211.meowui.theme.MeowPaletteStyle
import io.github.lingqiqi5211.meowui.theme.MeowTheme
import io.github.lingqiqi5211.meowui.theme.MeowThemeMode
import io.github.lingqiqi5211.meowui.theme.TestMaterialSuite
import io.github.lingqiqi5211.meowui.theme.TestMeowConfig
import io.github.lingqiqi5211.meowui.theme.TestMiuixSuite
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@Config(sdk = [33], qualifiers = "w411dp-h891dp")
@GraphicsMode(GraphicsMode.Mode.LEGACY)
class MeowAppearanceBindingTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun appearanceStateReadsPersistedFieldsAndWritesOnlyDiffs() {
        val backing = InMemoryPreferenceStore()
        val writtenKeys = mutableListOf<String>()
        val recordingStore =
            object : PreferenceStore by backing {
                override suspend fun <T : Any> write(
                    key: PreferenceKey<T>,
                    value: T,
                ): PreferenceWriteResult {
                    writtenKeys += key.name
                    return backing.write(key, value)
                }
            }
        val keys =
            MeowAppearanceKeys.prefixed(
                prefix = "test_",
                defaults = MeowAppearance(seedColor = Color(0xFF336699)),
            )
        runBlocking {
            backing.write(keys.style, MeowUiStyle.Miuix.name)
            backing.write(keys.themeMode, "INVALID_MODE")
            backing.write(keys.miuixGlassEnabled, true)
        }

        lateinit var current: MeowAppearance
        lateinit var update: (MeowAppearance) -> Unit
        compose.setContent {
            MeowPreferenceProvider(recordingStore) {
                val (appearance, setAppearance) = rememberMeowAppearanceState(TestMeowConfig, keys)
                current = appearance
                update = setAppearance
            }
        }

        compose.runOnIdle {
            assertEquals(MeowUiStyle.Miuix, current.style)
            assertEquals(MeowThemeMode.System, current.themeMode)
            assertEquals(Color(0xFF336699), current.seedColor)
            assertTrue(current.miuixGlassEnabled)

            writtenKeys.clear()
            update(
                current.copy(
                    paletteStyle = MeowPaletteStyle.Vibrant,
                    colorSpec = MeowColorSpec.Spec2025,
                    seedColor = Color(0xFF112233),
                ),
            )
        }

        compose.runOnIdle {
            assertEquals(
                listOf(keys.seedColor.name, keys.paletteStyle.name),
                writtenKeys,
            )
            assertEquals(Color(0xFF112233).toArgb(), backing.read(keys.seedColor))
            assertEquals(MeowPaletteStyle.Vibrant.name, backing.read(keys.paletteStyle))
            assertEquals(MeowPaletteStyle.Vibrant, current.paletteStyle)
        }
    }

    @Test
    fun appearanceWriterReportsFailuresThroughProvider() {
        val store = InMemoryPreferenceStore(PreferenceConnectionState.Disconnected())
        val results = mutableListOf<PreferenceWriteResult>()
        lateinit var update: (MeowAppearance) -> Unit

        compose.setContent {
            MeowPreferenceProvider(store = store, onWriteResult = results::add) {
                val (_, setAppearance) = rememberMeowAppearanceState(TestMeowConfig)
                update = setAppearance
            }
        }

        compose.runOnIdle {
            update(MeowAppearance(miuixGlassEnabled = true))
        }
        compose.runOnIdle {
            assertEquals(1, results.size)
            assertTrue(results.single() is PreferenceWriteResult.NotConnected)
        }
    }

    @Test
    fun appearanceContentHidesMiuixGlassWhenBlurOptionIsDisabled() {
        val appearance =
            MeowAppearance(
                style = MeowUiStyle.Miuix,
                themeMode = MeowThemeMode.Light,
                dynamicColor = false,
                blurEnabled = false,
            )
        compose.setContent {
            MeowTheme(appearance = appearance, config = TestMeowConfig) {
                Column {
                    MeowAppearanceContent(
                        appearance = appearance,
                        onAppearanceChange = {},
                        options = MeowAppearanceOptions(preview = false, blur = false, miuixGlass = true),
                    )
                }
            }
        }

        compose.onNodeWithText("Interface style").assertIsDisplayed()
        assertTrue(compose.onAllNodesWithText("Miuix Glass").fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun appearanceContentHidesMissingCapabilitiesAndPersistsSuiteOptions() {
        val radius = MeowSuiteOption(PreferenceKey("miuix_capsule_radius", 16), MeowUiStyle.Miuix)
        val config = MeowConfig(material = TestMaterialSuite(), miuix = TestMiuixSuite(extraOptions = listOf(radius)))
        val store = InMemoryPreferenceStore()
        lateinit var current: MeowAppearance
        lateinit var update: (MeowAppearance) -> Unit

        compose.setContent {
            MeowPreferenceProvider(store) {
                val (appearance, setAppearance) = rememberMeowAppearanceState(config = config)
                current = appearance
                update = setAppearance
                MeowTheme(appearance = appearance, config = config) {
                    Column {
                        MeowAppearanceContent(
                            appearance = appearance,
                            onAppearanceChange = setAppearance,
                            options = MeowAppearanceOptions(preview = false),
                        )
                    }
                }
            }
        }

        compose.onNodeWithText("Interface style").assertIsDisplayed()
        assertTrue(compose.onAllNodesWithText("Background blur").fetchSemanticsNodes().isEmpty())
        assertTrue(compose.onAllNodesWithText("Floating bottom bar").fetchSemanticsNodes().isEmpty())
        assertTrue(compose.onAllNodesWithText("Color style").fetchSemanticsNodes().isEmpty())

        compose.runOnIdle {
            update(current.copy(style = MeowUiStyle.Miuix).withOption(radius, 24))
        }
        compose.runOnIdle {
            assertEquals(MeowUiStyle.Miuix, current.style)
            assertEquals(24, current[radius])
            assertEquals("Miuix", store.read(MeowAppearanceKeys.Default.style))
            assertEquals(24, store.read(radius.key))
        }
    }

    @Test
    fun appearanceStatePersistsNavigationTransitionAndRespectsOptionVisibility() {
        val backing = InMemoryPreferenceStore()
        val keys = MeowAppearanceKeys.prefixed(prefix = "nav_")
        runBlocking {
            backing.write(keys.navigationTransition, "INVALID_TRANSITION")
        }

        lateinit var current: MeowAppearance
        lateinit var update: (MeowAppearance) -> Unit
        val showOption = androidx.compose.runtime.mutableStateOf(true)
        compose.setContent {
            MeowPreferenceProvider(backing) {
                val (appearance, setAppearance) = rememberMeowAppearanceState(TestMeowConfig, keys)
                current = appearance
                update = setAppearance
                MeowTheme(appearance = appearance, config = TestMeowConfig) {
                    Column {
                        MeowAppearanceContent(
                            appearance = appearance,
                            onAppearanceChange = setAppearance,
                            options =
                                MeowAppearanceOptions(
                                    preview = false,
                                    navigationTransition = showOption.value,
                                ),
                        )
                    }
                }
            }
        }

        compose.runOnIdle {
            assertEquals(MeowNavigationTransition.Slide, current.navigationTransition)
        }
        compose.onNodeWithText("Page transition").assertIsDisplayed()

        compose.runOnIdle {
            update(current.copy(navigationTransition = MeowNavigationTransition.Fade))
        }
        compose.runOnIdle {
            assertEquals(MeowNavigationTransition.Fade, current.navigationTransition)
            assertEquals(MeowNavigationTransition.Fade.name, backing.read(keys.navigationTransition))
            update(current.copy(navigationTransition = MeowNavigationTransition.Instant))
        }
        compose.runOnIdle {
            assertEquals(MeowNavigationTransition.Instant, current.navigationTransition)
            assertEquals(MeowNavigationTransition.Instant.name, backing.read(keys.navigationTransition))
            showOption.value = false
        }
        compose.runOnIdle {
            assertTrue(compose.onAllNodesWithText("Page transition").fetchSemanticsNodes().isEmpty())
        }
    }
}
