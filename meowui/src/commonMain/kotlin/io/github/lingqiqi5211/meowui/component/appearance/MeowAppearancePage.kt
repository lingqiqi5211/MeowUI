package io.github.lingqiqi5211.meowui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.platform.meowPredictiveBackSupported
import io.github.lingqiqi5211.meowui.spi.LocalMeowConfig
import io.github.lingqiqi5211.meowui.spi.LocalMeowThemeSuite
import io.github.lingqiqi5211.meowui.theme.MeowAppearance
import io.github.lingqiqi5211.meowui.theme.MeowAppearanceDefaults
import io.github.lingqiqi5211.meowui.theme.MeowBlur
import io.github.lingqiqi5211.meowui.theme.MeowColorSpec
import io.github.lingqiqi5211.meowui.theme.MeowPaletteStyle
import io.github.lingqiqi5211.meowui.theme.MeowTheme
import io.github.lingqiqi5211.meowui.theme.MeowThemeMode
import io.github.lingqiqi5211.meowui.theme.availableColorSpecs
import io.github.lingqiqi5211.meowui.theme.availablePaletteStyles
import io.github.lingqiqi5211.meowui.theme.effectiveColorSettings
import kotlin.math.roundToInt

/** 可替换的外观设置页文字。 */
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
    val hasFloatingBarCapability = config.floatingBar != null || suiteHasNativeFloatingBar
    val hasBlurCapability = MeowBlur.isSupported && config.blur?.isSupported == true
    val showBlur = options.blur && hasBlurCapability
    val showPredictiveBack = options.predictiveBack && meowPredictiveBackSupported

    if (options.preview) {
        val effectivePreviewAppearance =
            remember(appearance, hasFloatingBarCapability, hasBlurCapability) {
                appearance.copy(
                    floatingNavigationBarEnabled = appearance.floatingNavigationBarEnabled && hasFloatingBarCapability,
                    blurEnabled = appearance.blurEnabled && hasBlurCapability,
                )
            }
        previewContent?.invoke(effectivePreviewAppearance) ?: MeowAppearancePreview(
            appearance = effectivePreviewAppearance,
            sideNavigationRail = options.sideNavigationRail,
        )
    }

    if (options.themeColor && colorExtension != null) {
        AnimatedVisibility(
            visible = colorCustomizable,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            AppearanceColorCard(title = labels.themeColor) {
                colorExtension.RenderAppearanceColorPicker(
                    appearance = appearance,
                    onAppearanceChange = onAppearanceChange,
                    customColorTitle = labels.customColor,
                    confirmText = labels.dialogConfirm,
                    cancelText = labels.dialogCancel,
                )
            }
        }
    }

    if (options.themeMode) {
        Column {
            AppearanceSectionTitle(labels.themeMode)
            val modes = MeowThemeMode.entries
            MeowTabRow(
                tabs = listOf(labels.systemMode, labels.lightMode, labels.darkMode),
                selectedIndex = modes.indexOf(appearance.themeMode),
                onTabSelected = { index ->
                    onAppearanceChange(appearance.copy(themeMode = modes[index]))
                },
                modifier = Modifier.fillMaxWidth(),
                style = MeowTabRowStyle.Contour,
            )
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
        colorItems?.invoke(this)
    }

    MeowPreferenceSection(title = labels.interfaceSettings) {
        if (options.interfaceStyle) {
            choice(
                id = "interfaceStyle",
                title = labels.interfaceStyle,
                value = activeSuite,
                options = config.suites,
                optionLabel = { suite -> suite.displayName },
                onValueChange = { suite ->
                    onAppearanceChange(appearance.copy(style = suite.style))
                },
            )
        }
        if (options.floatingNavigationBar && hasFloatingBarCapability) {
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

@Composable
private fun AppearanceColorCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        AppearanceSectionTitle(title)
        Spacer(Modifier.height(8.dp))
        MeowCard(contentPadding = PaddingValues(vertical = 16.dp)) {
            content()
        }
    }
}

@Composable
private fun AppearanceSectionTitle(text: String) {
    BasicText(
        text = text,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
        style = MeowTheme.typography.sectionTitle.copy(color = MeowTheme.colors.primary),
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
