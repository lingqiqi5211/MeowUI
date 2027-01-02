package io.github.lingqiqi5211.meowui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.lingqiqi5211.meowui.core.MeowUiStyle
import io.github.lingqiqi5211.meowui.spi.LocalMeowScrollContext
import io.github.lingqiqi5211.meowui.theme.MeowAppearance
import io.github.lingqiqi5211.meowui.theme.MeowNavigationTransition
import io.github.lingqiqi5211.meowui.theme.MeowTheme
import io.github.lingqiqi5211.meowui.theme.MeowThemeMode
import kotlinx.coroutines.launch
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

    @Test
    @Config(sdk = [33], qualifiers = "w1164dp-h777dp")
    fun snackbarStaysInsideContentAreaBesideExpandedRailAcrossAllStyles() {
        val classic = MeowAppearance(style = MeowUiStyle.Miuix, themeMode = MeowThemeMode.Light, dynamicColor = false)
        val cases =
            listOf(
                classic.copy(style = MeowUiStyle.MaterialExpressive) to LayoutDirection.Ltr,
                classic to LayoutDirection.Ltr,
                classic.copy(blurEnabled = true, miuixGlassEnabled = true) to LayoutDirection.Ltr,
                classic.copy(blurEnabled = true, miuixGlassEnabled = true) to LayoutDirection.Rtl,
            )
        var current by mutableIntStateOf(0)
        lateinit var showMessage: (String) -> Unit
        val items = listOf(MeowNavigationItem("Home", Icons.Rounded.Settings))
        compose.setContent {
            val (appearance, direction) = cases[current]
            MeowTheme(config = TestFullMeowConfig, appearance = appearance) {
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    val snackbarState = rememberMeowSnackbarState()
                    val scope = rememberCoroutineScope()
                    SideEffect { showMessage = { scope.launch { snackbarState.show(it) } } }
                    MeowPersistentRailHost(
                        rail = {
                            MeowNavigationRail(
                                items = items,
                                selectedIndex = 0,
                                onItemSelected = {},
                                state = rememberMeowNavigationRailState(initiallyExpanded = true),
                            )
                        },
                        modifier = Modifier.fillMaxSize().testTag("host"),
                    ) {
                        MeowScaffold(title = "Title", snackbarState = snackbarState) {
                            Box(Modifier.fillMaxSize().testTag("body"))
                        }
                    }
                }
            }
        }

        for (index in cases.indices) {
            compose.runOnIdle { current = index }
            compose.runOnIdle { showMessage("Saved $index") }
            compose.mainClock.advanceTimeBy(1_000)
            val body = compose.onNodeWithTag("body").getUnclippedBoundsInRoot()
            val message = compose.onNodeWithText("Saved $index", useUnmergedTree = true).getUnclippedBoundsInRoot()
            val detail = "case $index body=$body message=$message"
            // 先确认侧栏确实占用了空间，否则下面的断言没有意义。
            assertTrue(detail, body.right - body.left < 1100.dp)
            assertTrue(detail, message.left >= body.left && message.right <= body.right)
            // 等当前消息自动消失，避免下一条仍在队列里等待。
            compose.mainClock.advanceTimeBy(8_000)
        }
    }

    @Test
    fun snackbarStaysAboveFabWithFloatingBarAcrossAllStyles() {
        val classic = MeowAppearance(style = MeowUiStyle.Miuix, themeMode = MeowThemeMode.Light, dynamicColor = false)
        val appearances =
            listOf(
                classic.copy(style = MeowUiStyle.MaterialExpressive),
                classic,
                classic.copy(blurEnabled = true, miuixGlassEnabled = true),
            )
        var appearance by mutableStateOf(appearances.first())
        var barStyle by mutableStateOf(MeowNavigationBarStyle.Standard)
        var showFab by mutableStateOf(true)
        lateinit var showMessage: (String) -> Unit
        val items = listOf(MeowNavigationItem("Home", Icons.Rounded.Settings))
        compose.setContent {
            MeowTheme(config = TestFullMeowConfig, appearance = appearance) {
                val snackbarState = rememberMeowSnackbarState()
                val scope = rememberCoroutineScope()
                SideEffect { showMessage = { scope.launch { snackbarState.show(it) } } }
                MeowScaffold(
                    title = "Title",
                    snackbarState = snackbarState,
                    bottomBar = {
                        MeowNavigationBar(
                            items = items,
                            selectedIndex = 0,
                            onItemSelected = {},
                            style = barStyle,
                        )
                    },
                    floatingActionButton = {
                        if (showFab) {
                            MeowFab(
                                icon = Icons.Rounded.Info,
                                contentDescription = "Add",
                                onClick = {},
                                modifier = Modifier.testTag("fab"),
                            )
                        }
                    },
                ) { padding ->
                    Box(Modifier.fillMaxSize().padding(padding).testTag("body"))
                }
            }
        }

        var round = 0

        val fabGaps = mutableListOf<Float>()

        // 消息文字底边到悬浮按钮（或无按钮时到底栏）顶边的距离；有按钮时同时记录按钮到底栏的距离。
        fun messageGap(
            style: MeowNavigationBarStyle,
            fab: Boolean,
        ): Float {
            compose.runOnIdle {
                barStyle = style
                showFab = fab
            }
            compose.mainClock.advanceTimeBy(1_000)
            val text = "Saved ${round++}"
            compose.runOnIdle { showMessage(text) }
            compose.mainClock.advanceTimeBy(1_000)
            val message = compose.onNodeWithText(text, useUnmergedTree = true).getUnclippedBoundsInRoot()
            val barTop = compose.onNodeWithTag("body").getUnclippedBoundsInRoot().bottom
            val anchor =
                if (fab) {
                    val button = compose.onNodeWithTag("fab").getUnclippedBoundsInRoot()
                    fabGaps += (barTop - button.bottom).value
                    button.top
                } else {
                    barTop
                }
            compose.mainClock.advanceTimeBy(8_000)
            return (anchor - message.bottom).value
        }

        appearances.forEach { next ->
            fabGaps.clear()
            compose.runOnIdle { appearance = next }
            val detail = "style=${next.style} glass=${next.miuixGlassEnabled}"
            val standard = messageGap(MeowNavigationBarStyle.Standard, fab = true)
            val floating = messageGap(MeowNavigationBarStyle.Floating, fab = true)
            assertTrue("$detail standard=$standard", standard > 0f)
            assertEquals(detail, standard, floating, 1f)
            if (!next.miuixGlassEnabled) {
                // 悬浮按钮与消息都要下移，贴近悬浮底栏。
                assertTrue("$detail fab=$fabGaps", fabGaps[1] < fabGaps[0] - 1f)
                val standardBar = messageGap(MeowNavigationBarStyle.Standard, fab = false)
                val floatingBar = messageGap(MeowNavigationBarStyle.Floating, fab = false)
                assertTrue("$detail standard=$standardBar floating=$floatingBar", floatingBar < standardBar - 1f)
            }
        }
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
