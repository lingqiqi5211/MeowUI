package io.github.lingqiqi5211.meowui.platform

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.util.LruCache
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import io.github.lingqiqi5211.meowui.LocalMeowOwnsActivityWindow
import io.github.lingqiqi5211.meowui.spi.InternalMeowUiApi

@InternalMeowUiApi
actual val meowHasSystemSeedColor: Boolean
    get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

@InternalMeowUiApi
@Composable
actual fun meowSystemSeedColor(): Color = colorResource(id = android.R.color.system_accent1_500)

@InternalMeowUiApi
actual val meowPlatformBlurSupported: Boolean
    get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

@InternalMeowUiApi
actual val meowPredictiveBackSupported: Boolean
    get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE

@InternalMeowUiApi
@Composable
actual fun MeowPlatformBackHandler(
    enabled: Boolean,
    onBack: () -> Unit,
) {
    BackHandler(enabled = enabled, onBack = onBack)
}

@InternalMeowUiApi
@Composable
actual fun MeowSystemBarAppearanceEffect(
    darkTheme: Boolean,
    backgroundColor: Color,
) {
    val view = LocalView.current
    if (view.isInEditMode) return
    val ownsWindow = LocalMeowOwnsActivityWindow.current

    LaunchedEffect(view, darkTheme, ownsWindow) {
        val activity = view.context.findActivity() ?: return@LaunchedEffect
        val window = activity.window ?: return@LaunchedEffect
        if (ownsWindow) {
            val barStyle =
                if (darkTheme) {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT,
                    )
                }
            (activity as? ComponentActivity)?.enableEdgeToEdge(
                statusBarStyle = barStyle,
                navigationBarStyle = barStyle,
            )
        }
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = !darkTheme
        controller.isAppearanceLightNavigationBars = !darkTheme
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
    }

    if (ownsWindow) {
        DisposableEffect(view) {
            val window = view.context.findActivity()?.window
            val originalBackground = window?.decorView?.background
            onDispose {
                if (window != null) {
                    window.setBackgroundDrawable(originalBackground)
                }
            }
        }
        LaunchedEffect(view, backgroundColor) {
            if (backgroundColor == Color.Unspecified) return@LaunchedEffect
            val activity = view.context.findActivity() ?: return@LaunchedEffect
            val window = activity.window ?: return@LaunchedEffect
            val targetArgb = backgroundColor.toArgb()
            val currentBg = window.decorView.background as? ColorDrawable
            if (currentBg?.color != targetArgb) {
                window.setBackgroundDrawable(ColorDrawable(targetArgb))
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? =
    when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }

@InternalMeowUiApi
@Composable
actual fun rememberMeowWindowSizeDp(): DpSize {
    val configuration = LocalConfiguration.current
    return DpSize(
        width = configuration.screenWidthDp.dp,
        height = configuration.screenHeightDp.dp,
    )
}

@InternalMeowUiApi
actual class MeowBoundedCache<V : Any> actual constructor(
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
