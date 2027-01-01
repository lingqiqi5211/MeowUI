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
import io.github.lingqiqi5211.meowui.color.MeowColorExtension
import io.github.lingqiqi5211.meowui.component.MeowAppearanceLabels
import io.github.lingqiqi5211.meowui.component.MeowAppearanceOptions
import io.github.lingqiqi5211.meowui.component.MeowAppearancePage
import io.github.lingqiqi5211.meowui.component.MeowPreferencePage
import io.github.lingqiqi5211.meowui.component.MeowPreferenceSection
import io.github.lingqiqi5211.meowui.component.MeowTip
import io.github.lingqiqi5211.meowui.component.MeowTipStyle
import io.github.lingqiqi5211.meowui.core.preference.PreferenceConnectionState
import io.github.lingqiqi5211.meowui.core.preference.PreferenceKey
import io.github.lingqiqi5211.meowui.core.preference.PreferenceWriteResult
import io.github.lingqiqi5211.meowui.preference.MeowAppearanceKeys
import io.github.lingqiqi5211.meowui.preference.rememberMeowAppearanceState
import io.github.lingqiqi5211.meowui.preference.rememberMeowPreferenceConnectionState
import io.github.lingqiqi5211.meowui.preference.rememberMeowPreferenceValue
import io.github.lingqiqi5211.meowui.setMeowContent
import io.github.lingqiqi5211.meowui.spi.MeowConfig
import io.github.lingqiqi5211.meowui.theme.MeowAppearance
import io.github.lingqiqi5211.meowui.theme.MeowTheme
import io.github.lingqiqi5211.meowui.theme.material.MaterialExpressiveSuite
import io.github.lingqiqi5211.meowui.theme.miuix.glass.MiuixGlassSuite
import io.github.lingqiqi5211.meowui.xposed.MeowXposedPreferenceHost
import io.github.lingqiqi5211.meowui.xposed.setMeowXposedContent

/**
 * Xposed 设置页的编译契约样例：演示与普通应用相同的 key 绑定和 Section 写法，外观设置复用
 * 库内置的 [MeowAppearancePage] 与 [rememberMeowAppearanceState]。
 *
 * 两份 recipe 为独立编译样例，并未共享同一个页面或 key 对象；业务项目可自行提取公共定义。
 *
 * 这里没有 `@Test`，它只保证文档里的写法始终能编译。真实运行还需要 libxposed service 与
 * 已完成清单配置的宿主模块，本样例不连接 service。
 */

/** 设置页与 Hook 进程必须使用同一个非空 `preferenceName`。 */
internal const val RecipePreferenceName = "recipe_settings"

/**
 * 远程 key：设置页写，Hook 进程读。
 *
 * 外观项通过 [MeowAppearanceKeys.prefixed] 整组声明，避免手动维护十余个 key 与差量写入。
 */
internal object RecipeXposedKeys {
    val Appearance =
        MeowAppearanceKeys.prefixed(
            prefix = "recipe_",
            defaults =
                MeowAppearance(
                    dynamicColor = false,
                    seedColor = Color(0xFF7B4DFF),
                ),
        )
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
        miuixGlass = "Miuix 玻璃材质",
        miuixGlassSummary = "为顶栏与浮层启用玻璃效果",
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

private val RecipeXposedMeowConfig =
    MeowConfig(
        material = MaterialExpressiveSuite(),
        miuix = MiuixGlassSuite(),
        color = MeowColorExtension(),
    )

/**
 * 主题外壳：状态在这里读一次，同时交给 [MeowTheme] 与页面，两者用的必然是同一份
 * `MeowAppearance`，不会出现主题与页面各读一次、各自落后一帧的情况。
 */
@Composable
private fun RecipeTheme(content: @Composable (MeowAppearance, (MeowAppearance) -> Unit) -> Unit) {
    val (appearance, setAppearance) =
        rememberMeowAppearanceState(
            config = RecipeXposedMeowConfig,
            keys = RecipeXposedKeys.Appearance,
        )
    MeowTheme(appearance = appearance, config = RecipeXposedMeowConfig) { content(appearance, setAppearance) }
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
    MeowTip(
        message = message,
        style = MeowTipStyle.Error,
        onDismissRequest = onDismiss,
        dismissContentDescription = "关闭错误提示",
    )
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
            // 绑定 key 后组件自己读、写各一次；默认以 key.name 作为行 id。
            switch(key = RecipeXposedKeys.Enabled, title = "启用模块")

            slider(
                key = RecipeXposedKeys.Intensity,
                title = "生效强度",
                valueRange = 0f..1f,
                steps = 9,
                valueText = { "${(it * 100).toInt()}%" },
            )

            choice(
                key = RecipeXposedKeys.Mode,
                title = "运行模式",
                options = RecipeXposedModes,
            )

            switch(key = RecipeXposedKeys.ShowAdvanced, title = "显示高级选项")
        }

        if (showAdvanced) {
            MeowPreferenceSection(title = "高级") {
                info(
                    id = "restart_notice",
                    title = "改动在目标应用重启后生效",
                    summary = "Hook 进程只在启动时读取一次，之后按需观察变化。",
                )
            }
        }
    }
}
