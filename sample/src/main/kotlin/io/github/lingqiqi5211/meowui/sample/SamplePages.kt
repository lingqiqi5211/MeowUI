package io.github.lingqiqi5211.meowui.sample

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import io.github.lingqiqi5211.meowui.component.MeowText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ViewSidebar
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.component.MeowActionPreference
import io.github.lingqiqi5211.meowui.component.MeowAdaptiveLayout
import io.github.lingqiqi5211.meowui.component.MeowBreadcrumbBar
import io.github.lingqiqi5211.meowui.component.MeowBreadcrumbItem
import io.github.lingqiqi5211.meowui.component.MeowButton
import io.github.lingqiqi5211.meowui.component.MeowCard
import io.github.lingqiqi5211.meowui.component.MeowCompactPane
import io.github.lingqiqi5211.meowui.component.MeowEmptyState
import io.github.lingqiqi5211.meowui.component.MeowLoadingIndicator
import io.github.lingqiqi5211.meowui.component.MeowPopupPreference
import io.github.lingqiqi5211.meowui.component.MeowPreferenceItemContainer
import io.github.lingqiqi5211.meowui.component.MeowPreferencePage
import io.github.lingqiqi5211.meowui.component.MeowPreferenceScreen
import io.github.lingqiqi5211.meowui.component.MeowPreferenceScreenDefaults
import io.github.lingqiqi5211.meowui.component.MeowPreferenceSection
import io.github.lingqiqi5211.meowui.component.MeowPreferenceSectionHeader
import io.github.lingqiqi5211.meowui.component.MeowScaffold
import io.github.lingqiqi5211.meowui.component.MeowSearchBar
import io.github.lingqiqi5211.meowui.component.MeowTabRow
import io.github.lingqiqi5211.meowui.component.MeowTabRowStyle
import io.github.lingqiqi5211.meowui.component.MeowTip
import io.github.lingqiqi5211.meowui.component.MeowTipStyle
import io.github.lingqiqi5211.meowui.component.MeowWindowHeight
import io.github.lingqiqi5211.meowui.component.MeowWindowWidth
import io.github.lingqiqi5211.meowui.component.meowIcon
import io.github.lingqiqi5211.meowui.component.meowScaffoldScroll
import io.github.lingqiqi5211.meowui.core.MeowUiStyle
import io.github.lingqiqi5211.meowui.preference.rememberMeowPreferenceValue
import io.github.lingqiqi5211.meowui.spi.LocalMeowThemeSuite
import io.github.lingqiqi5211.meowui.theme.MeowAppearance
import io.github.lingqiqi5211.meowui.theme.MeowBlur
import io.github.lingqiqi5211.meowui.theme.MeowTheme
import kotlin.math.roundToInt
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Filter
import top.yukonga.miuix.kmp.icon.symbol.Theme

