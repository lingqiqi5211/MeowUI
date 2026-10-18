package io.github.lingqiqi5211.meowui.sample.recipes

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import io.github.lingqiqi5211.meowui.component.MeowAppearanceLabels
import io.github.lingqiqi5211.meowui.component.MeowAppearanceOptions
import io.github.lingqiqi5211.meowui.component.MeowAppearancePage
import io.github.lingqiqi5211.meowui.component.MeowPreferencePage
import io.github.lingqiqi5211.meowui.component.MeowPreferenceSection
import io.github.lingqiqi5211.meowui.component.MeowTip
import io.github.lingqiqi5211.meowui.component.MeowTipStyle
import io.github.lingqiqi5211.meowui.core.MeowUiStyle
import io.github.lingqiqi5211.meowui.core.preference.PreferenceConnectionState
import io.github.lingqiqi5211.meowui.core.preference.PreferenceKey
import io.github.lingqiqi5211.meowui.core.preference.PreferenceWriteResult
import io.github.lingqiqi5211.meowui.preference.MeowPreferenceProvider
import io.github.lingqiqi5211.meowui.preference.rememberMeowPreferenceConnectionState
import io.github.lingqiqi5211.meowui.preference.rememberMeowPreferenceStore
import io.github.lingqiqi5211.meowui.preference.rememberMeowPreferenceValue
import io.github.lingqiqi5211.meowui.preference.rememberMeowPreferenceWriter
import io.github.lingqiqi5211.meowui.theme.MeowAppearance
import io.github.lingqiqi5211.meowui.theme.MeowColorSpec
import io.github.lingqiqi5211.meowui.theme.MeowPaletteStyle
import io.github.lingqiqi5211.meowui.theme.MeowTheme
import io.github.lingqiqi5211.meowui.theme.MeowThemeMode

/**
 * 普通应用的最小设置页：一个 `PreferenceStore`、一份 `MeowAppearance`、一批 `PreferenceKey`。
 *
 * 外观设置不手写：页面直接复用库内置的 [MeowAppearancePage]（主题色、深浅模式、界面风格、
 * 模糊、界面缩放都在里面），主题与页面共用同一份 `MeowAppearance`。外观项也存放在同一个
 * store 里，所以每次改动都会写回 key，重启后仍是用户选的那一套。
 *
 * 存储名只允许一段文件名，库按文件路径在进程内复用实例，调用侧不要自行关闭它。
 */
private const val RecipeStoreName = "app_settings_recipe"

private const val RecipeStyleMaterial = "material"
private const val RecipeStyleMiuix = "miuix"

private val RecipeDefaultSeed = 0xFF7B4DFF.toInt()

/** 业务 key：普通应用与（若同时提供远程设置）Hook 进程引用同一份定义。 */
private object RecipeKeys {
    val Style = PreferenceKey("recipe_style", RecipeStyleMaterial)
    val ThemeMode = PreferenceKey("recipe_theme_mode", MeowThemeMode.System.name)
    val DynamicColor = PreferenceKey("recipe_dynamic_color", false)
    val SeedColor = PreferenceKey("recipe_seed_color", RecipeDefaultSeed)
    val PaletteStyle = PreferenceKey("recipe_palette_style", MeowPaletteStyle.TonalSpot.name)
    val ColorSpec = PreferenceKey("recipe_color_spec", MeowColorSpec.Spec2025.name)
    val MiuixMonet = PreferenceKey("recipe_miuix_monet", true)
    val AmoledDark = PreferenceKey("recipe_amoled_dark", false)
    val Blur = PreferenceKey("recipe_blur", true)
    val InterfaceScale = PreferenceKey("recipe_interface_scale", 1f)
    val Enabled = PreferenceKey("recipe_enabled", false)
    val Intensity = PreferenceKey("recipe_intensity", 0.5f)
    val Mode = PreferenceKey("recipe_mode", "balanced")
    val ShowAdvanced = PreferenceKey("recipe_show_advanced", false)
    val ShowDetails = PreferenceKey("recipe_show_details", true)
}

private val RecipeModes = listOf("balanced", "performance", "battery")

