package io.github.lingqiqi5211.meowui.sampledesktop

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.color.MeowColorExtension
import io.github.lingqiqi5211.meowui.component.MeowAppearanceLabels
import io.github.lingqiqi5211.meowui.component.MeowAppearanceOptions
import io.github.lingqiqi5211.meowui.component.MeowAppearancePage
import io.github.lingqiqi5211.meowui.component.MeowNavHost
import io.github.lingqiqi5211.meowui.component.MeowNavigationBar
import io.github.lingqiqi5211.meowui.component.MeowNavigationBarStyle
import io.github.lingqiqi5211.meowui.component.MeowNavigationItem
import io.github.lingqiqi5211.meowui.component.MeowPreferencePage
import io.github.lingqiqi5211.meowui.component.MeowPreferenceSection
import io.github.lingqiqi5211.meowui.component.MeowSearchBar
import io.github.lingqiqi5211.meowui.component.MeowTopBarAction
import io.github.lingqiqi5211.meowui.core.MeowUiStyle
import io.github.lingqiqi5211.meowui.floatingbar.MeowFloatingBarExtension
import io.github.lingqiqi5211.meowui.preference.MeowPreferenceProvider
import io.github.lingqiqi5211.meowui.preference.rememberMeowPreferenceValue
import io.github.lingqiqi5211.meowui.preference.rememberMeowPreferenceWriter
import io.github.lingqiqi5211.meowui.spi.MeowConfig
import io.github.lingqiqi5211.meowui.theme.MeowAppearance
import io.github.lingqiqi5211.meowui.theme.MeowColorSpec
import io.github.lingqiqi5211.meowui.theme.MeowPaletteStyle
import io.github.lingqiqi5211.meowui.theme.MeowTheme
import io.github.lingqiqi5211.meowui.theme.MeowThemeMode
import io.github.lingqiqi5211.meowui.theme.material.MaterialExpressiveSuite
import io.github.lingqiqi5211.meowui.theme.miuix.glass.MiuixGlassSuite

private val SampleDesktopMeowConfig =
    MeowConfig(
        material = MaterialExpressiveSuite(),
        miuix = MiuixGlassSuite(),
        color = MeowColorExtension(),
        floatingBar = MeowFloatingBarExtension(),
    )

/** 外观页当前显示哪些内置行。示例没有侧栏导航与预测式返回接入，对应行关掉。 */
private val SampleDesktopAppearanceOptions =
    MeowAppearanceOptions(
        sideNavigationRail = false,
        predictiveBack = false,
    )

/**
 * 外观页文案：库默认是英文，这里换成本示例的中文。
 *
 * 定制只走公开的 [MeowAppearanceLabels] 与 [MeowAppearanceOptions]；不通过 `extraContent`
 * 重画任何内置行。验收脚本按这里的文本定位控件。
 */
internal val SampleDesktopAppearanceLabels =
    MeowAppearanceLabels(
        title = "外观",
        themeColor = "主题色",
        themeMode = "深浅模式",
        systemMode = "跟随系统",
        lightMode = "浅色",
        darkMode = "深色",
        colorSettings = "颜色",
        paletteStyle = "色彩风格",
        colorSpec = "色彩标准",
        miuixMonet = "Monet 取色",
        miuixMonetSummary = "由壁纸或种子色生成整套配色",
        miuixGlass = "Miuix 玻璃材质",
        miuixGlassSummary = "为顶栏、悬浮底栏和浮层启用玻璃效果",
        interfaceSettings = "界面",
        interfaceStyle = "界面风格",
        blur = "背景模糊",
        blurSummary = "顶栏对身后内容做磨砂，不可用时退回不透明底色",
        interfaceScale = "界面缩放",
        interfaceScaleSummary = "调整整个界面的尺寸",
        defaultValue = "默认",
        customColor = "自定义颜色",
        dialogConfirm = "完成",
        dialogCancel = "取消",
    )

