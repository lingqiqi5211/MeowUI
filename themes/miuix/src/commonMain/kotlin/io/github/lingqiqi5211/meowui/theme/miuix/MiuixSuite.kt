package io.github.lingqiqi5211.meowui.theme.miuix

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.component.MeowAppearanceLabels
import io.github.lingqiqi5211.meowui.component.MeowAppearanceOptions
import io.github.lingqiqi5211.meowui.component.MeowPreferenceSectionScope
import io.github.lingqiqi5211.meowui.core.MeowSuiteOption
import io.github.lingqiqi5211.meowui.platform.meowHasSystemSeedColor
import io.github.lingqiqi5211.meowui.platform.meowSystemSeedColor
import io.github.lingqiqi5211.meowui.spi.InternalMeowUiApi
import io.github.lingqiqi5211.meowui.spi.LocalMeowMiuixGlassActive
import io.github.lingqiqi5211.meowui.spi.LocalMeowOnSheet
import io.github.lingqiqi5211.meowui.spi.MeowAppearanceRenderer
import io.github.lingqiqi5211.meowui.spi.MeowBlurExtension
import io.github.lingqiqi5211.meowui.spi.MeowColorExtension
import io.github.lingqiqi5211.meowui.spi.MeowFeedbackRenderer
import io.github.lingqiqi5211.meowui.spi.MeowIconCatalog
import io.github.lingqiqi5211.meowui.spi.MeowLayoutRenderer
import io.github.lingqiqi5211.meowui.spi.MeowMiuixSuite
import io.github.lingqiqi5211.meowui.spi.MeowNavigationRenderer
import io.github.lingqiqi5211.meowui.spi.MeowOverlayRenderer
import io.github.lingqiqi5211.meowui.spi.MeowPreferenceRenderer
import io.github.lingqiqi5211.meowui.spi.MeowSnackbarDriver
import io.github.lingqiqi5211.meowui.spi.MeowStyleChoice
import io.github.lingqiqi5211.meowui.spi.MeowSwatchColors
import io.github.lingqiqi5211.meowui.theme.LocalMeowBlurEnabled
import io.github.lingqiqi5211.meowui.theme.LocalMeowDarkTheme
import io.github.lingqiqi5211.meowui.theme.MeowAppearance
import io.github.lingqiqi5211.meowui.theme.MeowColorScheme
import io.github.lingqiqi5211.meowui.theme.MeowColorSettings
import io.github.lingqiqi5211.meowui.theme.MeowColorSpec
import io.github.lingqiqi5211.meowui.theme.MeowDimensions
import io.github.lingqiqi5211.meowui.theme.MeowPaletteStyle
import io.github.lingqiqi5211.meowui.theme.MeowShapes
import io.github.lingqiqi5211.meowui.theme.MeowTypography
import io.github.lingqiqi5211.meowui.theme.ProvideMeowTokens
import io.github.lingqiqi5211.meowui.theme.effectiveColorSettings
import io.github.lingqiqi5211.meowui.theme.meowStatusColors
import io.github.lingqiqi5211.meowui.theme.miuix.appearance.MiuixAppearanceRenderer
import io.github.lingqiqi5211.meowui.theme.miuix.feedback.MiuixFeedbackRenderer
import io.github.lingqiqi5211.meowui.theme.miuix.feedback.MiuixSnackbarDriver
import io.github.lingqiqi5211.meowui.theme.miuix.layout.MiuixLayoutRenderer
import io.github.lingqiqi5211.meowui.theme.miuix.navigation.MiuixNavigationRenderer
import io.github.lingqiqi5211.meowui.theme.miuix.overlay.MiuixOverlayRenderer
import io.github.lingqiqi5211.meowui.theme.miuix.preference.MiuixPreferenceRenderer
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeColorSpec
import top.yukonga.miuix.kmp.theme.ThemeController
import top.yukonga.miuix.kmp.theme.ThemePaletteStyle

private val MiuixShapes =
    MeowShapes(
        section = RoundedCornerShape(18.dp),
        item = RoundedCornerShape(14.dp),
        dialog = RoundedCornerShape(24.dp),
    )

@Immutable
internal data class MiuixRuntimeState(
    val overscrollBounce: Boolean = true,
    val activeGlass: MiuixGlassHooks? = null,
    val configuredGlass: MiuixGlassHooks? = null,
    val symbolWeight: Float? = null,
)

internal val LocalMiuixRuntimeState = compositionLocalOf { MiuixRuntimeState() }

@Composable
internal fun currentActiveGlass(): MiuixGlassHooks? = LocalMiuixRuntimeState.current.activeGlass

