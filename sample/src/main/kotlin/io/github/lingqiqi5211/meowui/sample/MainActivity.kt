package io.github.lingqiqi5211.meowui.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ViewSidebar
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewSidebar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.color.MeowColorExtension
import io.github.lingqiqi5211.meowui.component.MeowActionPreference
import io.github.lingqiqi5211.meowui.component.MeowAlertDialog
import io.github.lingqiqi5211.meowui.component.MeowAlertStyle
import io.github.lingqiqi5211.meowui.component.MeowAppearancePage
import io.github.lingqiqi5211.meowui.component.MeowBottomSheet
import io.github.lingqiqi5211.meowui.component.MeowColorPaletteDialog
import io.github.lingqiqi5211.meowui.component.MeowColorPaletteMode
import io.github.lingqiqi5211.meowui.component.MeowEmptyState
import io.github.lingqiqi5211.meowui.component.MeowFab
import io.github.lingqiqi5211.meowui.component.MeowLoadingDialog
import io.github.lingqiqi5211.meowui.component.MeowMenuCascade
import io.github.lingqiqi5211.meowui.component.MeowMenuItem
import io.github.lingqiqi5211.meowui.component.MeowMultiChoiceDialog
import io.github.lingqiqi5211.meowui.component.MeowNavHost
import io.github.lingqiqi5211.meowui.component.MeowNavigationBarStyle
import io.github.lingqiqi5211.meowui.component.MeowNavigationItem
import io.github.lingqiqi5211.meowui.component.MeowNavigationRail
import io.github.lingqiqi5211.meowui.component.MeowNavigationScaffold
import io.github.lingqiqi5211.meowui.component.MeowNavigationSelection
import io.github.lingqiqi5211.meowui.component.MeowPersistentRailHost
import io.github.lingqiqi5211.meowui.component.MeowPreferenceItemContainer
import io.github.lingqiqi5211.meowui.component.MeowPreferenceSection
import io.github.lingqiqi5211.meowui.component.MeowPullToRefresh
import io.github.lingqiqi5211.meowui.component.MeowSearchOverlay
import io.github.lingqiqi5211.meowui.component.MeowSingleChoiceDialog
import io.github.lingqiqi5211.meowui.component.MeowSnackbarResult
import io.github.lingqiqi5211.meowui.component.MeowTextInputDialog
import io.github.lingqiqi5211.meowui.component.MeowTopBarAction
import io.github.lingqiqi5211.meowui.component.MeowWindowWidth
import io.github.lingqiqi5211.meowui.component.meowIcon
import io.github.lingqiqi5211.meowui.component.rememberMeowNavigationRailState
import io.github.lingqiqi5211.meowui.component.rememberMeowNavigationSelection
import io.github.lingqiqi5211.meowui.component.rememberMeowSnackbarState
import io.github.lingqiqi5211.meowui.core.preference.InMemoryPreferenceStore
import io.github.lingqiqi5211.meowui.floatingbar.MeowFloatingBarExtension
import io.github.lingqiqi5211.meowui.preference.MeowPreferenceProvider
import io.github.lingqiqi5211.meowui.preference.rememberMeowAppearanceState
import io.github.lingqiqi5211.meowui.preference.rememberMeowPreferenceValue
import io.github.lingqiqi5211.meowui.setMeowContent
import io.github.lingqiqi5211.meowui.spi.MeowConfig
import io.github.lingqiqi5211.meowui.theme.MeowAppearance
import io.github.lingqiqi5211.meowui.theme.MeowTheme
import io.github.lingqiqi5211.meowui.theme.material.MaterialExpressiveSuite
import io.github.lingqiqi5211.meowui.theme.material.MaterialSuiteOptions
import io.github.lingqiqi5211.meowui.theme.miuix.MiuixSuiteOptions
import io.github.lingqiqi5211.meowui.theme.miuix.glass.MiuixGlassSuite
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Add
import top.yukonga.miuix.kmp.icon.symbol.Folder
import top.yukonga.miuix.kmp.icon.symbol.FolderFill
import top.yukonga.miuix.kmp.icon.symbol.Home
import top.yukonga.miuix.kmp.icon.symbol.HomeFill
import top.yukonga.miuix.kmp.icon.symbol.Info
import top.yukonga.miuix.kmp.icon.symbol.LeftSplitScreen
import top.yukonga.miuix.kmp.icon.symbol.LeftSplitScreenFill
import top.yukonga.miuix.kmp.icon.symbol.More
import top.yukonga.miuix.kmp.icon.symbol.Refresh
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.icon.symbol.Settings
import top.yukonga.miuix.kmp.icon.symbol.SettingsFill
import top.yukonga.miuix.kmp.icon.symbol.Sidebar
import top.yukonga.miuix.kmp.icon.symbol.Theme
import top.yukonga.miuix.kmp.icon.symbol.Tune
import top.yukonga.miuix.kmp.icon.symbol.Widget
import top.yukonga.miuix.kmp.symbol.SymbolWeights