/**
 * 外观页文字：默认是英文，这里换成本示例的中文。其余字段保持库默认值。
 *
 * 内置行由 [MeowAppearanceOptions] 裁剪，文案由 [MeowAppearanceLabels] 定制；两者都是公开
 * 类型，调用侧不接触 Material 或 Miuix 的私有控件。
 */
private val RecipeAppearanceLabels =
    MeowAppearanceLabels(
        title = "外观",
        themeColor = "主题色",
        themeMode = "深浅模式",
        systemMode = "跟随系统",
        lightMode = "浅色",
        darkMode = "深色",
        colorSettings = "颜色",
        paletteStyle = "色彩风格",
        colorSpec = "色彩标准",
        miuixMonet = "Monet 取色",
        miuixMonetSummary = "由壁纸或种子色生成整套配色",
        interfaceSettings = "界面",
        interfaceStyle = "界面风格",
        blur = "背景模糊",
        blurSummary = "顶栏对身后内容做磨砂，不可用时退回不透明底色",
        interfaceScale = "界面缩放",
        interfaceScaleSummary = "调整整个界面的尺寸",
        defaultValue = "默认",
        customColor = "自定义颜色",
        dialogConfirm = "完成",
        dialogCancel = "取消",
    )

/**
 * 本示例没有底栏、侧栏导航与 `MeowNavHost`，关掉对应的内置行：
 * 显示出来的每一项都能在两个分支里真正生效。
 */
private val RecipeAppearanceOptions =
    MeowAppearanceOptions(
        floatingNavigationBar = false,
        sideNavigationRail = false,
        predictiveBack = false,
    )

private fun recipeModeLabel(mode: String): String =
    when (mode) {
        "performance" -> "性能"
        "battery" -> "省电"
        else -> "均衡"
    }

/**
 * 宿主入口：存储、外观状态、写入结果与连接状态都在这一层持有，页面只接收渲染所需的值。
 *
 * 若将本业务页面提取到调用方的共享源码，只需替换宿主为
 * `setMeowXposedContent`（`meowui-xposed`），组件与 key 绑定写法不变。
 */
@Composable
fun AppSettingsRecipeHost() {
    val store = rememberMeowPreferenceStore(RecipeStoreName)
    // 只保留最近一次失败；成功后不清除，让用户看到并自己关闭。
    var writeFailure by remember { mutableStateOf<PreferenceWriteResult?>(null) }
    val connectionState by rememberMeowPreferenceConnectionState(store)

    MeowPreferenceProvider(
        store = store,
        onWriteResult = { result ->
            if (result !is PreferenceWriteResult.Success) writeFailure = result
        },
    ) {
        val appearance = rememberRecipeAppearance()
        val onAppearanceChange = rememberRecipeAppearanceWriter(appearance)
        // 换成 MeowUiStyle.Miuix 就是另一套原生实现；页面与 key 契约不变。
        MeowTheme(appearance = appearance) {
            AppSettingsRecipePage(
                appearance = appearance,
                onAppearanceChange = onAppearanceChange,
                connectionState = connectionState,
                writeFailure = writeFailure,
                onDismissWriteFailure = { writeFailure = null },
            )
        }
    }
}

/** 从 key 读出 `MeowAppearance`：主题与外观页拿到的是同一份状态。 */
@Composable
private fun rememberRecipeAppearance(): MeowAppearance {
    val styleName by rememberMeowPreferenceValue(RecipeKeys.Style)
    val themeModeName by rememberMeowPreferenceValue(RecipeKeys.ThemeMode)
    val dynamicColor by rememberMeowPreferenceValue(RecipeKeys.DynamicColor)
    val seedColor by rememberMeowPreferenceValue(RecipeKeys.SeedColor)
    val paletteStyleName by rememberMeowPreferenceValue(RecipeKeys.PaletteStyle)
    val colorSpecName by rememberMeowPreferenceValue(RecipeKeys.ColorSpec)
    val miuixMonet by rememberMeowPreferenceValue(RecipeKeys.MiuixMonet)
    val amoledDark by rememberMeowPreferenceValue(RecipeKeys.AmoledDark)
    val blur by rememberMeowPreferenceValue(RecipeKeys.Blur)
    val interfaceScale by rememberMeowPreferenceValue(RecipeKeys.InterfaceScale)

    return MeowAppearance(
        style =
            if (styleName == RecipeStyleMiuix) {
                MeowUiStyle.Miuix
            } else {
                MeowUiStyle.MaterialExpressive
            },
        themeMode = MeowThemeMode.entries.firstOrNull { it.name == themeModeName } ?: MeowThemeMode.System,
        dynamicColor = dynamicColor,
        seedColor = Color(seedColor),
        paletteStyle =
            MeowPaletteStyle.entries.firstOrNull { it.name == paletteStyleName }
                ?: MeowPaletteStyle.TonalSpot,
        colorSpec = MeowColorSpec.entries.firstOrNull { it.name == colorSpecName } ?: MeowColorSpec.Spec2025,
        miuixMonetEnabled = miuixMonet,
        amoledDarkEnabled = amoledDark,
        blurEnabled = blur,
        interfaceScale = interfaceScale,
    )
}

