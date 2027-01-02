package io.github.lingqiqi5211.meowui.component

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import io.github.lingqiqi5211.meowui.spi.LocalMeowScrollContext
import io.github.lingqiqi5211.meowui.theme.MeowAppearance
import io.github.lingqiqi5211.meowui.theme.MeowNavigationTransition
import io.github.lingqiqi5211.meowui.theme.MeowTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import top.yukonga.miuix.kmp.basic.ScrollBehavior as MiuixScrollBehavior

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

    @Test
    fun miuixDynamicTitlePreservesScrollOffsetAndDuplicateTabTitlesStayIsolated() {
        var dynamicTitle by mutableStateOf("Selected 1")
        var singlePageScroll: MiuixScrollBehavior? = null
        var navScroll: MiuixScrollBehavior? = null
        var showNav by mutableStateOf(false)
        lateinit var selection: MeowNavigationSelection
        val duplicateTitleItems =
            listOf(
                MeowNavigationItem("Tab A", Icons.Rounded.Settings, pageTitle = "Shared"),
                MeowNavigationItem("Tab B", Icons.Rounded.Info, pageTitle = "Shared"),
            )

        compose.setContent {
            MeowTheme(config = TestFullMeowConfig, style = MeowUiStyle.Miuix) {
                if (!showNav) {
                    MeowScaffold(title = dynamicTitle) { padding ->
                        val scroll = LocalMeowScrollContext.current.nativeScrollBehavior as MiuixScrollBehavior
                        SideEffect { singlePageScroll = scroll }
                        Text("Body", Modifier.padding(padding))
                    }
                } else {
                    val pagerState = rememberPagerState(pageCount = { duplicateTitleItems.size })
                    selection = rememberMeowNavigationSelection(pagerState)
                    MeowNavigationScaffold(
                        items = duplicateTitleItems,
                        selection = selection,
                        transition = MeowNavigationTransition.Instant,
                    ) { page, padding ->
                        val scroll = LocalMeowScrollContext.current.nativeScrollBehavior as MiuixScrollBehavior
                        SideEffect { navScroll = scroll }
                        Text("Page $page", Modifier.padding(padding))
                    }
                }
            }
        }

        // 单页标题动态变化不应归零顶栏滚动偏移。
        compose.runOnIdle {
            val state = checkNotNull(singlePageScroll).state
            state.heightOffsetLimit = -200f
            state.heightOffset = -120f
            state.contentOffset = -300f
            dynamicTitle = "Selected 2"
        }
        compose.waitForIdle()
        compose.runOnIdle {
            val state = checkNotNull(singlePageScroll).state
            assertEquals(-120f, state.heightOffset, 0.01f)
            assertEquals(-300f, state.contentOffset, 0.01f)
            showNav = true
        }
        compose.waitForIdle()

        // 同名标题的不同 Tab 各自维护独立的顶栏滚动偏移。
        compose.runOnIdle {
            val state = checkNotNull(navScroll).state
            state.heightOffsetLimit = -200f
            state.heightOffset = -90f
            state.contentOffset = -240f
            selection.select(1)
        }
        compose.waitForIdle()
        compose.runOnIdle {
            val state = checkNotNull(navScroll).state
            assertEquals(0f, state.heightOffset, 0.01f)
            assertEquals(0f, state.contentOffset, 0.01f)
            state.heightOffset = -45f
            state.contentOffset = -110f
            selection.select(0)
        }
        compose.waitForIdle()
        compose.runOnIdle {
            val state = checkNotNull(navScroll).state
            assertEquals(-90f, state.heightOffset, 0.01f)
            assertEquals(-240f, state.contentOffset, 0.01f)
        }
    }

    @Test
    fun miuixNestedScaffoldKeepsScrollOffsetWhenTabsSwitch() {
        var nestedScroll: MiuixScrollBehavior? = null
        lateinit var selection: MeowNavigationSelection
        val items = List(4) { MeowNavigationItem("Tab $it", Icons.Rounded.Settings) }
        compose.setContent {
            MeowTheme(config = TestFullMeowConfig, style = MeowUiStyle.Miuix) {
                val pagerState = rememberPagerState(pageCount = { items.size })
                selection = rememberMeowNavigationSelection(pagerState)
                MeowNavigationScaffold(
                    items = items,
                    selection = selection,
                    transition = MeowNavigationTransition.Instant,
                ) { page, _ ->
                    if (page == 0) {
                        MeowScaffold(title = "Nested") { padding ->
                            val scroll = LocalMeowScrollContext.current.nativeScrollBehavior as MiuixScrollBehavior
                            SideEffect { nestedScroll = scroll }
                            Text("Nested body", Modifier.padding(padding))
                        }
                    } else {
                        Text("Page $page")
                    }
                }
            }
        }
        compose.waitForIdle()
        compose.runOnIdle {
            val state = checkNotNull(nestedScroll).state
            state.heightOffsetLimit = -200f
            state.heightOffset = -120f
            state.contentOffset = -300f
            selection.select(1)
        }
        compose.waitForIdle()
        // 相邻页仍保活，内层顶栏不得被清零。
        compose.runOnIdle {
            assertEquals(-300f, checkNotNull(nestedScroll).state.contentOffset, 0.01f)
            selection.select(3)
        }
        compose.waitForIdle()
        compose.runOnIdle { selection.select(0) }
        compose.waitForIdle()
        // 页面释放后再返回，恢复的仍是离开前的偏移。
        compose.runOnIdle {
            assertEquals(-300f, checkNotNull(nestedScroll).state.contentOffset, 0.01f)
        }
    }

    @Test
    fun externalSelectionHonorsOnPageSettledAndTransitionOverrideAcrossParentRecomposition() {
        val settled = mutableListOf<Int>()
        var parentTick by mutableIntStateOf(0)
        lateinit var selection: MeowNavigationSelection
        val items =
            listOf(
                MeowNavigationItem("First", Icons.Rounded.Settings),
                MeowNavigationItem("Second", Icons.Rounded.Info, modifier = Modifier.testTag("tab.second")),
                MeowNavigationItem("Third", Icons.Rounded.Settings),
            )

        compose.setContent {
            MeowTheme(
                config = TestFullMeowConfig,
                appearance =
                    MeowAppearance(
                        style = MeowUiStyle.Miuix,
                        navigationTransition = MeowNavigationTransition.Slide,
                    ),
            ) {
                @Suppress("UNUSED_VARIABLE")
                val tick = parentTick
                val pagerState = rememberPagerState(pageCount = { items.size })
                selection = rememberMeowNavigationSelection(pagerState)
                val stableItems = remember { items }
                MeowNavigationScaffold(
                    items = stableItems,
                    selection = selection,
                    onPageSettled = settled::add,
                    transition = MeowNavigationTransition.Instant,
                ) { page, padding ->
                    Text("Page $page", Modifier.padding(padding))
                }
            }
        }

        compose.waitForIdle()
        compose.runOnIdle {
            assertEquals(MeowNavigationTransition.Instant, selection.transition)
            // 父级重组时 MeowNavigationScaffold 参数未变会被跳过，overrideTransition 不得被父级 SideEffect 覆写。
            parentTick++
        }
        compose.waitForIdle()
        compose.runOnIdle {
            assertEquals(MeowNavigationTransition.Instant, selection.transition)
        }
        compose.onNodeWithTag("tab.second").performClick()
        compose.waitForIdle()
        compose.runOnIdle {
            assertEquals(1, selection.index)
            assertEquals(listOf(1), settled)
        }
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
        compose.runOnIdle { assertEquals(listOf(0, 1), composed.sorted()) }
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
