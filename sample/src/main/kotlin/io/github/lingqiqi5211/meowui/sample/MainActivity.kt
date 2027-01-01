package io.github.lingqiqi5211.meowui.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.lingqiqi5211.meowui.color.MeowColorExtension
import io.github.lingqiqi5211.meowui.component.MeowAlertDialog
import io.github.lingqiqi5211.meowui.component.MeowAlertStyle
import io.github.lingqiqi5211.meowui.component.MeowAppearancePage
import io.github.lingqiqi5211.meowui.component.MeowBottomSheet
import io.github.lingqiqi5211.meowui.component.MeowColorPaletteDialog
import io.github.lingqiqi5211.meowui.component.MeowColorPaletteMode
import io.github.lingqiqi5211.meowui.component.MeowFab
import io.github.lingqiqi5211.meowui.component.MeowLoadingDialog
import io.github.lingqiqi5211.meowui.component.MeowMenuCascade
import io.github.lingqiqi5211.meowui.component.MeowMenuItem
import io.github.lingqiqi5211.meowui.component.MeowMultiChoiceDialog
import io.github.lingqiqi5211.meowui.component.MeowNavHost
import io.github.lingqiqi5211.meowui.component.MeowNavigationBarStyle
import io.github.lingqiqi5211.meowui.component.MeowNavigationItem
import io.github.lingqiqi5211.meowui.component.MeowNavigationScaffold
import io.github.lingqiqi5211.meowui.component.MeowPreferenceSection
import io.github.lingqiqi5211.meowui.component.MeowPullToRefresh
import io.github.lingqiqi5211.meowui.component.MeowSingleChoiceDialog
import io.github.lingqiqi5211.meowui.component.MeowSnackbarResult
import io.github.lingqiqi5211.meowui.component.MeowTextInputDialog
import io.github.lingqiqi5211.meowui.component.MeowTopBarAction
import io.github.lingqiqi5211.meowui.component.rememberMeowSnackbarState
import io.github.lingqiqi5211.meowui.core.preference.InMemoryPreferenceStore
import io.github.lingqiqi5211.meowui.floatingbar.MeowFloatingBarExtension
import io.github.lingqiqi5211.meowui.preference.MeowPreferenceProvider
import io.github.lingqiqi5211.meowui.preference.rememberMeowAppearanceState
import io.github.lingqiqi5211.meowui.preference.rememberMeowPreferenceValue
import io.github.lingqiqi5211.meowui.setMeowContent
import io.github.lingqiqi5211.meowui.spi.MeowConfig
import io.github.lingqiqi5211.meowui.theme.MeowTheme
import io.github.lingqiqi5211.meowui.theme.material.MaterialExpressiveSuite
import io.github.lingqiqi5211.meowui.theme.material.MaterialSuiteOptions
import io.github.lingqiqi5211.meowui.theme.miuix.MiuixSuiteOptions
import io.github.lingqiqi5211.meowui.theme.miuix.glass.MiuixGlassSuite
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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
                MeowTheme(appearance = appearance, config = SampleMeowConfig) {
                    MeowSampleApp(
                        appearance = appearance,
                        onAppearanceChange = setAppearance,
                    )
                }
            }
        }
    }
}

private enum class SampleRoute {
    Main,
    Appearance,
}