/**
 * 示例应用的唯一页面树。
 *
 * 页面只写一份：风格、深浅色、动态取色、种子色与 Blur 都由 [MeowTheme] 按
 * [MeowAppearance] 分发到 Material 3 Expressive 或 Miuix，示例里没有任何
 * `if (style == ...)` 分支。
 *
 * 外观设置不手写：外观页是库内置的 [MeowAppearancePage]，主题与页面共用同一份
 * [MeowAppearance]。外观项存放在同一个 `InMemoryPreferenceStore` 里，所以外观页显示的每一个
 * 开关都真正写进 key 并立刻生效；进程退出即丢弃，不读写磁盘。
 */
@Composable
internal fun SampleDesktopApp(state: SampleDesktopState) {
    MeowPreferenceProvider(state.store) {
        DesktopContent(state)
    }
}

@Composable
private fun DesktopContent(state: SampleDesktopState) {
    val appearance = rememberDesktopAppearance()
    val onAppearanceChange = rememberDesktopAppearanceWriter(appearance)

    // MeowNavHost 会缓存 entry 的内容 lambda，直接捕获的参数会停在旧快照上；
    // 经 rememberUpdatedState 中转后，缓存的 lambda 每次重组都能读到最新外观。
    val currentAppearance by rememberUpdatedState(appearance)
    val currentAppearanceChange by rememberUpdatedState<(MeowAppearance) -> Unit>(onAppearanceChange)

    MeowTheme(appearance = appearance, config = SampleDesktopMeowConfig) {
        val backStack = state.backStack
        MeowNavHost(
            backStack = backStack,
            modifier = Modifier.fillMaxSize(),
            onBack = {
                if (backStack.size > 1) state.backStack = backStack.dropLast(1)
            },
        ) { route ->
            when (route) {
                SampleDesktopRoute.Home -> {
                    HomePage(state, currentAppearance)
                }

                SampleDesktopRoute.Appearance -> {
                    MeowAppearancePage(
                        appearance = currentAppearance,
                        onAppearanceChange = currentAppearanceChange,
                        onBackClick = { state.backStack = state.backStack.dropLast(1) },
                        labels = SampleDesktopAppearanceLabels,
                        options = SampleDesktopAppearanceOptions,
                    )
                }

                SampleDesktopRoute.Details -> {
                    DetailsPage(state, currentAppearance)
                }

                SampleDesktopRoute.StandaloneBar -> {
                    StandaloneBarPage(state)
                }
            }
        }
    }
}

/** 从 key 读出 `MeowAppearance`：主题与外观页拿到的是同一份状态。 */
@Composable
private fun rememberDesktopAppearance(): MeowAppearance {
    val styleName by rememberMeowPreferenceValue(SampleDesktopPreferences.Style)
    val themeModeName by rememberMeowPreferenceValue(SampleDesktopPreferences.ThemeMode)
    val dynamicColor by rememberMeowPreferenceValue(SampleDesktopPreferences.DynamicColor)
    val seedColor by rememberMeowPreferenceValue(SampleDesktopPreferences.SeedColor)
    val paletteStyleName by rememberMeowPreferenceValue(SampleDesktopPreferences.PaletteStyle)
    val colorSpecName by rememberMeowPreferenceValue(SampleDesktopPreferences.ColorSpec)
    val miuixMonet by rememberMeowPreferenceValue(SampleDesktopPreferences.MiuixMonet)
    val miuixGlass by rememberMeowPreferenceValue(SampleDesktopPreferences.MiuixGlass)
    val amoledDark by rememberMeowPreferenceValue(SampleDesktopPreferences.AmoledDark)
    val blur by rememberMeowPreferenceValue(SampleDesktopPreferences.Blur)
    val floatingBar by rememberMeowPreferenceValue(SampleDesktopPreferences.FloatingBar)
    val interfaceScale by rememberMeowPreferenceValue(SampleDesktopPreferences.InterfaceScale)

    return MeowAppearance(
        style =
            if (styleName == SampleDesktopStyles.Miuix) {
                MeowUiStyle.Miuix
            } else {
                MeowUiStyle.MaterialExpressive
            },
        themeMode =
            MeowThemeMode.entries.firstOrNull { it.name == themeModeName }
                ?: MeowThemeMode.Light,
        dynamicColor = dynamicColor,
        seedColor = Color(seedColor),
        paletteStyle =
            MeowPaletteStyle.entries.firstOrNull { it.name == paletteStyleName }
                ?: MeowPaletteStyle.TonalSpot,
        colorSpec =
            MeowColorSpec.entries.firstOrNull { it.name == colorSpecName }
                ?: MeowColorSpec.Spec2025,
        miuixMonetEnabled = miuixMonet,
        miuixGlassEnabled = miuixGlass,
        amoledDarkEnabled = amoledDark,
        blurEnabled = blur,
        floatingNavigationBarEnabled = floatingBar,
        interfaceScale = interfaceScale,
    )
}

