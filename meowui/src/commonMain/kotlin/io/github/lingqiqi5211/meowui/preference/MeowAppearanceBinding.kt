package io.github.lingqiqi5211.meowui.preference

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import io.github.lingqiqi5211.meowui.core.MeowUiStyle
import io.github.lingqiqi5211.meowui.core.preference.PreferenceKey
import io.github.lingqiqi5211.meowui.core.preference.PreferenceReader
import io.github.lingqiqi5211.meowui.core.preference.PreferenceStore
import io.github.lingqiqi5211.meowui.core.preference.PreferenceWriteResult
import io.github.lingqiqi5211.meowui.theme.MeowAppearance
import io.github.lingqiqi5211.meowui.theme.MeowColorSpec
import io.github.lingqiqi5211.meowui.theme.MeowPaletteStyle
import io.github.lingqiqi5211.meowui.theme.MeowThemeMode

/**
 * 持久化 [MeowAppearance] 所需的整组 [PreferenceKey]。
 *
 * 枚举字段统一按 `enum.name` 存储（见库内置 R8 规则）；种子色以 ARGB `Int` 存储。
 * 常规场景直接使用 [Default] 或 [prefixed]；已有存量 key 名称的应用可显式传入对应 key。
 */
@Immutable
data class MeowAppearanceKeys(
    val style: PreferenceKey<String>,
    val themeMode: PreferenceKey<String>,
    val dynamicColor: PreferenceKey<Boolean>,
    val seedColor: PreferenceKey<Int>,
    val paletteStyle: PreferenceKey<String>,
    val colorSpec: PreferenceKey<String>,
    val miuixMonetEnabled: PreferenceKey<Boolean>,
    val miuixGlassEnabled: PreferenceKey<Boolean>,
    val amoledDarkEnabled: PreferenceKey<Boolean>,
    val blurEnabled: PreferenceKey<Boolean>,
    val floatingNavigationBarEnabled: PreferenceKey<Boolean>,
    val predictiveBackEnabled: PreferenceKey<Boolean>,
    val interfaceScale: PreferenceKey<Float>,
) {
    companion object {
        /** 默认前缀 `meow_appearance_` 与 [MeowAppearance] 默认值组成的一组 key。 */
        val Default: MeowAppearanceKeys = prefixed()

        /**
         * 按统一前缀生成一组外观 key，各 key 的默认值取自 [defaults]。
         */
        fun prefixed(
            prefix: String = "meow_appearance_",
            defaults: MeowAppearance = MeowAppearance(),
        ): MeowAppearanceKeys =
            MeowAppearanceKeys(
                style = PreferenceKey("${prefix}style", defaults.style.name),
                themeMode = PreferenceKey("${prefix}theme_mode", defaults.themeMode.name),
                dynamicColor = PreferenceKey("${prefix}dynamic_color", defaults.dynamicColor),
                seedColor = PreferenceKey("${prefix}seed_color", defaults.seedColor.toArgb()),
                paletteStyle = PreferenceKey("${prefix}palette_style", defaults.paletteStyle.name),
                colorSpec = PreferenceKey("${prefix}color_spec", defaults.colorSpec.name),
                miuixMonetEnabled = PreferenceKey("${prefix}miuix_monet", defaults.miuixMonetEnabled),
                miuixGlassEnabled = PreferenceKey("${prefix}miuix_glass", defaults.miuixGlassEnabled),
                amoledDarkEnabled = PreferenceKey("${prefix}amoled_dark", defaults.amoledDarkEnabled),
                blurEnabled = PreferenceKey("${prefix}blur", defaults.blurEnabled),
                floatingNavigationBarEnabled =
                    PreferenceKey("${prefix}floating_navigation_bar", defaults.floatingNavigationBarEnabled),
                predictiveBackEnabled = PreferenceKey("${prefix}predictive_back", defaults.predictiveBackEnabled),
                interfaceScale = PreferenceKey("${prefix}interface_scale", defaults.interfaceScale),
            )
    }
}

/**
 * 观察 [keys] 对应的偏好并组装成 [MeowAppearance]。
 *
 * 读取失败或存储中存在未知枚举名时回退到对应 key 的默认值。
 */