/**
 * 把外观页回传的 `MeowAppearance` 按字段差量写回 key。
 *
 * 页面本身不保存设置，[onAppearanceChange] 每次都给出一份完整的新状态；这里只写真正变化的
 * 字段，避免一次点击产生十次存储写入。
 */
@Composable
private fun rememberRecipeAppearanceWriter(appearance: MeowAppearance): (MeowAppearance) -> Unit {
    val writeStyle = rememberMeowPreferenceWriter(RecipeKeys.Style)
    val writeThemeMode = rememberMeowPreferenceWriter(RecipeKeys.ThemeMode)
    val writeDynamicColor = rememberMeowPreferenceWriter(RecipeKeys.DynamicColor)
    val writeSeedColor = rememberMeowPreferenceWriter(RecipeKeys.SeedColor)
    val writePaletteStyle = rememberMeowPreferenceWriter(RecipeKeys.PaletteStyle)
    val writeColorSpec = rememberMeowPreferenceWriter(RecipeKeys.ColorSpec)
    val writeMiuixMonet = rememberMeowPreferenceWriter(RecipeKeys.MiuixMonet)
    val writeAmoledDark = rememberMeowPreferenceWriter(RecipeKeys.AmoledDark)
    val writeBlur = rememberMeowPreferenceWriter(RecipeKeys.Blur)
    val writeInterfaceScale = rememberMeowPreferenceWriter(RecipeKeys.InterfaceScale)

    return { updated ->
        if (updated.style != appearance.style) {
            writeStyle(
                if (updated.style == MeowUiStyle.Miuix) RecipeStyleMiuix else RecipeStyleMaterial,
            )
        }
        if (updated.themeMode != appearance.themeMode) writeThemeMode(updated.themeMode.name)
        if (updated.dynamicColor != appearance.dynamicColor) writeDynamicColor(updated.dynamicColor)
        if (updated.seedColor != appearance.seedColor) writeSeedColor(updated.seedColor.toArgb())
        if (updated.paletteStyle != appearance.paletteStyle) writePaletteStyle(updated.paletteStyle.name)
        if (updated.colorSpec != appearance.colorSpec) writeColorSpec(updated.colorSpec.name)
        if (updated.miuixMonetEnabled != appearance.miuixMonetEnabled) {
            writeMiuixMonet(updated.miuixMonetEnabled)
        }
        if (updated.amoledDarkEnabled != appearance.amoledDarkEnabled) {
            writeAmoledDark(updated.amoledDarkEnabled)
        }
        if (updated.blurEnabled != appearance.blurEnabled) writeBlur(updated.blurEnabled)
        if (updated.interfaceScale != appearance.interfaceScale) {
            writeInterfaceScale(updated.interfaceScale)
        }
    }
}

@Composable
private fun RecipeWriteFailure(
    result: PreferenceWriteResult?,
    onDismiss: () -> Unit,
) {
    val message =
        when (result) {
            null, PreferenceWriteResult.Success -> return
            is PreferenceWriteResult.NotConnected -> "设置未连接，本次改动没有保存。"
            is PreferenceWriteResult.Failure -> "保存失败：${result.cause.message ?: result.cause::class.simpleName}"
        }
    MeowTip(message = message, style = MeowTipStyle.Error, actionText = "关闭", onAction = onDismiss)
}

