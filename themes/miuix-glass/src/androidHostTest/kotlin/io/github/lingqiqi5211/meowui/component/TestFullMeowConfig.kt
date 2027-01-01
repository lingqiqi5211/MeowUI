package io.github.lingqiqi5211.meowui.component

import io.github.lingqiqi5211.meowui.color.MeowColorExtension
import io.github.lingqiqi5211.meowui.floatingbar.MeowFloatingBarExtension
import io.github.lingqiqi5211.meowui.spi.MeowConfig
import io.github.lingqiqi5211.meowui.theme.material.MaterialExpressiveSuite
import io.github.lingqiqi5211.meowui.theme.miuix.glass.MiuixGlassSuite

/** MD3E + Miuix + Glass，并启用全部可选扩展。 */
internal val TestFullMeowConfig: MeowConfig =
    MeowConfig(
        material = MaterialExpressiveSuite(),
        miuix = MiuixGlassSuite(),
        color = MeowColorExtension(),
        floatingBar = MeowFloatingBarExtension(),
    )
