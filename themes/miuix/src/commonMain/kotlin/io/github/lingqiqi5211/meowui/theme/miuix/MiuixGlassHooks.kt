package io.github.lingqiqi5211.meowui.theme.miuix

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import io.github.lingqiqi5211.meowui.component.MeowAppearanceLabels
import io.github.lingqiqi5211.meowui.component.MeowAppearanceOptions
import io.github.lingqiqi5211.meowui.component.MeowHaptics
import io.github.lingqiqi5211.meowui.component.MeowMenuItem
import io.github.lingqiqi5211.meowui.component.MeowNavigationItem
import io.github.lingqiqi5211.meowui.component.MeowNavigationRailState
import io.github.lingqiqi5211.meowui.component.MeowPreferenceSectionScope
import io.github.lingqiqi5211.meowui.component.MeowTabRowStyle
import io.github.lingqiqi5211.meowui.component.MeowTopBarAction
import io.github.lingqiqi5211.meowui.core.MeowSuiteOption
import io.github.lingqiqi5211.meowui.core.MeowUiStyle
import io.github.lingqiqi5211.meowui.spi.InternalMeowUiApi
import io.github.lingqiqi5211.meowui.spi.MeowBackdropHandle
import io.github.lingqiqi5211.meowui.spi.MeowBlurExtension
import io.github.lingqiqi5211.meowui.spi.MeowStyleChoice
import io.github.lingqiqi5211.meowui.theme.MeowAppearance
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.ScrollBehavior as MiuixTopAppBarScrollBehavior

/**
 * `:themes:meowui-miuix` 与 `:themes:meowui-miuix-glass` 之间的零反射插件契约。
 *
 * 未引入 `:themes:meowui-miuix-glass` 时，`:themes:meowui-miuix` 以零 `miuix-glass` / `miuix-blur`
 * 依赖独立编译运行经典 Miuix；由该模块的 `GlassSuite()` 与 `MiuixGlassSuite()` 传入实现后启用 Glass 表面。
 */
@Stable
@InternalMeowUiApi
interface MiuixGlassHooks {
    /** Glass 采样所需的背景模糊，由 [MiuixSuite] 默认注册到 `MeowConfig.blur`。 */
    val blur: MeowBlurExtension

    val declaredOptions: List<MeowSuiteOption<*>>

    val expandedRailWidth: Dp

    fun requiresBlur(appearance: MeowAppearance): Boolean

    fun isGlassActive(
        appearance: MeowAppearance,
        blurActive: Boolean,
    ): Boolean

    fun styleChoices(
        suiteDisplayName: String,
        appearance: MeowAppearance,
        labels: MeowAppearanceLabels,
        options: MeowAppearanceOptions,
    ): List<MeowStyleChoice>? = null

    fun contributeInterfaceOptions(
        scope: MeowPreferenceSectionScope,
        appearance: MeowAppearance,
        onAppearanceChange: (MeowAppearance) -> Unit,
        labels: MeowAppearanceLabels,
        options: MeowAppearanceOptions,
    )

    fun hasLayerBackdrop(backdrop: MeowBackdropHandle?): Boolean

    fun hasOverlayBackdrop(backdrop: MeowBackdropHandle?): Boolean

    @Composable
    fun searchScaffoldModifier(
        modifier: Modifier,
        expanded: Boolean,
    ): Modifier

    @Composable
    fun TopBar(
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
    )

    @Composable
    fun AnchoredMenu(
        expanded: Boolean,
        onDismissRequest: () -> Unit,
        entries: List<DropdownEntry>,
        collapseOnSelection: Boolean,
        overlayBackdrop: MeowBackdropHandle,
    )

    @Composable
    fun TabRow(
        tabs: List<String>,
        selectedIndex: Int,
        onTabSelected: (Int) -> Unit,
        modifier: Modifier,
        style: MeowTabRowStyle,
    )

