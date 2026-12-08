package io.github.lingqiqi5211.meowui.sampledesktop

import io.github.lingqiqi5211.meowui.core.preference.PreferenceKey
import io.github.lingqiqi5211.meowui.theme.MeowColorSpec
import io.github.lingqiqi5211.meowui.theme.MeowPaletteStyle
import io.github.lingqiqi5211.meowui.theme.MeowThemeMode

/**
 * 示例应用共用的设置 key。
 *
 * 示例使用 `InMemoryPreferenceStore`：进程退出即丢失，不读写磁盘。真实 Desktop 应用可换成
 * `rememberMeowPreferenceStore(directory, name)` 提供的本地持久化，组件绑定不变。
 *
 * 外观相关的 key 与库内置外观页一一对应：外观页回传的 `MeowAppearance` 按字段差量写回这里，
 * 主题再从同一批 key 读回来，所以页面显示的每个开关都真正生效，也不存在第二份外观状态。
 */
internal object SampleDesktopPreferences {
    /** `"material"` = Material 3 Expressive，`"miuix"` = Miuix。 */
    val Style = PreferenceKey("desktop_style", "material")

    val ThemeMode = PreferenceKey("desktop_theme_mode", MeowThemeMode.Light.name)

    /**
     * Desktop 没有系统壁纸主色，动态取色恒回退到 [SeedColor]；示例默认关闭，只用来演示
     * 同一份绑定在两端都可用。
     */
    val DynamicColor = PreferenceKey("desktop_dynamic_color", false)

    val SeedColor = PreferenceKey("desktop_seed_color", 0xFF7B4DFF.toInt())
    val PaletteStyle = PreferenceKey("desktop_palette_style", MeowPaletteStyle.TonalSpot.name)
    val ColorSpec = PreferenceKey("desktop_color_spec", MeowColorSpec.Spec2025.name)
    val MiuixMonet = PreferenceKey("desktop_miuix_monet", true)
    val MiuixGlass = PreferenceKey("desktop_miuix_glass", false)
    val AmoledDark = PreferenceKey("desktop_amoled_dark", false)
    val Blur = PreferenceKey("desktop_blur", true)
    val FloatingBar = PreferenceKey("desktop_floating_bar", true)
    val InterfaceScale = PreferenceKey("desktop_interface_scale", 1f)
    val FeatureEnabled = PreferenceKey("desktop_feature_enabled", true)
    val Intensity = PreferenceKey("desktop_intensity", 0.65f)
    val Mode = PreferenceKey("desktop_mode", SampleDesktopModes.Balanced)
    val ShowExtra = PreferenceKey("desktop_show_extra", false)
}

internal object SampleDesktopModes {
    const val Relaxed = "Relaxed"
    const val Balanced = "Balanced"
    const val Strict = "Strict"

    val all = listOf(Relaxed, Balanced, Strict)
}

/** `SampleDesktopPreferences.Style` 的取值；与 `MeowUiStyle` 一一对应，存储里只放字符串。 */
internal object SampleDesktopStyles {
    const val Material = "material"
    const val Miuix = "miuix"
}
