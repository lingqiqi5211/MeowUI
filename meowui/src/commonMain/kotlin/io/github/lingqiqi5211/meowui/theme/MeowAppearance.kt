package io.github.lingqiqi5211.meowui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import io.github.lingqiqi5211.meowui.core.MeowBuiltInSuiteOptions
import io.github.lingqiqi5211.meowui.core.MeowSuiteOption
import io.github.lingqiqi5211.meowui.core.MeowSuiteValues
import io.github.lingqiqi5211.meowui.core.MeowUiStyle

/** 深浅色跟随方式。 */
enum class MeowThemeMode {
    System,
    Light,
    Dark,
}

/** 底部栏 / 侧边栏切换主导航页时的过渡动画。 */
enum class MeowNavigationTransition {
    /** 无动画，立即切到目标页（闪现）。 */
    Instant,

    /** 淡出跳转再淡入（缓变）。 */
    Fade,

    /** 沿分页轴以弹簧滑过中间页到达目标页（对齐上游 Miuix 经过动画）。 */
    Slide,
}

/** 生成主题色时采用的 Material color specification。 */
enum class MeowColorSpec {
    Spec2021,
    Spec2025,

    /** CMF 使用此标准；普通现代调色板按 Spec2025 处理。 */
    Spec2026,
}

/**
 * MeowUI 外观设置的统一受控状态。
 *
 * - [style] 选择 Material 3 Expressive 或 Miuix；Miuix 侧能否使用 Glass 由 `MeowConfig` 的主题组合决定。
 * - [suiteValues] 承载各主题套件各自声明的差异化开关与参数（通过 `appearance[option]` 读取、
 *   `appearance.withOption(option, value)` 更新）。
 * - [miuixMonetEnabled]、[amoledDarkEnabled]、[miuixGlassEnabled] 是 [suiteValues] 中对应项的便捷读写入口。
 */
