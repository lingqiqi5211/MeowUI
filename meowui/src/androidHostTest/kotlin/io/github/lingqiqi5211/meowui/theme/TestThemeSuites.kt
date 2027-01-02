package io.github.lingqiqi5211.meowui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.Popup
import io.github.lingqiqi5211.meowui.component.MeowAlertStyle
import io.github.lingqiqi5211.meowui.component.MeowAppearanceLabels
import io.github.lingqiqi5211.meowui.component.MeowAppearanceOptions
import io.github.lingqiqi5211.meowui.component.MeowBreadcrumbItem
import io.github.lingqiqi5211.meowui.component.MeowMenuCascade
import io.github.lingqiqi5211.meowui.component.MeowMenuItem
import io.github.lingqiqi5211.meowui.component.MeowNavigationItem
import io.github.lingqiqi5211.meowui.component.MeowNavigationRailState
import io.github.lingqiqi5211.meowui.component.MeowPreferenceSectionEntry
import io.github.lingqiqi5211.meowui.component.MeowPreferenceSectionScope
import io.github.lingqiqi5211.meowui.component.MeowScaffoldEffect
import io.github.lingqiqi5211.meowui.component.MeowSnackbarResult
import io.github.lingqiqi5211.meowui.component.MeowTabRowStyle
import io.github.lingqiqi5211.meowui.component.MeowTipStyle
import io.github.lingqiqi5211.meowui.component.MeowTopBarAction
import io.github.lingqiqi5211.meowui.component.resolveCurrentRequired
import io.github.lingqiqi5211.meowui.core.MeowBuiltInSuiteOptions
import io.github.lingqiqi5211.meowui.core.MeowSuiteOption
import io.github.lingqiqi5211.meowui.core.MeowUiStyle
import io.github.lingqiqi5211.meowui.platform.MeowPlatformBackHandler
import io.github.lingqiqi5211.meowui.spi.MeowAppearancePreviewState
import io.github.lingqiqi5211.meowui.spi.MeowAppearanceRenderer
import io.github.lingqiqi5211.meowui.spi.MeowBackdropHandle
import io.github.lingqiqi5211.meowui.spi.MeowColorExtension
import io.github.lingqiqi5211.meowui.spi.MeowColorSwatch
import io.github.lingqiqi5211.meowui.spi.MeowConfig
import io.github.lingqiqi5211.meowui.spi.MeowFeedbackRenderer
import io.github.lingqiqi5211.meowui.spi.MeowIconCatalog
import io.github.lingqiqi5211.meowui.spi.MeowLayoutRenderer
import io.github.lingqiqi5211.meowui.spi.MeowMaterialSuite
import io.github.lingqiqi5211.meowui.spi.MeowMiuixSuite
import io.github.lingqiqi5211.meowui.spi.MeowNavigationRenderer
import io.github.lingqiqi5211.meowui.spi.MeowOverlayRenderer
import io.github.lingqiqi5211.meowui.spi.MeowPreferenceRenderer
import io.github.lingqiqi5211.meowui.spi.MeowSnackbarDriver
import io.github.lingqiqi5211.meowui.spi.MeowStyleChoice
import io.github.lingqiqi5211.meowui.spi.MeowSwatchColors
import io.github.lingqiqi5211.meowui.spi.MeowSwatchLayout
import io.github.lingqiqi5211.meowui.spi.MeowThemeSuite
import kotlinx.coroutines.CompletableDeferred

/** `:meowui` 不依赖任何真实主题，单元测试用这两套纯 Foundation 实现组成 [MeowConfig]。 */
internal val TestMeowConfig: MeowConfig = MeowConfig(material = TestMaterialSuite(), miuix = TestMiuixSuite())

internal class TestMaterialSuite :
    TestThemeSuite(MeowUiStyle.MaterialExpressive, "Material 3 Expressive"),
    MeowMaterialSuite {
    override val style: MeowUiStyle get() = MeowUiStyle.MaterialExpressive
}

internal class TestMiuixSuite(
    private val extraOptions: List<MeowSuiteOption<*>> = emptyList(),
) : TestThemeSuite(MeowUiStyle.Miuix, "Miuix"),
    MeowMiuixSuite {
    override val style: MeowUiStyle get() = MeowUiStyle.Miuix
    override val declaredOptions: List<MeowSuiteOption<*>> get() = super<TestThemeSuite>.declaredOptions + extraOptions
}

private val PlaceholderVector: ImageVector by lazy {
    ImageVector
        .Builder(
            name = "MeowTestIcon",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).path(fill = SolidColor(Color.Black)) {
            moveTo(4f, 4f)
            lineTo(20f, 4f)
            lineTo(20f, 20f)
            lineTo(4f, 20f)
            close()
        }.build()
}

private object TestAppearanceRenderer : MeowAppearanceRenderer {
    override val swatchLayout: MeowSwatchLayout =
        MeowSwatchLayout(48.dp, 48.dp, 8.dp, 16.dp, 0.dp, 0.dp, 5f)

    @Composable
    override fun Preview(
        state: MeowAppearancePreviewState,
        modifier: Modifier,
    ) = Box(modifier)

    @Composable
    override fun ThemeModeSelector(
        selected: MeowThemeMode,
        label: (MeowThemeMode) -> String,
        onSelect: (MeowThemeMode) -> Unit,
        modifier: Modifier,
    ) = Row(modifier) {
        MeowThemeMode.entries.forEach { mode ->
            BasicText(label(mode), Modifier.selectable(selected = mode == selected, onClick = { onSelect(mode) }))
        }
    }

    @Composable
    override fun ColorSwatch(
        swatch: MeowColorSwatch,
        modifier: Modifier,
    ) = Box(modifier)