@Composable
internal fun ComponentsTabPage(onOpenAppearance: () -> Unit) {
    val showAdvanced by rememberMeowPreferenceValue(SamplePreferences.ShowAdvanced)
    var selectedTipStyle by rememberSaveable { mutableIntStateOf(0) }
    var tipVisible by rememberSaveable { mutableStateOf(true) }
    var tipExpanded by rememberSaveable { mutableStateOf(false) }
    var groupedPreset by rememberSaveable { mutableStateOf("Balanced") }

    MeowPreferenceScreen {
        MeowCard(
            containerColor = MeowTheme.colors.primary,
            contentColor = MeowTheme.colors.onPrimary,
            onClick = onOpenAppearance,
        ) {
            BasicText(
                text = "Working",
                style = MeowTheme.typography.title.copy(color = MeowTheme.colors.onPrimary),
            )
            BasicText(
                text = "Tap to open built-in Appearance settings",
                style = MeowTheme.typography.summary.copy(color = MeowTheme.colors.onPrimary.copy(alpha = 0.85f)),
            )
        }

        // 可关闭 + 结构化正文 Tip 演示，搭配 Standard TabRow（Miuix Glass 下切换为 GlassTabRow）
        MeowTabRow(
            tabs = MeowTipStyle.entries.map { it.name },
            selectedIndex = selectedTipStyle,
            onTabSelected = { selectedTipStyle = it },
            modifier = Modifier.fillMaxWidth(),
            style = MeowTabRowStyle.Standard,
        )
        if (tipVisible) {
            MeowTip(
                title = "Before exporting",
                style = MeowTipStyle.entries[selectedTipStyle],
                actionText = if (tipExpanded) "Hide details" else "Show details",
                onAction = { tipExpanded = !tipExpanded },
                onDismissRequest = { tipVisible = false },
                dismissContentDescription = "Dismiss export notice",
            ) {
                MeowText("Exports include your active scopes and preference rules.")
                if (tipExpanded) {
                    MeowText("1. Verify destination permissions before sharing.")
                    MeowText("2. Keep a backup copy before importing over existing rules.")
                }
            }
        } else {
            MeowButton(text = "Restore notice", onClick = { tipVisible = true })
        }

        MeowPreferenceSection(title = "Preferences") {
            switch(
                key = SamplePreferences.EnableFeature,
                title = "Enable module",
                summary = "Bound directly to a PreferenceKey",
            )
            checkbox(
                key = SamplePreferences.AutoApply,
                title = "Auto apply on boot",
                summary = "Secondary boolean option",
            )
            slider(
                key = SamplePreferences.Intensity,
                title = "Effect intensity",
                valueRange = 0f..1f,
                steps = 9,
                valueText = { "${(it * 100).roundToInt()}%" },
                showDefaultValue = true,
            )
            choice(
                key = SamplePreferences.Mode,
                title = "Operating mode",
                options = SampleModes,
            )
            preference(id = "groupedPreset") {
                MeowPopupPreference(
                    title = "Grouped preset",
                    summary = "Grouped popup with glass surface in Miuix Glass",
                    value = groupedPreset,
                    options = emptyList(),
                    groups = listOf(listOf("Fast", "Balanced"), listOf("Quiet", "Custom")),
                    onValueChange = { groupedPreset = it },
                )
            }
            multiChoice(
                key = SamplePreferences.ActiveScopes,
                title = "Target scopes",
                summary = "Bound to PreferenceKey<Set<String>>",
                options = SampleScopes,
                valueText = { selected -> if (selected.isEmpty()) "None" else "${selected.size} selected" },
            )
            textInput(
                key = SamplePreferences.CustomTag,
                title = "Custom tag",
                placeholder = "Enter a label",
                allowBlank = false,
                confirmText = "Save",
                cancelText = "Cancel",
            )
            switch(
                key = SamplePreferences.ShowAdvanced,
                title = "Show advanced section",
            )
        }

        if (showAdvanced) {
            MeowPreferenceSection(title = "Advanced") {
                switch(
                    key = SamplePreferences.VerboseLog,
                    title = "Verbose diagnostics",
                    summary = "Conditional section driven by normal Kotlin if",
                )
                info(
                    id = "restartNotice",
                    title = "Apply timing",
                    summary = "Read-only info row without click or arrow semantics",
                    value = "Next launch",
                )
            }
        }
    }
}

