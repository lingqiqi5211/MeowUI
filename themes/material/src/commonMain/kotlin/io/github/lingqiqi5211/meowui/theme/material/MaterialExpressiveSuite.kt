package io.github.lingqiqi5211.meowui.theme.material

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import io.github.lingqiqi5211.meowui.component.MeowAppearanceLabels
import io.github.lingqiqi5211.meowui.component.MeowAppearanceOptions
import io.github.lingqiqi5211.meowui.component.MeowPreferenceSectionScope
import io.github.lingqiqi5211.meowui.core.MeowSuiteOption
import io.github.lingqiqi5211.meowui.platform.meowHasSystemSeedColor
import io.github.lingqiqi5211.meowui.platform.meowSystemSeedColor
import io.github.lingqiqi5211.meowui.spi.MeowColorExtension
import io.github.lingqiqi5211.meowui.spi.MeowFeedbackRenderer
import io.github.lingqiqi5211.meowui.spi.MeowIconCatalog
import io.github.lingqiqi5211.meowui.spi.MeowLayoutRenderer
import io.github.lingqiqi5211.meowui.spi.MeowMaterialSuite
import io.github.lingqiqi5211.meowui.spi.MeowNavigationRenderer
import io.github.lingqiqi5211.meowui.spi.MeowOverlayRenderer
import io.github.lingqiqi5211.meowui.spi.MeowPreferenceRenderer
import io.github.lingqiqi5211.meowui.spi.MeowSnackbarDriver
import io.github.lingqiqi5211.meowui.spi.MeowSwatchColors
import io.github.lingqiqi5211.meowui.theme.MeowAppearance
import io.github.lingqiqi5211.meowui.theme.MeowColorScheme
import io.github.lingqiqi5211.meowui.theme.MeowColorSpec
import io.github.lingqiqi5211.meowui.theme.MeowDimensions
import io.github.lingqiqi5211.meowui.theme.MeowPaletteStyle
import io.github.lingqiqi5211.meowui.theme.MeowShapes
import io.github.lingqiqi5211.meowui.theme.MeowTypography
import io.github.lingqiqi5211.meowui.theme.ProvideMeowTokens
import io.github.lingqiqi5211.meowui.theme.meowStatusColors

/**
 * Material 3 Expressive 主题套件，三种主题组合都以它作为 `MeowConfig.material`。
 *
 * 零 `miuix-*` 与零 `material-color-utilities` 硬依赖：
 * - 当宿主同时引入 `:meowui-color` 时，完整还原 10 种 HCT 调色板与 2021–2026 色彩标准；
 * - 未引入 `:meowui-color` 时，自动使用基于种子色派生的 MD3 浅/深色表，同样支持 AMOLED 纯黑与平滑色彩过渡。
 */
