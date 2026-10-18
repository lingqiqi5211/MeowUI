package io.github.lingqiqi5211.meowui.xposed.recipes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import io.github.lingqiqi5211.meowui.preference.rememberMeowPreferenceConnectionState
import io.github.lingqiqi5211.meowui.preference.rememberMeowPreferenceValue
import io.github.lingqiqi5211.meowui.preference.rememberMeowPreferenceWriter
import io.github.lingqiqi5211.meowui.setMeowContent
import io.github.lingqiqi5211.meowui.theme.MeowAppearance
import io.github.lingqiqi5211.meowui.theme.MeowColorSpec
import io.github.lingqiqi5211.meowui.theme.MeowPaletteStyle
import io.github.lingqiqi5211.meowui.theme.MeowTheme
import io.github.lingqiqi5211.meowui.theme.MeowThemeMode
import io.github.lingqiqi5211.meowui.xposed.MeowXposedPreferenceHost
import io.github.lingqiqi5211.meowui.xposed.setMeowXposedContent

/**
 * Xposed 设置页的编译契约样例：演示与普通应用相同的 key 绑定和 Section 写法，外观设置复用
 * 库内置的 [MeowAppearancePage]。
 *
 * 两份 recipe 为独立编译样例，并未共享同一个页面或 key 对象；业务项目可自行提取公共定义。
 *
 * 这里没有 `@Test`，它只保证文档里的写法始终能编译。真实运行还需要 libxposed service 与
 * 已完成清单配置的宿主模块，本样例不连接 service。
 */

/** 设置页与 Hook 进程必须使用同一个非空 `preferenceName`。 */
internal const val RecipePreferenceName = "recipe_settings"

private const val RecipeStyleMaterial = "material"
private const val RecipeStyleMiuix = "miuix"

private val RecipeDefaultSeed = 0xFF7B4DFF.toInt()

/**
 * 外观项同样是远程 key：设置页写，Hook 进程可以读。
 *
 * 与业务 key 一样只定义一次，两边引用同一个对象；本样例不连接 service，因此只演示设置侧。
 */
internal object RecipeXposedKeys {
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
}

private val RecipeXposedModes = listOf("balanced", "performance", "battery")

/**
 * 外观页文案定制；显示出来的内置行都对应真实生效的远程 key。
 *
 * 本模块没有底栏与预测式返回接入，对应行关掉，避免出现“显示但不生效”的开关。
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

private val RecipeAppearanceOptions =
    MeowAppearanceOptions(
        floatingNavigationBar = false,
        sideNavigationRail = false,
        predictiveBack = false,
    )

/**
 * 推荐入口：Activity 只声明 `preferenceName`，连接的建立与关闭由 [setMeowXposedContent] 管理。
 *
 * 把业务页面与 key 提取到共享源码后，也可放进普通应用的 `MeowPreferenceProvider`。
 */
internal class RecipeSettingsActivity : ComponentActivity() {
    // onWriteResult 在组合之外回调，用 snapshot state 让页面重新读到最新失败。
    private var writeFailure by mutableStateOf<PreferenceWriteResult?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setMeowXposedContent(
            preferenceName = RecipePreferenceName,
            onWriteResult = { result ->
                if (result !is PreferenceWriteResult.Success) writeFailure = result
            },
        ) {
            RecipeTheme { appearance, onAppearanceChange ->
                RecipeSettingsPage(
                    appearance = appearance,
                    onAppearanceChange = onAppearanceChange,
                    writeFailure = writeFailure,
                    onDismissWriteFailure = { writeFailure = null },
                )
            }
        }
    }
}

/**
 * 在已有 Compose 树中嵌入设置页时使用：连接仍由 [MeowXposedPreferenceHost] 管理。
 */