@Composable
internal fun OverlaysTabPage(
    dialogMode: String,
    dialogFlags: Set<String>,
    dialogText: String,
    seedColor: Color,
    onOpenAlert: () -> Unit,
    onOpenWarning: () -> Unit,
    onOpenSingleChoice: () -> Unit,
    onOpenMultiChoice: () -> Unit,
    onOpenTextInput: () -> Unit,
    onOpenLoading: () -> Unit,
    onOpenPaletteSliders: () -> Unit,
    onOpenPaletteGrid: () -> Unit,
    onOpenBottomSheet: () -> Unit,
    onShowSnackbar: () -> Unit,
) {
    MeowPreferenceScreen {
        MeowPreferenceSection(title = "Dialogs") {
            action(
                id = "alert",
                title = "Information dialog",
                summary = "Single primary action",
                onClick = onOpenAlert,
            )
            action(
                id = "warning",
                title = "Warning dialog",
                summary = "Destructive emphasis",
                onClick = onOpenWarning,
            )
            action(
                id = "singleChoice",
                title = "Single-choice dialog",
                summary = "Commits only on confirm",
                value = dialogMode,
                onClick = onOpenSingleChoice,
            )
            action(
                id = "multiChoice",
                title = "Multi-choice dialog",
                summary = "Batch confirmation for multiple items",
                value = "${dialogFlags.size} selected",
                onClick = onOpenMultiChoice,
            )
            action(
                id = "textInput",
                title = "Validated text dialog",
                summary = "Invalid input disables confirmation",
                value = dialogText,
                onClick = onOpenTextInput,
            )
            action(
                id = "loading",
                title = "Loading dialog",
                summary = "Optional dismissal behavior",
                onClick = onOpenLoading,
            )
            action(
                id = "paletteSliders",
                title = "Color palette (sliders)",
                summary = "HSV slider picker",
                trailing = { ColorDot(seedColor) },
                onClick = onOpenPaletteSliders,
            )
            action(
                id = "paletteGrid",
                title = "Color palette (grid)",
                summary = "HSV grid picker",
                trailing = { ColorDot(seedColor) },
                onClick = onOpenPaletteGrid,
            )
        }

        MeowPreferenceSection(title = "Sheets & feedback") {
            action(
                id = "sheet",
                title = "Open Bottom Sheet",
                summary = "Hosted inside MeowNavigationScaffold.overlayContent",
                onClick = onOpenBottomSheet,
            )
            action(
                id = "snackbar",
                title = "Show snackbar",
                summary = "Cross-style snackbar with undo action",
                onClick = onShowSnackbar,
            )
            item(id = "busy") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    MeowText("Busy indicator")
                    MeowLoadingIndicator()
                }
            }
        }
    }
}