@Stable
class MaterialExpressiveSuite(
    override val displayName: String = "Material 3 Expressive",
    val exposedOptions: Set<MeowSuiteOption<*>> = setOf(MaterialSuiteOptions.AmoledDark),
    val expressiveMotionLabel: Pair<String, String> =
        "Expressive motion" to "Use bouncy spring spatial and effects motion",
    val tokenTransform: ((MeowColorScheme) -> MeowColorScheme)? = null,
) : MeowMaterialSuite {
    override val icons: MeowIconCatalog
        get() = MaterialIconCatalog

    override val declaredOptions: List<MeowSuiteOption<*>> =
        (exposedOptions + MaterialSuiteOptions.AmoledDark).distinctBy { it.key.name }

    override val layout: MeowLayoutRenderer
        get() = MaterialLayoutRenderer

    override val navigation: MeowNavigationRenderer
        get() = MaterialNavigationRenderer

    override val preference: MeowPreferenceRenderer
        get() = MaterialPreferenceRenderer

    override val overlay: MeowOverlayRenderer
        get() = MaterialOverlayRenderer

    override val feedback: MeowFeedbackRenderer
        get() = MaterialFeedbackRenderer

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    @Composable
    override fun ProvideTheme(
        appearance: MeowAppearance,
        darkTheme: Boolean,
        dimensions: MeowDimensions,
        colorExtension: MeowColorExtension?,
        content: @Composable () -> Unit,
    ) {
        val keyColor =
            if (appearance.dynamicColor && meowHasSystemSeedColor) {
                meowSystemSeedColor()
            } else {
                appearance.seedColor
            }
        val amoledDark = appearance[MaterialSuiteOptions.AmoledDark] && darkTheme
        val baseColorScheme =
            remember(
                keyColor,
                darkTheme,
                amoledDark,
                appearance.paletteStyle,
                appearance.colorSpec,
                colorExtension,
            ) {
                resolveMaterial3ColorScheme(
                    seedColor = keyColor,
                    isDark = darkTheme,
                    paletteStyle = appearance.paletteStyle,
                    colorSpec = appearance.colorSpec,
                    isAmoled = amoledDark,
                    colorExtension = colorExtension,
                )
            }
        val colorScheme = baseColorScheme.animateAsState()
        val useExpressiveMotion = appearance[MaterialSuiteOptions.ExpressiveMotion]
        val motionScheme =
            remember(useExpressiveMotion) {
                if (useExpressiveMotion) MotionScheme.expressive() else MotionScheme.standard()
            }

        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = motionScheme,
        ) {
            val colors = MaterialTheme.colorScheme
            val status = meowStatusColors(darkTheme)
            val typography = MaterialTheme.typography
            val meowTypography =
                remember(typography) {
                    MeowTypography(
                        pageTitle = typography.headlineMedium,
                        sectionTitle = typography.titleSmall,
                        title = typography.bodyLarge,
                        summary = typography.bodyMedium,
                        value = typography.labelLarge,
                        button = typography.labelLarge,
                    )
                }
            val shapes = MaterialTheme.shapes
            val meowShapes =
                remember(shapes) {
                    MeowShapes(
                        section = shapes.extraLarge,
                        item = shapes.large,
                        dialog = shapes.extraLarge,
                    )
                }
            val baseMeowColors =
                MeowColorScheme(
                    primary = colors.primary,
                    onPrimary = colors.onPrimary,
                    background = colors.background,
                    onBackground = colors.onBackground,
                    surface = colors.surface,
                    onSurface = colors.onSurface,
                    surfaceVariant = colors.surfaceContainer,
                    onSurfaceVariant = colors.onSurfaceVariant,
                    outline = colors.outline,
                    divider = colors.outlineVariant,
                    error = colors.error,
                    onError = colors.onError,
                    primaryContainer = colors.primaryContainer,
                    onPrimaryContainer = colors.onPrimaryContainer,
                    secondaryContainer = colors.secondaryContainer,
                    onSecondaryContainer = colors.onSecondaryContainer,
                    tertiaryContainer = colors.tertiaryContainer,
                    onTertiaryContainer = colors.onTertiaryContainer,
                    errorContainer = colors.errorContainer,
                    onErrorContainer = colors.onErrorContainer,
                    surfaceContainerHighest = colors.surfaceContainerHighest,
                    onSurfaceContainerHighest = colors.onSurface,
                    page = colors.surfaceContainer,
                    successContainer = status.successContainer,
                    onSuccessContainer = status.onSuccessContainer,
                    warningContainer = status.warningContainer,
                    onWarningContainer = status.onWarningContainer,
                )
            val resolvedColors = tokenTransform?.invoke(baseMeowColors) ?: baseMeowColors
            ProvideMeowTokens(
                colors = resolvedColors,
                typography = meowTypography,
                shapes = meowShapes,
                dimensions = dimensions,
                content = content,
            )
        }
    }

    override fun previewSwatchColors(
        seedColor: Color,
        isDark: Boolean,
        paletteStyle: MeowPaletteStyle,
        colorSpec: MeowColorSpec?,
        colorExtension: MeowColorExtension?,
    ): MeowSwatchColors {
        val scheme =
            resolveMaterial3ColorScheme(
                seedColor = seedColor,
                isDark = isDark,
                paletteStyle = paletteStyle,
                colorSpec = colorSpec,
                isAmoled = false,
                colorExtension = colorExtension,
            )
        return MeowSwatchColors(
            surfaceContainer = scheme.surfaceContainer,
            primaryContainer = scheme.primaryContainer,
            tertiaryContainer = scheme.tertiaryContainer,
            primary = scheme.primary,
            onPrimary = scheme.onPrimary,
        )
    }

    override fun contributeColorOptions(
        scope: MeowPreferenceSectionScope,
        appearance: MeowAppearance,
        onAppearanceChange: (MeowAppearance) -> Unit,
        labels: MeowAppearanceLabels,
        options: MeowAppearanceOptions,
    ) {
        if (MaterialSuiteOptions.AmoledDark in exposedOptions && options.amoledDark) {
            scope.switch(
                id = "amoledDark",
                title = labels.amoledDark,
                summary = labels.amoledDarkSummary,
                checked = appearance[MaterialSuiteOptions.AmoledDark],
                onCheckedChange = {
                    onAppearanceChange(appearance.withOption(MaterialSuiteOptions.AmoledDark, it))
                },
            )
        }
    }

    override fun contributeInterfaceOptions(
        scope: MeowPreferenceSectionScope,
        appearance: MeowAppearance,
        onAppearanceChange: (MeowAppearance) -> Unit,
        labels: MeowAppearanceLabels,
        options: MeowAppearanceOptions,
    ) {
        if (MaterialSuiteOptions.ExpressiveMotion in exposedOptions) {
            scope.switch(
                id = "materialExpressiveMotion",
                title = expressiveMotionLabel.first,
                summary = expressiveMotionLabel.second,
                checked = appearance[MaterialSuiteOptions.ExpressiveMotion],
                onCheckedChange = {
                    onAppearanceChange(appearance.withOption(MaterialSuiteOptions.ExpressiveMotion, it))
                },
            )
        }
    }

    override fun createSnackbarDriver(): MeowSnackbarDriver = MaterialSnackbarDriver()
}