@Composable
internal fun RecipeSettingsPageWithHost() {
    var writeFailure by remember { mutableStateOf<PreferenceWriteResult?>(null) }

    MeowXposedPreferenceHost(
        preferenceName = RecipePreferenceName,
        onWriteResult = { result ->
            if (result !is PreferenceWriteResult.Success) writeFailure = result
        },
    ) {
        RecipeTheme { appearance, onAppearanceChange ->
            RecipeSettingsPage(
                appearance = appearance,
                onAppearanceChange = onAppearanceChange,
                writeFailure = writeFailure,
                onDismissWriteFailure = { writeFailure = null },
            )
        }
    }
}

/** 只包一层内容时用 [setMeowContent]；它负责 edge-to-edge，连接由 host 管。 */
internal fun ComponentActivity.showRecipeSettingsWithHost() {
    setMeowContent {
        RecipeSettingsPageWithHost()
    }
}

/** 从远程 key 读出 `MeowAppearance`：主题与外观页共用同一份状态。 */
@Composable
private fun rememberRecipeAppearance(): MeowAppearance {
    val styleName by rememberMeowPreferenceValue(RecipeXposedKeys.Style)
    val themeModeName by rememberMeowPreferenceValue(RecipeXposedKeys.ThemeMode)
    val dynamicColor by rememberMeowPreferenceValue(RecipeXposedKeys.DynamicColor)
    val seedColor by rememberMeowPreferenceValue(RecipeXposedKeys.SeedColor)
    val paletteStyleName by rememberMeowPreferenceValue(RecipeXposedKeys.PaletteStyle)
    val colorSpecName by rememberMeowPreferenceValue(RecipeXposedKeys.ColorSpec)
    val miuixMonet by rememberMeowPreferenceValue(RecipeXposedKeys.MiuixMonet)
    val amoledDark by rememberMeowPreferenceValue(RecipeXposedKeys.AmoledDark)
    val blur by rememberMeowPreferenceValue(RecipeXposedKeys.Blur)
    val interfaceScale by rememberMeowPreferenceValue(RecipeXposedKeys.InterfaceScale)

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
        colorSpec =
            MeowColorSpec.entries.firstOrNull { it.name == colorSpecName } ?: MeowColorSpec.Spec2025,
        miuixMonetEnabled = miuixMonet,
        amoledDarkEnabled = amoledDark,
        blurEnabled = blur,
        interfaceScale = interfaceScale,
    )
}

/**
 * 外观页回传的完整状态按字段差量写回远程 key。
 *
 * 页面不保存设置，每次变更都经 [onAppearanceChange] 回传；这里只写变化的字段，避免一次点击
 * 产生十次远程写入与十次值回环。
 */
