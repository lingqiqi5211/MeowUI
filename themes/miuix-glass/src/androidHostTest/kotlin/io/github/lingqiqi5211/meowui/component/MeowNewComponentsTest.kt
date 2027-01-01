package io.github.lingqiqi5211.meowui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.lingqiqi5211.meowui.core.MeowUiStyle
import io.github.lingqiqi5211.meowui.core.preference.InMemoryPreferenceStore
import io.github.lingqiqi5211.meowui.core.preference.PreferenceKey
import io.github.lingqiqi5211.meowui.preference.MeowPreferenceProvider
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
class MeowNewComponentsTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun emptyStateRendersAndInvokesActionInBothStyles() {
        val style = mutableStateOf(MeowUiStyle.MaterialExpressive)
        var clicks = 0
        compose.setContent {
            MeowTheme(config = TestFullMeowConfig, appearance = appearance(style.value)) {
                MeowEmptyState(
                    title = "No rules yet",
                    message = "Add a rule to get started.",
                    icon = Icons.Rounded.FilterList,
                    actionText = "Add rule",
                    onAction = { clicks++ },
                    actionModifier = Modifier.testTag("empty.action"),
                )
            }
        }
        for (uiStyle in MeowUiStyle.entries) {
            compose.runOnIdle { style.value = uiStyle }
            compose.onNodeWithText("No rules yet").assertIsDisplayed()
            compose.onNodeWithText("Add a rule to get started.").assertIsDisplayed()
            compose.onNodeWithTag("empty.action").performClick()
        }
        compose.runOnIdle { assertEquals(2, clicks) }
    }

    @Test
    fun lazyPreferenceItemContainerRendersSectionRowsInBothStyles() {
        val style = mutableStateOf(MeowUiStyle.MaterialExpressive)
        val rows = listOf("First row", "Middle row", "Last row")
        compose.setContent {
            MeowTheme(config = TestFullMeowConfig, appearance = appearance(style.value)) {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    item(key = "header") { MeowPreferenceSectionHeader(title = "Lazy section") }
                    itemsIndexed(rows, key = { _, title -> title }) { index, title ->
                        MeowPreferenceItemContainer(
                            index = index,
                            count = rows.size,
                            container = false,
                        ) {
                            MeowInfoPreference(title = title, value = "#$index")
                        }
                    }
                }
            }
        }
        for (uiStyle in MeowUiStyle.entries) {
            compose.runOnIdle { style.value = uiStyle }
            compose.onNodeWithText("Lazy section").assertIsDisplayed()
            rows.forEach { compose.onNodeWithText(it).assertIsDisplayed() }
        }
    }

    @Test
    fun multiChoicePreferenceCommitsStringSetOnlyOnConfirm() {
        val store = InMemoryPreferenceStore()
        val key = PreferenceKey("scopes", setOf("Alpha"))
        val callbacks = mutableListOf<Set<String>>()
        compose.setContent {
            MeowTheme(config = TestFullMeowConfig, appearance = appearance(MeowUiStyle.Miuix)) {
                MeowPreferenceProvider(store) {
                    MeowPreferenceSection {
                        multiChoice(
                            key = key,
                            title = "Scopes",
                            options = listOf("Alpha", "Beta", "Gamma"),
                            confirmText = "Apply",
                            cancelText = "Cancel",
                            onSelectedChange = callbacks::add,
                        )
                    }
                }
            }
        }
        compose.onNodeWithText("Scopes").performClick()
        compose.onNodeWithText("Beta").performClick()
        compose.onNodeWithText("Cancel").performClick()
        compose.runOnIdle {
            assertEquals(setOf("Alpha"), store.read(key))
            assertEquals(emptyList<Set<String>>(), callbacks)
        }
        compose.onNodeWithText("Scopes").performClick()
        compose.onNodeWithText("Beta").performClick()
        compose.onNodeWithText("Apply").performClick()
        compose.runOnIdle {
            assertEquals(setOf("Alpha", "Beta"), store.read(key))
            assertEquals(listOf(setOf("Alpha", "Beta")), callbacks)
        }
    }

    @Test
    fun miuixGlassCoversTabRowsSearchBarAndGroupedPopupPreference() {
        var tab by mutableStateOf(0)
        var contourTab by mutableStateOf(0)
        var searchExpanded by mutableStateOf(false)
        var searchQuery by mutableStateOf("")
        var picked by mutableStateOf("Fast")
        compose.setContent {
            MeowTheme(
                config = TestFullMeowConfig,
                style = MeowUiStyle.Miuix,
                darkTheme = true,
                dynamicColor = false,
                blurEnabled = true,
                miuixGlassEnabled = true,
            ) {
                MeowScaffold(title = "Glass check") { padding ->
                    Column(Modifier.padding(padding)) {
                        MeowTabRow(
                            tabs = listOf("One", "Two"),
                            selectedIndex = tab,
                            onTabSelected = { tab = it },
                        )
                        MeowTabRow(
                            tabs = listOf("Overview", "Contract"),
                            selectedIndex = contourTab,
                            onTabSelected = { contourTab = it },
                            style = MeowTabRowStyle.Contour,
                        )
                        MeowSearchBar(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            expanded = searchExpanded,
                            onExpandedChange = { searchExpanded = it },
                            placeholder = "Find item",
                            cancelText = "Dismiss search",
                            autoFocus = false,
                        ) {}
                        MeowPopupPreference(
                            title = "Grouped choice",
                            value = picked,
                            options = emptyList(),
                            groups = listOf(listOf("Fast", "Balanced"), listOf("Quiet")),
                            onValueChange = { picked = it },
                        )
                    }
                }
            }
        }
        compose.onNodeWithText("Two").performClick()
        compose.runOnIdle { assertEquals(1, tab) }
        compose.onNodeWithText("Contract").performClick()
        compose.runOnIdle { assertEquals(1, contourTab) }
        compose.onNodeWithText("Find item").performClick()
        compose.runOnIdle { assertEquals(true, searchExpanded) }
        compose.onNodeWithContentDescription("Dismiss search").performClick()
        compose.runOnIdle { assertEquals(false, searchExpanded) }
        compose.onNodeWithText("Grouped choice").performClick()
        compose.onNodeWithText("Quiet").performClick()
        compose.runOnIdle { assertEquals("Quiet", picked) }
    }

    private fun appearance(style: MeowUiStyle) =
        MeowAppearance(
            style = style,
            themeMode = MeowThemeMode.Light,
            dynamicColor = false,
            blurEnabled = false,
        )
}
