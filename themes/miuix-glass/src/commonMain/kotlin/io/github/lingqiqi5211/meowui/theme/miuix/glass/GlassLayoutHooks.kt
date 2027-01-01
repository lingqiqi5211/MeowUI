package io.github.lingqiqi5211.meowui.theme.miuix.glass

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.blur.asMiuixBackdrop
import io.github.lingqiqi5211.meowui.blur.asMiuixLayerBackdrop
import io.github.lingqiqi5211.meowui.component.MeowTopBarAction
import io.github.lingqiqi5211.meowui.component.rememberMeowHaptics
import io.github.lingqiqi5211.meowui.component.resolvedGroups
import io.github.lingqiqi5211.meowui.spi.LocalMeowOverlayBackdropHandle
import io.github.lingqiqi5211.meowui.spi.MeowBackdropHandle
import io.github.lingqiqi5211.meowui.theme.MeowBlur
import io.github.lingqiqi5211.meowui.theme.MeowTheme
import io.github.lingqiqi5211.meowui.theme.miuix.toMiuixDropdownEntries
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.DropdownArrowEndAction
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.IconButton as MiuixIconButton
import top.yukonga.miuix.kmp.basic.IconButtonDefaults as MiuixIconButtonDefaults
import top.yukonga.miuix.kmp.basic.ScrollBehavior as MiuixTopAppBarScrollBehavior
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.basic.TextButton as MiuixTextButton
import top.yukonga.miuix.kmp.basic.TopAppBarDefaults as MiuixTopAppBarDefaults
import top.yukonga.miuix.kmp.glass.GlassDropdownPreference as MiuixGlassDropdownPreference
import top.yukonga.miuix.kmp.glass.GlassFloatingActionButton
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassPopupDefaults
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.glass.glassSearchBarTransition
import top.yukonga.miuix.kmp.glass.glassSurface
import top.yukonga.miuix.kmp.overlay.OverlayCascadingListPopup
import top.yukonga.miuix.kmp.theme.MiuixTheme

internal const val GlassSearchBlurRadius = 50f

@Composable
internal fun GlassTopBar(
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
    val glass = backdrop.asMiuixLayerBackdrop() ?: return
    val resolvedNavigationIcon: (@Composable () -> Unit)? =
        navigationIcon
            ?: onBackClick?.let { back ->
                {
                    GlassTopBarIconButton(
                        onClick = back,
                        modifier = navigationModifier,
                    ) {
                        MiuixIcon(
                            imageVector = GlassIcons.back,
                            contentDescription = backContentDescription,
                            tint = MiuixTheme.colorScheme.onBackground,
                        )
                    }
                }
            }

    GlassTopAppBar(
        title = title,
        subtitle = subtitle,
        modifier = modifier,
        contentModifier =
            Modifier
                .glassSearchBarTransition(
                    expanded = glassSearchExpanded,
                    blurEnabled = MeowBlur.isBlurActive(),
                ) { 1f }
                .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Horizontal)),
        // 默认边距会额外保证 8dp 顶部间距（为对齐玻璃侧栏），无状态栏时会让切换玻璃效果产生位移；
        // 这里只保留与经典顶栏一致的水平边距，顶部系统栏边距始终由组件自身处理。
        defaultWindowInsetsPadding = false,
        backdrop = glass,
        progressiveBlur = true,
        bandBrush = GlassTopAppBarDefaults.bandBrush(baseColor),
        buttonSize = MiuixIconButtonDefaults.MinWidth,
        scrollBehavior = scrollBehavior,
        navigationIcon = {
            if (resolvedNavigationIcon != null) {
                val inset =
                    MiuixTopAppBarDefaults.NavigationIconPadding -
                        GlassTopAppBarDefaults.HorizontalPadding
                Box(Modifier.padding(start = inset)) {
                    resolvedNavigationIcon()
                }
            }
        },
        actions = {
            if (actionItems.isNotEmpty()) {
                actionItems.forEach { GlassTopBarAction(it) }
                Spacer(
                    Modifier.width(
                        MiuixTopAppBarDefaults.ActionIconPadding -
                            GlassTopAppBarDefaults.HorizontalPadding,
                    ),
                )
            }
        },
    )
}

@Composable
private fun GlassTopBarIconButton(
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    if (enabled) {
        GlassIconButton(
            onClick = onClick,
            modifier = modifier.semantics { role = Role.Button },
            content = content,
        )
    } else {
        MiuixIconButton(
            onClick = onClick,
            modifier =
                modifier.semantics(mergeDescendants = true) {
                    role = Role.Button
                    disabled()
                },
            enabled = false,
        ) {
            content()
        }
    }
}