@Composable
internal fun currentConfiguredGlass(): MiuixGlassHooks? = LocalMiuixRuntimeState.current.configuredGlass

@Composable
@InternalMeowUiApi
fun currentMiuixActiveGlass(): MiuixGlassHooks? = currentActiveGlass()

@Composable
internal fun currentOverscrollBounce(): Boolean = LocalMiuixRuntimeState.current.overscrollBounce

@Composable
internal fun currentSymbolWeight(): Float? = LocalMiuixRuntimeState.current.symbolWeight

@Composable
internal fun meowMiuixCardContainerColor(): Color {
    if (!LocalMeowOnSheet.current) return MiuixTheme.colorScheme.surfaceContainer
    val glass = currentActiveGlass()
    return when {
        glass != null -> glass.sheetCardContainerColor()
        LocalMeowDarkTheme.current -> MiuixTheme.colorScheme.surfaceContainerHigh
        else -> MiuixTheme.colorScheme.surfaceContainer
    }
}

@InternalMeowUiApi
val MiuixOverscrollBounceLabel: Pair<String, String> =
    "Overscroll bounce" to "Elastic spring bounce at the ends of preference lists"

/**
 * 经典 Miuix 主题套件，传给 `MeowConfig.miuix` 即为 MD3E + Miuix 组合。
 *
 * 需要 Glass 时引入 `:themes:meowui-miuix-glass`，改用 `GlassSuite()` 或 `MiuixGlassSuite()`。
 */