@Composable
fun rememberMeowAppearanceValue(
    keys: MeowAppearanceKeys = MeowAppearanceKeys.Default,
    store: PreferenceReader? = null,
): State<MeowAppearance> {
    val styleName = rememberMeowPreferenceValue(keys.style, store)
    val themeModeName = rememberMeowPreferenceValue(keys.themeMode, store)
    val dynamicColor = rememberMeowPreferenceValue(keys.dynamicColor, store)
    val seedColor = rememberMeowPreferenceValue(keys.seedColor, store)
    val paletteStyleName = rememberMeowPreferenceValue(keys.paletteStyle, store)
    val colorSpecName = rememberMeowPreferenceValue(keys.colorSpec, store)
    val miuixMonet = rememberMeowPreferenceValue(keys.miuixMonetEnabled, store)
    val miuixGlass = rememberMeowPreferenceValue(keys.miuixGlassEnabled, store)
    val amoledDark = rememberMeowPreferenceValue(keys.amoledDarkEnabled, store)
    val blur = rememberMeowPreferenceValue(keys.blurEnabled, store)
    val floatingNavigationBar = rememberMeowPreferenceValue(keys.floatingNavigationBarEnabled, store)
    val predictiveBack = rememberMeowPreferenceValue(keys.predictiveBackEnabled, store)
    val interfaceScale = rememberMeowPreferenceValue(keys.interfaceScale, store)

    val defaultStyle = remember(keys.style) { parseEnum(keys.style.defaultValue, MeowUiStyle.MaterialExpressive) }
    val defaultThemeMode = remember(keys.themeMode) { parseEnum(keys.themeMode.defaultValue, MeowThemeMode.System) }
    val defaultPaletteStyle =
        remember(keys.paletteStyle) { parseEnum(keys.paletteStyle.defaultValue, MeowPaletteStyle.TonalSpot) }
    val defaultColorSpec = remember(keys.colorSpec) { parseEnum(keys.colorSpec.defaultValue, MeowColorSpec.Spec2025) }

    return remember(
        styleName,
        themeModeName,
        dynamicColor,
        seedColor,
        paletteStyleName,
        colorSpecName,
        miuixMonet,
        miuixGlass,
        amoledDark,
        blur,
        floatingNavigationBar,
        predictiveBack,
        interfaceScale,
        defaultStyle,
        defaultThemeMode,
        defaultPaletteStyle,
        defaultColorSpec,
    ) {
        derivedStateOf {
            MeowAppearance(
                style = parseEnum(styleName.value, defaultStyle),
                themeMode = parseEnum(themeModeName.value, defaultThemeMode),
                dynamicColor = dynamicColor.value,
                seedColor = Color(seedColor.value),
                paletteStyle = parseEnum(paletteStyleName.value, defaultPaletteStyle),
                colorSpec = parseEnum(colorSpecName.value, defaultColorSpec),
                miuixMonetEnabled = miuixMonet.value,
                amoledDarkEnabled = amoledDark.value,
                blurEnabled = blur.value,
                floatingNavigationBarEnabled = floatingNavigationBar.value,
                predictiveBackEnabled = predictiveBack.value,
                interfaceScale = interfaceScale.value,
                miuixGlassEnabled = miuixGlass.value,
            )
        }
    }
}

/**
 * 返回稳定的差量写入函数：只写入相对当前值发生变化的 [MeowAppearance] 字段。
 *
 * 写入结果按字段经由 [onWriteResult] 或最近的 [MeowPreferenceProvider] 回调上报。
 */
