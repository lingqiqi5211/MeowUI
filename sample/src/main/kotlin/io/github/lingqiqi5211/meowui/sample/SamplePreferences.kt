package io.github.lingqiqi5211.meowui.sample

import io.github.lingqiqi5211.meowui.core.preference.PreferenceKey
import io.github.lingqiqi5211.meowui.preference.MeowAppearanceKeys

internal object SamplePreferences {
    val Appearance = MeowAppearanceKeys.prefixed(prefix = "sample_")

    val FloatingBarLabels = PreferenceKey("sample_floating_bar_labels", true)
    val EnableFeature = PreferenceKey("sample_enable_feature", true)
    val AutoApply = PreferenceKey("sample_auto_apply", false)
    val Intensity = PreferenceKey("sample_intensity", 0.65f)
    val Mode = PreferenceKey("sample_mode", "Balanced")
    val ActiveScopes = PreferenceKey("sample_active_scopes", setOf("System UI", "Launcher"))
    val CustomTag = PreferenceKey("sample_custom_tag", "Meow")
    val ShowAdvanced = PreferenceKey("sample_show_advanced", false)
    val VerboseLog = PreferenceKey("sample_verbose_log", false)
}

internal val SampleModes = listOf("Relaxed", "Balanced", "Performance")

internal val SampleScopes = listOf("System UI", "Launcher", "Settings", "Package Installer", "Security")