@Immutable
class MeowAppearance internal constructor(
    val style: MeowUiStyle,
    val themeMode: MeowThemeMode,
    val dynamicColor: Boolean,
    val seedColor: Color,
    val paletteStyle: MeowPaletteStyle,
    val colorSpec: MeowColorSpec,
    val blurEnabled: Boolean,
    val floatingNavigationBarEnabled: Boolean,
    val predictiveBackEnabled: Boolean,
    val interfaceScale: Float,
    val navigationTransition: MeowNavigationTransition,
    val suiteValues: MeowSuiteValues,
) {
    constructor(
        style: MeowUiStyle = MeowUiStyle.MaterialExpressive,
        themeMode: MeowThemeMode = MeowThemeMode.System,
        dynamicColor: Boolean = true,
        seedColor: Color = Color(0xFF6750A4),
        paletteStyle: MeowPaletteStyle = MeowPaletteStyle.TonalSpot,
        colorSpec: MeowColorSpec = MeowColorSpec.Spec2025,
        miuixMonetEnabled: Boolean = true,
        amoledDarkEnabled: Boolean = false,
        blurEnabled: Boolean = true,
        floatingNavigationBarEnabled: Boolean = true,
        predictiveBackEnabled: Boolean = true,
        interfaceScale: Float = 1f,
        miuixGlassEnabled: Boolean = false,
        navigationTransition: MeowNavigationTransition = MeowNavigationTransition.Slide,
    ) : this(
        style = style,
        themeMode = themeMode,
        dynamicColor = dynamicColor,
        seedColor = seedColor,
        paletteStyle = paletteStyle,
        colorSpec = colorSpec,
        blurEnabled = blurEnabled,
        floatingNavigationBarEnabled = floatingNavigationBarEnabled,
        predictiveBackEnabled = predictiveBackEnabled,
        interfaceScale = interfaceScale,
        navigationTransition = navigationTransition,
        suiteValues =
            MeowSuiteValues.Empty
                .with(MeowBuiltInSuiteOptions.MiuixMonetEnabled, miuixMonetEnabled)
                .with(MeowBuiltInSuiteOptions.MaterialAmoledDark, amoledDarkEnabled)
                .with(MeowBuiltInSuiteOptions.MiuixGlassEnabled, miuixGlassEnabled),
    )

    val miuixMonetEnabled: Boolean
        get() = suiteValues[MeowBuiltInSuiteOptions.MiuixMonetEnabled]

    val amoledDarkEnabled: Boolean
        get() = suiteValues[MeowBuiltInSuiteOptions.MaterialAmoledDark]

    val miuixGlassEnabled: Boolean
        get() = suiteValues[MeowBuiltInSuiteOptions.MiuixGlassEnabled]

    operator fun <T : Any> get(option: MeowSuiteOption<T>): T = suiteValues[option]

    fun <T : Any> withOption(
        option: MeowSuiteOption<T>,
        value: T,
    ): MeowAppearance {
        val nextValues = suiteValues.with(option, value)
        return if (nextValues == suiteValues) this else copy(suiteValues = nextValues)
    }

    fun copy(
        style: MeowUiStyle = this.style,
        themeMode: MeowThemeMode = this.themeMode,
        dynamicColor: Boolean = this.dynamicColor,
        seedColor: Color = this.seedColor,
        paletteStyle: MeowPaletteStyle = this.paletteStyle,
        colorSpec: MeowColorSpec = this.colorSpec,
        miuixMonetEnabled: Boolean = this.miuixMonetEnabled,
        amoledDarkEnabled: Boolean = this.amoledDarkEnabled,
        blurEnabled: Boolean = this.blurEnabled,
        floatingNavigationBarEnabled: Boolean = this.floatingNavigationBarEnabled,
        predictiveBackEnabled: Boolean = this.predictiveBackEnabled,
        interfaceScale: Float = this.interfaceScale,
        miuixGlassEnabled: Boolean = this.miuixGlassEnabled,
        navigationTransition: MeowNavigationTransition = this.navigationTransition,
        suiteValues: MeowSuiteValues = this.suiteValues,
    ): MeowAppearance {
        var resolvedValues = suiteValues
        if (suiteValues === this.suiteValues || miuixMonetEnabled != this.miuixMonetEnabled) {
            resolvedValues = resolvedValues.with(MeowBuiltInSuiteOptions.MiuixMonetEnabled, miuixMonetEnabled)
        }
        if (suiteValues === this.suiteValues || amoledDarkEnabled != this.amoledDarkEnabled) {
            resolvedValues = resolvedValues.with(MeowBuiltInSuiteOptions.MaterialAmoledDark, amoledDarkEnabled)
        }
        if (suiteValues === this.suiteValues || miuixGlassEnabled != this.miuixGlassEnabled) {
            resolvedValues = resolvedValues.with(MeowBuiltInSuiteOptions.MiuixGlassEnabled, miuixGlassEnabled)
        }
        return MeowAppearance(
            style = style,
            themeMode = themeMode,
            dynamicColor = dynamicColor,
            seedColor = seedColor,
            paletteStyle = paletteStyle,
            colorSpec = colorSpec,
            blurEnabled = blurEnabled,
            floatingNavigationBarEnabled = floatingNavigationBarEnabled,
            predictiveBackEnabled = predictiveBackEnabled,
            interfaceScale = interfaceScale,
            navigationTransition = navigationTransition,
            suiteValues = resolvedValues,
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is MeowAppearance) return false
        return style == other.style &&
            themeMode == other.themeMode &&
            dynamicColor == other.dynamicColor &&
            seedColor == other.seedColor &&
            paletteStyle == other.paletteStyle &&
            colorSpec == other.colorSpec &&
            blurEnabled == other.blurEnabled &&
            floatingNavigationBarEnabled == other.floatingNavigationBarEnabled &&
            predictiveBackEnabled == other.predictiveBackEnabled &&
            interfaceScale == other.interfaceScale &&
            navigationTransition == other.navigationTransition &&
            suiteValues == other.suiteValues
    }

    override fun hashCode(): Int {
        var result = style.hashCode()
        result = 31 * result + themeMode.hashCode()
        result = 31 * result + dynamicColor.hashCode()
        result = 31 * result + seedColor.hashCode()
        result = 31 * result + paletteStyle.hashCode()
        result = 31 * result + colorSpec.hashCode()
        result = 31 * result + blurEnabled.hashCode()
        result = 31 * result + floatingNavigationBarEnabled.hashCode()
        result = 31 * result + predictiveBackEnabled.hashCode()
        result = 31 * result + interfaceScale.hashCode()
        result = 31 * result + navigationTransition.hashCode()
        result = 31 * result + suiteValues.hashCode()
        return result
    }

    override fun toString(): String =
        "MeowAppearance(style=$style, themeMode=$themeMode, dynamicColor=$dynamicColor, " +
            "seedColor=$seedColor, paletteStyle=$paletteStyle, colorSpec=$colorSpec, " +
            "blurEnabled=$blurEnabled, floatingNavigationBarEnabled=$floatingNavigationBarEnabled, " +
            "predictiveBackEnabled=$predictiveBackEnabled, interfaceScale=$interfaceScale, " +
            "navigationTransition=$navigationTransition, suiteValues=$suiteValues)"
}

object MeowAppearanceDefaults {
    const val MinInterfaceScale = 0.8f
    const val MaxInterfaceScale = 1.1f
}