/**
 * 把外观页回传的完整状态按字段差量写回 key。
 *
 * 页面本身不保存设置，每次变更都经 `onAppearanceChange` 回传；这里只写变化的字段，避免一次
 * 点击产生十次存储写入。
 */
@Composable
private fun rememberDesktopAppearanceWriter(appearance: MeowAppearance): (MeowAppearance) -> Unit {
    val writeStyle = rememberMeowPreferenceWriter(SampleDesktopPreferences.Style)
    val writeThemeMode = rememberMeowPreferenceWriter(SampleDesktopPreferences.ThemeMode)
    val writeDynamicColor = rememberMeowPreferenceWriter(SampleDesktopPreferences.DynamicColor)
    val writeSeedColor = rememberMeowPreferenceWriter(SampleDesktopPreferences.SeedColor)
    val writePaletteStyle = rememberMeowPreferenceWriter(SampleDesktopPreferences.PaletteStyle)
    val writeColorSpec = rememberMeowPreferenceWriter(SampleDesktopPreferences.ColorSpec)
    val writeMiuixMonet = rememberMeowPreferenceWriter(SampleDesktopPreferences.MiuixMonet)
    val writeMiuixGlass = rememberMeowPreferenceWriter(SampleDesktopPreferences.MiuixGlass)
    val writeAmoledDark = rememberMeowPreferenceWriter(SampleDesktopPreferences.AmoledDark)
    val writeBlur = rememberMeowPreferenceWriter(SampleDesktopPreferences.Blur)
    val writeFloatingBar = rememberMeowPreferenceWriter(SampleDesktopPreferences.FloatingBar)
    val writeInterfaceScale = rememberMeowPreferenceWriter(SampleDesktopPreferences.InterfaceScale)

    return { updated ->
        if (updated.style != appearance.style) {
            writeStyle(
                if (updated.style == MeowUiStyle.Miuix) {
                    SampleDesktopStyles.Miuix
                } else {
                    SampleDesktopStyles.Material
                },
            )
        }
        if (updated.themeMode != appearance.themeMode) writeThemeMode(updated.themeMode.name)
        if (updated.dynamicColor != appearance.dynamicColor) writeDynamicColor(updated.dynamicColor)
        if (updated.seedColor != appearance.seedColor) writeSeedColor(updated.seedColor.toArgb())
        if (updated.paletteStyle != appearance.paletteStyle) {
            writePaletteStyle(updated.paletteStyle.name)
        }
        if (updated.colorSpec != appearance.colorSpec) writeColorSpec(updated.colorSpec.name)
        if (updated.miuixMonetEnabled != appearance.miuixMonetEnabled) {
            writeMiuixMonet(updated.miuixMonetEnabled)
        }
        if (updated.miuixGlassEnabled != appearance.miuixGlassEnabled) {
            writeMiuixGlass(updated.miuixGlassEnabled)
        }
        if (updated.amoledDarkEnabled != appearance.amoledDarkEnabled) {
            writeAmoledDark(updated.amoledDarkEnabled)
        }
        if (updated.blurEnabled != appearance.blurEnabled) writeBlur(updated.blurEnabled)
        if (updated.floatingNavigationBarEnabled != appearance.floatingNavigationBarEnabled) {
            writeFloatingBar(updated.floatingNavigationBarEnabled)
        }
        if (updated.interfaceScale != appearance.interfaceScale) {
            writeInterfaceScale(updated.interfaceScale)
        }
    }
}