@Stable
class MiuixSuite
@InternalMeowUiApi
constructor(
    private val glass: MiuixGlassHooks?,
    override val displayName: String,
    val exposedOptions: Set<MeowSuiteOption<*>>,
    val overscrollBounceLabel: Pair<String, String>,
    val tokenTransform: ((MeowColorScheme) -> MeowColorScheme)?,
    val symbolWeight: Float? = null,
) : MeowMiuixSuite {
    constructor(
        displayName: String = "Miuix",
        exposedOptions: Set<MeowSuiteOption<*>> = setOf(MiuixSuiteOptions.MonetEnabled),
        overscrollBounceLabel: Pair<String, String> = MiuixOverscrollBounceLabel,
        tokenTransform: ((MeowColorScheme) -> MeowColorScheme)? = null,
        symbolWeight: Float? = null,
    ) : this(
        glass = null,
        displayName = displayName,
        exposedOptions = exposedOptions,
        overscrollBounceLabel = overscrollBounceLabel,
        tokenTransform = tokenTransform,
        symbolWeight = symbolWeight,
    )

    override val bundledBlur: MeowBlurExtension?
        get() = glass?.blur

    override val icons: MeowIconCatalog
        get() = MiuixIconCatalog

    override val declaredOptions: List<MeowSuiteOption<*>> =
        (exposedOptions + MiuixSuiteOptions.MonetEnabled + glass?.declaredOptions.orEmpty())
            .distinctBy { it.key.name }

    override val layout: MeowLayoutRenderer
        get() = MiuixLayoutRenderer

    override val navigation: MeowNavigationRenderer
        get() = MiuixNavigationRenderer

    override val preference: MeowPreferenceRenderer
        get() = MiuixPreferenceRenderer

    override val overlay: MeowOverlayRenderer
        get() = MiuixOverlayRenderer

    override val feedback: MeowFeedbackRenderer
        get() = MiuixFeedbackRenderer

    override val appearancePage: MeowAppearanceRenderer
        get() = MiuixAppearanceRenderer

    @Composable
    override fun ProvideTheme(
        appearance: MeowAppearance,
        darkTheme: Boolean,
        dimensions: MeowDimensions,
        colorExtension: MeowColorExtension?,
        content: @Composable () -> Unit,
    ) {
        val monetEnabled = appearance[MiuixSuiteOptions.MonetEnabled]
        val keyColor =
            if (appearance.dynamicColor && meowHasSystemSeedColor) {
                meowSystemSeedColor()
            } else {
                appearance.seedColor
            }
        // 使用 System/MonetSystem 搭配 isDark 控制深浅色，保持 LocalColorSchemeMode（staticCompositionLocalOf）
        // 在深浅切换时不变化，避免触发 MiuixTheme 根级全树重组。
        val colorSchemeMode =
            if (monetEnabled) {
                ColorSchemeMode.MonetSystem
            } else {
                ColorSchemeMode.System
            }
        val settings = effectiveColorSettings(appearance.paletteStyle, appearance.colorSpec)
        val miuixPaletteStyle = settings.miuixPalette()
        val miuixColorSpec = settings.miuixSpec()
        val controller =
            remember(colorSchemeMode, keyColor, miuixPaletteStyle, miuixColorSpec, darkTheme) {
                ThemeController(
                    colorSchemeMode = colorSchemeMode,
                    keyColor = keyColor,
                    paletteStyle = miuixPaletteStyle,
                    colorSpec = miuixColorSpec,
                    isDark = darkTheme,
                )
            }
        val blurActive = LocalMeowBlurEnabled.current
        val activeGlass = glass?.takeIf { it.isGlassActive(appearance, blurActive) }
        val overscrollBounce = appearance[MiuixSuiteOptions.OverscrollBounce]
        val runtimeState =
            remember(overscrollBounce, activeGlass, glass, symbolWeight) {
                MiuixRuntimeState(
                    overscrollBounce = overscrollBounce,
                    activeGlass = activeGlass,
                    configuredGlass = glass,
                    symbolWeight = symbolWeight,
                )
            }

        MiuixTheme(controller = controller) {
            MiuixThemeTokensScope(
                darkTheme = darkTheme,
                dimensions = dimensions,
                runtimeState = runtimeState,
                tokenTransform = tokenTransform,
                content = content,
            )
        }
    }

    override fun isSeedColorCustomizable(appearance: MeowAppearance): Boolean =
        appearance[MiuixSuiteOptions.MonetEnabled]

    override fun requiresBlur(appearance: MeowAppearance): Boolean =
        glass?.requiresBlur(appearance) == true

    override fun previewSwatchColors(
        seedColor: Color,
        isDark: Boolean,
        paletteStyle: MeowPaletteStyle,
        colorSpec: MeowColorSpec?,
        colorExtension: MeowColorExtension?,
    ): MeowSwatchColors {
        val settings = effectiveColorSettings(paletteStyle, colorSpec)
        if (colorExtension != null) {
            val palettes =
                colorExtension.resolveTonalPalettes(
                    seedColor = seedColor,
                    isDark = isDark,
                    paletteStyle = settings.palette,
                    colorSpec = settings.spec,
                )
            // 与上游 Miuix MonetMapping.monetColors 的色阶一一对齐。
            return MeowSwatchColors(
                surfaceContainer = palettes.neutral(if (isDark) 15 else 94),
                primaryContainer = palettes.primary(if (isDark) 32 else 90),
                tertiaryContainer = palettes.tertiary(if (isDark) 29 else 91),
                primary = palettes.primary(if (isDark) 78 else 42),
                onPrimary = palettes.primary(if (isDark) 14 else 100),
                secondaryContainer = palettes.secondary(if (isDark) 29 else 91),
            )
        }
        return approximateMiuixSwatchColors(seedColor = seedColor, isDark = isDark)
    }

    override fun styleChoices(
        appearance: MeowAppearance,
        labels: MeowAppearanceLabels,
        options: MeowAppearanceOptions,
    ): List<MeowStyleChoice> =
        glass?.styleChoices(
            suiteDisplayName = displayName,
            appearance = appearance,
            labels = labels,
            options = options,
        ) ?: super.styleChoices(appearance, labels, options)

    override fun contributeColorOptions(
        scope: MeowPreferenceSectionScope,
        appearance: MeowAppearance,
        onAppearanceChange: (MeowAppearance) -> Unit,
        labels: MeowAppearanceLabels,
        options: MeowAppearanceOptions,
    ) {
        if (MiuixSuiteOptions.MonetEnabled in exposedOptions && options.themeColor) {
            scope.switch(
                id = "miuixMonet",
                title = labels.miuixMonet,
                summary = labels.miuixMonetSummary,
                checked = appearance[MiuixSuiteOptions.MonetEnabled],
                onCheckedChange = { enabled ->
                    onAppearanceChange(appearance.withOption(MiuixSuiteOptions.MonetEnabled, enabled))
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
        glass?.contributeInterfaceOptions(
            scope = scope,
            appearance = appearance,
            onAppearanceChange = onAppearanceChange,
            labels = labels,
            options = options,
        )
        if (MiuixSuiteOptions.OverscrollBounce in exposedOptions) {
            scope.switch(
                id = "miuixOverscrollBounce",
                title = overscrollBounceLabel.first,
                summary = overscrollBounceLabel.second,
                checked = appearance[MiuixSuiteOptions.OverscrollBounce],
                onCheckedChange = { enabled ->
                    onAppearanceChange(appearance.withOption(MiuixSuiteOptions.OverscrollBounce, enabled))
                },
            )
        }
    }

    override fun createSnackbarDriver(): MeowSnackbarDriver = MiuixSnackbarDriver()
}

@Composable
private fun MiuixThemeTokensScope(
    darkTheme: Boolean,
    dimensions: MeowDimensions,
    runtimeState: MiuixRuntimeState,
    tokenTransform: ((MeowColorScheme) -> MeowColorScheme)?,
    content: @Composable () -> Unit,
) {
    val colors = MiuixTheme.colorScheme
    val status = meowStatusColors(darkTheme)
    val typography = MiuixTheme.textStyles
    val meowTypography =
        remember(
            typography.title2,
            typography.subtitle,
            typography.main,
            typography.body2,
            typography.button,
        ) {
            MeowTypography(
                pageTitle = typography.title2,
                sectionTitle = typography.subtitle,
                title = typography.main,
                summary = typography.body2,
                value = typography.body2,
                button = typography.button,
            )
        }
    val resolvedScheme =
        remember(
            colors.primary,
            colors.onPrimary,
            colors.background,
            colors.onBackground,
            colors.surface,
            colors.onSurface,
            colors.surfaceContainer,
            colors.onSurfaceVariantSummary,
            colors.outline,
            colors.dividerLine,
            colors.error,
            colors.onError,
            colors.primaryContainer,
            colors.onPrimaryContainer,
            colors.secondaryContainer,
            colors.onSecondaryContainer,
            colors.tertiaryContainer,
            colors.onTertiaryContainer,
            colors.errorContainer,
            colors.onErrorContainer,
            colors.surfaceContainerHighest,
            colors.onSurfaceContainerHighest,
            status,
            tokenTransform,
        ) {
            val baseScheme =
                MeowColorScheme(
                    primary = colors.primary,
                    onPrimary = colors.onPrimary,
                    background = colors.background,
                    onBackground = colors.onBackground,
                    surface = colors.surface,
                    onSurface = colors.onSurface,
                    surfaceVariant = colors.surfaceContainer,
                    onSurfaceVariant = colors.onSurfaceVariantSummary,
                    outline = colors.outline,
                    divider = colors.dividerLine,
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
                    onSurfaceContainerHighest = colors.onSurfaceContainerHighest,
                    page = colors.surface,
                    successContainer = status.successContainer,
                    onSuccessContainer = status.onSuccessContainer,
                    warningContainer = status.warningContainer,
                    onWarningContainer = status.onWarningContainer,
                )
            tokenTransform?.invoke(baseScheme) ?: baseScheme
        }

    CompositionLocalProvider(
        LocalMiuixRuntimeState provides runtimeState,
        LocalMeowMiuixGlassActive provides (runtimeState.activeGlass != null),
    ) {
        ProvideMeowTokens(
            colors = resolvedScheme,
            typography = meowTypography,
            shapes = MiuixShapes,
            dimensions = dimensions,
            content = content,
        )
    }
}

private fun MeowColorSettings.miuixPalette(): ThemePaletteStyle =
    ThemePaletteStyle.valueOf(palette.name)

// Miuix 为 CMF 自动选择 2026；其公开枚举仅保留 2021 / 2025。
private fun MeowColorSettings.miuixSpec(): ThemeColorSpec =
    if (spec == MeowColorSpec.Spec2021) ThemeColorSpec.Spec2021 else ThemeColorSpec.Spec2025

private fun approximateMiuixSwatchColors(
    seedColor: Color,
    isDark: Boolean,
): MeowSwatchColors {
    val opaqueSeed = seedColor.copy(alpha = 1f)
    val shiftedTertiary =
        Color(
            red = opaqueSeed.blue,
            green = opaqueSeed.red,
            blue = opaqueSeed.green,
            alpha = 1f,
        )
    return if (isDark) {
        MeowSwatchColors(
            surfaceContainer = lerp(Color(0xFF1F1F1F), opaqueSeed, 0.08f),
            primaryContainer = lerp(Color(0xFF121212), opaqueSeed, 0.44f),
            tertiaryContainer = lerp(Color(0xFF181818), shiftedTertiary, 0.38f),
            primary = lerp(opaqueSeed, Color.White, 0.36f),
            onPrimary = lerp(opaqueSeed, Color.Black, 0.72f),
        )
    } else {
        MeowSwatchColors(
            surfaceContainer = lerp(Color(0xFFF3F3F3), opaqueSeed, 0.05f),
            primaryContainer = lerp(Color.White, opaqueSeed, 0.18f),
            tertiaryContainer = lerp(Color.White, shiftedTertiary, 0.16f),
            primary = lerp(opaqueSeed, Color.Black, 0.14f),
            onPrimary = Color.White,
        )
    }
}
