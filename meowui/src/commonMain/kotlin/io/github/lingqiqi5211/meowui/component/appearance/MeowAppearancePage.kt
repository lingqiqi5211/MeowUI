package io.github.lingqiqi5211.meowui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.platform.meowPredictiveBackSupported
import io.github.lingqiqi5211.meowui.spi.LocalMeowConfig
import io.github.lingqiqi5211.meowui.spi.LocalMeowThemeSuite
import io.github.lingqiqi5211.meowui.spi.MeowStyleChoice
import io.github.lingqiqi5211.meowui.theme.MeowAppearance
import io.github.lingqiqi5211.meowui.theme.MeowAppearanceDefaults
import io.github.lingqiqi5211.meowui.theme.MeowBlur
import io.github.lingqiqi5211.meowui.theme.MeowColorSpec
import io.github.lingqiqi5211.meowui.theme.MeowNavigationTransition
import io.github.lingqiqi5211.meowui.theme.MeowPaletteStyle
import io.github.lingqiqi5211.meowui.theme.MeowThemeMode
import io.github.lingqiqi5211.meowui.theme.availableColorSpecs
import io.github.lingqiqi5211.meowui.theme.availablePaletteStyles
import io.github.lingqiqi5211.meowui.theme.effectiveColorSettings
import kotlin.math.roundToInt

/** 可替换的外观设置页文字。[themeColor] 与 [miuixGlassSummary] 为兼容旧调用方保留。 */
@Immutable
data class MeowAppearanceLabels(
    val title: String = "Appearance",
    val themeColor: String = "Theme color",
    val themeMode: String = "Theme mode",
    val systemMode: String = "System",
    val lightMode: String = "Light",
    val darkMode: String = "Dark",
    val amoledDark: String = "AMOLED dark",
    val amoledDarkSummary: String = "Pure black backgrounds when dark theme is active",
    val colorSettings: String = "Colors",
    val paletteStyle: String = "Color style",
    val colorSpec: String = "Color standard",
    val miuixMonet: String = "Monet colors",
    val miuixMonetSummary: String = "Generate colors from wallpaper or a custom seed color",
    val interfaceSettings: String = "Interface",
    val interfaceStyle: String = "Interface style",
    val floatingNavigationBar: String = "Floating bottom bar",
    val floatingNavigationBarSummary: String = "Show the bottom bar as a floating pill",
    val blur: String = "Background blur",
    val blurSummary: String = "Frosted top bar and floating bottom bar",
    val predictiveBack: String = "Predictive back gesture",
    val predictiveBackSummary: String = "Preview the destination while swiping back",
    val interfaceScale: String = "Interface scale",
    val interfaceScaleSummary: String = "Adjust the size of the entire interface",
    val defaultValue: String = "Default",
    val customColor: String = "Custom color",
    val dialogConfirm: String = "Done",
    val dialogCancel: String = "Cancel",
    val miuixGlass: String = "Miuix Glass",
    val miuixGlassSummary: String = "Use glass surfaces for bars and overlays with background blur",
    val navigationTransition: String = "Page transition",
    val navigationTransitionInstant: String = "Instant",
    val navigationTransitionFade: String = "Fade",
    val navigationTransitionSlide: String = "Slide",
)

/**
 * 外观页显示哪些功能块。默认全开，同时按 `MeowConfig` 自动隐藏未安装的能力：未引入 `:meowui-color` 不显示
 * 取色器与调色板，未注册模糊不显示模糊开关，未引入 `:meowui-floating-bar` 不显示悬浮底栏开关，
 * 主题组合不可切换 Glass 时不显示 Glass 开关。
 */