@Composable
private fun HomePage(
    state: SampleDesktopState,
    appearance: MeowAppearance,
) {
    MeowPreferencePage(
        title = "MeowUI Desktop",
        subtitle = "一份页面，两种原生风格",
        actionItems =
            listOf(
                MeowTopBarAction.Icon(
                    icon = Icons.Rounded.Tune,
                    contentDescription = "示例说明",
                    onClick = { state.backStack = state.backStack + SampleDesktopRoute.Details },
                ),
            ),
        bottomBar = {
            DemoNavigationBar(
                selectedIndex = 0,
                selectedStyle = appearance,
                onSelected = { index -> state.backStack = stackFor(index) },
            )
        },
    ) {
        MeowSearchBar(
            modifier = Modifier.testTag(DesktopSearchTag),
            query = state.query,
            onQueryChange = { state.query = it },
            expanded = state.searchExpanded,
            onExpandedChange = { state.searchExpanded = it },
            placeholder = "搜索设置项",
            cancelText = "取消",
        ) {
            MeowPreferenceSection {
                val query = state.query
                val matches =
                    if (query.isBlank()) {
                        emptyList()
                    } else {
                        SearchableRows.filter { it.contains(query, ignoreCase = true) }
                    }
                if (matches.isEmpty()) {
                    action(
                        id = "search-empty",
                        title = if (query.isBlank()) "输入关键词开始搜索" else "没有匹配项",
                        onClick = {},
                    )
                } else {
                    matches.forEach { label ->
                        action(
                            id = "search-$label",
                            title = label,
                            onClick = {
                                state.query = ""
                                state.searchExpanded = false
                            },
                        )
                    }
                }
            }
        }

        MeowPreferenceSection(title = "外观") {
            // 外观页是库内置的一整页；这里只提供入口，不重复画风格、深浅色、取色与模糊控件。
            action(
                id = "appearance",
                title = "外观设置",
                summary = "主题色、深浅模式、界面风格、模糊与界面缩放",
                value = "打开",
                navigation = true,
                onClick = { state.backStack = state.backStack + SampleDesktopRoute.Appearance },
            )
        }

        MeowPreferenceSection(title = "控件") {
            switch(
                id = "feature-switch",
                key = SampleDesktopPreferences.FeatureEnabled,
                title = "启用高级设置",
                summary = "关闭后「高级」整组消失。",
            )
            slider(
                id = "intensity-slider",
                key = SampleDesktopPreferences.Intensity,
                title = "强度",
                modifier = Modifier.testTag(SliderRowTag),
                valueRange = 0f..1f,
                valueText = { "${(it * 100).toInt()}%" },
            )
            choice(
                id = "mode-choice",
                key = SampleDesktopPreferences.Mode,
                title = "模式",
                options = SampleDesktopModes.all,
            )
        }

        val featureEnabled by rememberMeowPreferenceValue(
            SampleDesktopPreferences.FeatureEnabled,
            state.store,
        )
        // 条件显示：这一组只在「启用高级设置」时存在，每行仍带显式 id。
        if (featureEnabled) {
            MeowPreferenceSection(title = "高级") {
                switch(
                    id = "show-extra-switch",
                    key = SampleDesktopPreferences.ShowExtra,
                    title = "显示更多说明",
                )
                action(
                    id = "advanced-row",
                    title = "只在高级设置开启时出现",
                    value = "前进",
                    navigation = true,
                    onClick = { state.backStack = state.backStack + SampleDesktopRoute.Details },
                )
            }
        }

        MeowPreferenceSection(title = "导航") {
            action(
                id = "standalone-bar",
                title = "独立底栏",
                summary = "未提供背景层时，模糊开关不影响底栏布局与点击。",
                onClick = { state.backStack = state.backStack + SampleDesktopRoute.StandaloneBar },
            )
            action(
                id = "open-details",
                title = "打开详情页",
                summary = "推入一页；按 Escape 返回。",
                value = "前进",
                navigation = true,
                onClick = { state.backStack = state.backStack + SampleDesktopRoute.Details },
            )
        }
    }
}

