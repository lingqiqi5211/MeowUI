package io.github.lingqiqi5211.meowui.theme.miuix.glass

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import io.github.lingqiqi5211.meowui.blur.MeowBlurExtension
import io.github.lingqiqi5211.meowui.blur.asMiuixBackdrop
import io.github.lingqiqi5211.meowui.blur.asMiuixLayerBackdrop
import io.github.lingqiqi5211.meowui.component.MeowAppearanceLabels
import io.github.lingqiqi5211.meowui.component.MeowAppearanceOptions
import io.github.lingqiqi5211.meowui.component.MeowNavigationItem
import io.github.lingqiqi5211.meowui.component.MeowNavigationRailState
import io.github.lingqiqi5211.meowui.component.MeowPreferenceSectionScope
import io.github.lingqiqi5211.meowui.component.MeowTabRowStyle
import io.github.lingqiqi5211.meowui.component.MeowTopBarAction
import io.github.lingqiqi5211.meowui.core.MeowBuiltInSuiteOptions
import io.github.lingqiqi5211.meowui.core.MeowSuiteOption
import io.github.lingqiqi5211.meowui.core.MeowUiStyle
import io.github.lingqiqi5211.meowui.spi.MeowBackdropHandle
import io.github.lingqiqi5211.meowui.spi.MeowBlurExtension
import io.github.lingqiqi5211.meowui.spi.MeowStyleChoice
import io.github.lingqiqi5211.meowui.theme.MeowAppearance
import io.github.lingqiqi5211.meowui.theme.MeowBlur
import io.github.lingqiqi5211.meowui.theme.MeowColorScheme
import io.github.lingqiqi5211.meowui.theme.miuix.MiuixGlassHooks
import io.github.lingqiqi5211.meowui.theme.miuix.MiuixOverscrollBounceLabel
import io.github.lingqiqi5211.meowui.theme.miuix.MiuixSuite
import io.github.lingqiqi5211.meowui.theme.miuix.MiuixSuiteOptions
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.ScrollBehavior as MiuixTopAppBarScrollBehavior
import top.yukonga.miuix.kmp.glass.GlassNavigationRailDefaults
import top.yukonga.miuix.kmp.glass.rememberGlassSearchBarAlpha

/** Miuix Glass 声明的可持久化差异项。 */
object MiuixGlassOptions {
    val GlassEnabled: MeowSuiteOption<Boolean> = MeowBuiltInSuiteOptions.MiuixGlassEnabled
}

/**
 * 固定使用 Glass 的 Miuix 套件，传给 `MeowConfig.miuix` 即为 MD3E + Glass 组合，外观页不显示 Glass 开关。
 *
 * 所需的背景模糊已自带；设备不支持模糊时显示为经典 Miuix 表面。
 */
fun GlassSuite(
    displayName: String = "Miuix Glass",
    exposedOptions: Set<MeowSuiteOption<*>> = setOf(MiuixSuiteOptions.MonetEnabled),
    overscrollBounceLabel: Pair<String, String> = MiuixOverscrollBounceLabel,
    tokenTransform: ((MeowColorScheme) -> MeowColorScheme)? = null,
    symbolWeight: Float? = null,
): MiuixSuite =
    MiuixSuite(
        glass = DefaultMiuixGlassHooks(alwaysOn = true),
        displayName = displayName,
        exposedOptions = exposedOptions,
        overscrollBounceLabel = overscrollBounceLabel,
        tokenTransform = tokenTransform,
        symbolWeight = symbolWeight,
    )

/**
 * 可在经典 Miuix 与 Glass 之间切换的套件，传给 `MeowConfig.miuix` 即为 MD3E + Miuix + Glass 组合。
 *
 * 外观页「界面风格」提供经典 Miuix 与 Glass 两个选项，默认经典 Miuix。所需的背景模糊已自带，
 * 设备不支持模糊时显示为经典 Miuix 表面。
 */