@Composable
private fun AppSettingsRecipePage(
    appearance: MeowAppearance,
    onAppearanceChange: (MeowAppearance) -> Unit,
    connectionState: PreferenceConnectionState,
    writeFailure: PreferenceWriteResult?,
    onDismissWriteFailure: () -> Unit,
) {
    // 业务页与外观页都是整页组件，各自带顶栏；用一次跳转切换，而不是把两套顶栏嵌套起来。
    var showAppearance by rememberSaveable { mutableStateOf(false) }
    BackHandler(enabled = showAppearance) { showAppearance = false }
    if (showAppearance) {
        MeowAppearancePage(
            appearance = appearance,
            onAppearanceChange = onAppearanceChange,
            onBackClick = { showAppearance = false },
            labels = RecipeAppearanceLabels,
            options = RecipeAppearanceOptions,
            extraContent = {
                RecipeWriteFailure(writeFailure, onDismissWriteFailure)
            },
        )
        return
    }

    // 业务侧自己持有的临时状态：不写 key，也不产生第二次写入。
    var showRestartReminder by remember { mutableStateOf(false) }
    var sessionPreview by remember { mutableFloatStateOf(0.5f) }
    val showAdvanced by rememberMeowPreferenceValue(RecipeKeys.ShowAdvanced)

    MeowPreferencePage(title = "应用设置") {
        when (val state = connectionState) {
            PreferenceConnectionState.Connecting -> {
                MeowTip(
                    message = "正在读取已保存的设置，这段时间内读到的是默认值。",
                    style = MeowTipStyle.Info,
                )
            }

            is PreferenceConnectionState.Disconnected -> {
                MeowTip(
                    message =
                        state.cause?.message
                            ?: "设置存储不可用，写入型设置项已禁用，改动不会保存。",
                    style = MeowTipStyle.Error,
                )
            }

            PreferenceConnectionState.Connected -> {
                Unit
            }
        }

        RecipeWriteFailure(writeFailure, onDismissWriteFailure)

        MeowPreferenceSection(title = "外观") {
            // 外观页是库内置的一整页；这里只提供入口，不重复画风格、深浅色、取色与模糊控件。
            action(
                id = "appearance",
                title = "外观设置",
                summary = "主题色、深浅模式、界面风格、模糊与界面缩放",
                value = "打开",
                navigation = true,
                onClick = { showAppearance = true },
            )
        }

        MeowPreferenceSection(title = "功能") {
            // 绑定 key 的行自己读取、观察并写回；这里的回调只通知业务，不再写同一个 key。
            switch(
                id = "enabled",
                key = RecipeKeys.Enabled,
                title = "启用功能",
                summary = "存储不可用时保持关闭",
                onCheckedChange = { showRestartReminder = true },
            )

            slider(
                id = "intensity",
                key = RecipeKeys.Intensity,
                title = "强度",
                valueRange = 0f..1f,
                steps = 9,
                valueText = { "${(it * 100).toInt()}%" },
            )

            choice(
                id = "mode",
                key = RecipeKeys.Mode,
                title = "运行模式",
                options = RecipeModes,
                optionLabel = ::recipeModeLabel,
            )

            switch(
                id = "show_advanced",
                key = RecipeKeys.ShowAdvanced,
                title = "显示高级选项",
            )
        }

        if (showRestartReminder) {
            MeowTip(
                message = "此功能在保存成功并重启应用后生效；保存失败时请查看错误提示。",
                style = MeowTipStyle.Info,
            )
        }

        // 条件分组：值来自 key 观察结果，分组本身按普通 Kotlin 语义出现或消失。
        if (showAdvanced) {
            MeowPreferenceSection(title = "高级") {
                checkbox(
                    id = "show_details",
                    key = RecipeKeys.ShowDetails,
                    title = "显示详细日志",
                )

                // 受控写法：值由调用侧持有，不绑定 key，因此不会写入存储。
                slider(
                    id = "session_preview",
                    title = "本次会话预览强度",
                    value = sessionPreview,
                    onValueChange = { sessionPreview = it },
                    valueRange = 0f..1f,
                    enabled = connectionState !is PreferenceConnectionState.Disconnected,
                )
            }
        }
    }
}