    @Composable
    override fun SeedColorEditor(
        color: Color,
        onColorChange: (Color) -> Unit,
        modifier: Modifier,
        fallback: @Composable () -> Unit,
    ) = fallback()
}

private object TestIcons : MeowIconCatalog {
    override val confirm: ImageVector get() = PlaceholderVector
    override val info: ImageVector get() = PlaceholderVector
    override val success: ImageVector get() = PlaceholderVector
    override val warning: ImageVector get() = PlaceholderVector
    override val error: ImageVector get() = PlaceholderVector
}

private val TestShapes =
    MeowShapes(
        section = RoundedCornerShape(18.dp),
        item = RoundedCornerShape(14.dp),
        dialog = RoundedCornerShape(24.dp),
    )

/**
 * 纯 `compose-foundation` 的最小主题实现，仅供测试。
 */
internal abstract class TestThemeSuite(
    override val style: MeowUiStyle,
    override val displayName: String,
) : MeowThemeSuite,
    MeowLayoutRenderer,
    MeowNavigationRenderer,
    MeowPreferenceRenderer,
    MeowOverlayRenderer,
    MeowFeedbackRenderer {
    override val icons: MeowIconCatalog get() = TestIcons

    override val declaredOptions: List<MeowSuiteOption<*>> =
        when (style) {
            MeowUiStyle.MaterialExpressive -> listOf(MeowBuiltInSuiteOptions.MaterialAmoledDark)
            MeowUiStyle.Miuix ->
                listOf(
                    MeowBuiltInSuiteOptions.MiuixMonetEnabled,
                    MeowBuiltInSuiteOptions.MiuixGlassEnabled,
                )
        }

    override val layout: MeowLayoutRenderer get() = this
    override val navigation: MeowNavigationRenderer get() = this
    override val preference: MeowPreferenceRenderer get() = this
    override val overlay: MeowOverlayRenderer get() = this
    override val feedback: MeowFeedbackRenderer get() = this
    override val appearancePage: MeowAppearanceRenderer get() = TestAppearanceRenderer

    override val collapsedRailWidth: Dp = 80.dp
    override val expandedRailWidth: Dp = 220.dp

    @Composable
    override fun ProvideTheme(
        appearance: MeowAppearance,
        darkTheme: Boolean,
        dimensions: MeowDimensions,
        colorExtension: MeowColorExtension?,
        content: @Composable () -> Unit,
    ) {
        val status = meowStatusColors(darkTheme)
        val onBg = if (darkTheme) Color(0xFFE6E1E5) else Color(0xFF1C1B1F)
        val bg =
            if (darkTheme && style == MeowUiStyle.MaterialExpressive && appearance.amoledDarkEnabled) {
                Color.Black
            } else if (darkTheme) {
                Color(0xFF141218)
            } else {
                Color(0xFFF7F2FA)
            }
        val cardBg = if (darkTheme) Color(0xFF211F26) else Color.White
        val scheme =
            MeowColorScheme(
                primary = appearance.seedColor,
                onPrimary = Color.White,
                background = bg,
                onBackground = onBg,
                surface = cardBg,
                onSurface = onBg,
                surfaceVariant = cardBg,
                onSurfaceVariant = onBg.copy(alpha = 0.72f),
                outline = onBg.copy(alpha = 0.3f),
                divider = onBg.copy(alpha = 0.15f),
                error = Color(0xFFB3261E),
                onError = Color.White,
                primaryContainer = appearance.seedColor.copy(alpha = 0.18f),
                onPrimaryContainer = onBg,
                secondaryContainer = cardBg,
                onSecondaryContainer = onBg,
                tertiaryContainer = cardBg,
                onTertiaryContainer = onBg,
                errorContainer = Color(0xFFF9DEDC),
                onErrorContainer = Color(0xFF410E0B),
                surfaceContainerHighest = cardBg,
                onSurfaceContainerHighest = onBg,
                page = bg,
                successContainer = status.successContainer,
                onSuccessContainer = status.onSuccessContainer,
                warningContainer = status.warningContainer,
                onWarningContainer = status.onWarningContainer,
            )
        val typography =
            remember(onBg) {
                MeowTypography(
                    pageTitle = TextStyle(color = onBg, fontSize = 24.sp, fontWeight = FontWeight.SemiBold),
                    sectionTitle = TextStyle(color = onBg, fontSize = 13.sp, fontWeight = FontWeight.Medium),
                    title = TextStyle(color = onBg, fontSize = 16.sp),
                    summary = TextStyle(color = onBg.copy(alpha = 0.72f), fontSize = 14.sp),
                    value = TextStyle(color = onBg.copy(alpha = 0.72f), fontSize = 14.sp),
                    button = TextStyle(color = onBg, fontSize = 14.sp, fontWeight = FontWeight.Medium),
                )
            }
        ProvideMeowTokens(
            colors = scheme,
            typography = typography,
            shapes = TestShapes,
            dimensions = dimensions,
            content = content,
        )
    }

    override fun isSeedColorCustomizable(appearance: MeowAppearance): Boolean =
        style != MeowUiStyle.Miuix || appearance.miuixMonetEnabled

    override fun previewSwatchColors(
        seedColor: Color,
        isDark: Boolean,
        paletteStyle: MeowPaletteStyle,
        colorSpec: MeowColorSpec?,
        colorExtension: MeowColorExtension?,
    ): MeowSwatchColors =
        MeowSwatchColors(
            surfaceContainer = if (isDark) Color(0xFF211F26) else Color(0xFFF3EDF7),
            primaryContainer = seedColor.copy(alpha = 0.25f),
            tertiaryContainer = seedColor.copy(alpha = 0.18f),
            primary = seedColor,
            onPrimary = Color.White,
        )

    override fun contributeColorOptions(
        scope: MeowPreferenceSectionScope,
        appearance: MeowAppearance,
        onAppearanceChange: (MeowAppearance) -> Unit,
        labels: MeowAppearanceLabels,
        options: MeowAppearanceOptions,
    ) {
        if (style == MeowUiStyle.Miuix && options.themeColor) {
            scope.switch(
                id = "miuixMonet",
                title = labels.miuixMonet,
                summary = labels.miuixMonetSummary,
                checked = appearance.miuixMonetEnabled,
                onCheckedChange = { onAppearanceChange(appearance.copy(miuixMonetEnabled = it)) },
            )
        }
    }

    override fun contributeTrailingColorOptions(
        scope: MeowPreferenceSectionScope,
        appearance: MeowAppearance,
        onAppearanceChange: (MeowAppearance) -> Unit,
        labels: MeowAppearanceLabels,
        options: MeowAppearanceOptions,
    ) {
        if (style == MeowUiStyle.MaterialExpressive && options.amoledDark) {
            scope.switch(
                id = "amoledDark",
                title = labels.amoledDark,
                summary = labels.amoledDarkSummary,
                checked = appearance.amoledDarkEnabled,
                onCheckedChange = { onAppearanceChange(appearance.copy(amoledDarkEnabled = it)) },
            )
        }
    }

    override fun styleChoices(
        appearance: MeowAppearance,
        labels: MeowAppearanceLabels,
        options: MeowAppearanceOptions,
    ): List<MeowStyleChoice> {
        if (style != MeowUiStyle.Miuix) return super.styleChoices(appearance, labels, options)
        val showGlass =
            options.miuixGlass &&
                MeowBlur.isSupported &&
                (options.blur || appearance.blurEnabled)
        val glassSelected = showGlass && appearance.style == MeowUiStyle.Miuix && appearance.miuixGlassEnabled
        return buildList {
            add(
                MeowStyleChoice(
                    id = MeowUiStyle.Miuix.name,
                    label = displayName,
                    selected = appearance.style == MeowUiStyle.Miuix && !glassSelected,
                    onSelect = { it.copy(style = MeowUiStyle.Miuix, miuixGlassEnabled = false) },
                ),
            )
            if (showGlass) {
                add(
                    MeowStyleChoice(
                        id = "MiuixGlass",
                        label = labels.miuixGlass,
                        selected = glassSelected,
                        onSelect = {
                            it.copy(
                                style = MeowUiStyle.Miuix,
                                blurEnabled = if (options.blur) true else it.blurEnabled,
                                miuixGlassEnabled = true,
                            )
                        },
                    ),
                )
            }
        }
    }

    override fun contributeInterfaceOptions(
        scope: MeowPreferenceSectionScope,
        appearance: MeowAppearance,
        onAppearanceChange: (MeowAppearance) -> Unit,
        labels: MeowAppearanceLabels,
        options: MeowAppearanceOptions,
    ) = Unit

    private class TestSnackbarDriver : MeowSnackbarDriver {
        var message by mutableStateOf<String?>(null)
        var actionLabel by mutableStateOf<String?>(null)
        var pending: CompletableDeferred<MeowSnackbarResult>? = null

        override suspend fun show(
            message: String,
            actionLabel: String?,
        ): MeowSnackbarResult {
            pending?.complete(MeowSnackbarResult.Dismissed)
            val deferred = CompletableDeferred<MeowSnackbarResult>()
            this.message = message
            this.actionLabel = actionLabel
            this.pending = deferred
            return try {
                deferred.await()
            } finally {
                if (this.pending === deferred) {
                    this.message = null
                    this.actionLabel = null
                    this.pending = null
                }
            }
        }

        override fun onDeactivated() {
            pending?.complete(MeowSnackbarResult.Dismissed)
            pending = null
            message = null
            actionLabel = null
        }
    }

    override fun createSnackbarDriver(): MeowSnackbarDriver = TestSnackbarDriver()

    @Composable
    override fun Scaffold(
        title: String,
        subtitle: String,
        onBackClick: (() -> Unit)?,
        navigationModifier: Modifier,
        navigationIcon: (@Composable () -> Unit)?,
        actionItems: List<MeowTopBarAction>,
        bottomBar: @Composable () -> Unit,
        floatingActionButton: @Composable () -> Unit,
        snackbarHost: @Composable () -> Unit,
        effect: MeowScaffoldEffect,
        backContentDescription: String,
        backdrop: MeowBackdropHandle?,
        glassSearchExpanded: Boolean,
        overlayNavigationRail: (@Composable () -> Unit)?,
        content: @Composable (PaddingValues) -> Unit,
    ) {
        Column(modifier = Modifier.fillMaxSize().background(MeowTheme.colors.page)) {
            TopBar(
                title = title,
                modifier = Modifier.fillMaxWidth(),
                subtitle = subtitle,
                onBackClick = onBackClick,
                navigationModifier = navigationModifier,
                navigationIcon = navigationIcon,
                actionItems = actionItems,
                backContentDescription = backContentDescription,
            )
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                content(PaddingValues(0.dp))
                Box(modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)) {
                    floatingActionButton()
                }
                Box(modifier = Modifier.align(Alignment.BottomCenter)) {
                    snackbarHost()
                }
            }
            bottomBar()
        }
    }

    @Composable
    override fun TopBar(
        title: String,
        modifier: Modifier,
        subtitle: String,
        onBackClick: (() -> Unit)?,
        navigationModifier: Modifier,
        navigationIcon: (@Composable () -> Unit)?,
        actionItems: List<MeowTopBarAction>,
        backContentDescription: String,
    ) {
        Row(
            modifier = modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (navigationIcon != null) {
                navigationIcon()
            } else if (onBackClick != null) {
                Box(
                    modifier =
                        navigationModifier
                            .semantics { contentDescription = backContentDescription }
                            .clickable(role = Role.Button, onClick = onBackClick)
                            .padding(4.dp),
                ) {
                    BasicText("<", style = MeowTheme.typography.title)
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                if (title.isNotEmpty()) BasicText(title, style = MeowTheme.typography.pageTitle)
                if (subtitle.isNotEmpty()) BasicText(subtitle, style = MeowTheme.typography.summary)
            }
            actionItems.forEach { action ->
                when (action) {
                    is MeowTopBarAction.Icon -> {
                        Box(
                            modifier =
                                action.modifier
                                    .semantics { contentDescription = action.contentDescription }
                                    .clickable(enabled = action.enabled, role = Role.Button, onClick = action.onClick)
                                    .padding(4.dp),
                        ) {
                            Icon(
                                action.icon.resolveCurrentRequired().rememberPainter(),
                                action.contentDescription,
                                Modifier.size(20.dp),
                                MeowTheme.colors.onSurface,
                            )
                        }
                    }

                    is MeowTopBarAction.Text -> {
                        Box(
                            modifier =
                                action.modifier
                                    .clickable(enabled = action.enabled, role = Role.Button, onClick = action.onClick)
                                    .padding(4.dp),
                        ) {
                            BasicText(action.text, style = MeowTheme.typography.button)
                        }
                    }

                    is MeowTopBarAction.Menu -> {
                        var open by remember { mutableStateOf(false) }
                        Box {
                            Box(
                                modifier =
                                    action.modifier
                                        .semantics { contentDescription = action.contentDescription }
                                        .clickable(enabled = action.enabled, role = Role.Button) { open = true }
                                        .padding(4.dp),
                            ) {
                                Icon(
                                    action.icon.resolveCurrentRequired().rememberPainter(),
                                    action.contentDescription,
                                    Modifier.size(20.dp),
                                    MeowTheme.colors.onSurface,
                                )
                            }
                            AnchoredMenu(
                                expanded = open,
                                onDismissRequest = { open = false },
                                groups = action.groups.ifEmpty { listOf(action.items) },
                                cascade = action.cascade,
                                collapseOnSelection = action.collapseOnSelection,
                            )
                        }
                    }
                }
            }
        }
    }

    @Composable
    override fun AnchoredMenu(
        expanded: Boolean,
        onDismissRequest: () -> Unit,
        groups: List<List<MeowMenuItem>>,
        cascade: MeowMenuCascade,
        collapseOnSelection: Boolean,
    ) {
        if (!expanded) return
        Popup(onDismissRequest = onDismissRequest) {
            Column(
                modifier =
                    Modifier
                        .background(MeowTheme.colors.surface, TestShapes.item)
                        .padding(8.dp),
            ) {
                groups.flatten().forEach { item ->
                    Row(
                        modifier =
                            Modifier
                                .clickable(enabled = item.enabled) {
                                    item.onClick()
                                    if (collapseOnSelection) onDismissRequest()
                                }.padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        BasicText(item.text, style = MeowTheme.typography.title)
                    }
                }
            }
        }
    }

    @Composable
    override fun PullToRefresh(
        isRefreshing: Boolean,
        onRefresh: () -> Unit,
        modifier: Modifier,
        contentPadding: PaddingValues,
        indicatorTopPadding: Dp,
        refreshTexts: List<String>,
        content: @Composable () -> Unit,
    ) {
        Box(modifier = modifier.padding(contentPadding)) {
            content()
        }
    }

    @Composable
    override fun <T : Any> NavHostDisplay(
        backStack: List<T>,
        modifier: Modifier,
        onBack: (() -> Unit)?,
        predictiveBackEnabled: Boolean,
        pageColor: Color,
        instantTransition: Boolean,
        content: @Composable (T) -> Unit,
    ) {
        val stateHolder = rememberSaveableStateHolder()
        MeowPlatformBackHandler(enabled = backStack.size > 1 && onBack != null) {
            onBack?.invoke()
        }
        val top = backStack.lastOrNull() ?: return
        Box(modifier = modifier.fillMaxSize().background(pageColor)) {
            stateHolder.SaveableStateProvider(top) {
                content(top)
            }
        }
    }

    @Composable
    override fun TabRow(
        tabs: List<String>,
        selectedIndex: Int,
        onTabSelected: (Int) -> Unit,
        modifier: Modifier,
        style: MeowTabRowStyle,
    ) {
        Row(modifier = modifier.fillMaxWidth()) {
            tabs.forEachIndexed { index, tab ->
                Box(
                    modifier =
                        Modifier
                            .weight(1f)
                            .selectable(
                                selected = index == selectedIndex,
                                role = Role.Tab,
                                onClick = { onTabSelected(index) },
                            ).padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    BasicText(tab, style = MeowTheme.typography.button)
                }
            }
        }
    }

    @Composable
    override fun StandardNavigationBar(
        items: List<MeowNavigationItem>,
        selectedIndex: Int,
        onSelectItem: (Int) -> Unit,
        modifier: Modifier,
        containerColorOverride: Color?,
    ) {
        Row(
            modifier =
                modifier
                    .fillMaxWidth()
                    .background(containerColorOverride ?: MeowTheme.colors.surface),
        ) {
            items.forEachIndexed { index, item ->
                Box(
                    modifier =
                        Modifier
                            .weight(1f)
                            .selectable(
                                selected = index == selectedIndex,
                                enabled = item.enabled,
                                role = Role.Tab,
                                onClick = { onSelectItem(index) },
                            ).padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    BasicText(item.label, style = MeowTheme.typography.button)
                }
            }
        }
    }

    @Composable
    override fun NavigationRail(
        items: List<MeowNavigationItem>,
        selectedIndex: Int,
        onSelectItem: (Int) -> Unit,
        modifier: Modifier,
        state: MeowNavigationRailState?,
        expandContentDescription: String,
        collapseContentDescription: String,
        header: (@Composable ColumnScope.() -> Unit)?,
        secondaryItems: List<MeowNavigationItem>,
        selectedSecondaryIndex: Int,
        onSelectSecondaryItem: ((Int) -> Unit)?,
    ) {
        val width = if (state?.isExpanded == true) expandedRailWidth else collapsedRailWidth
        Column(modifier = modifier.width(width).background(MeowTheme.colors.surface)) {
            if (state != null) {
                val desc = if (state.isExpanded) collapseContentDescription else expandContentDescription
                Box(
                    modifier =
                        Modifier
                            .semantics { contentDescription = desc }
                            .clickable(role = Role.Button) { state.toggle() }
                            .padding(12.dp),
                ) {
                    BasicText(desc, style = MeowTheme.typography.button)
                }
            }
            header?.invoke(this)
            items.forEachIndexed { index, item ->
                Box(
                    modifier =
                        item.modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = index == selectedIndex,
                                enabled = item.enabled,
                                role = Role.Tab,
                                onClick = { onSelectItem(index) },
                            ).padding(12.dp),
                ) {
                    BasicText(item.label, style = MeowTheme.typography.button)
                }
            }
        }
    }

    @Composable
    override fun BreadcrumbBar(
        items: List<MeowBreadcrumbItem>,
        onItemClick: (Int) -> Unit,
        modifier: Modifier,
        highlightIndex: Int,
        enabled: Boolean,
        itemMaxWidth: Dp,
        contentPadding: PaddingValues,
        edgeFadeWidth: Dp,
        edgeFadeInset: Dp,
    ) {
        Row(modifier = modifier.padding(contentPadding), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items.forEachIndexed { index, item ->
                BasicText(
                    text = item.text ?: item.path,
                    style = MeowTheme.typography.button,
                    modifier = Modifier.clickable(enabled = enabled) { onItemClick(index) },
                )
            }
        }
    }

    override fun defaultScreenContentPadding(dimensions: MeowDimensions): PaddingValues =
        PaddingValues(
            horizontal = dimensions.pageHorizontalPadding,
            vertical = dimensions.pageVerticalPadding,
        )

    @Composable
    override fun PreferenceScreen(
        modifier: Modifier,
        mergedPadding: PaddingValues,
        content: @Composable ColumnScope.() -> Unit,
    ) {
        Column(
            modifier =
                modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(mergedPadding),
            verticalArrangement = Arrangement.spacedBy(MeowTheme.dimensions.sectionSpacing),
            content = content,
        )
    }

    @Composable
    override fun PreferenceSection(
        modifier: Modifier,
        title: String?,
        entries: List<MeowPreferenceSectionEntry>,
    ) {
        Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (!title.isNullOrBlank()) {
                PreferenceSectionHeader(title = title, modifier = Modifier)
            }
            entries.forEachIndexed { index, entry ->
                PreferenceItemContainer(
                    index = index,
                    count = entries.size,
                    modifier = Modifier,
                    container = entry.container,
                    content = entry.content,
                )
            }
        }
    }

    @Composable
    override fun PreferenceSectionHeader(
        title: String,
        modifier: Modifier,
    ) {
        BasicText(title, style = MeowTheme.typography.sectionTitle, modifier = modifier.padding(vertical = 4.dp))
    }

    @Composable
    override fun PreferenceItemContainer(
        index: Int,
        count: Int,
        modifier: Modifier,
        container: Boolean,
        content: @Composable () -> Unit,
    ) {
        val bg = if (container) MeowTheme.colors.surface else Color.Transparent
        Box(modifier = modifier.fillMaxWidth().clip(TestShapes.item).background(bg)) {
            content()
        }
    }

    @Composable
    override fun InfoPreference(
        title: String,
        modifier: Modifier,
        summary: String?,
        value: String?,
        leading: (@Composable () -> Unit)?,
        trailing: (@Composable () -> Unit)?,
    ) {
        Row(
            modifier = modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            leading?.invoke()
            Column(modifier = Modifier.weight(1f)) {
                BasicText(title, style = MeowTheme.typography.title)
                if (!summary.isNullOrBlank()) BasicText(summary, style = MeowTheme.typography.summary)
            }
            if (!value.isNullOrBlank()) BasicText(value, style = MeowTheme.typography.value)
            trailing?.invoke()
        }
    }

    @Composable
    override fun ActionPreference(
        title: String,
        modifier: Modifier,
        summary: String?,
        value: String?,
        enabled: Boolean,
        navigation: Boolean,
        leading: (@Composable () -> Unit)?,
        trailing: (@Composable () -> Unit)?,
        onClick: () -> Unit,
    ) {
        InfoPreference(
            title = title,
            modifier = modifier.clickable(enabled = enabled, role = Role.Button, onClick = onClick),
            summary = summary,
            value = value,
            leading = leading,
            trailing = trailing,
        )
    }

    @Composable
    override fun SwitchPreference(
        title: String,
        checked: Boolean,
        onCheckedChange: (Boolean) -> Unit,
        modifier: Modifier,
        summary: String?,
        enabled: Boolean,
        leading: (@Composable () -> Unit)?,
    ) {
        InfoPreference(
            title = title,
            modifier =
                modifier.toggleable(
                    value = checked,
                    enabled = enabled,
                    role = Role.Switch,
                    onValueChange = onCheckedChange,
                ),
            summary = summary,
            value = if (checked) "ON" else "OFF",
            leading = leading,
            trailing = null,
        )
    }

    @Composable
    override fun CheckboxPreference(
        title: String,
        checked: Boolean,
        onCheckedChange: (Boolean) -> Unit,
        modifier: Modifier,
        summary: String?,
        enabled: Boolean,
        leading: (@Composable () -> Unit)?,
    ) {
        InfoPreference(
            title = title,
            modifier =
                modifier.toggleable(
                    value = checked,
                    enabled = enabled,
                    role = Role.Checkbox,
                    onValueChange = onCheckedChange,
                ),
            summary = summary,
            value = if (checked) "[x]" else "[ ]",
            leading = leading,
            trailing = null,
        )
    }

    @Composable
    override fun SliderPreference(
        title: String,
        value: Float,
        onValueChange: (Float) -> Unit,
        modifier: Modifier,
        summary: String?,
        valueRange: ClosedFloatingPointRange<Float>,
        steps: Int,
        enabled: Boolean,
        displayText: String,
        onValueChangeFinished: (() -> Unit)?,
        onClick: (() -> Unit)?,
        marker: Float?,
        keyPoints: List<Float>,
        snapToDefault: Boolean,
        showSteps: Boolean,
    ) {
        InfoPreference(
            title = title,
            modifier =
                if (onClick != null) {
                    modifier.clickable(enabled = enabled, onClick = onClick)
                } else {
                    modifier
                },
            summary = summary,
            value = displayText,
            leading = null,
            trailing = null,
        )
    }

    @Composable
    override fun <T> PopupPreference(
        title: String,
        value: T,
        groups: List<List<T>>,
        onValueChange: (T) -> Unit,
        modifier: Modifier,
        summary: String?,
        enabled: Boolean,
        optionLabel: (T) -> String,
        optionSummary: ((T) -> String?)?,
        optionEnabled: ((T) -> Boolean)?,
        optionLeading: (@Composable (T) -> Unit)?,
        collapseOnSelection: Boolean,
        leading: (@Composable () -> Unit)?,
    ) {
        var expanded by remember { mutableStateOf(false) }
        Box {
            ActionPreference(
                title = title,
                modifier = modifier,
                summary = summary,
                value = optionLabel(value),
                enabled = enabled,
                navigation = false,
                leading = leading,
                trailing = null,
                onClick = { expanded = true },
            )
            if (expanded) {
                Popup(onDismissRequest = { expanded = false }) {
                    Column(
                        modifier =
                            Modifier
                                .background(MeowTheme.colors.surface, TestShapes.item)
                                .padding(8.dp),
                    ) {
                        groups.flatten().forEach { option ->
                            val itemEnabled = optionEnabled?.invoke(option) ?: true
                            Row(
                                modifier =
                                    Modifier
                                        .clickable(enabled = itemEnabled) {
                                            onValueChange(option)
                                            if (collapseOnSelection) expanded = false
                                        }.padding(horizontal = 12.dp, vertical = 8.dp),
                            ) {
                                optionLeading?.invoke(option)
                                Column {
                                    BasicText(optionLabel(option), style = MeowTheme.typography.title)
                                    val optSummary = optionSummary?.invoke(option)
                                    if (!optSummary.isNullOrBlank()) {
                                        BasicText(optSummary, style = MeowTheme.typography.summary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    override fun Button(
        text: String,
        onClick: () -> Unit,
        modifier: Modifier,
        enabled: Boolean,
    ) {
        Box(
            modifier =
                modifier
                    .clip(TestShapes.item)
                    .background(MeowTheme.colors.primary)
                    .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            BasicText(text, style = MeowTheme.typography.button.copy(color = MeowTheme.colors.onPrimary))
        }
    }

    @Composable
    override fun AlertDialog(
        show: Boolean,
        title: String,
        message: String,
        confirmText: String,
        cancelText: String?,
        style: MeowAlertStyle,
        confirmEnabled: Boolean,
        confirmModifier: Modifier,
        cancelModifier: Modifier,
        onConfirm: () -> Unit,
        onCancel: () -> Unit,
        onDismissRequest: () -> Unit,
    ) {
        CustomDialog(
            show = show,
            title = title,
            confirmText = confirmText,
            cancelText = cancelText,
            confirmEnabled = confirmEnabled,
            confirmModifier = confirmModifier,
            cancelModifier = cancelModifier,
            onConfirm = onConfirm,
            onCancel = onCancel,
            onDismissRequest = onDismissRequest,
        ) {
            BasicText(message, style = MeowTheme.typography.summary)
        }
    }

    @Composable
    override fun <T> SingleChoiceDialog(
        show: Boolean,
        title: String,
        selected: T,
        options: List<T>,
        optionLabel: (T) -> String,
        confirmText: String,
        cancelText: String,
        confirmEnabled: Boolean,
        confirmModifier: Modifier,
        cancelModifier: Modifier,
        onSelected: (T) -> Unit,
        onConfirm: () -> Unit,
        onDismissRequest: () -> Unit,
    ) {
        CustomDialog(
            show = show,
            title = title,
            confirmText = confirmText,
            cancelText = cancelText,
            confirmEnabled = confirmEnabled,
            confirmModifier = confirmModifier,
            cancelModifier = cancelModifier,
            onConfirm = onConfirm,
            onCancel = onDismissRequest,
            onDismissRequest = onDismissRequest,
        ) {
            Column {
                options.forEach { option ->
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .selectable(
                                    selected = option == selected,
                                    role = Role.RadioButton,
                                    onClick = { onSelected(option) },
                                ).padding(vertical = 8.dp),
                    ) {
                        BasicText(optionLabel(option), style = MeowTheme.typography.title)
                    }
                }
            }
        }
    }

    @Composable
    override fun <T> MultiChoiceDialog(
        show: Boolean,
        title: String,
        selected: Set<T>,
        options: List<T>,
        optionLabel: (T) -> String,
        confirmText: String,
        cancelText: String,
        confirmModifier: Modifier,
        cancelModifier: Modifier,
        onToggled: (T) -> Unit,
        onConfirm: () -> Unit,
        onDismissRequest: () -> Unit,
    ) {
        CustomDialog(
            show = show,
            title = title,
            confirmText = confirmText,
            cancelText = cancelText,
            confirmModifier = confirmModifier,
            cancelModifier = cancelModifier,
            onConfirm = onConfirm,
            onCancel = onDismissRequest,
            onDismissRequest = onDismissRequest,
        ) {
            Column {
                options.forEach { option ->
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .toggleable(
                                    value = option in selected,
                                    role = Role.Checkbox,
                                    onValueChange = { onToggled(option) },
                                ).padding(vertical = 8.dp),
                    ) {
                        BasicText(optionLabel(option), style = MeowTheme.typography.title)
                    }
                }
            }
        }
    }

    @Composable
    override fun TextInputDialog(
        show: Boolean,
        title: String,
        value: String,
        placeholder: String,
        validationError: String?,
        confirmText: String,
        cancelText: String,
        singleLine: Boolean,
        minLines: Int,
        maxLines: Int,
        confirmEnabled: Boolean,
        confirmModifier: Modifier,
        cancelModifier: Modifier,
        fieldModifier: Modifier,
        onValueChange: (String) -> Unit,
        onConfirm: () -> Unit,
        onDismissRequest: () -> Unit,
    ) {
        CustomDialog(
            show = show,
            title = title,
            confirmText = confirmText,
            cancelText = cancelText,
            confirmEnabled = confirmEnabled,
            confirmModifier = confirmModifier,
            cancelModifier = cancelModifier,
            onConfirm = onConfirm,
            onCancel = onDismissRequest,
            onDismissRequest = onDismissRequest,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = singleLine,
                    textStyle = MeowTheme.typography.title,
                    modifier = fieldModifier.fillMaxWidth(),
                    decorationBox = { inner ->
                        Box {
                            if (value.isEmpty() && placeholder.isNotEmpty()) {
                                BasicText(placeholder, style = MeowTheme.typography.summary)
                            }
                            inner()
                        }
                    },
                )
                if (!validationError.isNullOrBlank()) {
                    BasicText(
                        validationError,
                        style = MeowTheme.typography.summary.copy(color = MeowTheme.colors.error),
                    )
                }
            }
        }
    }

    @Composable
    override fun LoadingDialog(
        show: Boolean,
        title: String?,
        message: String?,
        onDismissRequest: (() -> Unit)?,
    ) {
        if (!show) return
        Dialog(onDismissRequest = { onDismissRequest?.invoke() }) {
            Column(
                modifier =
                    Modifier
                        .background(MeowTheme.colors.surface, TestShapes.dialog)
                        .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (!title.isNullOrBlank()) BasicText(title, style = MeowTheme.typography.title)
                if (!message.isNullOrBlank()) BasicText(message, style = MeowTheme.typography.summary)
            }
        }
    }

    @Composable
    override fun CustomDialog(
        show: Boolean,
        title: String,
        confirmText: String,
        cancelText: String?,
        confirmEnabled: Boolean,
        confirmModifier: Modifier,
        cancelModifier: Modifier,
        onConfirm: () -> Unit,
        onCancel: () -> Unit,
        onDismissRequest: () -> Unit,
        content: @Composable () -> Unit,
    ) {
        if (!show) return
        Dialog(onDismissRequest = onDismissRequest) {
            Column(
                modifier =
                    Modifier
                        .background(MeowTheme.colors.surface, TestShapes.dialog)
                        .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (title.isNotEmpty()) BasicText(title, style = MeowTheme.typography.title)
                content()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                ) {
                    if (cancelText != null) {
                        Box(
                            modifier =
                                cancelModifier
                                    .clickable(role = Role.Button, onClick = onCancel)
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            BasicText(cancelText, style = MeowTheme.typography.button)
                        }
                    }
                    Box(
                        modifier =
                            confirmModifier
                                .clickable(enabled = confirmEnabled, role = Role.Button, onClick = onConfirm)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        BasicText(confirmText, style = MeowTheme.typography.button)
                    }
                }
            }
        }
    }

    @Composable
    override fun BottomSheet(
        show: Boolean,
        onDismissRequest: () -> Unit,
        modifier: Modifier,
        title: String,
        startAction: (@Composable () -> Unit)?,
        endAction: (@Composable () -> Unit)?,
        fullHeight: Boolean,
        content: @Composable ColumnScope.() -> Unit,
    ) {
        if (!show) return
        Dialog(onDismissRequest = onDismissRequest) {
            Column(
                modifier =
                    modifier
                        .fillMaxWidth()
                        .background(MeowTheme.colors.surface, TestShapes.dialog)
                        .padding(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    startAction?.invoke()
                    if (title.isNotEmpty()) {
                        BasicText(title, style = MeowTheme.typography.title, modifier = Modifier.weight(1f))
                    }
                    endAction?.invoke()
                }
                content()
            }
        }
    }

    @Composable
    override fun SearchBarCollapsed(placeholder: String) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .background(MeowTheme.colors.surface, TestShapes.item)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
            BasicText(placeholder, style = MeowTheme.typography.summary)
        }
    }

    @Composable
    override fun SearchBarExpandedOverlay(
        query: String,
        onQueryChange: (String) -> Unit,
        placeholder: String,
        cancelText: String,
        clearContentDescription: String,
        expanded: Boolean,
        focusRequester: FocusRequester,
        onSubmit: () -> Unit,
        onCancel: () -> Unit,
        topInset: Dp,
        barTop: () -> Dp,
        surfaceAlpha: () -> Float,
        glassProgress: () -> Float,
        glassCancelAlpha: () -> Float,
        content: @Composable ColumnScope.() -> Unit,
    ) {
        Column(modifier = Modifier.fillMaxSize().background(MeowTheme.colors.page).padding(top = topInset)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    textStyle = MeowTheme.typography.title,
                    modifier = Modifier.weight(1f).focusRequester(focusRequester),
                )
                BasicText(
                    cancelText,
                    style = MeowTheme.typography.button,
                    modifier = Modifier.clickable(role = Role.Button, onClick = onCancel),
                )
            }
            content()
        }
    }

    @Composable
    override fun Card(
        modifier: Modifier,
        index: Int,
        count: Int,
        containerColor: Color,
        contentColor: Color,
        contentPadding: PaddingValues,
        onClick: (() -> Unit)?,
        onLongClick: (() -> Unit)?,
        content: @Composable ColumnScope.() -> Unit,
    ) {
        val clickMod =
            when {
                onClick != null && onLongClick != null ->
                    Modifier.combinedClickable(onClick = onClick, onLongClick = onLongClick)
                onClick != null -> Modifier.clickable(onClick = onClick)
                onLongClick != null -> Modifier.combinedClickable(onClick = {}, onLongClick = onLongClick)
                else -> Modifier
            }
        Column(
            modifier =
                modifier
                    .clip(TestShapes.item)
                    .background(containerColor)
                    .then(clickMod)
                    .padding(contentPadding),
            content = content,
        )
    }

    @Composable
    override fun TipText(message: String) {
        BasicText(message, style = MeowTheme.typography.summary)
    }

    @Composable
    override fun Tip(
        modifier: Modifier,
        title: String?,
        style: MeowTipStyle,
        icon: Painter?,
        actionText: String?,
        onAction: (() -> Unit)?,
        actionModifier: Modifier,
        onDismissRequest: (() -> Unit)?,
        dismissContentDescription: String?,
        content: @Composable ColumnScope.() -> Unit,
    ) {
        Column(
            modifier =
                modifier
                    .fillMaxWidth()
                    .background(MeowTheme.colors.surface, TestShapes.item)
                    .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!title.isNullOrBlank()) {
                    BasicText(title, style = MeowTheme.typography.title, modifier = Modifier.weight(1f))
                }
                if (onDismissRequest != null) {
                    Box(
                        modifier =
                            Modifier
                                .then(
                                    if (!dismissContentDescription.isNullOrBlank()) {
                                        Modifier.semantics { contentDescription = dismissContentDescription }
                                    } else {
                                        Modifier
                                    },
                                ).clickable(role = Role.Button, onClick = onDismissRequest)
                                .padding(4.dp),
                    ) {
                        BasicText("x", style = MeowTheme.typography.button)
                    }
                }
            }
            content()
            if (!actionText.isNullOrBlank() && onAction != null) {
                Box(
                    modifier =
                        actionModifier
                            .clickable(role = Role.Button, onClick = onAction)
                            .padding(vertical = 4.dp),
                ) {
                    BasicText(actionText, style = MeowTheme.typography.button)
                }
            }
        }
    }

    @Composable
    override fun EmptyState(
        title: String,
        modifier: Modifier,
        message: String?,
        icon: Painter?,
        actionText: String?,
        onAction: (() -> Unit)?,
        actionModifier: Modifier,
    ) {
        Column(
            modifier = modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            BasicText(title, style = MeowTheme.typography.title)
            if (!message.isNullOrBlank()) BasicText(message, style = MeowTheme.typography.summary)
            if (!actionText.isNullOrBlank() && onAction != null) {
                Button(text = actionText, onClick = onAction, modifier = actionModifier, enabled = true)
            }
        }
    }

    @Composable
    override fun Fab(
        icon: Painter,
        contentDescription: String,
        onClick: () -> Unit,
        modifier: Modifier,
    ) {
        Box(
            modifier =
                modifier
                    .size(56.dp)
                    .clip(TestShapes.item)
                    .background(MeowTheme.colors.primary)
                    .semantics { this.contentDescription = contentDescription }
                    .clickable(role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription, Modifier.size(24.dp), MeowTheme.colors.onPrimary)
        }
    }

    @Composable
    override fun LoadingIndicator(modifier: Modifier) {
        Box(modifier = modifier.size(24.dp).background(MeowTheme.colors.primary, RoundedCornerShape(12.dp)))
    }

    @Composable
    override fun Icon(
        painter: Painter,
        contentDescription: String?,
        modifier: Modifier,
        tint: Color,
    ) {
        Canvas(
            modifier =
                modifier
                    .size(24.dp)
                    .then(
                        if (!contentDescription.isNullOrEmpty()) {
                            Modifier.semantics { this.contentDescription = contentDescription }
                        } else {
                            Modifier
                        },
                    ),
        ) {
            with(painter) {
                draw(size = size, colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(tint))
            }
        }
    }

    @Composable
    override fun SnackbarHost(driver: MeowSnackbarDriver) {
        val testDriver = driver as? TestSnackbarDriver ?: return
        val msg = testDriver.message ?: return
        Row(
            modifier =
                Modifier
                    .padding(12.dp)
                    .background(MeowTheme.colors.onSurface, TestShapes.item)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicText(msg, style = MeowTheme.typography.summary.copy(color = MeowTheme.colors.surface))
            val action = testDriver.actionLabel
            if (!action.isNullOrBlank()) {
                BasicText(
                    action,
                    style = MeowTheme.typography.button.copy(color = MeowTheme.colors.primary),
                    modifier =
                        Modifier.clickable(role = Role.Button) {
                            testDriver.pending?.complete(MeowSnackbarResult.ActionPerformed)
                        },
                )
            }
        }
    }
}
