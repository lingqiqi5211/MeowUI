package io.github.lingqiqi5211.meowui.theme.material

import io.github.lingqiqi5211.meowui.core.MeowBuiltInSuiteOptions
import io.github.lingqiqi5211.meowui.core.MeowSuiteOption
import io.github.lingqiqi5211.meowui.core.MeowUiStyle
import io.github.lingqiqi5211.meowui.core.preference.PreferenceKey

/**
 * Material 3 Expressive 主题套件声明的可持久化差异化配置项。
 */
object MaterialSuiteOptions {
    /** 深色模式下将页面与底层表面压为纯黑，保留卡片与搜索框层级对比。 */
    val AmoledDark: MeowSuiteOption<Boolean> = MeowBuiltInSuiteOptions.MaterialAmoledDark

    /** 是否启用富有弹性的 Material 3 Expressive 空间与效果弹簧动效（关闭时切换为 Standard 动效）。 */
    val ExpressiveMotion: MeowSuiteOption<Boolean> =
        MeowSuiteOption(
            key = PreferenceKey("meow_material_expressive_motion", true),
            style = MeowUiStyle.MaterialExpressive,
        )
}
