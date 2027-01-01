package io.github.lingqiqi5211.meowui.component

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.lingqiqi5211.meowui.core.MeowUiStyle
import io.github.lingqiqi5211.meowui.theme.MeowTheme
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
class MeowNavigationScaffoldTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun materialSelectionRestoresAndOverlayIsNotRepeatedPerPage() = checkSelectionAndRestoration(MeowUiStyle.MaterialExpressive)

    @Test
    fun miuixSelectionRestoresAndOverlayIsNotRepeatedPerPage() = checkSelectionAndRestoration(MeowUiStyle.Miuix)

    @Test
    fun materialPagerComposesOnlyTheRequestedPages() = checkPageRetention(MeowUiStyle.MaterialExpressive)

    @Test
    fun miuixPagerComposesOnlyTheRequestedPages() = checkPageRetention(MeowUiStyle.Miuix)

    @Test
    fun perPageSubtitleActionsAndRailSwitchCleanly() {
        var actionClicks = 0
        val items =
            listOf(
                MeowNavigationItem("First tab", Icons.Rounded.Settings, pageTitle = "First title"),
                MeowNavigationItem(
                    "Second tab",
                    Icons.Rounded.Settings,
                    modifier = Modifier.testTag("rail.second"),
                    pageTitle = "Second title",
                ),
            )
        compose.setContent {
            MeowTheme(config = TestFullMeowConfig, style = MeowUiStyle.MaterialExpressive) {
                MeowNavigationScaffold(
                    items = items,
                    subtitle = { page -> "Subtitle $page" },
                    actionItems = { page ->
                        if (page == 0) {
                            listOf(
                                MeowTopBarAction.Icon(
                                    icon = Icons.Rounded.Info,
                                    contentDescription = "First action",
                                    onClick = { actionClicks++ },
                                ),
                            )
                        } else {
                            emptyList()
                        }
                    },
                    navigationRail = { selectedIndex, onSelect ->
                        MeowNavigationRail(
                            items = items,
                            selectedIndex = selectedIndex,
                            onItemSelected = onSelect,
                        )
                    },
                ) { page, padding ->
                    Text("Body $page", Modifier.padding(padding))
                }
            }
        }
        assertTitleDisplayed("First title")
        compose.onNodeWithContentDescription("First action").performClick()
        compose.runOnIdle { assertEquals(1, actionClicks) }
        compose.onNodeWithTag("rail.second").performClick()
        compose.waitForIdle()
        assertTitleDisplayed("Second title")
        assertTrue(compose.onAllNodesWithContentDescription("First action").fetchSemanticsNodes().isEmpty())
    }

    private fun checkPageRetention(style: MeowUiStyle) {
        val items = List(4) { MeowNavigationItem("Tab $it", Icons.Rounded.Settings) }
        val composed = mutableListOf<Int>()
        var keepPagesAlive by mutableStateOf(false)
        compose.setContent {
            MeowTheme(config = TestFullMeowConfig, style = style) {
                MeowNavigationScaffold(items = items, keepPagesAlive = keepPagesAlive) { page, padding ->
                    DisposableEffect(page) {
                        composed += page
                        onDispose { }
                    }
                    Text("Page $page", Modifier.padding(padding))
                }
            }
        }
        compose.runOnIdle {
            assertEquals(listOf(0), composed)
            keepPagesAlive = true
        }
        compose.runOnIdle { assertEquals(items.indices.toList(), composed.sorted()) }
    }

    private fun checkSelectionAndRestoration(style: MeowUiStyle) {
        val restoration = StateRestorationTester(compose)
        val settled = mutableListOf<Int>()
        var overlayInstances = 0
        val items =
            listOf(
                MeowNavigationItem("First tab", Icons.Rounded.Settings, pageTitle = "First title"),
                MeowNavigationItem(
                    "Second tab",
                    Icons.Rounded.Settings,
                    modifier = Modifier.testTag("rail.second"),
                    pageTitle = "Second title",
                ),
            )
        restoration.setContent {
            MeowTheme(config = TestFullMeowConfig, style = style) {
                MeowNavigationScaffold(
                    items = items,
                    onPageSettled = settled::add,
                    overlayContent = {
                        DisposableEffect(Unit) {
                            overlayInstances++
                            onDispose { overlayInstances-- }
                        }
                    },
                ) { page, padding ->
                    var count by rememberSaveable { mutableIntStateOf(0) }
                    Button(onClick = { count++ }, modifier = Modifier.padding(padding)) {
                        Text("Page $page count $count")
                    }
                }
            }
        }
        assertTitleDisplayed("First title")
        compose.onNodeWithTag("rail.second").performClick()
        compose.waitForIdle()
        assertTitleDisplayed("Second title")
        compose.onNodeWithText("Page 1 count 0").performClick()
        compose.runOnIdle {
            assertEquals(listOf(1), settled)
            assertEquals(1, overlayInstances)
        }
        restoration.emulateSavedInstanceStateRestore()
        assertTitleDisplayed("Second title")
        compose.onNodeWithText("Page 1 count 1").assertIsDisplayed()
        compose.runOnIdle { assertEquals(1, overlayInstances) }
    }

    private fun assertTitleDisplayed(title: String) {
        // The Miuix app bar composes both the collapsed and expanded titles.
        val titles = compose.onAllNodesWithText(title)
        assertTrue(titles.fetchSemanticsNodes().indices.any { titles[it].isDisplayed() })
    }
}
