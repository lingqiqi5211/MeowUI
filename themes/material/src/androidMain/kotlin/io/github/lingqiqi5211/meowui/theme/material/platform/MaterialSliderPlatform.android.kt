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
): SliderState = remember(steps, valueRange) { SliderState(value, steps, valueRange) }

/** Android 的 Material3 把滑条回调作为参数传入。 */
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
    MaterialSlider(
        state = state,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        onValueChangeFinished = onValueChangeFinished,
        colors = colors,
        track = track,
    )
}
