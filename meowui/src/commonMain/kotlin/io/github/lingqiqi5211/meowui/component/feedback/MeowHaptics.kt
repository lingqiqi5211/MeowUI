package io.github.lingqiqi5211.meowui.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import io.github.lingqiqi5211.meowui.spi.InternalMeowUiApi

@Stable
@InternalMeowUiApi
class MeowHaptics(
    private val feedback: State<HapticFeedback>,
) {
    fun toggled(on: Boolean) {
        perform(if (on) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
    }

    fun menuOpened() = perform(HapticFeedbackType.ContextClick)

    fun picked() = perform(HapticFeedbackType.Confirm)

    fun thresholdReached() = perform(HapticFeedbackType.GestureThresholdActivate)

    fun tick() = perform(HapticFeedbackType.TextHandleMove)

    private fun perform(type: HapticFeedbackType) = feedback.value.performHapticFeedback(type)
}

@Composable
@InternalMeowUiApi
fun rememberMeowHaptics(): MeowHaptics {
    val feedback = rememberUpdatedState(LocalHapticFeedback.current)
    return remember { MeowHaptics(feedback) }
}

@Stable
@InternalMeowUiApi
class MeowSliderHaptic {
    private var atEdge = false
    private var lastStep = Float.NaN

    fun onValueChange(
        value: Float,
        valueRange: ClosedFloatingPointRange<Float>,
        steps: Int,
        keyPoint: Float?,
        haptics: MeowHaptics,
    ) {
        val isAtEdge = value == valueRange.start || value == valueRange.endInclusive
        if (isAtEdge && !atEdge) haptics.thresholdReached()
        atEdge = isAtEdge
        val changedStep = steps > 0 && value != lastStep
        val landedOnKeyPoint = keyPoint != null && value == keyPoint && lastStep != keyPoint
        if (!isAtEdge && (changedStep || landedOnKeyPoint)) haptics.tick()
        lastStep = value
    }

    fun settle(
        value: Float,
        valueRange: ClosedFloatingPointRange<Float>,
    ) {
        atEdge = value == valueRange.start || value == valueRange.endInclusive
        lastStep = value
    }
}

@Composable
@InternalMeowUiApi
fun rememberSliderHaptic(
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
): MeowSliderHaptic {
    val state = remember { MeowSliderHaptic() }
    SideEffect { state.settle(value, valueRange) }
    return state
}