internal val SampleMeowConfig =
    MeowConfig(
        material =
            MaterialExpressiveSuite(
                exposedOptions =
                    setOf(
                        MaterialSuiteOptions.AmoledDark,
                        MaterialSuiteOptions.ExpressiveMotion,
                    ),
            ),
        miuix =
            MiuixGlassSuite(
                exposedOptions =
                    setOf(
                        MiuixSuiteOptions.MonetEnabled,
                        MiuixSuiteOptions.OverscrollBounce,
                    ),
            ),
        color = MeowColorExtension(),
        floatingBar = MeowFloatingBarExtension(),
    )

@Stable
private class SampleAppearanceHolder(
    initial: MeowAppearance,
    onChange: (MeowAppearance) -> Unit,
) {
    var current by mutableStateOf(initial)
    var onChange: (MeowAppearance) -> Unit = onChange
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setMeowContent {
            val store = remember { InMemoryPreferenceStore() }
            MeowPreferenceProvider(store) {
                val (appearance, setAppearance) =
                    rememberMeowAppearanceState(
                        config = SampleMeowConfig,
                        keys = SamplePreferences.Appearance,
                    )
                val appearanceHolder = remember { SampleAppearanceHolder(appearance, setAppearance) }
                appearanceHolder.current = appearance
                appearanceHolder.onChange = setAppearance
                val appContent: @Composable () -> Unit =
                    remember(appearanceHolder) {
                        { MeowSampleApp(appearanceHolder = appearanceHolder) }
                    }
                MeowTheme(
                    appearance = appearance,
                    config = SampleMeowConfig,
                    content = appContent,
                )
            }
        }
    }
}

private sealed interface SampleRoute {
    data object Shell : SampleRoute

    data object Appearance : SampleRoute

    data object DualPaneDemo : SampleRoute

    data class RuleDetail(val index: Int) : SampleRoute
}

private val SampleBackStackSaver =
    listSaver<MutableState<List<SampleRoute>>, String>(
        save = { state ->
            state.value.map { route ->
                when (route) {
                    SampleRoute.Shell -> "shell"
                    SampleRoute.Appearance -> "appearance"
                    SampleRoute.DualPaneDemo -> "dual-pane"
                    is SampleRoute.RuleDetail -> "rule/${route.index}"
                }
            }
        },
        restore = { encoded ->
            val restored =
                encoded.mapNotNull { key ->
                    when {
                        key == "shell" -> SampleRoute.Shell
                        key == "appearance" -> SampleRoute.Appearance
                        key == "dual-pane" -> SampleRoute.DualPaneDemo
                        key.startsWith("rule/") -> key.removePrefix("rule/").toIntOrNull()?.let(SampleRoute::RuleDetail)
                        else -> null
                    }
                }
            mutableStateOf(restored.ifEmpty { listOf(SampleRoute.Shell) })
        },
    )

