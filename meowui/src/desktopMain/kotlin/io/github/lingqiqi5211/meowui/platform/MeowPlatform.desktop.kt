package io.github.lingqiqi5211.meowui.platform

import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.isSpecified
import io.github.lingqiqi5211.meowui.spi.InternalMeowUiApi

@InternalMeowUiApi
actual val meowHasSystemSeedColor: Boolean = false

@InternalMeowUiApi
@Composable
actual fun meowSystemSeedColor(): Color =
    error("Desktop has no system seed color; check meowHasSystemSeedColor first.")

@InternalMeowUiApi
actual val meowPlatformBlurSupported: Boolean = true

@InternalMeowUiApi
actual val meowPredictiveBackSupported: Boolean = false

@OptIn(ExperimentalComposeUiApi::class)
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
) = Unit

@InternalMeowUiApi
@Composable
actual fun rememberMeowWindowSizeDp(): DpSize {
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

@InternalMeowUiApi
actual class MeowBoundedCache<V : Any> actual constructor(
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