fun MiuixGlassSuite(
    displayName: String = "Miuix",
    exposedOptions: Set<MeowSuiteOption<*>> = setOf(MiuixSuiteOptions.MonetEnabled),
    overscrollBounceLabel: Pair<String, String> = MiuixOverscrollBounceLabel,
    tokenTransform: ((MeowColorScheme) -> MeowColorScheme)? = null,
    symbolWeight: Float? = null,
): MiuixSuite =
    MiuixSuite(
        glass = DefaultMiuixGlassHooks(alwaysOn = false),
        displayName = displayName,
        exposedOptions = exposedOptions,
        overscrollBounceLabel = overscrollBounceLabel,
        tokenTransform = tokenTransform,
        symbolWeight = symbolWeight,
    )

@Immutable
internal data class DefaultMiuixGlassHooks(
    private val alwaysOn: Boolean,
) : MiuixGlassHooks {
    override val blur: MeowBlurExtension = MeowBlurExtension()

    override val declaredOptions: List<MeowSuiteOption<*>> =
        listOf(MiuixGlassOptions.GlassEnabled)

    override val expandedRailWidth: Dp
        get() = GlassNavigationRailDefaults.ExpandedWidth

    override fun requiresBlur(appearance: MeowAppearance): Boolean =
        appearance.style == MeowUiStyle.Miuix &&
            (alwaysOn || appearance[MiuixGlassOptions.GlassEnabled])

    override fun isGlassActive(
        appearance: MeowAppearance,
        blurActive: Boolean,
    ): Boolean = blurActive && (alwaysOn || appearance[MiuixGlassOptions.GlassEnabled])

    override fun styleChoices(
        suiteDisplayName: String,
        appearance: MeowAppearance,
        labels: MeowAppearanceLabels,
        options: MeowAppearanceOptions,
    ): List<MeowStyleChoice>? {
        if (alwaysOn) return null
        val showGlass = options.miuixGlass && MeowBlur.isSupported
        val glassSelected =
            showGlass &&
                appearance.style == MeowUiStyle.Miuix &&
                appearance[MiuixGlassOptions.GlassEnabled]
        return buildList {
            add(
                MeowStyleChoice(
                    id = MeowUiStyle.Miuix.name,
                    label = suiteDisplayName,
                    selected = appearance.style == MeowUiStyle.Miuix && !glassSelected,
                    onSelect = { current ->
                        current
                            .copy(style = MeowUiStyle.Miuix)
                            .withOption(MiuixGlassOptions.GlassEnabled, false)
                    },
                ),
            )
            if (showGlass) {
                add(
                    MeowStyleChoice(
                        id = "MiuixGlass",
                        label = labels.miuixGlass,
                        selected = glassSelected,
                        onSelect = { current ->
                            current
                                .copy(style = MeowUiStyle.Miuix)
                                .withOption(MiuixGlassOptions.GlassEnabled, true)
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

    override fun hasLayerBackdrop(backdrop: MeowBackdropHandle?): Boolean =
        backdrop.asMiuixLayerBackdrop() != null

    override fun hasOverlayBackdrop(backdrop: MeowBackdropHandle?): Boolean =
        backdrop.asMiuixBackdrop() != null

    @Composable
    override fun searchScaffoldModifier(
        modifier: Modifier,
        expanded: Boolean,
    ): Modifier {
        val searchBarAlpha = rememberGlassSearchBarAlpha(expanded)
        return modifier
            .graphicsLayer { alpha = searchBarAlpha.value }
            .then(if (expanded) Modifier.clearAndSetSemantics {} else Modifier)
    }

    @Composable
    override fun TopBar(
        title: String,
        subtitle: String,
        modifier: Modifier,
        baseColor: Color,
        backdrop: MeowBackdropHandle,
        scrollBehavior: MiuixTopAppBarScrollBehavior?,
        glassSearchExpanded: Boolean,
        onBackClick: (() -> Unit)?,
        navigationModifier: Modifier,
        navigationIcon: (@Composable () -> Unit)?,
        actionItems: List<MeowTopBarAction>,
        backContentDescription: String,
    ) {
        GlassTopBar(
            title = title,
            subtitle = subtitle,
            modifier = modifier,
            baseColor = baseColor,
            backdrop = backdrop,
            scrollBehavior = scrollBehavior,
            glassSearchExpanded = glassSearchExpanded,
            onBackClick = onBackClick,
            navigationModifier = navigationModifier,
            navigationIcon = navigationIcon,
            actionItems = actionItems,
            backContentDescription = backContentDescription,
        )
    }

    @Composable
    override fun AnchoredMenu(
        expanded: Boolean,
        onDismissRequest: () -> Unit,
        entries: List<DropdownEntry>,
        collapseOnSelection: Boolean,
        overlayBackdrop: MeowBackdropHandle,
    ) {
        GlassAnchoredMenu(
            expanded = expanded,
            onDismissRequest = onDismissRequest,
            entries = entries,
            collapseOnSelection = collapseOnSelection,
            overlayBackdrop = overlayBackdrop,
        )
    }

    @Composable
    override fun TabRow(
        tabs: List<String>,
        selectedIndex: Int,
        onTabSelected: (Int) -> Unit,
        modifier: Modifier,
        style: MeowTabRowStyle,
    ) {
        GlassTabRowContent(
            tabs = tabs,
            selectedIndex = selectedIndex,
            onTabSelected = onTabSelected,
            modifier = modifier,
            style = style,
        )
    }

    @Composable
    override fun NavigationBar(
        items: List<MeowNavigationItem>,
        selectedIndex: Int,
        onSelectItem: (Int) -> Unit,
        modifier: Modifier,
        showLabels: Boolean,
        backdrop: MeowBackdropHandle?,
    ) {
        GlassNavigationBarContent(
            items = items,
            selectedIndex = selectedIndex,
            onSelectItem = onSelectItem,
            modifier = modifier,
            showLabels = showLabels,
            backdrop = backdrop,
        )
    }

    @Composable
    override fun decorateFloatingBarSurface(
        modifier: Modifier,
        backdrop: MeowBackdropHandle?,
        shape: Shape,
    ): Modifier? =
        glassFloatingBarSurface(
            modifier = modifier,
            backdrop = backdrop,
        )

    @Composable
    override fun PersistentRailHost(
        rail: (@Composable () -> Unit)?,
        glassActive: Boolean,
        modifier: Modifier,
        content: @Composable () -> Unit,
    ) {
        GlassPersistentRailHost(
            rail = rail,
            glassActive = glassActive,
            modifier = modifier,
            content = content,
        )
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
        railBackdrop: MeowBackdropHandle?,
        secondaryItems: List<MeowNavigationItem>,
        selectedSecondaryIndex: Int,
        onSelectSecondaryItem: ((Int) -> Unit)?,
    ) {
        GlassNavigationRailContent(
            items = items,
            selectedIndex = selectedIndex,
            onSelectItem = onSelectItem,
            modifier = modifier,
            state = state,
            expandContentDescription = expandContentDescription,
            collapseContentDescription = collapseContentDescription,
            railBackdrop = railBackdrop,
            secondaryItems = secondaryItems,
            selectedSecondaryIndex = selectedSecondaryIndex,
            onSelectSecondaryItem = onSelectSecondaryItem,
        )
    }

    @Composable
    override fun TextField(
        value: String,
        onValueChange: (String) -> Unit,
        modifier: Modifier,
        placeholder: String,
        isError: Boolean,
        singleLine: Boolean,
        minLines: Int,
        maxLines: Int,
    ) {
        GlassDialogTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier,
            placeholder = placeholder,
            isError = isError,
            singleLine = singleLine,
            minLines = minLines,
            maxLines = maxLines,
        )
    }

    @Composable
    override fun sheetCardContainerColor(): Color = glassSheetCardContainerColor()

    @Composable
    override fun <T> PopupPreference(
        title: String,
        value: T,
        groups: List<List<T>>,
        onValueChange: (T) -> Unit,
        modifier: Modifier,
        summary: String?,
        enabled: Boolean,
        leading: (@Composable () -> Unit)?,
        optionLabel: (T) -> String,
        optionSummary: ((T) -> String?)?,
        optionEnabled: ((T) -> Boolean)?,
        optionLeading: (@Composable (T) -> Unit)?,
        collapseOnSelection: Boolean,
        overlayBackdrop: MeowBackdropHandle,
    ) {
        GlassPopupPreference(
            title = title,
            value = value,
            groups = groups,
            onValueChange = onValueChange,
            modifier = modifier,
            summary = summary,
            enabled = enabled,
            leading = leading,
            optionLabel = optionLabel,
            optionSummary = optionSummary,
            optionEnabled = optionEnabled,
            optionLeading = optionLeading,
            collapseOnSelection = collapseOnSelection,
            overlayBackdrop = overlayBackdrop,
        )
    }

    @Composable
    override fun DialogShell(
        show: Boolean,
        title: String?,
        titleColor: Color,
        summary: String?,
        insideMargin: DpSize,
        onDismissRequest: (() -> Unit)?,
        overlayBackdrop: MeowBackdropHandle,
        content: @Composable () -> Unit,
    ) {
        GlassDialogShell(
            show = show,
            title = title,
            titleColor = titleColor,
            summary = summary,
            insideMargin = insideMargin,
            onDismissRequest = onDismissRequest,
            overlayBackdrop = overlayBackdrop,
            content = content,
        )
    }

    @Composable
    override fun DialogButtons(
        confirmText: String,
        cancelText: String?,
        onConfirm: () -> Unit,
        onCancel: () -> Unit,
        modifier: Modifier,
        confirmEnabled: Boolean,
        destructive: Boolean,
        confirmModifier: Modifier,
        cancelModifier: Modifier,
    ) {
        GlassDialogButtons(
            confirmText = confirmText,
            cancelText = cancelText,
            onConfirm = onConfirm,
            onCancel = onCancel,
            modifier = modifier,
            confirmEnabled = confirmEnabled,
            destructive = destructive,
            confirmModifier = confirmModifier,
            cancelModifier = cancelModifier,
        )
    }

    @Composable
    override fun BottomSheet(
        show: Boolean,
        onDismissRequest: () -> Unit,
        modifier: Modifier,
        title: String?,
        startAction: (@Composable () -> Unit)?,
        endAction: (@Composable () -> Unit)?,
        fullHeight: Boolean,
        scrollState: ScrollState,
        overlayBackdrop: MeowBackdropHandle?,
        sheetBody: @Composable (PaddingValues) -> Unit,
    ) {
        GlassBottomSheetContent(
            show = show,
            onDismissRequest = onDismissRequest,
            modifier = modifier,
            title = title,
            startAction = startAction,
            endAction = endAction,
            fullHeight = fullHeight,
            scrollState = scrollState,
            overlayBackdrop = overlayBackdrop,
            sheetBody = sheetBody,
        )
    }

    @Composable
    override fun SearchBarCollapsed(placeholder: String) {
        GlassSearchBarCollapsed(placeholder = placeholder)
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
        glassProgress: () -> Float,
        glassCancelAlpha: () -> Float,
        content: @Composable ColumnScope.() -> Unit,
    ) {
        MiuixGlassSearchOverlay(
            query = query,
            onQueryChange = onQueryChange,
            placeholder = placeholder,
            cancelText = cancelText,
            clearContentDescription = clearContentDescription,
            focusRequester = focusRequester,
            onSubmit = onSubmit,
            onCancel = onCancel,
            expanded = expanded,
            topInset = topInset,
            progress = glassProgress,
            cancelAlpha = glassCancelAlpha,
            content = content,
        )
    }

    @Composable
    override fun Fab(
        icon: Painter,
        contentDescription: String,
        onClick: () -> Unit,
        modifier: Modifier,
        backdrop: MeowBackdropHandle,
    ) {
        GlassFab(
            icon = icon,
            contentDescription = contentDescription,
            onClick = onClick,
            modifier = modifier,
            backdrop = backdrop,
        )
    }
}
