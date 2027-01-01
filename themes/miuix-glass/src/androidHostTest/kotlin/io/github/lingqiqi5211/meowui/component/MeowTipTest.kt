package io.github.lingqiqi5211.meowui.component

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.lingqiqi5211.meowui.core.MeowUiStyle
import io.github.lingqiqi5211.meowui.theme.MeowAppearance
import io.github.lingqiqi5211.meowui.theme.MeowTheme
import io.github.lingqiqi5211.meowui.theme.MeowThemeMode
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@Config(sdk = [33], qualifiers = "w411dp-h891dp")
@GraphicsMode(GraphicsMode.Mode.LEGACY)
class MeowTipTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun dismissAndActionRemainIndependentAndUseCurrentCallbacks() {
        val style = mutableStateOf(MeowUiStyle.MaterialExpressive)
        val generation = mutableStateOf(0)
        val actions = mutableListOf<Int>()
        val dismissals = mutableListOf<Int>()
        compose.setContent {
            MeowTheme(
                config = TestFullMeowConfig,
                appearance =
                    MeowAppearance(
                        style = style.value,
                        themeMode = MeowThemeMode.Light,
                        dynamicColor = false,
                        blurEnabled = false,
                    ),
            ) {
                val current = generation.value
                MeowTip(
                    modifier = Modifier.testTag("tip"),
                    title = "Before exporting",
                    actionText = "Export",
                    onAction = { actions += current },
                    onDismissRequest = { dismissals += current },
                    dismissContentDescription = "Dismiss notice",
                ) {
                    Text("First paragraph")
                    Text("Second paragraph")
                }
            }
        }
        for (uiStyle in MeowUiStyle.entries) {
            compose.runOnIdle {
                style.value = uiStyle
                generation.value = 1
                actions.clear()
                dismissals.clear()
            }
            compose.onNodeWithText("First paragraph").assertIsDisplayed()
            compose.onNodeWithText("Second paragraph").assertIsDisplayed()
            compose.onNodeWithText("Export").performClick()
            compose.runOnIdle {
                assertEquals(listOf(1), actions)
                assertEquals(emptyList<Int>(), dismissals)
                generation.value = 2
            }
            compose.onNodeWithContentDescription("Dismiss notice").performClick()
            compose.runOnIdle {
                assertEquals(listOf(1), actions)
                assertEquals(listOf(2), dismissals)
            }
            // A request alone must not hide the card: the owner may ask for confirmation.
            compose.onNodeWithTag("tip").assertIsDisplayed()
        }
    }

    @Test
    fun structuredContentCanOverrideItsOwnTextColor() {
        val style = mutableStateOf(MeowUiStyle.MaterialExpressive)
        var actualColor = Color.Unspecified
        val expectedColor = Color.Magenta
        compose.setContent {
            MeowTheme(
                config = TestFullMeowConfig,
                appearance =
                    MeowAppearance(
                        style = style.value,
                        dynamicColor = false,
                        blurEnabled = false,
                    ),
            ) {
                MeowTip(style = MeowTipStyle.Error) {
                    // Nested buttons and surfaces supply their own content color.
                    CompositionLocalProvider(LocalContentColor provides expectedColor) {
                        Text(
                            text = "Custom content",
                            onTextLayout = { actualColor = it.layoutInput.style.color },
                        )
                    }
                }
            }
        }
        for (uiStyle in MeowUiStyle.entries) {
            compose.runOnIdle { style.value = uiStyle }
            compose.onNodeWithText("Custom content").assertIsDisplayed()
            compose.runOnIdle { assertEquals(expectedColor, actualColor) }
        }
    }

    @Test
    fun ownerControlsInitialVisibilityAndCanRestoreTheMessageOverload() {
        val style = mutableStateOf(MeowUiStyle.MaterialExpressive)
        val visible = mutableStateOf(false)
        compose.setContent {
            MeowTheme(
                config = TestFullMeowConfig,
                appearance =
                    MeowAppearance(
                        style = style.value,
                        themeMode = MeowThemeMode.Dark,
                        dynamicColor = false,
                        blurEnabled = false,
                    ),
            ) {
                if (visible.value) {
                    MeowTip(
                        message = "Saved rules",
                        showIcon = false,
                        onDismissRequest = { visible.value = false },
                        dismissContentDescription = "Dismiss notice",
                    )
                }
            }
        }
        for (uiStyle in MeowUiStyle.entries) {
            compose.runOnIdle { style.value = uiStyle }
            compose.onNodeWithText("Saved rules").assertDoesNotExist()
            compose.runOnIdle { visible.value = true }
            compose.onNodeWithText("Saved rules").assertIsDisplayed()
            compose.onNodeWithContentDescription("Dismiss notice").performClick()
            compose.onNodeWithText("Saved rules").assertDoesNotExist()
        }
    }

    @Test
    fun untitledDismissibleTipRendersAllStylesInBothUiBranches() {
        val uiStyle = mutableStateOf(MeowUiStyle.MaterialExpressive)
        val tipStyle = mutableStateOf(MeowTipStyle.Info)
        var dismissals = 0
        compose.setContent {
            MeowTheme(
                config = TestFullMeowConfig,
                appearance =
                    MeowAppearance(
                        style = uiStyle.value,
                        themeMode = MeowThemeMode.Light,
                        dynamicColor = false,
                        blurEnabled = false,
                    ),
            ) {
                MeowTip(
                    message = "Notice body",
                    style = tipStyle.value,
                    onDismissRequest = { dismissals++ },
                    dismissContentDescription = "Close tip",
                )
            }
        }
        for (branch in MeowUiStyle.entries) {
            for (semantic in MeowTipStyle.entries) {
                compose.runOnIdle {
                    uiStyle.value = branch
                    tipStyle.value = semantic
                }
                compose.onNodeWithText("Notice body").assertIsDisplayed()
                compose.onNodeWithContentDescription("Close tip").performClick()
            }
        }
        compose.runOnIdle { assertEquals(MeowUiStyle.entries.size * MeowTipStyle.entries.size, dismissals) }
    }
}
