package io.github.lingqiqi5211.meowui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import io.github.lingqiqi5211.meowui.core.MeowUiStyle
import io.github.lingqiqi5211.meowui.platform.MeowSystemBarAppearanceEffect
import io.github.lingqiqi5211.meowui.spi.LocalMeowConfig
import io.github.lingqiqi5211.meowui.spi.LocalMeowThemeSuite
import io.github.lingqiqi5211.meowui.spi.MeowConfig

object MeowTheme {
    /** 当前激活的界面风格。 */
    val style: MeowUiStyle
        @Composable
        @ReadOnlyComposable
        get() = LocalMeowThemeSuite.current.style

    val colors: MeowColorScheme
        @Composable
        @ReadOnlyComposable
        get() = LocalMeowColors.current

    val typography: MeowTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalMeowTypography.current

    val shapes: MeowShapes
        @Composable
        @ReadOnlyComposable
        get() = LocalMeowShapes.current

    val dimensions: MeowDimensions
        @Composable
        @ReadOnlyComposable
        get() = LocalMeowDimensions.current

    /**
     * MeowUI 主题入口。
     *
     * [config] 声明应用使用的主题组合与可选扩展；切换风格时通过 `movableContentOf` 保留整个页面树的组合与输入状态。
     */
    @Composable
    operator fun invoke(
        appearance: MeowAppearance,
        config: MeowConfig,
        dimensions: MeowDimensions = MeowDimensions(),
        content: @Composable () -> Unit,
    ) {
        val darkTheme =
            when (appearance.themeMode) {
                MeowThemeMode.System -> isSystemInDarkTheme()
                MeowThemeMode.Light -> false
                MeowThemeMode.Dark -> true
            }
        val baseDensity = LocalDensity.current
        val targetScale =
            appearance.interfaceScale
                .takeIf(Float::isFinite)
                ?.coerceIn(
                    MeowAppearanceDefaults.MinInterfaceScale,
                    MeowAppearanceDefaults.MaxInterfaceScale,
                ) ?: 1f
        val interfaceScale by animateFloatAsState(
            targetValue = targetScale,
            animationSpec =
                spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            label = "MeowInterfaceScale",
        )
        val scaledDensity =
            remember(baseDensity, interfaceScale) {
                Density(
                    density = baseDensity.density * interfaceScale,
                    fontScale = baseDensity.fontScale,
                )
            }

        val resolvedBlurEnabled =
            appearance.blurEnabled && MeowBlur.isSupported && config.blur?.isSupported == true
        val activeSuite = config.resolveSuite(appearance.style)

        val latestContent by rememberUpdatedState(content)
        val movableContent =
            remember {
                movableContentOf { latestContent() }
            }

        MeowSystemBarAppearanceEffect(darkTheme = darkTheme)

        CompositionLocalProvider(
            LocalDensity provides scaledDensity,
            LocalMeowConfig provides config,
            LocalMeowThemeSuite provides activeSuite,
            LocalMeowDarkTheme provides darkTheme,
            LocalMeowBlurEnabled provides resolvedBlurEnabled,
        ) {
            key(activeSuite.style) {
                activeSuite.ProvideTheme(
                    appearance = appearance,
                    darkTheme = darkTheme,
                    dimensions = dimensions,
                    colorExtension = config.color,
                    content = movableContent,
                )
            }
        }
    }

    /**
     * 不持有 [MeowAppearance] 时使用的离散参数入口。
     */
    @Composable
    operator fun invoke(
        style: MeowUiStyle,
        darkTheme: Boolean = isSystemInDarkTheme(),
        dynamicColor: Boolean = true,
        seedColor: Color = Color(0xFF6750A4),
        paletteStyle: MeowPaletteStyle = MeowPaletteStyle.TonalSpot,
        dimensions: MeowDimensions = MeowDimensions(),
        amoledDark: Boolean = false,
        colorSpec: MeowColorSpec? = null,
        miuixMonetEnabled: Boolean = true,
        blurEnabled: Boolean = true,
        miuixGlassEnabled: Boolean = false,
        config: MeowConfig,
        content: @Composable () -> Unit,
    ) {
        val appearance =
            MeowAppearance(
                style = style,
                themeMode = if (darkTheme) MeowThemeMode.Dark else MeowThemeMode.Light,
                dynamicColor = dynamicColor,
                seedColor = seedColor,
                paletteStyle = paletteStyle,
                colorSpec = colorSpec ?: MeowColorSpec.Spec2025,
                miuixMonetEnabled = miuixMonetEnabled,
                amoledDarkEnabled = amoledDark,
                blurEnabled = blurEnabled,
                miuixGlassEnabled = miuixGlassEnabled,
            )
        invoke(
            appearance = appearance,
            config = config,
            dimensions = dimensions,
            content = content,
        )
    }
}