@Composable
private fun DetailsPage(
    state: SampleDesktopState,
    appearance: MeowAppearance,
) {
    val styleName =
        if (appearance.style == MeowUiStyle.Miuix) "Miuix" else "Material 3 Expressive"
    MeowPreferencePage(
        title = "详情",
        subtitle = "第二页",
        onBackClick = { state.backStack = state.backStack.dropLast(1) },
        bottomBar = {
            DemoNavigationBar(
                selectedIndex = 1,
                selectedStyle = appearance,
                onSelected = { index -> state.backStack = stackFor(index) },
            )
        },
    ) {
        MeowPreferenceSection(title = "当前状态") {
            action(
                id = "details-marker",
                title = "风格",
                value = styleName,
                onClick = {},
            )
            action(
                id = "details-blur-row",
                title = "背景模糊",
                value = if (appearance.blurEnabled) "开" else "关",
                onClick = {},
            )
        }
        MeowPreferenceSection(title = "返回") {
            action(
                id = "details-back-row",
                title = "返回上一页",
                summary = "与顶栏返回、Escape 走同一条返回栈。",
                onClick = { state.backStack = state.backStack.dropLast(1) },
            )
        }
    }
}

/**
 * 不使用 Scaffold，因此底栏没有可采样的背景层，走公开组件的回退路径。
 *
 * 背景模糊只在外观页里设置；这里的下拉入口只是把入口就地再放一次，不复制外观控件。
 */
@Composable
private fun StandaloneBarPage(state: SampleDesktopState) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        MeowPreferenceSection(title = "无背景层") {
            action(
                id = "standalone-appearance",
                title = "外观设置",
                summary = "在这里改背景模糊，返回后本页底栏布局保持不变。",
                value = "打开",
                navigation = true,
                modifier = Modifier.testTag("standalone-appearance"),
                onClick = { state.backStack = state.backStack + SampleDesktopRoute.Appearance },
            )
            action(
                id = "standalone-back",
                title = "返回首页",
                onClick = { state.backStack = listOf(SampleDesktopRoute.Home) },
            )
        }
        DemoNavigationBar(
            selectedIndex = 0,
            selectedStyle = null,
            onSelected = { state.backStack = stackFor(it) },
            modifier = Modifier.testTag(StandaloneBarTag),
            detailsModifier = Modifier.testTag("standalone-details-tab"),
        )
    }
}

@Composable
private fun DemoNavigationBar(
    selectedIndex: Int,
    selectedStyle: MeowAppearance?,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    detailsModifier: Modifier = Modifier,
) {
    MeowNavigationBar(
        modifier = modifier,
        items =
            listOf(
                MeowNavigationItem(label = "首页", icon = Icons.Rounded.Folder),
                MeowNavigationItem(label = "详情", icon = Icons.Rounded.Tune, modifier = detailsModifier),
            ),
        selectedIndex = selectedIndex,
        onItemSelected = onSelected,
        // 悬浮形态同样来自外观页的开关，示例只读不另做控件。
        style =
            if (selectedStyle?.floatingNavigationBarEnabled != false) {
                MeowNavigationBarStyle.Floating
            } else {
                MeowNavigationBarStyle.Standard
            },
    )
}

private fun stackFor(index: Int): List<SampleDesktopRoute> =
    if (index == 0) {
        listOf(SampleDesktopRoute.Home)
    } else {
        listOf(SampleDesktopRoute.Home, SampleDesktopRoute.Details)
    }

private val SearchableRows =
    listOf("外观设置", "启用高级设置", "强度", "模式", "打开详情页", "独立底栏")