@Immutable
data class MeowAppearanceOptions(
    val preview: Boolean = true,
    val themeColor: Boolean = true,
    val themeMode: Boolean = true,
    val amoledDark: Boolean = true,
    val interfaceStyle: Boolean = true,
    val floatingNavigationBar: Boolean = true,
    val sideNavigationRail: Boolean = true,
    val blur: Boolean = true,
    val predictiveBack: Boolean = true,
    val interfaceScale: Boolean = true,
    val miuixGlass: Boolean = true,
    val navigationTransition: Boolean = true,
) {
    companion object {
        val All: MeowAppearanceOptions = MeowAppearanceOptions()

        val None: MeowAppearanceOptions =
            MeowAppearanceOptions(
                preview = false,
                themeColor = false,
                themeMode = false,
                amoledDark = false,
                interfaceStyle = false,
                floatingNavigationBar = false,
                sideNavigationRail = false,
                blur = false,
                predictiveBack = false,
                interfaceScale = false,
                miuixGlass = false,
                navigationTransition = false,
            )
    }
}

@Composable
fun MeowAppearancePage(
    appearance: MeowAppearance,
    onAppearanceChange: (MeowAppearance) -> Unit,
    modifier: Modifier = Modifier,
    onBackClick: (() -> Unit)? = null,
    navigationModifier: Modifier = Modifier,
    labels: MeowAppearanceLabels = MeowAppearanceLabels(),
    previewContent: (@Composable (MeowAppearance) -> Unit)? = null,
    extraContent: @Composable ColumnScope.() -> Unit = {},
    options: MeowAppearanceOptions = MeowAppearanceOptions.All,
    colorItems: (MeowPreferenceSectionScope.() -> Unit)? = null,
    interfaceItems: (MeowPreferenceSectionScope.() -> Unit)? = null,
) {
    MeowPreferencePage(
        title = labels.title,
        modifier = modifier,
        onBackClick = onBackClick,
        navigationModifier = navigationModifier,
    ) {
        MeowAppearanceContent(
            appearance = appearance,
            onAppearanceChange = onAppearanceChange,
            labels = labels,
            previewContent = previewContent,
            extraContent = extraContent,
            options = options,
            colorItems = colorItems,
            interfaceItems = interfaceItems,
        )
    }
}

