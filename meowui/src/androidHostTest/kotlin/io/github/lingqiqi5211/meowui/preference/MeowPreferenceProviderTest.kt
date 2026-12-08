package io.github.lingqiqi5211.meowui.preference

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.lingqiqi5211.meowui.core.preference.InMemoryPreferenceStore
import io.github.lingqiqi5211.meowui.core.preference.PreferenceConnectionState
import io.github.lingqiqi5211.meowui.core.preference.PreferenceKey
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@Config(sdk = [33], qualifiers = "w411dp-h891dp")
@GraphicsMode(GraphicsMode.Mode.LEGACY)
class MeowPreferenceProviderTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun connectingShowsLoadingWithoutComposingDependentContent() {
        val store = InMemoryPreferenceStore(PreferenceConnectionState.Connecting)
        var contentCompositions = 0

        compose.setContent {
            MeowPreferenceProvider(
                store = store,
                loadingContent = { BasicText("Loading") },
            ) {
                contentCompositions++
                BasicText("Settings")
            }
        }

        compose.onNodeWithText("Loading").assertIsDisplayed()
        compose.onNodeWithText("Settings").assertDoesNotExist()
        assertEquals(0, contentCompositions)

        compose.runOnIdle { store.updateConnectionState(PreferenceConnectionState.Connected) }
        compose.onNodeWithText("Settings").assertIsDisplayed()
        compose.onNodeWithText("Loading").assertDoesNotExist()
    }

    @Test
    fun initiallyConnectedContentReadsStoredValueBeforeFirstComposition() {
        val store = InMemoryPreferenceStore()
        val key = PreferenceKey("saved_value", "default")
        runBlocking { store.write(key, "saved") }
        val observed = mutableListOf<String>()
        val settings: @Composable () -> Unit = {
            val value by rememberMeowPreferenceValue(key)
            SideEffect { observed += value }
            BasicText(value)
        }

        // Source-compatible with the 0.1.5 three-positional-argument call.
        compose.setContent { MeowPreferenceProvider(store, {}, settings) }

        compose.onNodeWithText("saved").assertIsDisplayed()
        assertFalse("The key default must not be a first-frame placeholder", "default" in observed)
    }

    @Test
    fun switchingToConnectingStoreDoesNotComposeItsDefaults() {
        val first = InMemoryPreferenceStore()
        val next = InMemoryPreferenceStore()
        val active = mutableStateOf(first)
        val key = PreferenceKey("switch_value", "placeholder")
        val observed = mutableListOf<String>()
        runBlocking {
            first.write(key, "first")
            next.write(key, "next")
        }
        next.updateConnectionState(PreferenceConnectionState.Connecting)
        compose.setContent {
            MeowPreferenceProvider(active.value, loadingContent = { BasicText("Loading") }) {
                val value by rememberMeowPreferenceValue(key)
                SideEffect { observed += value }
                BasicText(value)
            }
        }
        compose.onNodeWithText("first").assertIsDisplayed()
        compose.runOnIdle { active.value = next }
        compose.onNodeWithText("Loading").assertIsDisplayed()
        compose.runOnIdle {
            assertFalse("The next store must stay behind its loading boundary", "next" in observed)
            next.updateConnectionState(PreferenceConnectionState.Connected)
        }
        compose.onNodeWithText("next").assertIsDisplayed()
        assertFalse("Switching stores must not render placeholder defaults", "placeholder" in observed)
    }

    @Test
    fun disconnectedContentUsesSafeDefaultsInsteadOfStayingBlank() {
        val store = InMemoryPreferenceStore(PreferenceConnectionState.Disconnected())
        val key = PreferenceKey("safe_value", "safe")

        compose.setContent {
            MeowPreferenceProvider(store) {
                val value by rememberMeowPreferenceValue(key)
                BasicText(value)
            }
        }

        compose.onNodeWithText("safe").assertIsDisplayed()
    }
}