@Composable
internal fun LazyListTabPage(
    padding: PaddingValues,
    query: String,
    onQueryChange: (String) -> Unit,
    itemCount: Int,
    onClearQuery: () -> Unit,
    onOpenRule: (Int) -> Unit,
) {
    val layoutDirection = LocalLayoutDirection.current
    val basePadding = MeowPreferenceScreenDefaults.contentPadding()
    val mergedPadding =
        PaddingValues(
            start = basePadding.calculateStartPadding(layoutDirection) + padding.calculateStartPadding(layoutDirection),
            top = basePadding.calculateTopPadding() + padding.calculateTopPadding(),
            end = basePadding.calculateEndPadding(layoutDirection) + padding.calculateEndPadding(layoutDirection),
            bottom = basePadding.calculateBottomPadding() + padding.calculateBottomPadding() + 72.dp,
        )

    var searchExpanded by rememberSaveable { mutableStateOf(false) }
    var breadcrumbDepth by rememberSaveable { mutableIntStateOf(3) }
    val allSegments = listOf("Root", "Modules", "Hooks", "SystemUI")
    val segments =
        allSegments
            .take(breadcrumbDepth.coerceIn(1, allSegments.size))
            .map { MeowBreadcrumbItem(path = it) }

    val allItems =
        remember(itemCount) {
            List(itemCount) { index ->
                val group = if (index % 3 == 0) "System" else "User"
                SampleListEntry(
                    index = index,
                    id = "entry_$index",
                    title = "Rule #${index + 1}",
                    summary = "$group hook target · lazy segmented item",
                    badge = if (index % 2 == 0) "Active" else "Idle",
                )
            }
        }
    val filtered =
        remember(allItems, query) {
            val trimmed = query.trim()
            if (trimmed.isEmpty()) {
                allItems
            } else {
                allItems.filter {
                    it.title.contains(trimmed, ignoreCase = true) ||
                        it.summary.contains(trimmed, ignoreCase = true) ||
                        it.badge.contains(trimmed, ignoreCase = true)
                }
            }
        }

    LazyColumn(
        modifier = Modifier.fillMaxSize().meowScaffoldScroll(),
        contentPadding = mergedPadding,
        overscrollEffect = null,
    ) {
        item(key = "search") {
            MeowSearchBar(
                query = query,
                onQueryChange = onQueryChange,
                expanded = searchExpanded,
                onExpandedChange = { searchExpanded = it },
                placeholder = "Search rules (try \"999\" for empty state)",
                modifier = Modifier.padding(bottom = 10.dp),
            ) {
                if (filtered.isEmpty()) {
                    MeowEmptyState(
                        title = "No matching rules",
                        message = "No entries match \"$query\".",
                        icon = meowIcon(material = Icons.Rounded.FilterList, miuix = MiuixIcons.Symbol.Filter),
                        actionText = "Clear search",
                        onAction = onClearQuery,
                    )
                } else {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        itemsIndexed(
                            items = filtered,
                            key = { _, entry -> entry.id },
                        ) { index, entry ->
                            MeowPreferenceItemContainer(
                                index = index,
                                count = filtered.size,
                                container = false,
                            ) {
                                MeowActionPreference(
                                    title = entry.title,
                                    summary = entry.summary,
                                    value = entry.badge,
                                    onClick = {
                                        searchExpanded = false
                                        onOpenRule(entry.index)
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
        item(key = "breadcrumb") {
            MeowBreadcrumbBar(
                items = segments,
                onItemClick = { index -> breadcrumbDepth = index + 1 },
                modifier = Modifier.padding(bottom = 12.dp),
            )
        }
        if (filtered.isEmpty()) {
            item(key = "empty") {
                MeowEmptyState(
                    title = "No matching rules",
                    message = "No entries match \"$query\". Clear the filter or tap + to add a new rule.",
                    icon = meowIcon(material = Icons.Rounded.FilterList, miuix = MiuixIcons.Symbol.Filter),
                    actionText = "Clear search",
                    onAction = onClearQuery,
                )
            }
        } else {
            item(key = "header") {
                MeowPreferenceSectionHeader(title = "Rules (${filtered.size})")
            }
            itemsIndexed(
                items = filtered,
                key = { _, entry -> entry.id },
            ) { index, entry ->
                MeowPreferenceItemContainer(
                    index = index,
                    count = filtered.size,
                    container = false,
                ) {
                    MeowActionPreference(
                        title = entry.title,
                        summary = entry.summary,
                        value = entry.badge,
                        onClick = {
                            if (breadcrumbDepth < allSegments.size) breadcrumbDepth++
                            onOpenRule(entry.index)
                        },
                    )
                }
            }
        }
    }
}

@Composable
internal fun SampleDualPaneDemoPage(onBackClick: () -> Unit) {
    var selectedRuleIndex by rememberSaveable { mutableIntStateOf(0) }
    var compactShowingDetail by rememberSaveable { mutableStateOf(false) }

    MeowAdaptiveLayout(
        compactPane = if (compactShowingDetail) MeowCompactPane.Detail else MeowCompactPane.List,
        modifier = Modifier.fillMaxSize(),
        expandedBreakpoint = MeowWindowWidth.Expanded,
        expandedMinHeight = MeowWindowHeight.Medium,
        listPaneWidth = 400.dp,
        detailPaneMinWidth = 360.dp,
        listPane = {
            SampleDualPaneListScaffold(
                selectedRuleIndex = selectedRuleIndex,
                onBackClick = onBackClick,
                onSelectRule = { ruleIdx ->
                    selectedRuleIndex = ruleIdx
                    compactShowingDetail = true
                },
            )
        },
        detailPane = {
            SampleRuleDetailPage(
                ruleIndex = selectedRuleIndex,
                onBackClick = null,
            )
        },
        compactContent = { _ ->
            BackHandler(enabled = compactShowingDetail) {
                compactShowingDetail = false
            }
            if (compactShowingDetail) {
                SampleRuleDetailPage(
                    ruleIndex = selectedRuleIndex,
                    onBackClick = { compactShowingDetail = false },
                )
            } else {
                SampleDualPaneListScaffold(
                    selectedRuleIndex = selectedRuleIndex,
                    onBackClick = onBackClick,
                    onSelectRule = { ruleIdx ->
                        selectedRuleIndex = ruleIdx
                        compactShowingDetail = true
                    },
                )
            }
        },
    )
}

@Composable
private fun SampleDualPaneListScaffold(
    selectedRuleIndex: Int,
    onBackClick: () -> Unit,
    onSelectRule: (Int) -> Unit,
) {
    MeowScaffold(
        title = "Dual-pane rules",
        subtitle = "Master-detail layout (MeowAdaptiveLayout)",
        onBackClick = onBackClick,
    ) { padding ->
        val layoutDirection = LocalLayoutDirection.current
        val basePadding = MeowPreferenceScreenDefaults.contentPadding()
        val merged =
            PaddingValues(
                start = basePadding.calculateStartPadding(layoutDirection) + padding.calculateStartPadding(layoutDirection),
                top = basePadding.calculateTopPadding() + padding.calculateTopPadding(),
                end = basePadding.calculateEndPadding(layoutDirection) + padding.calculateEndPadding(layoutDirection),
                bottom = basePadding.calculateBottomPadding() + padding.calculateBottomPadding(),
            )
        LazyColumn(
            modifier = Modifier.fillMaxSize().meowScaffoldScroll(),
            contentPadding = merged,
            overscrollEffect = null,
        ) {
            itemsIndexed(List(12) { it }, key = { _, idx -> idx }) { index, ruleIdx ->
                MeowPreferenceItemContainer(
                    index = index,
                    count = 12,
                    container = false,
                ) {
                    MeowActionPreference(
                        title = "Rule #${ruleIdx + 1}",
                        summary = if (ruleIdx % 3 == 0) "System hook target" else "User hook target",
                        value = if (ruleIdx == selectedRuleIndex) "Selected" else if (ruleIdx % 2 == 0) "Active" else "Idle",
                        onClick = { onSelectRule(ruleIdx) },
                    )
                }
            }
        }
    }
}

@Composable
internal fun SampleRuleDetailPage(
    ruleIndex: Int,
    onBackClick: (() -> Unit)?,
) {
    val group = if (ruleIndex % 3 == 0) "System" else "User"
    var enabled by rememberSaveable(ruleIndex) { mutableStateOf(ruleIndex % 2 == 0) }
    var verbose by rememberSaveable(ruleIndex) { mutableStateOf(false) }

    MeowPreferencePage(
        title = "Rule #${ruleIndex + 1}",
        subtitle = "$group hook target",
        onBackClick = onBackClick,
    ) {
        MeowCard(
            containerColor = MeowTheme.colors.primaryContainer,
            contentColor = MeowTheme.colors.onPrimaryContainer,
        ) {
            BasicText(
                text = "Rule #${ruleIndex + 1}",
                style = MeowTheme.typography.title.copy(color = MeowTheme.colors.onPrimaryContainer),
            )
            BasicText(
                text = "$group hook target · Status: ${if (enabled) "Active" else "Idle"}",
                style =
                    MeowTheme.typography.summary.copy(
                        color = MeowTheme.colors.onPrimaryContainer.copy(alpha = 0.85f),
                    ),
            )
        }
        MeowPreferenceSection(title = "Rule details") {
            info(
                id = "ruleId",
                title = "Identifier",
                value = "entry_$ruleIndex",
            )
            info(
                id = "ruleScope",
                title = "Target group",
                value = group,
            )
            switch(
                id = "ruleEnabled",
                title = "Enable hook rule",
                summary = "Applies to target package on next process start",
                checked = enabled,
                onCheckedChange = { enabled = it },
            )
            switch(
                id = "ruleVerbose",
                title = "Trace invocations",
                summary = "Record hook entry and exit timing in diagnostics",
                checked = verbose,
                onCheckedChange = { verbose = it },
            )
        }
    }
}

@Composable
internal fun SettingsTabPage(
    appearance: MeowAppearance,
    onAppearanceChange: (MeowAppearance) -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenDualPaneDemo: () -> Unit,
) {
    var tabPreview by rememberSaveable { mutableIntStateOf(0) }
    val activeSuite = LocalMeowThemeSuite.current
    val suiteRequiresBlur = activeSuite.requiresBlur(appearance)
    val suiteForcesFloating = activeSuite.navigation.forcesFloatingNavigationBar()

    MeowPreferenceScreen {
        MeowPreferenceSection(title = "Appearance") {
            action(
                id = "openAppearance",
                title = "Theme & appearance",
                summary = "Colors, dark mode, UI style, blur, Miuix Glass, and scale",
                icon = meowIcon(material = Icons.Outlined.Palette, miuix = MiuixIcons.Symbol.Theme),
                value =
                    when {
                        appearance.style != MeowUiStyle.Miuix -> "Material"
                        suiteRequiresBlur -> "Miuix Glass"
                        else -> "Miuix"
                    },
                navigation = true,
                onClick = onOpenAppearance,
            )
            action(
                id = "openDualPane",
                title = "Dual-pane layout demo",
                summary = "Standalone master-detail showcase via MeowAdaptiveLayout",
                icon = meowIcon(material = Icons.Outlined.ViewSidebar),
                navigation = true,
                onClick = onOpenDualPaneDemo,
            )
            if (MeowBlur.isSupported && !suiteRequiresBlur) {
                switch(
                    id = "quickBlur",
                    title = "Background blur",
                    summary = "Frosted bars with automatic opaque fallback",
                    checked = appearance.blurEnabled,
                    onCheckedChange = { onAppearanceChange(appearance.copy(blurEnabled = it)) },
                )
            }
            if (!suiteForcesFloating) {
                switch(
                    id = "quickFloating",
                    title = "Floating bottom bar",
                    summary = "Switch between standard bar and floating pill",
                    checked = appearance.floatingNavigationBarEnabled,
                    onCheckedChange = {
                        onAppearanceChange(appearance.copy(floatingNavigationBarEnabled = it))
                    },
                )
            }
            switch(
                key = SamplePreferences.FloatingBarLabels,
                title = "Floating bar labels",
                summary = "Show labels under floating bottom bar icons",
            )
        }

        MeowTabRow(
            tabs = listOf("Overview", "Contract"),
            selectedIndex = tabPreview,
            onTabSelected = { tabPreview = it },
            modifier = Modifier.fillMaxWidth(),
            style = MeowTabRowStyle.Contour,
        )

        MeowPreferenceSection(title = if (tabPreview == 0) "Runtime" else "0.2.0 Contract") {
            if (tabPreview == 0) {
                info(
                    id = "style",
                    title = "Active style",
                    value = appearance.style.name,
                )
                info(
                    id = "blur",
                    title = "RuntimeShader blur",
                    value = if (MeowBlur.isSupported) "Supported" else "Unavailable",
                )
                info(
                    id = "glass",
                    title = "Miuix Glass",
                    value = if (appearance.miuixGlassEnabled && appearance.blurEnabled) "On" else "Off",
                )
            } else {
                info(
                    id = "appearanceHelper",
                    title = "Appearance binding",
                    summary = "Driven by MeowAppearanceKeys + rememberMeowAppearanceState",
                )
                info(
                    id = "icons",
                    title = "Bring your own icons",
                    summary = "Bind native Material ImageVector and Miuix VariableSymbol via meowIcon(...)",
                )
            }
        }
        Spacer(Modifier.height(4.dp))
    }
}

private data class SampleListEntry(
    val index: Int,
    val id: String,
    val title: String,
    val summary: String,
    val badge: String,
)

@Composable
private fun ColorDot(color: Color) {
    Box(
        modifier =
            Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(color),
    )
}
