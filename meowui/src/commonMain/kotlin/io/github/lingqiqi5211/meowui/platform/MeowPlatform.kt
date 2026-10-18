package io.github.lingqiqi5211.meowui.platform

import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize

/**
 * 共享 UI 只依赖这些平台能力，不直接引用 Android 系统类。
 *
 * 每一项都对应一个「Android 有、Desktop 没有系统级对应物」的语义，Desktop 的实现必须保持
 * 布局与可读性，不能只是让编译通过。
 */

/** 系统主色是否存在，可作动态取色的来源。Android 12 起有；Desktop 没有壁纸取色。 */
internal expect val meowHasSystemSeedColor: Boolean

/** 系统主色。仅在 [meowHasSystemSeedColor] 为 true 时读取。 */
@Composable
internal expect fun meowSystemSeedColor(): Color

/** 让状态栏与导航栏前景亮暗跟随主题。Desktop 没有系统栏，实现为 no-op。 */
@Composable
internal expect fun MeowSystemBarAppearanceEffect(darkTheme: Boolean)

/**
 * 预测式返回是否是当前平台的系统特性。Android 14 起有；Desktop 不显示这个开关。
 *
 * 注意这与 [MeowPlatformBackHandler] 无关：返回键在 Desktop 上仍然可用（Escape），
 * 只是系统不会提供手势进度预告。
 */
internal expect val meowPredictiveBackSupported: Boolean

/** 接管返回：Android 走系统返回（含预测式返回），Desktop 走 Escape。 */
@Composable
internal expect fun MeowPlatformBackHandler(
    enabled: Boolean,
    onBack: () -> Unit,
)

/**
 * 记住滑条状态。两端 Material3 的构造函数参数不同（桌面版多一个完成回调），
 * 因此按键 remember 与构造都放在平台实现里。
 */
@Composable
internal expect fun rememberMeowSliderState(
    value: Float,
    steps: Int,
    valueRange: ClosedFloatingPointRange<Float>,
): SliderState

/**
 * Material 滑条：两端 Material3 的签名在这一处不同——Android 把回调作为参数，
 * 桌面版把它们放在 [SliderState] 上。共享代码仍只描述语义，由这里各自对接。
 */
@Composable
internal expect fun MeowMaterialSlider(
    state: SliderState,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: (() -> Unit)?,
    enabled: Boolean,
    colors: SliderColors,
    modifier: Modifier,
    track: @Composable (SliderState) -> Unit,
)

/** 当前窗口的 dp 尺寸，供外观预览按窗口形状切换机身与分栏。 */
@Composable
internal expect fun rememberMeowWindowSizeDp(): DpSize

/**
 * 有限的、可并发访问的配色缓存。
 *
 * 色块配色按种子色展开，任意自选色都会产生新 key，所以必须有容量上限；同时生成发生在
 * 后台线程而读取在组合线程，实现需保证并发安全。
 */
internal expect class MeowBoundedCache<V : Any>(
    maxSize: Int,
) {
    fun get(key: Any): V?

    fun put(
        key: Any,
        value: V,
    )
}