    @Composable
    fun NavigationBar(
        items: List<MeowNavigationItem>,
        selectedIndex: Int,
        onSelectItem: (Int) -> Unit,
        modifier: Modifier,
        showLabels: Boolean,
        backdrop: MeowBackdropHandle?,
    )

    @Composable
    fun decorateFloatingBarSurface(
        modifier: Modifier,
        backdrop: MeowBackdropHandle?,
        shape: Shape,
    ): Modifier?

    @Composable
    fun PersistentRailHost(
        rail: (@Composable () -> Unit)?,
        glassActive: Boolean,
        modifier: Modifier,
        content: @Composable () -> Unit,
    )

    @Composable
    fun NavigationRail(
        items: List<MeowNavigationItem>,
        selectedIndex: Int,
        onSelectItem: (Int) -> Unit,
        modifier: Modifier,
        state: MeowNavigationRailState?,
        expandContentDescription: String,
        collapseContentDescription: String,
        railBackdrop: MeowBackdropHandle?,
        secondaryItems: List<MeowNavigationItem> = emptyList(),
        selectedSecondaryIndex: Int = -1,
        onSelectSecondaryItem: ((Int) -> Unit)? = null,
    )

    @Composable
    fun TextField(
        value: String,
        onValueChange: (String) -> Unit,
        modifier: Modifier,
        placeholder: String,
        isError: Boolean,
        singleLine: Boolean,
        minLines: Int,
        maxLines: Int,
    )

    @Composable
    fun sheetCardContainerColor(): Color

    @Composable
    fun <T> PopupPreference(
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
    )

    @Composable
    fun DialogShell(
        show: Boolean,
        title: String?,
        titleColor: Color,
        summary: String?,
        insideMargin: DpSize,
        onDismissRequest: (() -> Unit)?,
        overlayBackdrop: MeowBackdropHandle,
        content: @Composable () -> Unit,
    )

    @Composable
    fun DialogButtons(
        confirmText: String,
        cancelText: String?,
        onConfirm: () -> Unit,
        onCancel: () -> Unit,
        modifier: Modifier,
        confirmEnabled: Boolean,
        destructive: Boolean,
        confirmModifier: Modifier,
        cancelModifier: Modifier,
    )

    @Composable
    fun BottomSheet(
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
    )

    @Composable
    fun SearchBarCollapsed(placeholder: String)

    @Composable
    fun SearchBarExpandedOverlay(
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
    )

    @Composable
    fun Fab(
        icon: Painter,
        contentDescription: String,
        onClick: () -> Unit,
        modifier: Modifier,
        backdrop: MeowBackdropHandle,
    )
}

/**
 * 递归把 [MeowMenuItem] 分组转换为 Miuix `DropdownEntry`，叶子项点选时触发 `Confirm` 触感。
 */
@InternalMeowUiApi
fun List<List<MeowMenuItem>>.toMiuixDropdownEntries(
    haptics: MeowHaptics,
    isGlass: Boolean = false,
): List<DropdownEntry> =
    map { group ->
        DropdownEntry(items = group.map { it.toMiuixDropdownItem(haptics, isGlass) })
    }

private fun MeowMenuItem.toMiuixDropdownItem(
    haptics: MeowHaptics,
    isGlass: Boolean,
): DropdownItem {
    val onPicked = onClick
    val resolvedIcon = icon?.resolveOrNull(MeowUiStyle.Miuix, isGlass = isGlass)
    return DropdownItem(
        text = text,
        summary = summary,
        enabled = enabled,
        selected = selected == true,
        onClick = {
            haptics.picked()
            onPicked()
        },
        icon =
            resolvedIcon?.let { source ->
                { modifier ->
                    MiuixIcon(
                        painter = source.rememberPainter(),
                        contentDescription = null,
                        modifier = modifier,
                    )
                }
            },
        children = children.takeIf { it.isNotEmpty() }?.map { it.toMiuixDropdownItem(haptics, isGlass) },
    )
}