@Composable
private fun MeowSampleApp(
    appearance: io.github.lingqiqi5211.meowui.theme.MeowAppearance,
    onAppearanceChange: (io.github.lingqiqi5211.meowui.theme.MeowAppearance) -> Unit,
) {
    val floatingLabels by rememberMeowPreferenceValue(SamplePreferences.FloatingBarLabels)
    val currentAppearance by rememberUpdatedState(appearance)
    val currentAppearanceChange by rememberUpdatedState(onAppearanceChange)
    val currentFloatingLabels by rememberUpdatedState(floatingLabels)

    var backStack by rememberSaveable { mutableStateOf(listOf(SampleRoute.Main)) }
    val openAppearance = {
        if (backStack.last() != SampleRoute.Appearance) backStack = backStack + SampleRoute.Appearance
    }
    val closeAppearance = {
        if (backStack.size > 1) backStack = backStack.dropLast(1)
    }

    var isRefreshing by rememberSaveable { mutableStateOf(false) }
    var sortOption by rememberSaveable { mutableIntStateOf(0) }
    var viewOption by rememberSaveable { mutableIntStateOf(0) }
    var filterOption by rememberSaveable { mutableIntStateOf(0) }
    var listQuery by rememberSaveable { mutableStateOf("") }
    var listItemCount by rememberSaveable { mutableIntStateOf(16) }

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

    val navigationItems =
        listOf(
            MeowNavigationItem(
                label = "Components",
                icon = Icons.Outlined.Home,
                pageTitle = "MeowUI",
            ),
            MeowNavigationItem(
                label = "Overlays",
                icon = Icons.Outlined.Apps,
                badge = "4",
                pageTitle = "Overlays",
            ),
            MeowNavigationItem(
                label = "List",
                icon = Icons.Rounded.Folder,
                pageTitle = "Lazy List",
            ),
            MeowNavigationItem(
                label = "Settings",
                icon = Icons.Outlined.Settings,
                pageTitle = "Settings",
            ),
        )

    val optionsMenu =
        MeowTopBarAction.Menu(
            icon = Icons.Rounded.Tune,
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
            icon = Icons.Rounded.MoreVert,
            contentDescription = "More actions",
            items =
                listOf(
                    MeowMenuItem(
                        text = "Appearance",
                        icon = Icons.Outlined.Settings,
                        onClick = openAppearance,
                    ),
                    MeowMenuItem(
                        text = "Open bottom sheet",
                        icon = Icons.Outlined.Apps,
                        onClick = { showBottomSheet = true },
                    ),
                    MeowMenuItem(
                        text = "About MeowUI",
                        icon = Icons.Rounded.Info,
                        onClick = { showAlert = true },
                    ),
                ),
        )

    MeowNavHost(
        backStack = backStack,
        modifier = Modifier.fillMaxSize(),
        onBack = closeAppearance,
        predictiveBackEnabled = currentAppearance.predictiveBackEnabled,
    ) { route ->
        when (route) {
            SampleRoute.Main -> {
                val infoIcon = Icons.Rounded.Info
                val refreshIcon = Icons.Rounded.Refresh

                MeowNavigationScaffold(
                    items = navigationItems,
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
                            0 -> listOf(optionsMenu, overflowMenu)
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
                                icon = Icons.Rounded.Add,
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
                        if (currentAppearance.floatingNavigationBarEnabled) {
                            MeowNavigationBarStyle.Floating
                        } else {
                            MeowNavigationBarStyle.Standard
                        },
                    showFloatingLabels = currentFloatingLabels,
                    snackbarState = snackbarState,
                    overlayContent = {
                        MeowBottomSheet(
                            show = showBottomSheet,
                            title = "Bottom Sheet",
                            onDismissRequest = { showBottomSheet = false },
                        ) {
                            MeowPreferenceSection(title = "Shared content") {
                                action(
                                    id = "closeSheet",
                                    title = "Close sheet",
                                    summary = "Material and Miuix render this sheet natively.",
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
                            initialColor = currentAppearance.seedColor,
                            mode = MeowColorPaletteMode.Sliders,
                            onConfirm = { color ->
                                currentAppearanceChange(currentAppearance.copy(dynamicColor = false, seedColor = color))
                                showPaletteSliders = false
                            },
                            onDismissRequest = { showPaletteSliders = false },
                        )
                        MeowColorPaletteDialog(
                            show = showPaletteGrid,
                            title = "Color palette (grid)",
                            initialColor = currentAppearance.seedColor,
                            mode = MeowColorPaletteMode.Grid,
                            onConfirm = { color ->
                                currentAppearanceChange(currentAppearance.copy(dynamicColor = false, seedColor = color))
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
                                ComponentsTabPage(onOpenAppearance = openAppearance)
                            }
                        }

                        1 -> {
                            OverlaysTabPage(
                                dialogMode = dialogMode,
                                dialogFlags = dialogFlags,
                                dialogText = dialogText,
                                seedColor = currentAppearance.seedColor,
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
                            )
                        }

                        else -> {
                            SettingsTabPage(
                                appearance = currentAppearance,
                                onAppearanceChange = currentAppearanceChange,
                                onOpenAppearance = openAppearance,
                            )
                        }
                    }
                }
            }

            SampleRoute.Appearance -> {
                MeowAppearancePage(
                    appearance = currentAppearance,
                    onAppearanceChange = currentAppearanceChange,
                    onBackClick = closeAppearance,
                )
            }
        }
    }
}