@Composable
fun ColumnScope.MeowAppearanceContent(
    appearance: MeowAppearance,
    onAppearanceChange: (MeowAppearance) -> Unit,
    labels: MeowAppearanceLabels = MeowAppearanceLabels(),
    previewContent: (@Composable (MeowAppearance) -> Unit)? = null,
    extraContent: @Composable ColumnScope.() -> Unit = {},
    options: MeowAppearanceOptions = MeowAppearanceOptions.All,
    colorItems: (MeowPreferenceSectionScope.() -> Unit)? = null,
    interfaceItems: (MeowPreferenceSectionScope.() -> Unit)? = null,
) {
    val config = LocalMeowConfig.current
    val activeSuite = LocalMeowThemeSuite.current
    val colorExtension = config.color
    val colorCustomizable = activeSuite.isSeedColorCustomizable(appearance)
    val showPalette = options.themeColor && colorCustomizable && colorExtension != null
    val suiteHasNativeFloatingBar = activeSuite.navigation.hasNativeFloatingNavigationBar()
    val forcesFloatingBar = activeSuite.navigation.forcesFloatingNavigationBar()
    val hasFloatingBarCapability = config.floatingBar != null || suiteHasNativeFloatingBar
    val showFloatingBarOption = options.floatingNavigationBar && hasFloatingBarCapability && !forcesFloatingBar
    val hasBlurCapability = MeowBlur.isSupported && config.blur?.isSupported == true
    val suiteRequiresBlur = activeSuite.requiresBlur(appearance)
    val showBlur = options.blur && hasBlurCapability && !suiteRequiresBlur
    val showPredictiveBack = options.predictiveBack && meowPredictiveBackSupported

    if (options.preview) {
        val effectivePreviewAppearance =
            remember(appearance, hasFloatingBarCapability, forcesFloatingBar, hasBlurCapability, suiteRequiresBlur) {
                appearance.copy(
                    floatingNavigationBarEnabled =
                        forcesFloatingBar || (appearance.floatingNavigationBarEnabled && hasFloatingBarCapability),
                    blurEnabled = (appearance.blurEnabled || suiteRequiresBlur) && hasBlurCapability,
                )
            }
        previewContent?.invoke(effectivePreviewAppearance) ?: MeowAppearancePreview(
            appearance = effectivePreviewAppearance,
            sideNavigationRail = options.sideNavigationRail,
        )
    }

    if (options.themeMode) {
        val themeModeSelector: @Composable () -> Unit = {
            activeSuite.appearancePage.ThemeModeSelector(
                selected = appearance.themeMode,
                label = { mode ->
                    when (mode) {
                        MeowThemeMode.System -> labels.systemMode
                        MeowThemeMode.Light -> labels.lightMode
                        MeowThemeMode.Dark -> labels.darkMode
                    }
                },
                onSelect = { mode -> onAppearanceChange(appearance.copy(themeMode = mode)) },
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = labels.themeMode },
            )
        }
        // 有预览时分段切换紧贴预览，含义已经明确；没有预览时与分组标题包在同一列内，避免外层间距叠加。
        if (options.preview) {
            themeModeSelector()
        } else {
            Column(Modifier.fillMaxWidth()) {
                MeowPreferenceSectionHeader(labels.themeMode)
                themeModeSelector()
            }
        }
    }

    MeowPreferenceSection(title = labels.colorSettings) {
        activeSuite.contributeColorOptions(
            scope = this,
            appearance = appearance,
            onAppearanceChange = onAppearanceChange,
            labels = labels,
            options = options,
        )
        if (showPalette) {
            item(id = "seedColor") {
                colorExtension.RenderAppearanceColorPicker(
                    appearance = appearance,
                    onAppearanceChange = onAppearanceChange,
                )
            }
            preference(id = "customColor") {
                colorExtension.RenderAppearanceCustomColor(
                    appearance = appearance,
                    onAppearanceChange = onAppearanceChange,
                    title = labels.customColor,
                    confirmText = labels.dialogConfirm,
                    cancelText = labels.dialogCancel,
                )
            }
            choice(
                id = "paletteStyle",
                title = labels.paletteStyle,
                value = effectiveColorSettings(appearance.paletteStyle, appearance.colorSpec).palette,
                options = availablePaletteStyles,
                optionLabel = MeowPaletteStyle::displayName,
                onValueChange = { style ->
                    onAppearanceChange(
                        appearance.copy(
                            paletteStyle = style,
                            colorSpec = effectiveColorSettings(style, appearance.colorSpec).spec,
                        ),
                    )
                },
            )
            val settings = effectiveColorSettings(appearance.paletteStyle, appearance.colorSpec)
            val availableSpecs = availableColorSpecs(settings.palette)
            choice(
                id = "colorSpec",
                title = labels.colorSpec,
                value = settings.spec,
                options = availableSpecs,
                enabled = availableSpecs.size > 1,
                optionLabel = { spec ->
                    when (spec) {
                        MeowColorSpec.Spec2021 -> "2021"
                        MeowColorSpec.Spec2025 -> "2025"
                        MeowColorSpec.Spec2026 -> "2026"
                    }
                },
                onValueChange = { spec ->
                    onAppearanceChange(appearance.copy(paletteStyle = settings.palette, colorSpec = spec))
                },
            )
        }
        activeSuite.contributeTrailingColorOptions(
            scope = this,
            appearance = appearance,
            onAppearanceChange = onAppearanceChange,
            labels = labels,
            options = options,
        )
        colorItems?.invoke(this)
    }

    MeowPreferenceSection(title = labels.interfaceSettings) {
        if (options.interfaceStyle) {
            val styleChoices =
                config.suites.flatMap { suite ->
                    suite.styleChoices(
                        appearance = appearance,
                        labels = labels,
                        options = options,
                    )
                }
            val selectedChoice =
                styleChoices.firstOrNull { it.selected }
                    ?: styleChoices.first { it.id == activeSuite.style.name }
            choice(
                id = "interfaceStyle",
                title = labels.interfaceStyle,
                value = selectedChoice,
                options = styleChoices,
                optionLabel = MeowStyleChoice::label,
                onValueChange = { picked ->
                    onAppearanceChange(picked.onSelect(appearance))
                },
            )
        }
        if (showFloatingBarOption) {
            switch(
                id = "floatingNavigationBar",
                title = labels.floatingNavigationBar,
                summary = labels.floatingNavigationBarSummary,
                checked = appearance.floatingNavigationBarEnabled,
                onCheckedChange = { enabled ->
                    onAppearanceChange(appearance.copy(floatingNavigationBarEnabled = enabled))
                },
            )
        }
        if (showBlur) {
            switch(
                id = "blur",
                title = labels.blur,
                summary = labels.blurSummary,
                checked = appearance.blurEnabled,
                onCheckedChange = { enabled ->
                    onAppearanceChange(appearance.copy(blurEnabled = enabled))
                },
            )
        }
        activeSuite.contributeInterfaceOptions(
            scope = this,
            appearance = appearance,
            onAppearanceChange = onAppearanceChange,
            labels = labels,
            options = options,
        )
        if (showPredictiveBack) {
            switch(
                id = "predictiveBack",
                title = labels.predictiveBack,
                summary = labels.predictiveBackSummary,
                checked = appearance.predictiveBackEnabled,
                onCheckedChange = { enabled ->
                    onAppearanceChange(appearance.copy(predictiveBackEnabled = enabled))
                },
            )
        }
        if (options.navigationTransition) {
            choice(
                id = "navigationTransition",
                title = labels.navigationTransition,
                value = appearance.navigationTransition,
                options = MeowNavigationTransition.entries,
                optionLabel = { mode ->
                    when (mode) {
                        MeowNavigationTransition.Instant -> labels.navigationTransitionInstant
                        MeowNavigationTransition.Fade -> labels.navigationTransitionFade
                        MeowNavigationTransition.Slide -> labels.navigationTransitionSlide
                    }
                },
                onValueChange = { mode ->
                    onAppearanceChange(appearance.copy(navigationTransition = mode))
                },
            )
        }
        if (options.interfaceScale) {
            preference(id = "interfaceScale") {
                InterfaceScaleItem(
                    appearance = appearance,
                    onAppearanceChange = onAppearanceChange,
                    labels = labels,
                )
            }
        }
        interfaceItems?.invoke(this)
    }

    extraContent()
    Spacer(Modifier.height(4.dp))
}

