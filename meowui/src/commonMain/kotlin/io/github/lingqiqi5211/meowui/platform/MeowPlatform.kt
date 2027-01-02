package io.github.lingqiqi5211.meowui.platform

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import io.github.lingqiqi5211.meowui.spi.InternalMeowUiApi

/** 系统主色是否存在，可作动态取色的来源。Android 12 起有；Desktop 没有壁纸取色。 */
@InternalMeowUiApi
expect val meowHasSystemSeedColor: Boolean

/** 系统主色。仅在 [meowHasSystemSeedColor] 为 true 时读取。 */
@InternalMeowUiApi
@Composable
expect fun meowSystemSeedColor(): Color

/** 当前系统运行时是否支持 RuntimeShader 模糊（Android 13+ / Desktop Skiko）。 */
@InternalMeowUiApi
expect val meowPlatformBlurSupported: Boolean

/** 让状态栏与导航栏前景亮暗及窗口底色跟随主题。Desktop 没有系统栏，实现为 no-op。 */
@InternalMeowUiApi
@Composable
expect fun MeowSystemBarAppearanceEffect(
    darkTheme: Boolean,
    backgroundColor: Color = Color.Unspecified,
)

/** 预测式返回是否是当前平台的系统特性。Android 14 起有；Desktop 不显示这个开关。 */
@InternalMeowUiApi
expect val meowPredictiveBackSupported: Boolean

/** 接管返回：Android 走系统返回（含预测式返回），Desktop 走 Escape。 */
@InternalMeowUiApi
@Composable
expect fun MeowPlatformBackHandler(
    enabled: Boolean,
    onBack: () -> Unit,
)

/** 当前窗口的 dp 尺寸，供外观预览按窗口形状切换机身与分栏。 */
@InternalMeowUiApi
@Composable
expect fun rememberMeowWindowSizeDp(): DpSize

/** 有限的、可并发访问的配色缓存。 */
@InternalMeowUiApi
expect class MeowBoundedCache<V : Any>(
    maxSize: Int,
) {
    fun get(key: Any): V?

    fun put(
        key: Any,
        value: V,
    )
}
