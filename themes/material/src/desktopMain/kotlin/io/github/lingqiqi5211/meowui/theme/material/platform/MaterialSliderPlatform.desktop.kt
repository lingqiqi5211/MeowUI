package io.github.lingqiqi5211.meowui.theme.material

import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.material3.Slider as MaterialSlider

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
