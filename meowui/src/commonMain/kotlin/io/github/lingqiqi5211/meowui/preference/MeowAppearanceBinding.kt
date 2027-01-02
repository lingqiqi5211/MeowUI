package io.github.lingqiqi5211.meowui.preference

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import io.github.lingqiqi5211.meowui.core.MeowBuiltInSuiteOptions
import io.github.lingqiqi5211.meowui.core.MeowSuiteOption
import io.github.lingqiqi5211.meowui.core.MeowSuiteValues
import io.github.lingqiqi5211.meowui.core.MeowUiStyle
import io.github.lingqiqi5211.meowui.core.preference.PreferenceKey
import io.github.lingqiqi5211.meowui.core.preference.PreferenceReader
import io.github.lingqiqi5211.meowui.core.preference.PreferenceStore
import io.github.lingqiqi5211.meowui.core.preference.PreferenceWriteResult
import io.github.lingqiqi5211.meowui.spi.MeowConfig
import io.github.lingqiqi5211.meowui.theme.MeowAppearance
import io.github.lingqiqi5211.meowui.theme.MeowColorSpec
import io.github.lingqiqi5211.meowui.theme.MeowNavigationTransition
import io.github.lingqiqi5211.meowui.theme.MeowPaletteStyle
import io.github.lingqiqi5211.meowui.theme.MeowThemeMode

private val BuiltInOptionKeyNames =
    setOf(
        MeowBuiltInSuiteOptions.MaterialAmoledDark.key.name,
        MeowBuiltInSuiteOptions.MiuixMonetEnabled.key.name,
        MeowBuiltInSuiteOptions.MiuixGlassEnabled.key.name,
    )

/**
 * 持久化 [MeowAppearance] 核心字段所需的整组 [PreferenceKey]。
 *
 * 各主题套件通过 [MeowSuiteOption] 额外声明的专属差异项自带独立的 [PreferenceKey]，无需在此重复列出。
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
    val navigationTransition: PreferenceKey<String> =
        PreferenceKey("meow_appearance_navigation_transition", MeowNavigationTransition.Slide.name),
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
                navigationTransition =
                    PreferenceKey("${prefix}navigation_transition", defaults.navigationTransition.name),
            )
    }
}

/**
 * 观察 [keys] 及 [config] 中各套件声明的 [MeowSuiteOption] 并组装成 [MeowAppearance]。
 */
@Composable
fun rememberMeowAppearanceValue(
    config: MeowConfig,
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
    val navigationTransitionName = rememberMeowPreferenceValue(keys.navigationTransition, store)

    val extraOptions =
        remember(config) {
            config.allDeclaredOptions.filterNot { it.key.name in BuiltInOptionKeyNames }
        }
    val extraStates =
        extraOptions.map { option ->
            key(option.key.name) {
                option to rememberUntypedOptionValue(option, store)
            }
        }

    val defaultStyle = remember(keys.style) { parseEnum(keys.style.defaultValue, MeowUiStyle.MaterialExpressive) }
    val defaultThemeMode = remember(keys.themeMode) { parseEnum(keys.themeMode.defaultValue, MeowThemeMode.System) }
    val defaultPaletteStyle =
        remember(keys.paletteStyle) { parseEnum(keys.paletteStyle.defaultValue, MeowPaletteStyle.TonalSpot) }
    val defaultColorSpec = remember(keys.colorSpec) { parseEnum(keys.colorSpec.defaultValue, MeowColorSpec.Spec2025) }
    val defaultNavigationTransition =
        remember(keys.navigationTransition) {
            parseEnum(keys.navigationTransition.defaultValue, MeowNavigationTransition.Slide)
        }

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
        navigationTransitionName,
        extraStates,
        defaultStyle,
        defaultThemeMode,
        defaultPaletteStyle,
        defaultColorSpec,
        defaultNavigationTransition,
    ) {
        derivedStateOf {
            var values =
                MeowSuiteValues.Empty
                    .with(MeowBuiltInSuiteOptions.MiuixMonetEnabled, miuixMonet.value)
                    .with(MeowBuiltInSuiteOptions.MaterialAmoledDark, amoledDark.value)
                    .with(MeowBuiltInSuiteOptions.MiuixGlassEnabled, miuixGlass.value)
            for ((option, state) in extraStates) {
                values = values.withUntyped(option, state.value)
            }
            MeowAppearance(
                style = parseEnum(styleName.value, defaultStyle),
                themeMode = parseEnum(themeModeName.value, defaultThemeMode),
                dynamicColor = dynamicColor.value,
                seedColor = Color(seedColor.value),
                paletteStyle = parseEnum(paletteStyleName.value, defaultPaletteStyle),
                colorSpec = parseEnum(colorSpecName.value, defaultColorSpec),
                blurEnabled = blur.value,
                floatingNavigationBarEnabled = floatingNavigationBar.value,
                predictiveBackEnabled = predictiveBack.value,
                interfaceScale = interfaceScale.value,
                navigationTransition = parseEnum(navigationTransitionName.value, defaultNavigationTransition),
                suiteValues = values,
            )
        }
    }
}

