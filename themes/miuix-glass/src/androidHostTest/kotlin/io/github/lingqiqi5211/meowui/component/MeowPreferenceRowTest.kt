package io.github.lingqiqi5211.meowui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.lingqiqi5211.meowui.core.MeowUiStyle
import io.github.lingqiqi5211.meowui.core.preference.InMemoryPreferenceStore
import io.github.lingqiqi5211.meowui.core.preference.PreferenceKey
import io.github.lingqiqi5211.meowui.preference.MeowPreferenceProvider
import io.github.lingqiqi5211.meowui.preference.rememberMeowPreferenceValue
import io.github.lingqiqi5211.meowui.theme.MeowAppearance
import io.github.lingqiqi5211.meowui.theme.MeowTheme
import io.github.lingqiqi5211.meowui.theme.MeowThemeMode
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@Config(sdk = [33], qualifiers = "w411dp-h891dp")
@GraphicsMode(GraphicsMode.Mode.LEGACY)
class MeowPreferenceRowTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun materialDistinguishesInformationFromActions() {
        assertRowSemantics(MeowUiStyle.MaterialExpressive)
    }

    @Test
    fun miuixDistinguishesInformationFromActions() {
        assertRowSemantics(MeowUiStyle.Miuix)
    }

    @Test
    fun materialLeavesKeepStateAndUpdateAfterReordering() {
        assertLeafIdentity(MeowUiStyle.MaterialExpressive)
    }

    @Test
    fun miuixLeavesKeepStateAndUpdateAfterReordering() {
        assertLeafIdentity(MeowUiStyle.Miuix)
    }

    @Test
    fun lateDeclarationsFailInsteadOfSilentlyLosingRows() {
        val scope = MeowPreferenceSectionScope()
        scope.info(id = "version", title = "Version", value = "1")
        scope.build()
        assertThrows(IllegalStateException::class.java) {
            scope.preference(id = "late") {}
        }
    }

    @Test
    fun preferenceAndInfoShareTheSameIdentityNamespace() {
        val scope = MeowPreferenceSectionScope()
        scope.preference(id = "version") {}
        scope.info(id = "version", title = "Version")
        assertThrows(IllegalArgumentException::class.java) { scope.build() }
    }

    @Test
    fun materialPreferenceUpdatesStayInTheReadingLeaf() {
        assertPreferenceRecomposition(MeowUiStyle.MaterialExpressive)
    }

    @Test
    fun miuixPreferenceUpdatesStayInTheReadingLeaf() {
        assertPreferenceRecomposition(MeowUiStyle.Miuix)
    }

    @Test
    fun miuixToggleRowsKeepOneAccessibleControlAndExposeDisabledState() {
        var enabled by mutableStateOf(true)
        var checked by mutableStateOf(false)
        val writes = mutableListOf<Boolean>()
        val onChange: (Boolean) -> Unit = { value ->
            writes += value
            checked = value
        }
        compose.setContent {
            MeowTheme(config = TestFullMeowConfig, appearance = appearance(MeowUiStyle.Miuix)) {
                Column {
                    MeowSwitchPreference("Switch", checked, onChange, enabled = enabled)
                    MeowCheckboxPreference("Checkbox", checked, onChange, enabled = enabled)
                }
            }
        }
        compose.onAllNodes(isToggleable()).assertCountEquals(2)
        compose.onAllNodes(hasClickAction()).assertCountEquals(2)
        compose.onNodeWithText("Switch").assertIsOff().performClick()
        compose.onNodeWithText("Checkbox").assertIsOn().performClick()
        compose.runOnIdle { enabled = false }
        for (label in listOf("Switch", "Checkbox")) {
            compose.onNodeWithText(label).assertIsOff().assertIsNotEnabled().performTouchInput { click() }
        }
        compose.runOnIdle { assertEquals(listOf(true, false), writes) }
    }

    private fun assertPreferenceRecomposition(style: MeowUiStyle) {
        val store = InMemoryPreferenceStore()
        val key = PreferenceKey("counter", 0)
        var builds = 0
        var siblingCompositions = 0
        compose.setContent {
            MeowTheme(config = TestFullMeowConfig, appearance = appearance(style)) {
                MeowPreferenceProvider(store) {
                    MeowPreferenceSection {
                        builds++
                        preference(id = "counter") {
                            val value by rememberMeowPreferenceValue(key)
                            MeowInfoPreference(title = "Counter", value = "Value $value")
                        }
                        preference(id = "sibling") {
                            SideEffect { siblingCompositions++ }
                            MeowInfoPreference(title = "Unchanged")
                        }
                    }
                }
            }
        }
        compose.onNodeWithText("Value 0").assertIsDisplayed()
        val baseline = compose.runOnIdle { builds to siblingCompositions }
        compose.runOnIdle { runBlocking { store.write(key, 1) } }
        compose.onNodeWithText("Value 1").assertIsDisplayed()
        compose.runOnIdle {
            assertEquals(baseline.first, builds)
            assertEquals(baseline.second, siblingCompositions)
        }
    }

    private fun assertRowSemantics(style: MeowUiStyle) {
        var enabled by mutableStateOf(true)
        var actions = 0
        var navigations = 0
        compose.setContent {
            MeowTheme(config = TestFullMeowConfig, appearance = appearance(style)) {
                MeowPreferenceSection {
                    info(
                        id = "info",
                        title = "Version",
                        value = "Read-only value",
                        modifier = Modifier.testTag("info"),
                    )
                    action(
                        id = "action",
                        title = "Back up",
                        enabled = enabled,
                        modifier = Modifier.testTag("action"),
                        onClick = { actions++ },
                    )
                    action(
                        id = "navigation",
                        title = "Scope",
                        navigation = true,
                        enabled = enabled,
                        modifier = Modifier.testTag("navigation"),
                        onClick = { navigations++ },
                    )
                }
            }
        }
        compose
            .onNodeWithTag("info")
            .assertIsDisplayed()
            .assertHasNoClickAction()
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Role))
        compose.onNodeWithText("Read-only value").assertIsDisplayed()
        compose.onNodeWithTag("action").assertHasClickAction().performClick()
        compose.onNodeWithTag("navigation").assertHasClickAction().performClick()
        compose.runOnIdle {
            assertEquals(1, actions)
            assertEquals(1, navigations)
            enabled = false
        }
        compose.onNodeWithTag("action").assertIsNotEnabled()
        compose.onNodeWithTag("navigation").assertIsNotEnabled()
        compose.onNodeWithTag("info").assertHasNoClickAction()
        compose.onNodeWithTag("action").performTouchInput { click() }
        compose.onNodeWithTag("navigation").performTouchInput { click() }
        compose.runOnIdle {
            assertEquals(1, actions)
            assertEquals(1, navigations)
        }
    }

    private fun assertLeafIdentity(style: MeowUiStyle) {
        var order by mutableStateOf(listOf("first", "second"))
        var label by mutableStateOf("initial")
        compose.setContent {
            MeowTheme(config = TestFullMeowConfig, appearance = appearance(style)) {
                MeowPreferenceSection {
                    order.forEach { id ->
                        preference(id) {
                            var clicks by remember { mutableIntStateOf(0) }
                            MeowActionPreference(
                                title = "$id $label $clicks",
                                modifier = Modifier.testTag(id),
                                onClick = { clicks++ },
                            )
                        }
                    }
                    info(id = "fixed", title = "Fixed row")
                }
            }
        }
        compose.onNodeWithTag("first").performClick()
        compose.runOnIdle {
            order = order.reversed()
            label = "updated"
        }
        compose.onNodeWithText("first updated 1").assertIsDisplayed()
        compose.onNodeWithText("second updated 0").assertIsDisplayed()
        compose.onNodeWithText("Fixed row").assertIsDisplayed()
    }

    @Test
    fun keyBoundSectionHelpersDefaultIdToKeyNameAndSupportLocalizedTextInputButtons() {
        val store = InMemoryPreferenceStore()
        val enabledKey = PreferenceKey("feature_enabled", false)
        val noteKey = PreferenceKey("note", "hello")
        val duplicateScope = MeowPreferenceSectionScope()
        duplicateScope.switch(key = enabledKey, title = "First")
        duplicateScope.switch(key = enabledKey, title = "Duplicate")
        assertThrows(IllegalArgumentException::class.java) { duplicateScope.build() }

        compose.setContent {
            MeowTheme(config = TestFullMeowConfig, appearance = appearance(MeowUiStyle.Miuix)) {
                MeowPreferenceProvider(store) {
                    MeowPreferenceSection {
                        switch(key = enabledKey, title = "Feature")
                        switch(key = enabledKey, title = "Alias", id = "feature_alias")
                        textInput(
                            key = noteKey,
                            title = "Note",
                            confirmText = "Save",
                            cancelText = "Dismiss",
                        )
                    }
                }
            }
        }

        compose.onNodeWithText("Feature").assertIsDisplayed()
        compose.onNodeWithText("Alias").assertIsDisplayed()
        compose.onNodeWithText("Note").performClick()
        compose.onNodeWithText("Save").assertIsDisplayed()
        compose.onNodeWithText("Dismiss").assertIsDisplayed()
    }

    private fun appearance(style: MeowUiStyle) =
        MeowAppearance(
            style = style,
            themeMode = MeowThemeMode.Light,
            dynamicColor = false,
        )
}