@Composable
private fun rememberRecipeAppearanceWriter(appearance: MeowAppearance): (MeowAppearance) -> Unit {
    val writeStyle = rememberMeowPreferenceWriter(RecipeXposedKeys.Style)
    val writeThemeMode = rememberMeowPreferenceWriter(RecipeXposedKeys.ThemeMode)
    val writeDynamicColor = rememberMeowPreferenceWriter(RecipeXposedKeys.DynamicColor)
    val writeSeedColor = rememberMeowPreferenceWriter(RecipeXposedKeys.SeedColor)
    val writePaletteStyle = rememberMeowPreferenceWriter(RecipeXposedKeys.PaletteStyle)
    val writeColorSpec = rememberMeowPreferenceWriter(RecipeXposedKeys.ColorSpec)
    val writeMiuixMonet = rememberMeowPreferenceWriter(RecipeXposedKeys.MiuixMonet)
    val writeAmoledDark = rememberMeowPreferenceWriter(RecipeXposedKeys.AmoledDark)
    val writeBlur = rememberMeowPreferenceWriter(RecipeXposedKeys.Blur)
    val writeInterfaceScale = rememberMeowPreferenceWriter(RecipeXposedKeys.InterfaceScale)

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

/**
 * 主题外壳：状态在这里读一次，同时交给 [MeowTheme] 与页面，两者用的必然是同一份
 * `MeowAppearance`，不会出现主题与页面各读一次、各自落后一帧的情况。
 */
@Composable
private fun RecipeTheme(content: @Composable (MeowAppearance, (MeowAppearance) -> Unit) -> Unit) {
    // 风格、深浅模式、取色与 Blur 全部来自远程 key，所以外观页改一次就等于写一条远程设置。
    val appearance = rememberRecipeAppearance()
    val onAppearanceChange = rememberRecipeAppearanceWriter(appearance)
    MeowTheme(appearance = appearance) { content(appearance, onAppearanceChange) }
}

@Composable
private fun RecipeWriteFailure(
    result: PreferenceWriteResult?,
    onDismiss: () -> Unit,
) {
    val message =
        when (result) {
            null, PreferenceWriteResult.Success -> return
            is PreferenceWriteResult.NotConnected -> "设置服务未连接，本次改动没有保存。"
            is PreferenceWriteResult.Failure -> "保存失败：${result.cause.message ?: result.cause::class.simpleName}"
        }
    MeowTip(message = message, style = MeowTipStyle.Error, actionText = "关闭", onAction = onDismiss)
}

@Composable
private fun RecipeSettingsPage(
    appearance: MeowAppearance,
    onAppearanceChange: (MeowAppearance) -> Unit,
    writeFailure: PreferenceWriteResult?,
    onDismissWriteFailure: () -> Unit,
) {
    val connectionState by rememberMeowPreferenceConnectionState()
    val showAdvanced by rememberMeowPreferenceValue(RecipeXposedKeys.ShowAdvanced)
    // 业务页与外观页各自带顶栏，用一次跳转切换，不嵌套两层顶栏。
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

    MeowPreferencePage(title = "模块设置") {
        when (val state = connectionState) {
            PreferenceConnectionState.Connecting -> {
                MeowTip(
                    message = "正在连接远程设置，这段时间内读到的是默认值。",
                    style = MeowTipStyle.Info,
                )
            }

            is PreferenceConnectionState.Disconnected -> {
                MeowTip(
                    message = state.cause?.message ?: "远程设置不可用，写入型设置项已禁用。",
                    style = MeowTipStyle.Error,
                )
            }

            PreferenceConnectionState.Connected -> {
                // 已连接时不显示状态提示。
            }
        }

        RecipeWriteFailure(writeFailure, onDismissWriteFailure)

        MeowPreferenceSection(title = "界面") {
            // 外观页是库内置的一整页；这里只给入口，不重复画风格、深浅色、取色与模糊控件。
            action(
                id = "appearance",
                title = "外观设置",
                summary = "主题色、深浅模式、界面风格、模糊与界面缩放",
                value = "打开",
                navigation = true,
                onClick = { showAppearance = true },
            )
        }

        MeowPreferenceSection(title = "行为") {
            // 绑定 key 后组件自己读、写各一次；附加回调只通知业务，不再写同一个 key。
            switch(id = "enabled", key = RecipeXposedKeys.Enabled, title = "启用模块")

            slider(
                id = "intensity",
                key = RecipeXposedKeys.Intensity,
                title = "生效强度",
                valueRange = 0f..1f,
                steps = 9,
                valueText = { "${(it * 100).toInt()}%" },
            )

            choice(
                id = "mode",
                key = RecipeXposedKeys.Mode,
                title = "运行模式",
                options = RecipeXposedModes,
            )

            switch(id = "show_advanced", key = RecipeXposedKeys.ShowAdvanced, title = "显示高级选项")
        }

        if (showAdvanced) {
            MeowPreferenceSection(title = "高级") {
                action(
                    id = "restart_notice",
                    title = "改动在目标应用重启后生效",
                    summary = "Hook 进程只在启动时读取一次，之后按需观察变化。",
                    onClick = {},
                )
            }
        }
    }
}