@Composable
private fun GlassTopBarAction(action: MeowTopBarAction) {
    when (action) {
        is MeowTopBarAction.Icon -> {
            GlassTopBarIconButton(
                onClick = action.onClick,
                modifier = action.modifier,
                enabled = action.enabled,
            ) {
                MiuixIcon(
                    imageVector = action.icon,
                    contentDescription = action.contentDescription,
                )
            }
        }

        is MeowTopBarAction.Text -> {
            MiuixTextButton(
                text = action.text,
                onClick = action.onClick,
                modifier = action.modifier,
                enabled = action.enabled,
            )
        }

        is MeowTopBarAction.Menu -> {
            val groups = action.resolvedGroups
            val haptics = rememberMeowHaptics()
            var expanded by remember { mutableStateOf(false) }
            val entries = remember(groups, haptics) { groups.toMiuixDropdownEntries(haptics) }
            val overlayBackdrop = LocalMeowOverlayBackdropHandle.current
            GlassTopBarIconButton(
                onClick = {
                    haptics.menuOpened()
                    expanded = true
                },
                modifier = action.modifier,
                enabled = action.enabled && groups.isNotEmpty(),
            ) {
                MiuixIcon(
                    imageVector = action.icon,
                    contentDescription = action.contentDescription,
                )
                if (overlayBackdrop != null) {
                    GlassAnchoredMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        entries = entries,
                        collapseOnSelection = action.collapseOnSelection,
                        overlayBackdrop = overlayBackdrop,
                    )
                } else {
                    OverlayCascadingListPopup(
                        show = expanded,
                        surface = null,
                        entries = entries,
                        onDismissRequest = { expanded = false },
                        renderInRootScaffold = false,
                        collapseOnSelection = action.collapseOnSelection,
                    )
                }
            }
        }
    }
}

@Composable
internal fun GlassAnchoredMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    entries: List<DropdownEntry>,
    collapseOnSelection: Boolean,
    overlayBackdrop: MeowBackdropHandle,
) {
    val glass = overlayBackdrop.asMiuixBackdrop()
    OverlayCascadingListPopup(
        show = expanded,
        surface = if (glass != null) glassSurface(glass, GlassPopupDefaults.visuals()) else null,
        entries = entries,
        onDismissRequest = onDismissRequest,
        renderInRootScaffold = false,
        collapseOnSelection = collapseOnSelection,
    )
}

@Composable
internal fun <T> GlassPopupPreference(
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
    overlayBackdrop: MeowBackdropHandle,
) {
    val glass = overlayBackdrop.asMiuixBackdrop() ?: return
    val singleGroup = groups.singleOrNull()
    if (
        singleGroup != null &&
        optionSummary == null &&
        optionEnabled == null &&
        optionLeading == null &&
        collapseOnSelection
    ) {
        val selectedIndex = singleGroup.indexOf(value)
        MiuixGlassDropdownPreference(
            onSelectedIndexChange = { index ->
                if (enabled) singleGroup.getOrNull(index)?.let(onValueChange)
            },
            items = singleGroup.map(optionLabel),
            selectedIndex = selectedIndex,
            title = title,
            backdrop = glass,
            modifier = modifier,
            enabled = enabled,
            showValue = selectedIndex >= 0,
            renderInRootScaffold = false,
            summary = summary,
        )
        return
    }

    val haptics = rememberMeowHaptics()
    var expanded by remember { mutableStateOf(false) }
    val entries =
        groups.map { group ->
            DropdownEntry(
                items =
                    group.map { option ->
                        DropdownItem(
                            text = optionLabel(option),
                            summary = optionSummary?.invoke(option),
                            enabled = enabled && (optionEnabled?.invoke(option) ?: true),
                            selected = option == value,
                            onClick = {
                                if (enabled) {
                                    haptics.picked()
                                    onValueChange(option)
                                }
                            },
                            icon =
                                optionLeading?.let { leading ->
                                    { iconModifier -> Box(modifier = iconModifier) { leading(option) } }
                                },
                        )
                    },
            )
        }
    val selectedLabel =
        groups
            .asSequence()
            .flatten()
            .firstOrNull { it == value }
            ?.let(optionLabel)
    val actionColor =
        if (enabled) {
            MiuixTheme.colorScheme.onSurfaceVariantActions
        } else {
            MiuixTheme.colorScheme.disabledOnSecondaryVariant
        }
    BasicComponent(
        modifier = modifier,
        title = title,
        summary = summary,
        enabled = enabled,
        onClick = {
            haptics.menuOpened()
            expanded = true
        },
        endActions = {
            if (!selectedLabel.isNullOrBlank()) {
                MiuixText(
                    text = selectedLabel,
                    modifier = Modifier.padding(end = 8.dp).weight(1f, fill = false),
                    color = actionColor,
                    style = MeowTheme.typography.value,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.End,
                )
            }
            DropdownArrowEndAction(actionColor = actionColor)
            OverlayCascadingListPopup(
                show = expanded,
                surface = glassSurface(glass, GlassPopupDefaults.visuals()),
                entries = entries,
                onDismissRequest = { expanded = false },
                renderInRootScaffold = false,
                collapseOnSelection = collapseOnSelection,
            )
        },
    )
}

@Composable
internal fun GlassFab(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier,
    backdrop: MeowBackdropHandle,
) {
    val glass = backdrop.asMiuixLayerBackdrop() ?: return
    GlassFloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        backdrop = glass,
    ) {
        MiuixIcon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = MeowTheme.colors.onPrimary,
        )
    }
}
