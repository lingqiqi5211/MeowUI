package io.github.lingqiqi5211.meowui.theme.miuix.glass

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.blur.asMiuixBackdrop
import io.github.lingqiqi5211.meowui.blur.asMiuixLayerBackdrop
import io.github.lingqiqi5211.meowui.component.LocalMeowPageVisible
import io.github.lingqiqi5211.meowui.component.MeowTopBarAction
import io.github.lingqiqi5211.meowui.component.rememberMeowHaptics
import io.github.lingqiqi5211.meowui.component.resolveCurrentRequired
import io.github.lingqiqi5211.meowui.component.resolvedGroups
import io.github.lingqiqi5211.meowui.spi.LocalMeowOverlayBackdropHandle
import io.github.lingqiqi5211.meowui.spi.LocalMeowOverlayRailHost
import io.github.lingqiqi5211.meowui.spi.LocalMeowRailPrimaryRoute
import io.github.lingqiqi5211.meowui.spi.LocalMeowTopLayer
import io.github.lingqiqi5211.meowui.spi.MeowBackdropHandle
import io.github.lingqiqi5211.meowui.spi.MeowTopLayer
import io.github.lingqiqi5211.meowui.spi.rememberMeowOverlayBackdropActive
import io.github.lingqiqi5211.meowui.theme.LocalMeowDarkTheme
import io.github.lingqiqi5211.meowui.theme.MeowBlur
import io.github.lingqiqi5211.meowui.theme.MeowTheme
import io.github.lingqiqi5211.meowui.theme.miuix.preference.miuixStartAction
import io.github.lingqiqi5211.meowui.theme.miuix.toMiuixDropdownEntries
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.HorizontalDivider as MiuixHorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.IconButton as MiuixIconButton
import top.yukonga.miuix.kmp.basic.ScrollBehavior as MiuixTopAppBarScrollBehavior
import top.yukonga.miuix.kmp.basic.TextButton as MiuixTextButton
import top.yukonga.miuix.kmp.glass.GlassDropdownPopup
import top.yukonga.miuix.kmp.glass.GlassDropdownPreference as MiuixGlassDropdownPreference
import top.yukonga.miuix.kmp.glass.GlassFloatingActionButton
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassIconDropdownMenu
import top.yukonga.miuix.kmp.glass.GlassPopup
import top.yukonga.miuix.kmp.glass.GlassPopupDefaults
import top.yukonga.miuix.kmp.glass.GlassPopupItem
import top.yukonga.miuix.kmp.glass.GlassSecondaryPopup
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.glass.glassPopupAnchor
import top.yukonga.miuix.kmp.glass.glassPopupAnchorContent
import top.yukonga.miuix.kmp.glass.glassSearchBarTransition
import top.yukonga.miuix.kmp.glass.glassSurface
import top.yukonga.miuix.kmp.glass.rememberGlassPopupAnchor
import top.yukonga.miuix.kmp.material.GlassDefaults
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
    val isDark = LocalMeowDarkTheme.current
    val railHost = LocalMeowOverlayRailHost.current
    val hasOverlayRail = railHost != null
    val isPrimaryRoute = LocalMeowRailPrimaryRoute.current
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

    val bandBrush = remember(baseColor) { GlassTopAppBarDefaults.bandBrush(baseColor) }

    GlassTopAppBar(
        title = title,
        subtitle = subtitle,
        modifier = modifier,
        expandable = !hasOverlayRail,
        style = GlassDefaults.style(isDark),
        contentModifier =
            Modifier
                .glassSearchBarTransition(
                    expanded = glassSearchExpanded,
                    blurEnabled = MeowBlur.isBlurActive(),
                ) { 1f }
                .then(
                    if (railHost != null) {
                        Modifier.windowInsetsPadding(railHost.startInsets)
                    } else {
                        Modifier
                            .windowInsetsPadding(
                                WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal),
                            ).windowInsetsPadding(
                                WindowInsets.navigationBars.only(WindowInsetsSides.Horizontal),
                            )
                    },
                ),
        // 有悬浮玻璃侧栏时启用默认窗口边距以对齐侧栏顶部安全区与收起胶囊；
        // 无侧栏时保持与经典顶栏一致的水平边距，避免无状态栏窗口切换玻璃时发生位移。
        defaultWindowInsetsPadding = hasOverlayRail,
        titleAlpha = {
            if (railHost != null && isPrimaryRoute) railHost.titleAlpha() else 1f
        },
        centerObstructionStart =
            if (railHost != null && !isPrimaryRoute) railHost.collapsedStart() else Dp.Unspecified,
        backdrop = glass,
        progressiveBlur = true,
        bandBrush = bandBrush,
        buttonSize = GlassTopAppBarDefaults.ButtonSize,
        scrollBehavior = scrollBehavior,
        navigationIcon = { resolvedNavigationIcon?.invoke() },
        actions = {
            if (actionItems.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    actionItems.forEachIndexed { index, action ->
                        val actionKey =
                            when (action) {
                                is MeowTopBarAction.Icon -> "icon:${action.contentDescription}"
                                is MeowTopBarAction.Text -> "text:${action.text}"
                                is MeowTopBarAction.Menu -> "menu:${action.contentDescription}"
                            }
                        key(actionKey, index) {
                            GlassTopBarAction(action)
                        }
                    }
                }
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
                    painter = action.icon.resolveCurrentRequired().rememberPainter(),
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
            val entries = remember(groups, haptics) { groups.toMiuixDropdownEntries(haptics, isGlass = true) }
            val iconPainter = action.icon.resolveCurrentRequired().rememberPainter()
            val overlayBackdrop = LocalMeowOverlayBackdropHandle.current
            val topLayer = LocalMeowTopLayer.current
            val pageVisible = LocalMeowPageVisible.current
            val useGlassTransformMenu = topLayer != null && overlayBackdrop != null
            val anchor = if (useGlassTransformMenu) rememberGlassPopupAnchor() else null
            LaunchedEffect(pageVisible) {
                if (!pageVisible && expanded) expanded = false
            }
            rememberMeowOverlayBackdropActive(expanded, exitHoldMillis = 600L)

            val buttonModifier =
                if (anchor != null) {
                    action.modifier.glassPopupAnchor(
                        anchor = anchor,
                        cornerRadius = GlassTopAppBarDefaults.ButtonSize / 2,
                        floating = true,
                    )
                } else {
                    action.modifier
                }
            val iconTint = MiuixTheme.colorScheme.onBackground
            GlassTopBarIconButton(
                onClick = {
                    if (!expanded) haptics.menuOpened()
                    expanded = !expanded
                },
                modifier = buttonModifier,
                enabled = action.enabled && groups.isNotEmpty(),
            ) {
                MiuixIcon(
                    painter = iconPainter,
                    contentDescription = action.contentDescription,
                    modifier = if (anchor != null) Modifier.glassPopupAnchorContent(anchor) else Modifier,
                    tint = iconTint,
                )
                if (!useGlassTransformMenu) {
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
                            renderInRootScaffold = true,
                            collapseOnSelection = action.collapseOnSelection,
                        )
                    }
                }
            }
            if (useGlassTransformMenu && anchor != null) {
                val isDark = LocalMeowDarkTheme.current
                val visuals = GlassPopupDefaults.visuals(style = GlassDefaults.style(isDark))
                val glassBackdrop = overlayBackdrop.asMiuixBackdrop()
                MeowTopLayer {
                    GlassIconDropdownMenu(
                        show = expanded,
                        onDismissRequest = { expanded = false },
                        anchor = anchor,
                        anchorContent = {
                            MiuixIcon(
                                painter = iconPainter,
                                contentDescription = null,
                                tint = iconTint,
                            )
                        },
                        entries = entries,
                        backdrop = glassBackdrop,
                        visuals = visuals,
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
    rememberMeowOverlayBackdropActive(expanded, exitHoldMillis = 600L)
    val isDark = LocalMeowDarkTheme.current
    val glass = overlayBackdrop.asMiuixBackdrop()
    val visuals = GlassPopupDefaults.visuals(style = GlassDefaults.style(isDark))
    val topLayer = LocalMeowTopLayer.current
    val groups = remember(entries) { entries.filter { it.items.isNotEmpty() } }

    if (topLayer == null || glass == null) {
        OverlayCascadingListPopup(
            show = expanded,
            surface = if (glass != null) glassSurface(glass, visuals) else null,
            entries = entries,
            onDismissRequest = onDismissRequest,
            renderInRootScaffold = true,
            collapseOnSelection = collapseOnSelection,
        )
        return
    }

    var anchorBounds by remember { mutableStateOf(Rect.Zero) }
    Box(
        modifier =
            Modifier.onGloballyPositioned { coords ->
                val target = coords.parentLayoutCoordinates?.takeIf { it.isAttached } ?: coords
                if (target.isAttached) {
                    anchorBounds = target.boundsInWindow()
                }
            },
    )

    val hasSubmenus = remember(groups) { groups.any { g -> g.items.any { !it.children.isNullOrEmpty() } } }
    if (!hasSubmenus) {
        MeowTopLayer {
            GlassDropdownPopup(
                entries = groups,
                show = expanded,
                onDismissRequest = onDismissRequest,
                anchorBounds = anchorBounds,
                backdrop = glass,
                visuals = visuals,
                collapseOnSelection = collapseOnSelection,
            )
        }
        return
    }

    var submenuPath by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var submenuOpen by remember { mutableStateOf(false) }
    var submenuAnchor by remember { mutableStateOf(Rect.Zero) }
    LaunchedEffect(expanded) {
        if (!expanded) submenuOpen = false
    }
    val submenuEntry = submenuPath?.let { groups.getOrNull(it.first) }
    val submenuItem = submenuPath?.let { submenuEntry?.items?.getOrNull(it.second) }
    val submenuShown = expanded && submenuOpen && !submenuItem?.children.isNullOrEmpty()

    MeowTopLayer {
        GlassPopup(
            show = expanded,
            onDismissRequest = {
                submenuOpen = false
                onDismissRequest()
            },
            anchorBounds = anchorBounds,
            backdrop = glass,
            visuals = visuals,
        ) {
            groups.forEachIndexed { groupIndex, entry ->
                entry.items.forEachIndexed { itemIndex, item ->
                    val children = item.children.orEmpty()
                    val hasChildren = children.isNotEmpty()
                    val rowBounds = if (hasChildren) remember(groupIndex, itemIndex) { mutableStateOf(Rect.Zero) } else null
                    GlassPopupItem(
                        item = item,
                        showArrow = hasChildren,
                        enabled = entry.enabled && item.enabled,
                        modifier =
                            if (rowBounds != null) {
                                Modifier.onGloballyPositioned { coords ->
                                    if (!submenuShown && coords.isAttached) {
                                        rowBounds.value = coords.boundsInWindow()
                                    }
                                }
                            } else {
                                Modifier
                            },
                        onClick = {
                            if (hasChildren) {
                                submenuAnchor = rowBounds?.value ?: anchorBounds
                                submenuPath = groupIndex to itemIndex
                                submenuOpen = true
                            } else {
                                item.onClick?.invoke()
                                if (collapseOnSelection) {
                                    submenuOpen = false
                                    onDismissRequest()
                                }
                            }
                        },
                    )
                }
                if (groupIndex < groups.lastIndex) {
                    GlassPopupInsetDivider()
                }
            }
        }
        if (submenuPath != null && submenuItem != null) {
            GlassSecondaryPopup(
                show = submenuShown,
                onDismissRequest = { submenuOpen = false },
                anchorBounds = submenuAnchor,
                backdrop = glass,
                visuals = visuals,
                onDismissFinished = {
                    if (!submenuShown) {
                        submenuPath = null
                    }
                },
            ) {
                GlassPopupItem(
                    item = submenuItem,
                    showArrow = true,
                    enabled = true,
                    onClick = { submenuOpen = false },
                )
                GlassPopupInsetDivider()
                submenuItem.children.orEmpty().forEach { child ->
                    GlassPopupItem(
                        item = child,
                        enabled = submenuEntry?.enabled == true && submenuItem.enabled && child.enabled,
                        onClick = {
                            child.onClick?.invoke()
                            if (collapseOnSelection) {
                                submenuOpen = false
                                onDismissRequest()
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun GlassPopupInsetDivider() {
    MiuixHorizontalDivider(
        modifier =
            Modifier.padding(
                horizontal = GlassPopupDefaults.DividerPaddingHorizontal,
                vertical = GlassPopupDefaults.DividerPaddingVertical,
            ),
        thickness = GlassPopupDefaults.DividerThickness,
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
    leading: (@Composable () -> Unit)?,
    optionLabel: (T) -> String,
    optionSummary: ((T) -> String?)?,
    optionEnabled: ((T) -> Boolean)?,
    optionLeading: (@Composable (T) -> Unit)?,
    collapseOnSelection: Boolean,
    overlayBackdrop: MeowBackdropHandle,
) {
    val glass = overlayBackdrop.asMiuixBackdrop() ?: return
    val isDark = LocalMeowDarkTheme.current
    val visuals = GlassPopupDefaults.visuals(style = GlassDefaults.style(isDark))
    var popupExpanded by remember { mutableStateOf(false) }
    rememberMeowOverlayBackdropActive(popupExpanded)
    val startAction = miuixStartAction(leading, enabled)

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
            renderInRootScaffold = true,
            summary = summary,
            startAction = startAction,
            visuals = visuals,
            onExpandedChange = { popupExpanded = it },
        )
        return
    }

    val haptics = rememberMeowHaptics()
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
    MiuixGlassDropdownPreference(
        entries = entries,
        title = title,
        backdrop = glass,
        modifier = modifier,
        enabled = enabled,
        showValue = true,
        renderInRootScaffold = true,
        summary = summary,
        startAction = startAction,
        visuals = visuals,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = { popupExpanded = it },
    )
}

@Composable
internal fun GlassFab(
    icon: Painter,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier,
    backdrop: MeowBackdropHandle,
) {
    val glass = backdrop.asMiuixLayerBackdrop() ?: return
    val isDark = LocalMeowDarkTheme.current
    GlassFloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        backdrop = glass,
        style = GlassDefaults.style(isDark),
    ) {
        MiuixIcon(
            painter = icon,
            contentDescription = contentDescription,
            tint = MeowTheme.colors.onPrimary,
        )
    }
}
