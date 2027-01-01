package io.github.lingqiqi5211.meowui.theme.miuix

import io.github.lingqiqi5211.meowui.core.MeowBuiltInSuiteOptions
import io.github.lingqiqi5211.meowui.core.MeowSuiteOption
import io.github.lingqiqi5211.meowui.core.MeowUiStyle
import io.github.lingqiqi5211.meowui.core.preference.PreferenceKey

/** Miuix 主题套件专属可持久化差异项。 */
object MiuixSuiteOptions {
    val MonetEnabled: MeowSuiteOption<Boolean> = MeowBuiltInSuiteOptions.MiuixMonetEnabled

    val OverscrollBounce: MeowSuiteOption<Boolean> =
        MeowSuiteOption(
            key = PreferenceKey("meow_miuix_overscroll_bounce", true),
            style = MeowUiStyle.Miuix,
        )
}
