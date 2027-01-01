package io.github.lingqiqi5211.meowui.theme.material

import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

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
