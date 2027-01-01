package io.github.lingqiqi5211.meowui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import io.github.lingqiqi5211.meowui.platform.meowPlatformBlurSupported
import io.github.lingqiqi5211.meowui.spi.LocalMeowConfig

/** 背景模糊的设备与配置可用性。 */
object MeowBlur {
    /**
     * 当前运行设备系统是否支持背景模糊（Android 13+ RuntimeShader 或 Desktop Skia）。
     */
    val isSupported: Boolean
        get() = meowPlatformBlurSupported

    /**
     * 当前组合树中背景模糊是否真正激活：同时要求用户开启模糊、宿主已注册 `:meowui-blur` 扩展且设备支持。
     */
    @Composable
    @ReadOnlyComposable
    fun isBlurActive(): Boolean =
        LocalMeowBlurEnabled.current && LocalMeowConfig.current.blur?.isSupported == true
}
