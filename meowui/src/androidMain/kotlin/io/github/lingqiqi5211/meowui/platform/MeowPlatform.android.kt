package io.github.lingqiqi5211.meowui.platform

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import android.util.LruCache
import androidx.activity.compose.BackHandler
import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.compose.material3.Slider as MaterialSlider

internal actual val meowHasSystemSeedColor: Boolean
    get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

@Composable
internal actual fun meowSystemSeedColor(): Color = colorResource(id = android.R.color.system_accent1_500)

internal actual val meowPredictiveBackSupported: Boolean
    get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE

@Composable
internal actual fun MeowPlatformBackHandler(
    enabled: Boolean,
    onBack: () -> Unit,
) {
    BackHandler(enabled = enabled, onBack = onBack)
}

/**
 * 让状态栏与导航栏前景亮暗跟随主题，而不是跟随系统深色模式，
 * 并关闭系统对导航栏强制加的对比度遮罩，保证边到边内容连续。
 */
@Composable
internal actual fun MeowSystemBarAppearanceEffect(darkTheme: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return

    // 只在深浅色真的变了才碰窗口：主题入口随外观状态频繁重组，每次都去找 Activity、
    // 写 inset controller 是白做。
    LaunchedEffect(view, darkTheme) {
        val window = view.context.findActivity()?.window ?: return@LaunchedEffect
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = !darkTheme
        controller.isAppearanceLightNavigationBars = !darkTheme
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
    }
}

private tailrec fun Context.findActivity(): Activity? =
    when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }

/**
 * 外观预览按屏幕长宽比决定机身形状，沿用拆分前的 [LocalConfiguration] 取值，
 * 不受窗口内嵌容器尺寸影响，首帧即正确。
 */
@Composable
internal actual fun rememberMeowWindowSizeDp(): DpSize {
    val configuration = LocalConfiguration.current
    return DpSize(
        width = configuration.screenWidthDp.dp,
        height = configuration.screenHeightDp.dp,
    )
}

internal actual class MeowBoundedCache<V : Any> actual constructor(
    maxSize: Int,
) {
    private val delegate = LruCache<Any, V>(maxSize)

    actual fun get(key: Any): V? = delegate.get(key)

    actual fun put(
        key: Any,
        value: V,
    ) {
        delegate.put(key, value)
    }
}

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
