package io.github.lingqiqi5211.meowui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import io.github.lingqiqi5211.meowui.core.MeowUiStyle

/** 深浅色跟随方式。 */
enum class MeowThemeMode {
    System,
    Light,
    Dark,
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
 * 可同时传给 `MeowTheme` 与 `MeowAppearancePage`，让主题应用和设置页面共用一份状态。
 * `miuixMonetEnabled` 关闭时使用 Miuix 原生默认配色；Material 分支忽略该值。
 * `amoledDarkEnabled` 开启时深色主题（含跟随系统进入深色）使用 AMOLED 纯黑背景，
 * 仅 Material 3 Expressive 分支生效；Miuix 分支忽略该值。
 * `predictiveBackEnabled` 由应用的导航层读取并决定是否注册预测式返回处理。
 */
@Immutable
data class MeowAppearance(
    val style: MeowUiStyle = MeowUiStyle.MaterialExpressive,
    val themeMode: MeowThemeMode = MeowThemeMode.System,
    val dynamicColor: Boolean = true,
    val seedColor: Color = Color(0xFF6750A4),
    val paletteStyle: MeowPaletteStyle = MeowPaletteStyle.TonalSpot,
    val colorSpec: MeowColorSpec = MeowColorSpec.Spec2025,
    val miuixMonetEnabled: Boolean = true,
    val amoledDarkEnabled: Boolean = false,
    /**
     * 悬浮控件（如悬浮底栏）是否对身后内容做背景模糊。
     *
     * 模糊基于 RuntimeShader,只在支持的设备上生效;不支持时自动退回不透明底色。
     */
    val blurEnabled: Boolean = true,
    /**
     * 底栏是否用悬浮胶囊形态。
     *
     * 只保存偏好：应用的底栏按它选择 `MeowNavigationBarStyle.Floating` 或 `Standard`。
     */
    val floatingNavigationBarEnabled: Boolean = true,
    val predictiveBackEnabled: Boolean = true,
    val interfaceScale: Float = 1f,
    /** Miuix 的玻璃材质。需要启用背景模糊，默认使用常规 Miuix 表面。 */
    val miuixGlassEnabled: Boolean = false,
)

object MeowAppearanceDefaults {
    const val MinInterfaceScale = 0.8f
    const val MaxInterfaceScale = 1.1f
}