@Composable
private fun MeowSampleApp(appearanceHolder: SampleAppearanceHolder) {
    val floatingLabels by rememberMeowPreferenceValue(SamplePreferences.FloatingBarLabels)
    val currentFloatingLabels by rememberUpdatedState(floatingLabels)
    val predictiveBackEnabled by remember(appearanceHolder) {
        derivedStateOf { appearanceHolder.current.predictiveBackEnabled }
    }

    val navigationItems =
        remember {
            listOf(
                MeowNavigationItem(
                    label = "Components",
                    icon = meowIcon(material = Icons.Outlined.Home, miuix = MiuixIcons.Symbol.Home),
                    selectedIcon = meowIcon(material = Icons.Rounded.Home, miuix = MiuixIcons.Symbol.HomeFill),
                    pageTitle = "MeowUI",
                ),
                MeowNavigationItem(
                    label = "Overlays",
                    icon = meowIcon(material = Icons.Outlined.Apps, miuix = MiuixIcons.Symbol.Widget),
                    selectedIcon =
                        meowIcon(
                            material = Icons.Rounded.Apps,
                            miuix = MiuixIcons.Symbol.Widget,
                            miuixWeight = SymbolWeights.Demibold,
                        ),
                    badge = "4",
                    pageTitle = "Overlays",
                ),
                MeowNavigationItem(
                    label = "List",
                    icon = meowIcon(material = Icons.Outlined.Folder, miuix = MiuixIcons.Symbol.Folder),
                    selectedIcon = meowIcon(material = Icons.Rounded.Folder, miuix = MiuixIcons.Symbol.FolderFill),
                    pageTitle = "Lazy List",
                ),
                MeowNavigationItem(
                    label = "Settings",
                    icon = meowIcon(material = Icons.Outlined.Settings, miuix = MiuixIcons.Symbol.Settings),
                    selectedIcon = meowIcon(material = Icons.Rounded.Settings, miuix = MiuixIcons.Symbol.SettingsFill),
                    pageTitle = "Settings",
                ),
            )
        }
    val secondaryItems =
        remember {
            listOf(
                MeowNavigationItem(
                    label = "Appearance",
                    icon = meowIcon(material = Icons.Outlined.Palette, miuix = MiuixIcons.Symbol.Theme),
                ),
                MeowNavigationItem(
                    label = "Dual pane",
                    icon = meowIcon(material = Icons.Outlined.ViewSidebar, miuix = MiuixIcons.Symbol.LeftSplitScreen),
                    selectedIcon =
                        meowIcon(
                            material = Icons.Rounded.ViewSidebar,
                            miuix = MiuixIcons.Symbol.LeftSplitScreenFill,
                        ),
                ),
            )
        }

    val pagerState = rememberPagerState(pageCount = { navigationItems.size })
    val selection = rememberMeowNavigationSelection(pagerState)

    var backStack by rememberSaveable(saver = SampleBackStackSaver) {
        mutableStateOf(listOf<SampleRoute>(SampleRoute.Shell))
    }
    var suppressNavTransition by remember { mutableStateOf(false) }
    LaunchedEffect(backStack) {
        if (suppressNavTransition) {
            delay(50)
            suppressNavTransition = false
        }
    }

    val openRoute: (SampleRoute) -> Unit = { route ->
        if (backStack.last() != route) {
            backStack = listOf(SampleRoute.Shell, route)
        }
    }
    val pop: () -> Unit = {
        if (backStack.size > 1) backStack = backStack.dropLast(1)
    }
    val openAppearance = { openRoute(SampleRoute.Appearance) }
    val openDualPaneDemo = { openRoute(SampleRoute.DualPaneDemo) }
    val openRule: (Int) -> Unit = { index -> openRoute(SampleRoute.RuleDetail(index)) }

    val density = LocalDensity.current
    val containerSize = LocalWindowInfo.current.containerSize
    val windowWidth = with(density) { containerSize.width.toDp() }
    val windowHeight = with(density) { containerSize.height.toDp() }
    val isWideForRail =
        windowWidth >= MeowWindowWidth.Expanded ||
            (windowWidth >= MeowWindowWidth.Medium && windowWidth.value > 0f && windowHeight / windowWidth < 1.2f)
    val shouldExpandRail = windowWidth >= MeowWindowWidth.Large
    val railState = rememberMeowNavigationRailState(initiallyExpanded = shouldExpandRail)
    var lastShouldExpandRail by rememberSaveable { mutableStateOf(shouldExpandRail) }
    LaunchedEffect(shouldExpandRail) {
        if (shouldExpandRail != lastShouldExpandRail) {
            lastShouldExpandRail = shouldExpandRail
            if (shouldExpandRail) railState.expand() else railState.collapse()
        }
    }

    val currentRoute = backStack.last()
    val showPersistentRail = isWideForRail && currentRoute != SampleRoute.DualPaneDemo

    MeowPersistentRailHost(
        rail =
            if (showPersistentRail) {
                {
                    MeowNavigationRail(
                        items = navigationItems,
                        selectedIndex = if (currentRoute == SampleRoute.Shell) selection.index else -1,
                        onItemSelected = { index ->
                            if (currentRoute != SampleRoute.Shell) {
                                suppressNavTransition = true
                                backStack = listOf(SampleRoute.Shell)
                            }
                            selection.select(index)
                        },
                        state = railState,
                        secondaryItems = secondaryItems,
                        selectedSecondaryIndex =
                            when (currentRoute) {
                                SampleRoute.Appearance -> 0
                                SampleRoute.DualPaneDemo -> 1
                                else -> -1
                            },
                        onSecondaryItemSelected = { index ->
                            val target =
                                when (index) {
                                    0 -> SampleRoute.Appearance
                                    else -> SampleRoute.DualPaneDemo
                                }
                            if (currentRoute != target) {
                                suppressNavTransition = true
                                backStack = listOf(SampleRoute.Shell, target)
                            }
                        },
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
            onBack = pop.takeIf { backStack.size > 1 },
            predictiveBackEnabled = predictiveBackEnabled,
            instantTransition = suppressNavTransition,
        ) { route ->
            when (route) {
                SampleRoute.Shell -> {
                    SampleShell(
                        navigationItems = navigationItems,
                        selection = selection,
                        appearanceHolder = appearanceHolder,
                        showFloatingLabels = currentFloatingLabels,
                        showBottomBar = !showPersistentRail,
                        onOpenAppearance = openAppearance,
                        onOpenDualPaneDemo = openDualPaneDemo,
                        onOpenRule = openRule,
                    )
                }

                SampleRoute.Appearance -> {
                    MeowAppearancePage(
                        appearance = appearanceHolder.current,
                        onAppearanceChange = appearanceHolder.onChange,
                        onBackClick = pop,
                    )
                }

                SampleRoute.DualPaneDemo -> {
                    SampleDualPaneDemoPage(onBackClick = pop)
                }

                is SampleRoute.RuleDetail -> {
                    SampleRuleDetailPage(
                        ruleIndex = route.index,
                        onBackClick = pop,
                    )
                }
            }
        }
    }
}

@Composable
private fun SampleShell(
    navigationItems: List<MeowNavigationItem>,
    selection: MeowNavigationSelection,
    appearanceHolder: SampleAppearanceHolder,
    showFloatingLabels: Boolean,
    showBottomBar: Boolean,
    onOpenAppearance: () -> Unit,
    onOpenDualPaneDemo: () -> Unit,
    onOpenRule: (Int) -> Unit,
) {
    val floatingNavigationBarEnabled by remember(appearanceHolder) {
        derivedStateOf { appearanceHolder.current.floatingNavigationBarEnabled }
    }
    val seedColor by remember(appearanceHolder) {
        derivedStateOf { appearanceHolder.current.seedColor }
    }
    var isRefreshing by rememberSaveable { mutableStateOf(false) }
    var sortOption by rememberSaveable { mutableIntStateOf(0) }
    var viewOption by rememberSaveable { mutableIntStateOf(0) }
    var filterOption by rememberSaveable { mutableIntStateOf(0) }
    var listQuery by rememberSaveable { mutableStateOf("") }
    var listItemCount by rememberSaveable { mutableIntStateOf(16) }
    var quickSearchExpanded by rememberSaveable { mutableStateOf(false) }
    var quickSearchQuery by rememberSaveable { mutableStateOf("") }

    var showAlert by rememberSaveable { mutableStateOf(false) }
    var showWarning by rememberSaveable { mutableStateOf(false) }
    var showSingleChoice by rememberSaveable { mutableStateOf(false) }
    var showMultiChoice by rememberSaveable { mutableStateOf(false) }
    var showTextInput by rememberSaveable { mutableStateOf(false) }
    var showLoading by rememberSaveable { mutableStateOf(false) }
    var showPaletteSliders by rememberSaveable { mutableStateOf(false) }
    var showPaletteGrid by rememberSaveable { mutableStateOf(false) }
    var showBottomSheet by rememberSaveable { mutableStateOf(false) }

    var dialogMode by rememberSaveable { mutableStateOf("Balanced") }
    var dialogFlags by rememberSaveable { mutableStateOf(setOf("Logs", "Crash dump")) }
    var dialogText by rememberSaveable { mutableStateOf("Meow") }

    val coroutineScope = rememberCoroutineScope()
    val snackbarState = rememberMeowSnackbarState()

    val optionsMenu =
        MeowTopBarAction.Menu(
            icon = meowIcon(material = Icons.Rounded.Tune, miuix = MiuixIcons.Symbol.Tune),
            contentDescription = "Display options",
            cascade = MeowMenuCascade.Sink,
            collapseOnSelection = false,
            groups =
                listOf(
                    listOf("Sort by name", "Sort by status").mapIndexed { index, label ->
                        MeowMenuItem(
                            text = label,
                            selected = sortOption == index,
                            onClick = { sortOption = index },
                        )
                    },
                    listOf(
                        MeowMenuItem(
                            text = "Density",
                            children =
                                listOf("Comfortable", "Compact").mapIndexed { index, label ->
                                    MeowMenuItem(
                                        text = label,
                                        selected = viewOption == index,
                                        onClick = { viewOption = index },
                                    )
                                },
                        ),
                        MeowMenuItem(
                            text = "Filter",
                            children =
                                listOf("All items", "Enabled only").mapIndexed { index, label ->
                                    MeowMenuItem(
                                        text = label,
                                        selected = filterOption == index,
                                        onClick = { filterOption = index },
                                    )
                                },
                        ),
                    ),
                ),
        )

    val overflowMenu =
        MeowTopBarAction.Menu(
            icon = meowIcon(material = Icons.Rounded.MoreVert, miuix = MiuixIcons.Symbol.More),
            contentDescription = "More actions",
            items =
                listOf(
                    MeowMenuItem(
                        text = "Appearance",
                        icon = meowIcon(material = Icons.Outlined.Palette, miuix = MiuixIcons.Symbol.Theme),
                        onClick = onOpenAppearance,
                    ),
                    MeowMenuItem(
                        text = "Dual-pane layout demo",
                        icon = meowIcon(material = Icons.Outlined.ViewSidebar, miuix = MiuixIcons.Symbol.Sidebar),
                        onClick = onOpenDualPaneDemo,
                    ),
                    MeowMenuItem(
                        text = "Open bottom sheet",
                        icon = meowIcon(material = Icons.Outlined.Apps, miuix = MiuixIcons.Symbol.Widget),
                        onClick = { showBottomSheet = true },
                    ),
                    MeowMenuItem(
                        text = "About MeowUI",
                        icon = meowIcon(material = Icons.Rounded.Info, miuix = MiuixIcons.Symbol.Info),
                        onClick = { showAlert = true },
                    ),
                ),
        )

    val quickSearchCatalog =
        remember {
            listOf(
                QuickSearchItem("appearance", "Theme & appearance", "Colors, dark mode, MD3E, Miuix & Miuix Glass", "Page"),
                QuickSearchItem("dual_pane", "Dual-pane master-detail", "Standalone MeowAdaptiveLayout demo", "Layout"),
                QuickSearchItem("rule_1", "Rule #1", "Inspect hook target details", "Rule"),
                QuickSearchItem("alert", "Information dialog", "Single primary action dialog", "Dialog"),
                QuickSearchItem("warning", "Warning dialog", "Destructive confirmation dialog", "Dialog"),
                QuickSearchItem("single", "Single-choice dialog", "Commits selection only on confirm", "Dialog"),
                QuickSearchItem("multi", "Multi-choice dialog", "Batch toggle multiple scopes", "Dialog"),
                QuickSearchItem("input", "Validated text dialog", "Live validation disables confirm", "Dialog"),
                QuickSearchItem("loading", "Loading dialog", "Progress indicator with optional cancel", "Dialog"),
                QuickSearchItem("palette_sliders", "Color palette (sliders)", "HSV slider color picker", "Color"),
                QuickSearchItem("palette_grid", "Color palette (grid)", "HSV grid color picker", "Color"),
                QuickSearchItem("sheet", "Bottom sheet", "Native modal / glass bottom sheet", "Overlay"),
                QuickSearchItem("snackbar", "Snackbar with undo", "Cross-style transient feedback", "Feedback"),
                QuickSearchItem("switch", "Switch preference", "Key-bound boolean switch row", "Control"),
                QuickSearchItem("checkbox", "Checkbox preference", "Secondary boolean row", "Control"),
                QuickSearchItem("slider", "Slider preference", "Stepped float preference with default snap", "Control"),
                QuickSearchItem("popup", "Grouped popup preference", "Cascading / grouped popup menu", "Control"),
                QuickSearchItem("tabs", "TabRow & Contour tabs", "Standard and segmented contour tabs", "Navigation"),
                QuickSearchItem("rail", "Persistent navigation rail", "Floating Glass rail / classic side rail", "Layout"),
            )
        }
    val filteredQuickSearch =
        remember(quickSearchCatalog, quickSearchQuery) {
            val trimmed = quickSearchQuery.trim()
            if (trimmed.isEmpty()) {
                quickSearchCatalog
            } else {
                quickSearchCatalog.filter { item ->
                    item.title.contains(trimmed, ignoreCase = true) ||
                        item.summary.contains(trimmed, ignoreCase = true) ||
                        item.category.contains(trimmed, ignoreCase = true)
                }
            }
        }
    val openQuickSearchItem: (String) -> Unit = { id ->
        quickSearchExpanded = false
        quickSearchQuery = ""
        when (id) {
            "appearance" -> onOpenAppearance()
            "dual_pane" -> onOpenDualPaneDemo()
            "rule_1" -> onOpenRule(0)
            "alert" -> showAlert = true
            "warning" -> showWarning = true
            "single" -> showSingleChoice = true
            "multi" -> showMultiChoice = true
            "input" -> showTextInput = true
            "loading" -> showLoading = true
            "palette_sliders" -> showPaletteSliders = true
            "palette_grid" -> showPaletteGrid = true
            "sheet" -> showBottomSheet = true
            "snackbar" -> {
                coroutineScope.launch {
                    val result = snackbarState.show("Settings saved", actionLabel = "Undo")
                    if (result == MeowSnackbarResult.ActionPerformed) {
                        snackbarState.show("Undone")
                    }
                }
            }
            else -> {
                val match = quickSearchCatalog.firstOrNull { it.id == id }
                if (match != null) {
                    coroutineScope.launch {
                        snackbarState.show("Selected: ${match.title}")
                    }
                }
            }
        }
    }

    val infoIcon = remember { meowIcon(material = Icons.Rounded.Info, miuix = MiuixIcons.Symbol.Info) }
    val refreshIcon = remember { meowIcon(material = Icons.Rounded.Refresh, miuix = MiuixIcons.Symbol.Refresh) }
    val searchIcon = remember { meowIcon(material = Icons.Rounded.Search, miuix = MiuixIcons.Symbol.Search) }
    val addIcon = remember { meowIcon(material = Icons.Rounded.Add, miuix = MiuixIcons.Symbol.Add) }

    MeowNavigationScaffold(
        items = navigationItems,
        selection = selection,
        showBottomBar = showBottomBar,
        subtitle = { page ->
            when (page) {
                0 -> "Material 3 Expressive · Miuix"
                1 -> "Dialogs, sheets & feedback"
                2 -> "Lazy segmented list & empty state"
                else -> ""
            }
        },
        actionItems = { page ->
            when (page) {
                0 ->
                    listOf(
                        MeowTopBarAction.Icon(
                            icon = searchIcon,
                            contentDescription = "Search components",
                            onClick = { quickSearchExpanded = true },
                        ),
                        optionsMenu,
                        overflowMenu,
                    )
                1 ->
                    listOf(
                        MeowTopBarAction.Icon(
                            icon = infoIcon,
                            contentDescription = "About MeowUI",
                            onClick = { showAlert = true },
                        ),
                    )
                2 ->
                    listOf(
                        MeowTopBarAction.Icon(
                            icon = refreshIcon,
                            contentDescription = "Reset list",
                            onClick = {
                                listQuery = ""
                                listItemCount = 16
                            },
                        ),
                    )
                else -> emptyList()
            }
        },
        floatingActionButton = { page ->
            if (page == 2) {
                MeowFab(
                    icon = addIcon,
                    contentDescription = "Add sample entry",
                    onClick = {
                        listItemCount += 1
                        coroutineScope.launch {
                            snackbarState.show(
                                message = "Added entry #$listItemCount",
                            )
                        }
                    },
                )
            }
        },
        navigationBarStyle =
            if (floatingNavigationBarEnabled) {
                MeowNavigationBarStyle.Floating
            } else {
                MeowNavigationBarStyle.Standard
            },
        showFloatingLabels = showFloatingLabels,
        snackbarState = snackbarState,
        overlayContent = {
            MeowSearchOverlay(
                query = quickSearchQuery,
                onQueryChange = { quickSearchQuery = it },
                expanded = quickSearchExpanded,
                onExpandedChange = { quickSearchExpanded = it },
                placeholder = "Search components & demos",
            ) { searchPadding ->
                if (filteredQuickSearch.isEmpty()) {
                    MeowEmptyState(
                        title = "No matching demos",
                        message = "No components match \"$quickSearchQuery\".",
                        icon = Icons.Rounded.FilterList,
                        actionText = "Clear search",
                        onAction = { quickSearchQuery = "" },
                        modifier = Modifier.padding(searchPadding),
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = searchPadding,
                    ) {
                        itemsIndexed(
                            items = filteredQuickSearch,
                            key = { _, item -> item.id },
                        ) { index, item ->
                            MeowPreferenceItemContainer(
                                index = index,
                                count = filteredQuickSearch.size,
                                container = false,
                            ) {
                                MeowActionPreference(
                                    title = item.title,
                                    summary = item.summary,
                                    value = item.category,
                                    onClick = { openQuickSearchItem(item.id) },
                                )
                            }
                        }
                    }
                }
            }
            MeowBottomSheet(
                show = showBottomSheet,
                title = "Bottom Sheet",
                onDismissRequest = { showBottomSheet = false },
            ) {
                MeowPreferenceSection(title = "Shared content") {
                    switch(
                        key = SamplePreferences.EnableFeature,
                        title = "Enable module",
                        summary = "Bound to the same PreferenceKey as the main page.",
                    )
                    switch(
                        key = SamplePreferences.AutoApply,
                        title = "Auto apply on boot",
                        summary = "Changes synchronize immediately across sheet and list.",
                    )
                    info(
                        id = "sheetLayout",
                        title = "Adaptive sheet width",
                        summary = "Centered up to 640dp on tablets with safe-area bottom insets.",
                        value = appearanceHolder.current.style.name,
                    )
                    action(
                        id = "closeSheet",
                        title = "Close sheet",
                        summary = "Material, Miuix and Miuix Glass render this sheet natively.",
                        onClick = { showBottomSheet = false },
                    )
                }
            }
            MeowAlertDialog(
                show = showAlert,
                title = "MeowUI 0.2.0",
                message = "One shared page tree renders Material 3 Expressive and Miuix natively.",
                confirmText = "OK",
                cancelText = null,
                onConfirm = { showAlert = false },
                onDismissRequest = { showAlert = false },
            )
            MeowAlertDialog(
                show = showWarning,
                title = "Reset module settings?",
                message = "This highlights destructive emphasis in both Material and Miuix dialogs.",
                style = MeowAlertStyle.Warning,
                confirmText = "Reset",
                cancelText = "Cancel",
                onConfirm = { showWarning = false },
                onDismissRequest = { showWarning = false },
            )
            MeowSingleChoiceDialog(
                show = showSingleChoice,
                title = "Choose a mode",
                selected = dialogMode,
                options = SampleModes,
                onSelected = {
                    dialogMode = it
                    showSingleChoice = false
                },
                onDismissRequest = { showSingleChoice = false },
            )
            MeowMultiChoiceDialog(
                show = showMultiChoice,
                title = "Export bundle contents",
                selected = dialogFlags,
                options = listOf("Logs", "Crash dump", "Active rules", "Device info"),
                onConfirmed = {
                    dialogFlags = it
                    showMultiChoice = false
                },
                onDismissRequest = { showMultiChoice = false },
            )
            MeowTextInputDialog(
                show = showTextInput,
                title = "Module tag",
                initialValue = dialogText,
                placeholder = "Enter a non-empty tag",
                allowBlank = false,
                validator = { text ->
                    if (text.length > 24) "Keep tags under 24 characters" else null
                },
                onConfirm = {
                    dialogText = it
                    showTextInput = false
                },
                onDismissRequest = { showTextInput = false },
            )
            MeowLoadingDialog(
                show = showLoading,
                title = "Syncing preferences",
                message = "Press back or tap outside to dismiss this sample.",
                onDismissRequest = { showLoading = false },
            )
            MeowColorPaletteDialog(
                show = showPaletteSliders,
                title = "Color palette (sliders)",
                initialColor = seedColor,
                mode = MeowColorPaletteMode.Sliders,
                onConfirm = { color ->
                    appearanceHolder.onChange(
                        appearanceHolder.current.copy(dynamicColor = false, seedColor = color),
                    )
                    showPaletteSliders = false
                },
                onDismissRequest = { showPaletteSliders = false },
            )
            MeowColorPaletteDialog(
                show = showPaletteGrid,
                title = "Color palette (grid)",
                initialColor = seedColor,
                mode = MeowColorPaletteMode.Grid,
                onConfirm = { color ->
                    appearanceHolder.onChange(
                        appearanceHolder.current.copy(dynamicColor = false, seedColor = color),
                    )
                    showPaletteGrid = false
                },
                onDismissRequest = { showPaletteGrid = false },
            )
        },
    ) { page, padding ->
        when (page) {
            0 -> {
                MeowPullToRefresh(
                    isRefreshing = isRefreshing,
                    onRefresh = {
                        if (!isRefreshing) {
                            isRefreshing = true
                            coroutineScope.launch {
                                delay(900)
                                isRefreshing = false
                            }
                        }
                    },
                ) {
                    ComponentsTabPage(onOpenAppearance = onOpenAppearance)
                }
            }

            1 -> {
                OverlaysTabPage(
                    dialogMode = dialogMode,
                    dialogFlags = dialogFlags,
                    dialogText = dialogText,
                    seedColor = seedColor,
                    onOpenAlert = { showAlert = true },
                    onOpenWarning = { showWarning = true },
                    onOpenSingleChoice = { showSingleChoice = true },
                    onOpenMultiChoice = { showMultiChoice = true },
                    onOpenTextInput = { showTextInput = true },
                    onOpenLoading = { showLoading = true },
                    onOpenPaletteSliders = { showPaletteSliders = true },
                    onOpenPaletteGrid = { showPaletteGrid = true },
                    onOpenBottomSheet = { showBottomSheet = true },
                    onShowSnackbar = {
                        coroutineScope.launch {
                            val result =
                                snackbarState.show(
                                    message = "Settings saved",
                                    actionLabel = "Undo",
                                )
                            if (result == MeowSnackbarResult.ActionPerformed) {
                                snackbarState.show("Undone")
                            }
                        }
                    },
                )
            }

            2 -> {
                LazyListTabPage(
                    padding = padding,
                    query = listQuery,
                    onQueryChange = { listQuery = it },
                    itemCount = listItemCount,
                    onClearQuery = { listQuery = "" },
                    onOpenRule = onOpenRule,
                )
            }

            else -> {
                SettingsTabPage(
                    appearance = appearanceHolder.current,
                    onAppearanceChange = appearanceHolder.onChange,
                    onOpenAppearance = onOpenAppearance,
                    onOpenDualPaneDemo = onOpenDualPaneDemo,
                )
            }
        }
    }
}

private data class QuickSearchItem(
    val id: String,
    val title: String,
    val summary: String,
    val category: String,
)
