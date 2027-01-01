package io.github.lingqiqi5211.meowui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import io.github.lingqiqi5211.meowui.spi.InternalMeowUiApi

/**
 * 让整套配色在切换时由单条进度驱动平滑过渡，首帧直接取目标值。
 *
 * [target] 的元素顺序必须固定，两次调用之间按下标一一对应。
 */
@Composable
@InternalMeowUiApi
fun rememberMeowColorTransition(target: List<Color>): List<Color> {
    val transition = remember { ColorListTransition(target) }
    LaunchedEffect(target) { transition.animateTo(target) }
    return transition.current
}

@Stable
private class ColorListTransition(initial: List<Color>) {
    private var from: List<Color> = initial
    private var to: List<Color> = initial
    private val progress = Animatable(1f)

    val current: List<Color>
        get() {
            val fraction = progress.value
            if (fraction >= 1f) return to
            return List(to.size) { index -> lerp(from[index], to[index], fraction) }
        }

    suspend fun animateTo(target: List<Color>) {
        if (target == to) return
        from = current
        to = target
        progress.snapTo(0f)
        progress.animateTo(1f, spring())
    }
}
