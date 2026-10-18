package io.github.lingqiqi5211.meowui.platform

import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.isSpecified
import androidx.compose.material3.Slider as MaterialSlider

/**
 * Desktop 没有系统壁纸取色，动态取色项因此不出现；调用侧传入的种子色就是唯一来源。
 */
internal actual val meowHasSystemSeedColor: Boolean = false

/** 只在 [meowHasSystemSeedColor] 为 true 时调用；Desktop 不会走到这里。 */
@Composable
internal actual fun meowSystemSeedColor(): Color = error("Desktop has no system seed color; check meowHasSystemSeedColor first.")

/** 系统不会预告返回手势的目标页，外观页不显示预测式返回开关。 */
internal actual val meowPredictiveBackSupported: Boolean = false

/**
 * Desktop 的返回入口是 Escape：Compose Multiplatform 把窗口的 Escape 键转成返回事件，
 * 再经 `LocalNavigationEventDispatcherOwner` 分发给最近注册的处理器。搜索浮层因此与
 * Android 一样能被关闭，而不是留一个空实现。
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal actual fun MeowPlatformBackHandler(
    enabled: Boolean,
    onBack: () -> Unit,
) {
    BackHandler(enabled = enabled, onBack = onBack)
}

/** 窗口没有状态栏与导航栏，也不存在系统强制对比度遮罩，无需处理。 */
@Composable
internal actual fun MeowSystemBarAppearanceEffect(darkTheme: Boolean) = Unit

/**
 * Desktop 的「屏幕」就是窗口本身，取窗口内容容器尺寸；容器尺寸未指定时按密度换算像素尺寸。
 */
@Composable
internal actual fun rememberMeowWindowSizeDp(): DpSize {
    val windowInfo = LocalWindowInfo.current
    val containerDpSize = windowInfo.containerDpSize
    if (containerDpSize.isSpecified) return containerDpSize
    val density = LocalDensity.current
    val containerSize = windowInfo.containerSize
    if (containerSize.width <= 0 || containerSize.height <= 0) return DpSize.Zero
    return with(density) {
        DpSize(containerSize.width.toDp(), containerSize.height.toDp())
    }
}

/**
 * 最近最少使用淘汰的有限缓存。读取在组合线程、生成在后台线程，所以整体加锁；
 * 命中时移动到队尾，与 [android.util.LruCache] 的语义一致。
 */
internal actual class MeowBoundedCache<V : Any> actual constructor(
    maxSize: Int,
) {
    private val entries =
        object : LinkedHashMap<Any, V>(maxSize, 0.75f, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Any, V>): Boolean = size > maxSize
        }

    actual fun get(key: Any): V? = synchronized(entries) { entries[key] }

    actual fun put(
        key: Any,
        value: V,
    ) {
        synchronized(entries) { entries[key] = value }
    }
}

@Composable
internal actual fun rememberMeowSliderState(
    value: Float,
    steps: Int,
    valueRange: ClosedFloatingPointRange<Float>,
): SliderState = remember(steps, valueRange) { SliderState(value, steps, valueRange = valueRange) }

/** 桌面 Material3 把滑条回调放在 [SliderState] 上，参数签名里只有状态。 */
@Composable
internal actual fun MeowMaterialSlider(
    state: SliderState,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: (() -> Unit)?,
    enabled: Boolean,
    colors: SliderColors,
    modifier: Modifier,
    track: @Composable (SliderState) -> Unit,
) {
    state.onValueChange = onValueChange
    state.onValueChangeFinished = onValueChangeFinished
    MaterialSlider(
        state = state,
        modifier = modifier,
        enabled = enabled,
        colors = colors,
        track = track,
    )
}