/**
 * 返回稳定的差量写入函数：只写入相对当前值发生变化的 [MeowAppearance] 核心字段及套件专属 [MeowSuiteOption]。
 */
@Composable
fun rememberMeowAppearanceWriter(
    config: MeowConfig,
    keys: MeowAppearanceKeys = MeowAppearanceKeys.Default,
    store: PreferenceStore? = null,
    onWriteResult: ((PreferenceWriteResult) -> Unit)? = null,
): (MeowAppearance) -> Unit {
    val current = rememberMeowAppearanceValue(config, keys, store)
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
    val writeNavigationTransition = rememberMeowPreferenceWriter(keys.navigationTransition, store, onWriteResult)

    val extraOptions =
        remember(config) {
            config.allDeclaredOptions.filterNot { it.key.name in BuiltInOptionKeyNames }
        }
    val extraWriters =
        extraOptions.map { option ->
            key(option.key.name) {
                option to rememberUntypedOptionWriter(option, store, onWriteResult)
            }
        }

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
        writeNavigationTransition,
        extraWriters,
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
            if (updated.navigationTransition != previous.navigationTransition) {
                writeNavigationTransition(updated.navigationTransition.name)
            }
            for ((option, writeExtra) in extraWriters) {
                val updatedVal = updated[option]
                val previousVal = previous[option]
                if (updatedVal != previousVal) {
                    writeExtra(updatedVal)
                }
            }
        }
    }
}

/**
 * 读写一体的 [MeowAppearance] 状态：自动绑定核心字段与 [config] 中各套件声明的 [MeowSuiteOption]。
 */
@Composable
fun rememberMeowAppearanceState(
    config: MeowConfig,
    keys: MeowAppearanceKeys = MeowAppearanceKeys.Default,
    store: PreferenceStore? = null,
    onWriteResult: ((PreferenceWriteResult) -> Unit)? = null,
): MutableState<MeowAppearance> {
    val observed = rememberMeowAppearanceValue(config, keys, store)
    val write = rememberMeowAppearanceWriter(config, keys, store, onWriteResult)
    return rememberAppearanceMutableState(observed, write)
}

@Composable
private fun rememberAppearanceMutableState(
    observed: State<MeowAppearance>,
    write: (MeowAppearance) -> Unit,
): MutableState<MeowAppearance> =
    remember(observed, write) {
        object : MutableState<MeowAppearance> {
            override var value: MeowAppearance
                get() = observed.value
                set(newValue) = write(newValue)

            override fun component1(): MeowAppearance = value

            override fun component2(): (MeowAppearance) -> Unit = write
        }
    }

@Composable
private fun <T : Any> rememberUntypedOptionValue(
    option: MeowSuiteOption<T>,
    store: PreferenceReader?,
): State<T> = rememberMeowPreferenceValue(option.key, store)

@Suppress("UNCHECKED_CAST")
@Composable
private fun <T : Any> rememberUntypedOptionWriter(
    option: MeowSuiteOption<T>,
    store: PreferenceStore?,
    onWriteResult: ((PreferenceWriteResult) -> Unit)?,
): (Any) -> Unit {
    val typedWriter = rememberMeowPreferenceWriter(option.key, store, onWriteResult)
    return remember(typedWriter) {
        { raw -> typedWriter(raw as T) }
    }
}

@Suppress("UNCHECKED_CAST")
private fun <T : Any> MeowSuiteValues.withUntyped(
    option: MeowSuiteOption<T>,
    raw: Any,
): MeowSuiteValues = with(option, raw as T)

private inline fun <reified E : Enum<E>> parseEnum(
    name: String,
    fallback: E,
): E = enumValues<E>().firstOrNull { it.name == name } ?: fallback