@Composable
fun rememberMeowAppearanceWriter(
    keys: MeowAppearanceKeys = MeowAppearanceKeys.Default,
    store: PreferenceStore? = null,
    onWriteResult: ((PreferenceWriteResult) -> Unit)? = null,
): (MeowAppearance) -> Unit {
    val current = rememberMeowAppearanceValue(keys, store)
    val writeStyle = rememberMeowPreferenceWriter(keys.style, store, onWriteResult)
    val writeThemeMode = rememberMeowPreferenceWriter(keys.themeMode, store, onWriteResult)
    val writeDynamicColor = rememberMeowPreferenceWriter(keys.dynamicColor, store, onWriteResult)
    val writeSeedColor = rememberMeowPreferenceWriter(keys.seedColor, store, onWriteResult)
    val writePaletteStyle = rememberMeowPreferenceWriter(keys.paletteStyle, store, onWriteResult)
    val writeColorSpec = rememberMeowPreferenceWriter(keys.colorSpec, store, onWriteResult)
    val writeMiuixMonet = rememberMeowPreferenceWriter(keys.miuixMonetEnabled, store, onWriteResult)
    val writeMiuixGlass = rememberMeowPreferenceWriter(keys.miuixGlassEnabled, store, onWriteResult)
    val writeAmoledDark = rememberMeowPreferenceWriter(keys.amoledDarkEnabled, store, onWriteResult)
    val writeBlur = rememberMeowPreferenceWriter(keys.blurEnabled, store, onWriteResult)
    val writeFloatingNavigationBar =
        rememberMeowPreferenceWriter(keys.floatingNavigationBarEnabled, store, onWriteResult)
    val writePredictiveBack = rememberMeowPreferenceWriter(keys.predictiveBackEnabled, store, onWriteResult)
    val writeInterfaceScale = rememberMeowPreferenceWriter(keys.interfaceScale, store, onWriteResult)

    return remember(
        current,
        writeStyle,
        writeThemeMode,
        writeDynamicColor,
        writeSeedColor,
        writePaletteStyle,
        writeColorSpec,
        writeMiuixMonet,
        writeMiuixGlass,
        writeAmoledDark,
        writeBlur,
        writeFloatingNavigationBar,
        writePredictiveBack,
        writeInterfaceScale,
    ) {
        { updated ->
            val previous = current.value
            if (updated.style != previous.style) writeStyle(updated.style.name)
            if (updated.themeMode != previous.themeMode) writeThemeMode(updated.themeMode.name)
            if (updated.dynamicColor != previous.dynamicColor) writeDynamicColor(updated.dynamicColor)
            if (updated.seedColor != previous.seedColor) writeSeedColor(updated.seedColor.toArgb())
            if (updated.paletteStyle != previous.paletteStyle) writePaletteStyle(updated.paletteStyle.name)
            if (updated.colorSpec != previous.colorSpec) writeColorSpec(updated.colorSpec.name)
            if (updated.miuixMonetEnabled != previous.miuixMonetEnabled) {
                writeMiuixMonet(updated.miuixMonetEnabled)
            }
            if (updated.miuixGlassEnabled != previous.miuixGlassEnabled) {
                writeMiuixGlass(updated.miuixGlassEnabled)
            }
            if (updated.amoledDarkEnabled != previous.amoledDarkEnabled) {
                writeAmoledDark(updated.amoledDarkEnabled)
            }
            if (updated.blurEnabled != previous.blurEnabled) writeBlur(updated.blurEnabled)
            if (updated.floatingNavigationBarEnabled != previous.floatingNavigationBarEnabled) {
                writeFloatingNavigationBar(updated.floatingNavigationBarEnabled)
            }
            if (updated.predictiveBackEnabled != previous.predictiveBackEnabled) {
                writePredictiveBack(updated.predictiveBackEnabled)
            }
            if (updated.interfaceScale != previous.interfaceScale) {
                writeInterfaceScale(updated.interfaceScale)
            }
        }
    }
}

/**
 * 读写一体的 [MeowAppearance] 状态：读取观察 [keys]，赋值按字段差量写回 [PreferenceStore]。
 *
 * 可直接解构传给 `MeowTheme` 与 `MeowAppearancePage`：
 * ```kotlin
 * val (appearance, setAppearance) = rememberMeowAppearanceState()
 * ```
 */
@Composable
fun rememberMeowAppearanceState(
    keys: MeowAppearanceKeys = MeowAppearanceKeys.Default,
    store: PreferenceStore? = null,
    onWriteResult: ((PreferenceWriteResult) -> Unit)? = null,
): MutableState<MeowAppearance> {
    val observed = rememberMeowAppearanceValue(keys, store)
    val write = rememberMeowAppearanceWriter(keys, store, onWriteResult)

    return remember(observed, write) {
        object : MutableState<MeowAppearance> {
            override var value: MeowAppearance
                get() = observed.value
                set(newValue) = write(newValue)

            override fun component1(): MeowAppearance = value

            override fun component2(): (MeowAppearance) -> Unit = write
        }
    }
}

private inline fun <reified E : Enum<E>> parseEnum(
    name: String,
    fallback: E,
): E = enumValues<E>().firstOrNull { it.name == name } ?: fallback
