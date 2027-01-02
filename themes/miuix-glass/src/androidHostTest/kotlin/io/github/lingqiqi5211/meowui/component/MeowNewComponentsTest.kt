package io.github.lingqiqi5211.meowui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.lingqiqi5211.meowui.core.MeowUiStyle
import io.github.lingqiqi5211.meowui.core.preference.InMemoryPreferenceStore
import io.github.lingqiqi5211.meowui.core.preference.PreferenceKey
import io.github.lingqiqi5211.meowui.preference.MeowPreferenceProvider
import io.github.lingqiqi5211.meowui.spi.LocalMeowOverlayRailHost
import io.github.lingqiqi5211.meowui.spi.MeowConfig
import io.github.lingqiqi5211.meowui.spi.MeowOverlayRailHostState
import io.github.lingqiqi5211.meowui.theme.MeowAppearance
import io.github.lingqiqi5211.meowui.theme.MeowNavigationTransition
import io.github.lingqiqi5211.meowui.theme.MeowTheme
import io.github.lingqiqi5211.meowui.theme.MeowThemeMode
import io.github.lingqiqi5211.meowui.theme.material.MaterialExpressiveSuite
import io.github.lingqiqi5211.meowui.theme.miuix.MiuixSuite
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Home
import top.yukonga.miuix.kmp.icon.symbol.HomeFill
import top.yukonga.miuix.kmp.icon.symbol.Settings
import top.yukonga.miuix.kmp.symbol.SymbolWeights
import top.yukonga.miuix.kmp.symbol.VariableSymbolPainter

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

    @Test
    fun searchOverlayOpensAndDismissesAcrossAllStyles() {
        val currentAppearance = mutableStateOf(appearance(MeowUiStyle.MaterialExpressive))
        var expanded by mutableStateOf(false)
        var query by mutableStateOf("rule")
        compose.setContent {
            MeowTheme(config = TestFullMeowConfig, appearance = currentAppearance.value) {
                MeowScaffold(
                    title = "Search overlay check",
                    actionItems =
                        listOf(
                            MeowTopBarAction.Icon(
                                icon = Icons.Rounded.Search,
                                contentDescription = "Open search",
                                onClick = { expanded = true },
                            ),
                        ),
                ) { padding ->
                    Column(Modifier.padding(padding)) {
                        MeowText("Page body")
                        MeowSearchOverlay(
                            query = query,
                            onQueryChange = { query = it },
                            expanded = expanded,
                            onExpandedChange = { expanded = it },
                            placeholder = "Search items",
                            cancelText = "Close search",
                            autoFocus = false,
                        ) { searchPadding ->
                            MeowText("Overlay result row", modifier = Modifier.padding(searchPadding))
                        }
                    }
                }
            }
        }

        val configs =
            listOf(
                appearance(MeowUiStyle.MaterialExpressive),
                appearance(MeowUiStyle.Miuix),
                MeowAppearance(
                    style = MeowUiStyle.Miuix,
                    themeMode = MeowThemeMode.Dark,
                    dynamicColor = false,
                    blurEnabled = true,
                    miuixGlassEnabled = true,
                ),
            )
        for (config in configs) {
            compose.runOnIdle {
                currentAppearance.value = config
                query = "rule"
                expanded = false
            }
            compose.waitForIdle()
            compose.onNodeWithContentDescription("Open search").performClick()
            compose.waitForIdle()
            compose.runOnIdle { assertTrue(expanded) }
            compose.onNodeWithText("Overlay result row").assertIsDisplayed()
            if (config.style == MeowUiStyle.Miuix && !config.miuixGlassEnabled) {
                compose.onNodeWithText("Close search").performClick()
            } else {
                compose.onNodeWithContentDescription("Close search").performClick()
            }
            compose.waitForIdle()
            compose.runOnIdle {
                assertFalse(expanded)
                assertEquals("", query)
            }
        }
    }

    @Test
    fun glassNavigationRailSwitchesPagesAndTogglesExpandedState() {
        val items =
            listOf(
                MeowNavigationItem("Home", Icons.Rounded.Home, pageTitle = "Home page"),
                MeowNavigationItem("Settings", Icons.Rounded.Settings, pageTitle = "Settings page"),
            )
        var railState: MeowNavigationRailState? = null
        compose.setContent {
            MeowTheme(
                config = TestFullMeowConfig,
                style = MeowUiStyle.Miuix,
                darkTheme = false,
                dynamicColor = false,
                blurEnabled = true,
                miuixGlassEnabled = true,
            ) {
                val remembered = rememberMeowNavigationRailState(initiallyExpanded = true)
                railState = remembered
                MeowNavigationScaffold(
                    items = items,
                    navigationRail = { selectedIndex, onSelect ->
                        MeowNavigationRail(
                            items = items,
                            selectedIndex = selectedIndex,
                            onItemSelected = onSelect,
                            state = remembered,
                            expandContentDescription = "Expand glass rail",
                            collapseContentDescription = "Collapse glass rail",
                        )
                    },
                ) { page, padding ->
                    Column(Modifier.padding(padding)) {
                        MeowText("Tab body $page")
                    }
                }
            }
        }

        compose.waitForIdle()
        assertTrue(compose.onAllNodesWithText("Home page").fetchSemanticsNodes().any { true })
        compose.onNodeWithText("Settings").performClick()
        compose.waitForIdle()
        val settingsTitles = compose.onAllNodesWithText("Settings page")
        assertTrue(settingsTitles.fetchSemanticsNodes().indices.any { settingsTitles[it].isDisplayed() })

        compose.onNodeWithContentDescription("Collapse glass rail").performClick()
        compose.waitForIdle()
        compose.runOnIdle { assertFalse(railState!!.isExpanded) }
        val homeCollapsed = compose.onNodeWithText("Home").getUnclippedBoundsInRoot()
        val settingsCollapsed = compose.onNodeWithText("Settings").getUnclippedBoundsInRoot()
        assertEquals(
            "Collapsed glass rail labels should align on one row: home=$homeCollapsed settings=$settingsCollapsed",
            homeCollapsed.top,
            settingsCollapsed.top,
        )

        compose.onNodeWithContentDescription("Expand glass rail").performClick()
        compose.waitForIdle()
        compose.runOnIdle { assertTrue(railState!!.isExpanded) }
        val homeExpanded = compose.onNodeWithText("Home").getUnclippedBoundsInRoot()
        val settingsExpanded = compose.onNodeWithText("Settings").getUnclippedBoundsInRoot()
        assertTrue(
            "Expanded glass rail labels should stack vertically: home=$homeExpanded settings=$settingsExpanded",
            settingsExpanded.top > homeExpanded.bottom,
        )
    }

    @Test
    fun glassNavigationRailCollapsesCleanlyAfterSwitchingFromMaterial() {
        val currentAppearance = mutableStateOf(appearance(MeowUiStyle.MaterialExpressive))
        val items =
            listOf(
                MeowNavigationItem("Home", Icons.Rounded.Home, pageTitle = "Home page"),
                MeowNavigationItem("Settings", Icons.Rounded.Settings, pageTitle = "Settings page"),
            )
        compose.setContent {
            MeowTheme(config = TestFullMeowConfig, appearance = currentAppearance.value) {
                val railState = rememberMeowNavigationRailState(initiallyExpanded = true)
                MeowNavHost(backStack = listOf("main")) {
                    MeowNavigationScaffold(
                        items = items,
                        navigationRail = { selectedIndex, onSelect ->
                            MeowNavigationRail(
                                items = items,
                                selectedIndex = selectedIndex,
                                onItemSelected = onSelect,
                                state = railState,
                                expandContentDescription = "Expand glass rail",
                                collapseContentDescription = "Collapse glass rail",
                            )
                        },
                    ) { page, padding ->
                        Column(Modifier.padding(padding)) {
                            MeowText("Tab body $page")
                        }
                    }
                }
            }
        }
        compose.waitForIdle()
        compose.runOnIdle {
            currentAppearance.value =
                MeowAppearance(
                    style = MeowUiStyle.Miuix,
                    themeMode = MeowThemeMode.Light,
                    dynamicColor = false,
                    blurEnabled = true,
                    miuixGlassEnabled = true,
                )
        }
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Collapse glass rail").performClick()
        compose.waitForIdle()
        val homeCollapsed = compose.onNodeWithText("Home").getUnclippedBoundsInRoot()
        val settingsCollapsed = compose.onNodeWithText("Settings").getUnclippedBoundsInRoot()
        assertEquals(
            "Collapsed glass rail labels after Material->Glass switch should align on one row: home=$homeCollapsed settings=$settingsCollapsed",
            homeCollapsed.top,
            settingsCollapsed.top,
        )
    }

    @Test
    fun adaptiveLayoutAtRootSurvivesMaterialToGlassSwitchAndRailCollapse() {
        val currentAppearance = mutableStateOf(appearance(MeowUiStyle.MaterialExpressive))
        val items =
            listOf(
                MeowNavigationItem("Home", Icons.Rounded.Home, pageTitle = "Home page"),
                MeowNavigationItem("Settings", Icons.Rounded.Settings, pageTitle = "Settings page"),
            )
        compose.setContent {
            MeowTheme(config = TestFullMeowConfig, appearance = currentAppearance.value) {
                val railState = rememberMeowNavigationRailState(initiallyExpanded = true)
                MeowAdaptiveLayout(
                    compactPane = MeowCompactPane.List,
                    listPane = {
                        MeowNavigationScaffold(
                            items = items,
                            navigationRail = { selectedIndex, onSelect ->
                                MeowNavigationRail(
                                    items = items,
                                    selectedIndex = selectedIndex,
                                    onItemSelected = onSelect,
                                    state = railState,
                                    expandContentDescription = "Expand glass rail",
                                    collapseContentDescription = "Collapse glass rail",
                                )
                            },
                        ) { page, padding ->
                            Column(Modifier.padding(padding)) {
                                MeowText("Adaptive body $page")
                            }
                        }
                    },
                    detailPane = { MeowText("Detail pane") },
                )
            }
        }
        compose.waitForIdle()
        compose.runOnIdle {
            currentAppearance.value =
                MeowAppearance(
                    style = MeowUiStyle.Miuix,
                    themeMode = MeowThemeMode.Light,
                    dynamicColor = false,
                    blurEnabled = true,
                    miuixGlassEnabled = true,
                )
        }
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Collapse glass rail").performClick()
        compose.waitForIdle()
        val homeCollapsed = compose.onNodeWithText("Home").getUnclippedBoundsInRoot()
        val settingsCollapsed = compose.onNodeWithText("Settings").getUnclippedBoundsInRoot()
        assertEquals(
            "MeowAdaptiveLayout at root must not break GlassNavigationRail collapse after theme switch: home=$homeCollapsed settings=$settingsCollapsed",
            homeCollapsed.top,
            settingsCollapsed.top,
        )
    }

    @Test
    fun persistentRailHostSupportsSecondaryItemsAcrossAllStyles() {
        val currentAppearance = mutableStateOf(appearance(MeowUiStyle.MaterialExpressive))
        var primaryIndex by mutableStateOf(0)
        var secondaryIndex by mutableStateOf(-1)
        val items =
            listOf(
                MeowNavigationItem("Home", Icons.Rounded.Home),
                MeowNavigationItem("Settings", Icons.Rounded.Settings),
            )
        val secondary =
            listOf(
                MeowNavigationItem("Appearance", Icons.Rounded.Search),
            )
        compose.setContent {
            MeowTheme(config = TestFullMeowConfig, appearance = currentAppearance.value) {
                val railState = rememberMeowNavigationRailState(initiallyExpanded = true)
                MeowPersistentRailHost(
                    rail = {
                        MeowNavigationRail(
                            items = items,
                            selectedIndex = primaryIndex,
                            onItemSelected = {
                                primaryIndex = it
                                secondaryIndex = -1
                            },
                            state = railState,
                            secondaryItems = secondary,
                            selectedSecondaryIndex = secondaryIndex,
                            onSecondaryItemSelected = {
                                primaryIndex = -1
                                secondaryIndex = it
                            },
                        )
                    },
                    modifier = Modifier.fillMaxSize(),
                ) {
                    MeowScaffold(title = if (secondaryIndex == 0) "Appearance" else "Home") { padding ->
                        Column(Modifier.padding(padding)) {
                            MeowText("Active $primaryIndex/$secondaryIndex")
                        }
                    }
                }
            }
        }
        val configs =
            listOf(
                appearance(MeowUiStyle.MaterialExpressive),
                appearance(MeowUiStyle.Miuix),
                MeowAppearance(
                    style = MeowUiStyle.Miuix,
                    themeMode = MeowThemeMode.Dark,
                    dynamicColor = false,
                    blurEnabled = true,
                    miuixGlassEnabled = true,
                ),
            )
        for (config in configs) {
            compose.runOnIdle {
                currentAppearance.value = config
                primaryIndex = 0
                secondaryIndex = -1
            }
            compose.waitForIdle()
            compose.onNodeWithText("Appearance").performClick()
            compose.waitForIdle()
            compose.runOnIdle {
                assertEquals(-1, primaryIndex)
                assertEquals(0, secondaryIndex)
            }
            compose.onNodeWithText("Settings").performClick()
            compose.waitForIdle()
            compose.runOnIdle {
                assertEquals(1, primaryIndex)
                assertEquals(-1, secondaryIndex)
            }
        }
    }

    @Test
    @Config(sdk = [33], qualifiers = "w1164dp-h777dp")
    fun persistentRailHostHidingRailForDualPanePreservesNavHostState() {
        var currentAppearance by mutableStateOf(
            MeowAppearance(
                style = MeowUiStyle.Miuix,
                themeMode = MeowThemeMode.Dark,
                dynamicColor = false,
                blurEnabled = true,
                miuixGlassEnabled = true,
            ),
        )
        var backStack by mutableStateOf(listOf("shell"))
        var shellIdentity: Any? = null
        val items = listOf(MeowNavigationItem("Home", Icons.Rounded.Home))
        val secondary = listOf(MeowNavigationItem("Dual pane", Icons.Rounded.Settings))

        compose.setContent {
            MeowTheme(config = TestFullMeowConfig, appearance = currentAppearance) {
                val railState = rememberMeowNavigationRailState(initiallyExpanded = true)
                val showRail = backStack.last() != "dual"
                MeowPersistentRailHost(
                    rail =
                        if (showRail) {
                            {
                                MeowNavigationRail(
                                    items = items,
                                    selectedIndex = if (backStack.last() == "shell") 0 else -1,
                                    onItemSelected = { backStack = listOf("shell") },
                                    state = railState,
                                    secondaryItems = secondary,
                                    selectedSecondaryIndex = -1,
                                    onSecondaryItemSelected = { backStack = listOf("shell", "dual") },
                                )
                            }
                        } else {
                            null
                        },
                    modifier = Modifier.fillMaxSize(),
                ) {
                    MeowNavHost(
                        backStack = backStack,
                        modifier = Modifier.fillMaxSize(),
                        onBack = { if (backStack.size > 1) backStack = backStack.dropLast(1) },
                        instantTransition = true,
                    ) { route ->
                        when (route) {
                            "shell" -> {
                                val token = remember { Any() }
                                SideEffect { shellIdentity = token }
                                MeowScaffold(title = "Shell") { padding ->
                                    Column(Modifier.padding(padding)) { MeowText("Shell Body") }
                                }
                            }

                            else -> {
                                MeowAdaptiveLayout(
                                    compactPane = MeowCompactPane.List,
                                    listPane = {
                                        MeowScaffold(
                                            title = "Dual List",
                                            onBackClick = { backStack = listOf("shell") },
                                        ) { padding ->
                                            Column(Modifier.padding(padding)) { MeowText("Dual List Body") }
                                        }
                                    },
                                    detailPane = {
                                        MeowScaffold(title = "Dual Detail") { padding ->
                                            Column(Modifier.padding(padding)) { MeowText("Dual Detail Body") }
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }

        val initialShell = compose.runOnIdle { shellIdentity }
        // 在 Glass 持久侧栏下切进独立双栏页（动态隐藏侧栏），不得崩溃且退出后保留底层 Shell 状态。
        compose.onNodeWithText("Dual pane").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Dual List Body").assertIsDisplayed()
        compose.onNodeWithText("Dual Detail Body").assertIsDisplayed()

        // 在双栏页内切换 Miuix <-> Miuix Glass，再返回 Shell。
        compose.runOnIdle {
            currentAppearance = currentAppearance.copy(miuixGlassEnabled = false)
        }
        compose.waitForIdle()
        compose.runOnIdle {
            currentAppearance = currentAppearance.copy(miuixGlassEnabled = true)
        }
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Back").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Shell Body").assertIsDisplayed()
        compose.runOnIdle {
            assertSame(initialShell, shellIdentity)
        }
    }

    @Test
    fun glassTopBarCascadingMenuOpensSubmenuAndSelectsLeaf() {
        var sortOption by mutableStateOf(0)
        var densityOption by mutableStateOf(0)
        compose.setContent {
            MeowTheme(
                config = TestFullMeowConfig,
                style = MeowUiStyle.Miuix,
                darkTheme = false,
                dynamicColor = false,
                blurEnabled = true,
                miuixGlassEnabled = true,
            ) {
                MeowScaffold(
                    title = "Glass Menu",
                    actionItems =
                        listOf(
                            MeowTopBarAction.Menu(
                                icon = Icons.Rounded.Settings,
                                contentDescription = "Display options",
                                collapseOnSelection = false,
                                groups =
                                    listOf(
                                        listOf(
                                            MeowMenuItem(
                                                text = "Sort by name",
                                                selected = sortOption == 0,
                                                onClick = { sortOption = 0 },
                                            ),
                                            MeowMenuItem(
                                                text = "Sort by status",
                                                selected = sortOption == 1,
                                                onClick = { sortOption = 1 },
                                            ),
                                        ),
                                        listOf(
                                            MeowMenuItem(
                                                text = "Density",
                                                children =
                                                    listOf(
                                                        MeowMenuItem(
                                                            text = "Comfortable",
                                                            selected = densityOption == 0,
                                                            onClick = { densityOption = 0 },
                                                        ),
                                                        MeowMenuItem(
                                                            text = "Compact",
                                                            selected = densityOption == 1,
                                                            onClick = { densityOption = 1 },
                                                        ),
                                                    ),
                                            ),
                                        ),
                                    ),
                            ),
                        ),
                ) { padding ->
                    Column(Modifier.padding(padding)) { MeowText("Menu host") }
                }
            }
        }

        compose.onNodeWithContentDescription("Display options").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Sort by status").assertIsDisplayed().performClick()
        compose.waitForIdle()
        compose.runOnIdle { assertEquals(1, sortOption) }

        compose.onNodeWithText("Density").assertIsDisplayed().performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Compact").assertIsDisplayed().performClick()
        compose.waitForIdle()
        compose.runOnIdle { assertEquals(1, densityOption) }
    }

    @Test
    fun navHostMarksCoveredRouteNotVisibleInMaterialAndMiuix() {
        val style = mutableStateOf(MeowUiStyle.MaterialExpressive)
        var backStack by mutableStateOf(listOf("root"))
        var rootVisible = true
        var pagerTabVisible = true
        var detailVisible = false
        val items =
            listOf(
                MeowNavigationItem("Home", Icons.Rounded.Home),
                MeowNavigationItem("Settings", Icons.Rounded.Settings),
            )
        compose.setContent {
            MeowTheme(config = TestFullMeowConfig, appearance = appearance(style.value)) {
                MeowNavHost(
                    backStack = backStack,
                    onBack = { if (backStack.size > 1) backStack = backStack.dropLast(1) },
                    instantTransition = true,
                ) { route ->
                    val visible = LocalMeowPageVisible.current
                    if (route == "root") {
                        SideEffect { rootVisible = visible }
                        MeowNavigationScaffold(items = items) { page, _ ->
                            if (page == 0) {
                                val tabVisible = LocalMeowPageVisible.current
                                SideEffect { pagerTabVisible = tabVisible }
                            }
                            MeowText("Root page $page")
                        }
                    } else {
                        SideEffect { detailVisible = visible }
                        MeowText("Detail route")
                    }
                }
            }
        }

        for (uiStyle in MeowUiStyle.entries) {
            compose.runOnIdle {
                style.value = uiStyle
                backStack = listOf("root")
            }
            compose.waitForIdle()
            compose.runOnIdle {
                assertTrue(rootVisible)
                assertTrue(pagerTabVisible)
            }

            compose.runOnIdle { backStack = listOf("root", "detail") }
            compose.waitForIdle()
            compose.runOnIdle {
                assertFalse(rootVisible)
                assertFalse(pagerTabVisible)
                assertTrue(detailVisible)
            }
        }
    }

    @Test
    fun materialPreferenceRowsKeepStateAcrossDarkLightSwitch() {
        var darkTheme by mutableStateOf(false)
        var switchChecked by mutableStateOf(true)
        var checkboxChecked by mutableStateOf(false)
        var sliderValue by mutableFloatStateOf(0.5f)
        var choice by mutableStateOf("Balanced")
        var clicks = 0
        var switchLeadingToken: Any? = null
        var actionLeadingToken: Any? = null
        var actionTrailingToken: Any? = null

        compose.setContent {
            MeowTheme(
                config = TestFullMeowConfig,
                style = MeowUiStyle.MaterialExpressive,
                darkTheme = darkTheme,
                dynamicColor = false,
            ) {
                MeowScaffold(title = "Preferences") { padding ->
                    Column(Modifier.padding(padding)) {
                        MeowPreferenceSection(title = "Controls") {
                            switch(
                                id = "sw",
                                title = "Toggle switch",
                                checked = switchChecked,
                                leading = {
                                    val token = remember { Any() }
                                    SideEffect { switchLeadingToken = token }
                                },
                                onCheckedChange = { switchChecked = it },
                            )
                            checkbox(
                                id = "cb",
                                title = "Toggle checkbox",
                                checked = checkboxChecked,
                                onCheckedChange = { checkboxChecked = it },
                            )
                            slider(
                                id = "sl",
                                title = "Intensity",
                                value = sliderValue,
                                onValueChange = { sliderValue = it },
                                valueText = { "${(it * 100).toInt()}%" },
                            )
                            choice(
                                id = "ch",
                                title = "Mode",
                                value = choice,
                                options = listOf("Balanced", "Turbo"),
                                onValueChange = { choice = it },
                            )
                            action(
                                id = "act",
                                title = "Run action",
                                leading = {
                                    val token = remember { Any() }
                                    SideEffect { actionLeadingToken = token }
                                },
                                trailing = {
                                    val token = remember { Any() }
                                    SideEffect { actionTrailingToken = token }
                                },
                                onClick = { clicks++ },
                            )
                        }
                    }
                }
            }
        }

        val initialSwitchLeading = compose.runOnIdle { checkNotNull(switchLeadingToken) }
        val initialActionLeading = compose.runOnIdle { checkNotNull(actionLeadingToken) }
        val initialActionTrailing = compose.runOnIdle { checkNotNull(actionTrailingToken) }
        compose.onNodeWithText("Toggle switch").assertIsDisplayed().performClick()
        compose.onNodeWithText("Toggle checkbox").assertIsDisplayed().performClick()
        compose.onNodeWithText("Run action").assertIsDisplayed().performClick()
        compose.waitForIdle()
        compose.runOnIdle {
            assertFalse(switchChecked)
            assertTrue(checkboxChecked)
            assertEquals(1, clicks)
            darkTheme = true
        }
        compose.waitForIdle()
        compose.onNodeWithText("50%").assertIsDisplayed()
        compose.onNodeWithText("Balanced").assertIsDisplayed()
        compose.runOnIdle {
            assertSame(initialSwitchLeading, switchLeadingToken)
            assertSame(initialActionLeading, actionLeadingToken)
            assertSame(initialActionTrailing, actionTrailingToken)
        }
        compose.onNodeWithText("Toggle switch").performClick()
        compose.onNodeWithText("Run action").performClick()
        compose.waitForIdle()
        compose.runOnIdle {
            assertTrue(switchChecked)
            assertTrue(checkboxChecked)
            assertEquals(2, clicks)
            darkTheme = false
        }
        compose.waitForIdle()
        compose.onNodeWithText("Toggle switch").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [33], qualifiers = "w1164dp-h777dp")
    fun bottomSheetRendersWithMaxWidthAcrossAllStylesOnTablet() {
        val currentAppearance = mutableStateOf(appearance(MeowUiStyle.MaterialExpressive))
        var showSheet by mutableStateOf(true)
        var closeClicks = 0

        compose.setContent {
            MeowTheme(config = TestFullMeowConfig, appearance = currentAppearance.value) {
                MeowScaffold(title = "Sheet Host") { padding ->
                    Column(Modifier.padding(padding)) {
                        MeowText("Host body")
                    }
                    MeowBottomSheet(
                        show = showSheet,
                        title = "Tablet Sheet",
                        onDismissRequest = { showSheet = false },
                    ) {
                        MeowPreferenceSection(title = "Sheet section") {
                            action(
                                id = "sheetClose",
                                title = "Close action",
                                modifier = Modifier.testTag("sheet.close"),
                                onClick = { closeClicks++ },
                            )
                        }
                    }
                }
            }
        }

        val configs =
            listOf(
                appearance(MeowUiStyle.MaterialExpressive),
                appearance(MeowUiStyle.Miuix),
                MeowAppearance(
                    style = MeowUiStyle.Miuix,
                    themeMode = MeowThemeMode.Light,
                    dynamicColor = false,
                    blurEnabled = true,
                    miuixGlassEnabled = true,
                ),
            )
        for (config in configs) {
            compose.runOnIdle {
                currentAppearance.value = config
                showSheet = true
            }
            compose.waitForIdle()
            val closeNode = compose.onNodeWithTag("sheet.close")
            closeNode.assertIsDisplayed()
            val bounds = closeNode.getUnclippedBoundsInRoot()
            assertTrue(
                "BottomSheet content width must stay within 640dp on tablet for $config: width=${bounds.width}",
                bounds.width <= 640.dp,
            )
            closeNode.performClick()
            compose.waitForIdle()
        }
        compose.runOnIdle { assertEquals(configs.size, closeClicks) }
    }

    @Test
    fun navigationTransitionModesSupportThemeConfigAndExplicitOverride() {
        val currentAppearance =
            mutableStateOf(
                appearance(MeowUiStyle.Miuix).copy(
                    navigationTransition = MeowNavigationTransition.Instant,
                ),
            )
        var overrideTransition by mutableStateOf<MeowNavigationTransition?>(null)
        lateinit var selection: MeowNavigationSelection

        compose.setContent {
            MeowTheme(config = TestFullMeowConfig, appearance = currentAppearance.value) {
                val pagerState = rememberPagerState(pageCount = { 4 })
                selection = rememberMeowNavigationSelection(pagerState, transition = overrideTransition)
                MeowNavigationPager(selection) { page ->
                    Box(Modifier.fillMaxSize()) {
                        MeowText("Page $page")
                    }
                }
            }
        }

        // Instant jumps directly without fading alpha.
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        compose.runOnIdle { selection.select(3) }
        compose.mainClock.advanceTimeBy(32)
        compose.runOnIdle {
            assertEquals(3, selection.index)
            assertEquals(3, selection.pagerState.currentPage)
            assertEquals(1f, selection.jumpAlpha.value, 0.001f)
            assertFalse(selection.selecting)
        }

        // Fade dips jumpAlpha while jumping and restores to 1f upon settling.
        compose.mainClock.autoAdvance = true
        compose.runOnIdle {
            currentAppearance.value =
                currentAppearance.value.copy(navigationTransition = MeowNavigationTransition.Fade)
        }
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        compose.runOnIdle {
            assertEquals(MeowNavigationTransition.Fade, selection.transition)
            selection.select(0)
        }
        compose.mainClock.advanceTimeByFrame()
        compose.mainClock.advanceTimeBy(48)
        compose.runOnIdle {
            assertTrue(
                "Fade transition should dip alpha mid-jump (alpha=${selection.jumpAlpha.value})",
                selection.jumpAlpha.value < 0.99f,
            )
        }
        compose.mainClock.advanceTimeBy(500)
        compose.runOnIdle {
            assertEquals(0, selection.index)
            assertEquals(0, selection.pagerState.currentPage)
            assertEquals(1f, selection.jumpAlpha.value, 0.001f)
            assertFalse(selection.selecting)
        }

        // Slide smoothly animates across pages while keeping alpha at 1f.
        compose.mainClock.autoAdvance = true
        compose.runOnIdle {
            currentAppearance.value =
                currentAppearance.value.copy(navigationTransition = MeowNavigationTransition.Slide)
        }
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        compose.runOnIdle {
            assertEquals(MeowNavigationTransition.Slide, selection.transition)
            selection.select(3)
        }
        compose.mainClock.advanceTimeByFrame()
        compose.mainClock.advanceTimeBy(64)
        compose.runOnIdle {
            assertEquals(1f, selection.jumpAlpha.value, 0.001f)
            assertTrue(selection.selecting)
        }
        compose.mainClock.advanceTimeBy(1_000)
        compose.runOnIdle {
            assertEquals(3, selection.index)
            assertEquals(3, selection.pagerState.currentPage)
            assertEquals(1f, selection.jumpAlpha.value, 0.001f)
            assertFalse(selection.selecting)
        }

        // Explicit transition parameter overrides theme MeowAppearance.navigationTransition.
        compose.mainClock.autoAdvance = true
        compose.runOnIdle {
            currentAppearance.value =
                currentAppearance.value.copy(navigationTransition = MeowNavigationTransition.Fade)
            overrideTransition = MeowNavigationTransition.Instant
        }
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        compose.runOnIdle {
            assertEquals(MeowNavigationTransition.Instant, selection.transition)
            selection.select(1)
        }
        compose.mainClock.advanceTimeBy(32)
        compose.runOnIdle {
            assertEquals(1, selection.index)
            assertEquals(1, selection.pagerState.currentPage)
            assertEquals(1f, selection.jumpAlpha.value, 0.001f)
            assertFalse(selection.selecting)
        }
    }

    @Test
    @Config(sdk = [33], qualifiers = "w1164dp-h777dp")
    fun pureClassicMiuixPersistentRailHostSupportsRootScaffoldAnchoredMenu() {
        val pureClassicConfig =
            MeowConfig(
                material = MaterialExpressiveSuite(),
                miuix = MiuixSuite(),
            )
        val items =
            listOf(
                MeowNavigationItem("Home", Icons.Rounded.Home),
                MeowNavigationItem("Settings", Icons.Rounded.Settings),
            )
        var selected by mutableStateOf(0)
        var menuClicks = 0

        compose.setContent {
            MeowTheme(
                config = pureClassicConfig,
                appearance = appearance(MeowUiStyle.Miuix),
            ) {
                MeowPersistentRailHost(
                    rail = {
                        MeowNavigationRail(
                            items = items,
                            selectedIndex = selected,
                            onItemSelected = { selected = it },
                        )
                    },
                ) {
                    MeowScaffold(
                        title = "Classic Rail Host",
                        actionItems =
                            listOf(
                                MeowTopBarAction.Menu(
                                    icon = Icons.Rounded.MoreVert,
                                    contentDescription = "Open menu",
                                    items =
                                        listOf(
                                            MeowMenuItem(
                                                text = "Menu action",
                                                onClick = { menuClicks++ },
                                            ),
                                        ),
                                ),
                            ),
                    ) { padding ->
                        Column(Modifier.padding(padding)) {
                            MeowText("Body content")
                        }
                    }
                }
            }
        }

        compose.onNodeWithContentDescription("Open menu").assertIsDisplayed().performClick()
        compose.onNodeWithText("Menu action").assertIsDisplayed().performClick()
        compose.runOnIdle { assertEquals(1, menuClicks) }
    }

    @Test
    fun hiddenOverlayRailHostReadsLiveInsetUntilFirstVisibleThenFreezes() {
        var liveStart = 262.dp
        var liveSearchTop = 64.dp
        var hidden = true
        val parent =
            MeowOverlayRailHostState().apply {
                overlayStartDp = { liveStart }
                searchTopDp = { liveSearchTop }
            }
        val child = parent.whenHidden { hidden }

        // 从未可见过（如进程重建后停在子页）时必须回退实时值，且不记作冻结缓存。
        assertEquals(262.dp, child.overlayStartDp())
        assertEquals(64.dp, child.searchTopDp())

        liveStart = 120.dp
        liveSearchTop = 44.dp
        assertEquals(120.dp, child.overlayStartDp())
        assertEquals(44.dp, child.searchTopDp())

        // 首次可见后记录实时值，此后再次隐藏才冻结。
        hidden = false
        assertEquals(120.dp, child.overlayStartDp())
        assertEquals(44.dp, child.searchTopDp())

        hidden = true
        liveStart = 262.dp
        liveSearchTop = 64.dp
        assertEquals(120.dp, child.overlayStartDp())
        assertEquals(44.dp, child.searchTopDp())

        // 在 MeowNavHost 直接以两层栈（模拟重建后停在子页）组合时，底层页也能读到实时侧栏边距而非 0.dp。
        var rootRailStart = 0.dp
        compose.setContent {
            MeowTheme(config = TestFullMeowConfig, appearance = appearance(MeowUiStyle.Miuix)) {
                CompositionLocalProvider(LocalMeowOverlayRailHost provides parent) {
                    MeowNavHost(backStack = listOf("root", "detail")) { route ->
                        val host = LocalMeowOverlayRailHost.current
                        if (route == "root" && host != null) {
                            SideEffect { rootRailStart = host.overlayStartDp() }
                        }
                        MeowText(route)
                    }
                }
            }
        }
        compose.waitForIdle()
        compose.runOnIdle { assertEquals(262.dp, rootRailStart) }
    }

    @Test
    @Config(sdk = [33], qualifiers = "w960dp-h700dp")
    fun adaptiveLayoutInsideNarrowBoxOnWideWindowNeverComposesDualPaneOnFirstFrame() {
        var detailComposed = false
        compose.setContent {
            MeowTheme(config = TestFullMeowConfig, appearance = appearance(MeowUiStyle.MaterialExpressive)) {
                Box(modifier = Modifier.width(500.dp).fillMaxHeight()) {
                    MeowAdaptiveLayout(
                        compactPane = MeowCompactPane.List,
                        listPane = { MeowText("Compact list") },
                        detailPane = {
                            SideEffect { detailComposed = true }
                            MeowText("Detail pane")
                        },
                    )
                }
            }
        }
        compose.waitForIdle()
        compose.onNodeWithText("Compact list").assertIsDisplayed()
        compose.runOnIdle {
            assertFalse("MeowAdaptiveLayout inside a 500dp box must never compose dual pane on frame 0", detailComposed)
        }
    }

    @Test
    @Config(sdk = [33], qualifiers = "w1164dp-h777dp")
    fun materialNavigationRailDoesNotDuplicateLabelInContentDescription() {
        val items =
            listOf(
                MeowNavigationItem("Home", Icons.Rounded.Home, modifier = Modifier.testTag("mat.rail.home")),
                MeowNavigationItem("Settings", Icons.Rounded.Settings),
            )
        compose.setContent {
            MeowTheme(config = TestFullMeowConfig, appearance = appearance(MeowUiStyle.MaterialExpressive)) {
                MeowNavigationRail(
                    items = items,
                    selectedIndex = 0,
                    onItemSelected = {},
                )
            }
        }
        val node = compose.onNodeWithTag("mat.rail.home").fetchSemanticsNode()
        val descriptions = node.config.getOrElseNullable(SemanticsProperties.ContentDescription) { null }
        assertTrue(
            "Material rail item already renders visible label text and should not duplicate it in contentDescription: $descriptions",
            descriptions.isNullOrEmpty(),
        )
    }

    @Test
    fun preferenceRowMaterialOnlyIconHasZeroIndentInMiuixAndShiftsTitleInMaterial() {
        val style = mutableStateOf(MeowUiStyle.Miuix)
        compose.setContent {
            MeowTheme(config = TestFullMeowConfig, appearance = appearance(style.value)) {
                MeowPreferenceSection {
                    action(
                        id = "plain",
                        title = "Plain row",
                        onClick = {},
                    )
                    action(
                        id = "matOnly",
                        title = "Material icon row",
                        icon = meowIcon(material = Icons.Rounded.Settings),
                        onClick = {},
                    )
                    action(
                        id = "both",
                        title = "Dual icon row",
                        icon = meowIcon(material = Icons.Rounded.Settings, miuix = MiuixIcons.Symbol.Settings),
                        onClick = {},
                    )
                }
            }
        }
        val miuixPlainLeft = compose.onNodeWithText("Plain row", useUnmergedTree = true).getUnclippedBoundsInRoot().left
        val miuixMatOnlyLeft =
            compose.onNodeWithText("Material icon row", useUnmergedTree = true).getUnclippedBoundsInRoot().left
        val miuixBothLeft = compose.onNodeWithText("Dual icon row", useUnmergedTree = true).getUnclippedBoundsInRoot().left
        assertEquals(
            "Material-only icon must not leave placeholder indent in Miuix",
            miuixPlainLeft,
            miuixMatOnlyLeft,
        )
        assertTrue(
            "Dual-theme icon must shift Miuix row title (plain=$miuixPlainLeft, dual=$miuixBothLeft)",
            miuixBothLeft > miuixPlainLeft + 16.dp,
        )

        compose.runOnIdle { style.value = MeowUiStyle.MaterialExpressive }
        compose.waitForIdle()
        val matPlainLeft = compose.onNodeWithText("Plain row", useUnmergedTree = true).getUnclippedBoundsInRoot().left
        val matIconRowLeft =
            compose.onNodeWithText("Material icon row", useUnmergedTree = true).getUnclippedBoundsInRoot().left
        val matBothLeft = compose.onNodeWithText("Dual icon row", useUnmergedTree = true).getUnclippedBoundsInRoot().left
        assertTrue(
            "Material-only icon must render leading icon in Material (plain=$matPlainLeft, icon=$matIconRowLeft)",
            matIconRowLeft > matPlainLeft + 16.dp,
        )
        assertEquals(
            "Material-only icon and dual-theme icon should align titles identically in Material",
            matIconRowLeft,
            matBothLeft,
        )
    }

    @Test
    fun miuixSymbolIconFollowsSuiteWeightAndCachesImageVectors() {
        val customWeightConfig =
            MeowConfig(
                material = MaterialExpressiveSuite(),
                miuix = MiuixSuite(symbolWeight = SymbolWeights.Medium),
            )
        val defaultWeightSpec = meowIcon(material = Icons.Outlined.Home, miuix = MiuixIcons.Symbol.Home)
        val overrideWeightSpec =
            meowIcon(
                material = Icons.Rounded.Home,
                miuix = MiuixIcons.Symbol.Home,
                miuixWeight = SymbolWeights.Demibold,
            )

        var defaultPainterWeight = 0f
        var overridePainterWeight = 0f
        var vectorA1: ImageVector? = null
        var vectorA2: ImageVector? = null
        var vectorHeavy: ImageVector? = null

        compose.setContent {
            MeowTheme(config = customWeightConfig, appearance = appearance(MeowUiStyle.Miuix)) {
                val defaultSource = defaultWeightSpec.resolveCurrentRequired()
                val overrideSource = overrideWeightSpec.resolveCurrentRequired()
                val defaultPainter = defaultSource.rememberPainter() as VariableSymbolPainter
                val overridePainter = overrideSource.rememberPainter() as VariableSymbolPainter
                defaultPainterWeight = defaultPainter.weight
                overridePainterWeight = overridePainter.weight
                vectorA1 = defaultSource.rememberImageVector()
                vectorA2 = defaultWeightSpec.resolveCurrentRequired().rememberImageVector()
                vectorHeavy = overrideSource.rememberImageVector()
            }
        }
        compose.runOnIdle {
            assertEquals(SymbolWeights.Medium, defaultPainterWeight, 0.001f)
            assertEquals(SymbolWeights.Demibold, overridePainterWeight, 0.001f)
            assertSame("Repeated symbol vector lookup should reuse bounded cache entry", vectorA1, vectorA2)
            assertNotSame("Distinct symbol weights should cache distinct ImageVectors", vectorA1, vectorHeavy)
        }
    }

    @Test
    fun navigationItemSelectedIconNeverLeaksAcrossThemes() {
        val matOnlySelected =
            MeowNavigationItem(
                label = "Home",
                icon = meowIcon(material = Icons.Outlined.Home, miuix = MiuixIcons.Symbol.Home),
                // 仅提供 Material 的选中态图标，Miuix 应保持其普通图标而不被 Material 图标覆盖。
                selectedIcon = meowIcon(material = Icons.Rounded.Home),
            )
        val bothSelected =
            MeowNavigationItem(
                label = "Home",
                icon = meowIcon(material = Icons.Outlined.Home, miuix = MiuixIcons.Symbol.Home),
                selectedIcon = meowIcon(material = Icons.Rounded.Home, miuix = MiuixIcons.Symbol.HomeFill),
            )
        val style = mutableStateOf(MeowUiStyle.MaterialExpressive)
        var unselectedSource: MeowIconSource? = null
        var selectedSource: MeowIconSource? = null
        var bothSelectedSource: MeowIconSource? = null
        compose.setContent {
            MeowTheme(config = TestFullMeowConfig, appearance = appearance(style.value)) {
                unselectedSource = matOnlySelected.resolveIcon(selected = false)
                selectedSource = matOnlySelected.resolveIcon(selected = true)
                bothSelectedSource = bothSelected.resolveIcon(selected = true)
                MeowIcon(
                    icon = meowIcon(material = Icons.Rounded.Home),
                    contentDescription = "Material only standalone icon",
                )
            }
        }
        compose.onNodeWithContentDescription("Material only standalone icon").assertIsDisplayed()
        compose.runOnIdle {
            assertEquals(Icons.Outlined.Home.asMeowIconSource(), unselectedSource)
            assertEquals(Icons.Rounded.Home.asMeowIconSource(), selectedSource)
            assertEquals(Icons.Rounded.Home.asMeowIconSource(), bothSelectedSource)
        }

        compose.runOnIdle { style.value = MeowUiStyle.Miuix }
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Material only standalone icon").assertDoesNotExist()
        compose.runOnIdle {
            assertEquals(MiuixIcons.Symbol.Home.asMeowIconSource(), unselectedSource)
            assertEquals(
                "Miuix selectedIcon was omitted, so selected state must keep Miuix base icon",
                MiuixIcons.Symbol.Home.asMeowIconSource(),
                selectedSource,
            )
            assertEquals(MiuixIcons.Symbol.HomeFill.asMeowIconSource(), bothSelectedSource)
        }
    }

    @Test
    fun positionalMiuixSymbolFillsBothClassicAndGlassSlots() {
        val symbol = MiuixIcons.Symbol.Home.asMeowIconSource()

        val both = meowIcon(Icons.Outlined.Home, MiuixIcons.Symbol.Home)
        assertEquals(symbol, both.miuix)
        assertEquals(symbol, both.miuixGlass)

        val glassOnly = meowGlassIcon(Icons.Outlined.Home, MiuixIcons.Symbol.Home)
        assertEquals(null, glassOnly.miuix)
        assertEquals(symbol, glassOnly.miuixGlass)
    }

    @Test
    fun glassSpecificIconIsUsedOnlyWhileGlassIsActive() {
        val rendered = mutableSetOf<String>()
        val spec =
            MeowIconSpec(
                miuix = RecordingIconSource("classic", rendered),
                miuixGlass = RecordingIconSource("glass", rendered),
            )
        val item = MeowNavigationItem(label = "Home", icon = spec)
        var current by mutableStateOf(appearance(MeowUiStyle.Miuix))
        compose.setContent {
            MeowTheme(config = TestFullMeowConfig, appearance = current) {
                MeowIcon(icon = spec, contentDescription = "Icon")
                item.resolveIcon(selected = false).rememberImageVector()
            }
        }
        compose.runOnIdle {
            assertEquals(setOf("classic.painter", "classic.vector"), rendered)
            rendered.clear()
            current = current.copy(blurEnabled = true, miuixGlassEnabled = true)
        }
        compose.runOnIdle { assertEquals(setOf("glass.painter", "glass.vector"), rendered) }
    }

    @Test
    fun floatingBarRendersSelectedIcon() {
        val rendered = mutableSetOf<String>()
        val items =
            listOf(
                MeowNavigationItem(
                    label = "Home",
                    icon = MeowIconSpec.same(RecordingIconSource("normal", rendered)),
                    selectedIcon = MeowIconSpec.same(RecordingIconSource("selected", rendered)),
                ),
            )
        compose.setContent {
            MeowTheme(config = TestFullMeowConfig, appearance = appearance(MeowUiStyle.Miuix)) {
                MeowNavigationBar(
                    items = items,
                    selectedIndex = 0,
                    onItemSelected = {},
                    style = MeowNavigationBarStyle.Floating,
                )
            }
        }
        compose.runOnIdle { assertEquals(setOf("normal.painter", "selected.painter"), rendered) }
    }

    /** 记录实际被组件取用的图标及取用方式。 */
    private class RecordingIconSource(
        private val name: String,
        private val rendered: MutableSet<String>,
    ) : MeowIconSource {
        private val delegate = Icons.Rounded.Home.asMeowIconSource()

        @Composable
        override fun rememberPainter(): Painter {
            SideEffect { rendered += "$name.painter" }
            return delegate.rememberPainter()
        }

        @Composable
        override fun rememberImageVector(): ImageVector {
            SideEffect { rendered += "$name.vector" }
            return delegate.rememberImageVector()
        }
    }

    private fun appearance(style: MeowUiStyle) =
        MeowAppearance(
            style = style,
            themeMode = MeowThemeMode.Light,
            dynamicColor = false,
            blurEnabled = false,
        )
}