@Composable
private fun InterfaceScaleItem(
    appearance: MeowAppearance,
    onAppearanceChange: (MeowAppearance) -> Unit,
    labels: MeowAppearanceLabels,
) {
    val normalizedScale =
        appearance.interfaceScale
            .takeIf(Float::isFinite)
            ?.coerceIn(
                MeowAppearanceDefaults.MinInterfaceScale,
                MeowAppearanceDefaults.MaxInterfaceScale,
            ) ?: 1f
    var draftScale by remember(normalizedScale) {
        mutableFloatStateOf(normalizedScale)
    }
    MeowSliderPreference(
        title = labels.interfaceScale,
        summary = labels.interfaceScaleSummary,
        value = draftScale,
        onValueChange = { draftScale = it },
        onValueChangeFinished = {
            val committed = (draftScale * 100).roundToInt() / 100f
            onAppearanceChange(appearance.copy(interfaceScale = committed))
        },
        valueRange = MeowAppearanceDefaults.MinInterfaceScale..MeowAppearanceDefaults.MaxInterfaceScale,
        valueText = { "${(it * 100).roundToInt()}%" },
        defaultValue = 1f,
        defaultText = labels.defaultValue,
    )
}

private fun MeowPaletteStyle.displayName(): String =
    when (this) {
        MeowPaletteStyle.TonalSpot -> "Tonal spot"
        MeowPaletteStyle.Neutral -> "Neutral"
        MeowPaletteStyle.Vibrant -> "Vibrant"
        MeowPaletteStyle.Expressive -> "Expressive"
        MeowPaletteStyle.Rainbow -> "Rainbow"
        MeowPaletteStyle.FruitSalad -> "Fruit salad"
        MeowPaletteStyle.Monochrome -> "Monochrome"
        MeowPaletteStyle.Fidelity -> "Fidelity"
        MeowPaletteStyle.Content -> "Content"
        MeowPaletteStyle.Cmf -> "CMF"
    }
