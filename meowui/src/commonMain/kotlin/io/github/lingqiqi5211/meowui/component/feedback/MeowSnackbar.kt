package io.github.lingqiqi5211.meowui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.core.MeowUiStyle
import io.github.lingqiqi5211.meowui.spi.InternalMeowUiApi
import io.github.lingqiqi5211.meowui.spi.LocalMeowBottomBarInset
import io.github.lingqiqi5211.meowui.spi.LocalMeowOverlayRailHost
import io.github.lingqiqi5211.meowui.spi.LocalMeowThemeSuite
import io.github.lingqiqi5211.meowui.spi.MeowSnackbarDriver
import io.github.lingqiqi5211.meowui.spi.MeowSnackbarGap
import io.github.lingqiqi5211.meowui.spi.MeowThemeSuite
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.selects.select
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

enum class MeowSnackbarResult {
    Dismissed,
    ActionPerformed,
}

@Stable
class MeowSnackbarState
    @InternalMeowUiApi
    constructor() {
    private class SuiteSession(
        val style: MeowUiStyle,
    )

    private val drivers = mutableMapOf<MeowUiStyle, MeowSnackbarDriver>()
    private val sessions = MutableStateFlow<SuiteSession?>(null)
    private val queue = Mutex()

    @InternalMeowUiApi
    fun driverFor(suite: MeowThemeSuite): MeowSnackbarDriver =
        drivers.getOrPut(suite.style) { suite.createSnackbarDriver() }

    @InternalMeowUiApi
    fun activateSuite(suite: MeowThemeSuite) {
        driverFor(suite)
        val current = sessions.value
        if (current?.style == suite.style) return
        // 必须先推进 session 再清理旧驱动：若旧驱动在 onDeactivated 中同步唤醒排队协程，
        // 下一条排队消息必须读到新套件的 session，而不能误投回旧套件后被一并冲掉。
        sessions.value = SuiteSession(suite.style)
        if (current != null) {
            drivers[current.style]?.onDeactivated()
        }
    }

    suspend fun show(
        message: String,
        actionLabel: String? = null,
    ): MeowSnackbarResult =
        queue.withLock {
            val session = sessions.value ?: return@withLock MeowSnackbarResult.Dismissed
            val driver = drivers[session.style] ?: return@withLock MeowSnackbarResult.Dismissed
            coroutineScope {
                val displayed = async { driver.show(message, actionLabel) }
                val suiteChanged =
                    async {
                        sessions.first { it !== session }
                        MeowSnackbarResult.Dismissed
                    }
                try {
                    select {
                        displayed.onAwait { it }
                        suiteChanged.onAwait { it }
                    }
                } finally {
                    displayed.cancel()
                    suiteChanged.cancel()
                }
            }
        }
}

@Composable
fun rememberMeowSnackbarState(): MeowSnackbarState {
    val state = remember { MeowSnackbarState() }
    val suite = LocalMeowThemeSuite.current
    SideEffect { state.activateSuite(suite) }
    return state
}

@Composable
internal fun MeowSnackbarHost(state: MeowSnackbarState) {
    val suite = LocalMeowThemeSuite.current
    val driver = state.driverFor(suite)
    SideEffect { state.activateSuite(suite) }
    val deadSpace = LocalMeowBottomBarInset.current?.deadSpaceTop ?: 0.dp
    val shift = (deadSpace - MeowSnackbarGap).coerceAtLeast(0.dp)

    // 悬浮玻璃侧栏叠在页面之上，消息与正文一样避开侧栏占用的起始边，否则会被侧栏盖住。
    val railHost = LocalMeowOverlayRailHost.current
    val railInsetModifier =
        if (railHost != null) Modifier.windowInsetsPadding(railHost.startInsets) else Modifier

    Box(modifier = railInsetModifier.offset { IntOffset(x = 0, y = shift.roundToPx()) }) {
        suite.feedback.SnackbarHost(driver)
    }
}

private val MeowLoadingIndicatorPlaceholderSize = 40.dp

@Composable
fun MeowLoadingIndicator(modifier: Modifier = Modifier) {
    if (!LocalMeowPageVisible.current) {
        Box(modifier = modifier.size(MeowLoadingIndicatorPlaceholderSize))
        return
    }
    LocalMeowThemeSuite.current.feedback.LoadingIndicator(modifier = modifier)
}
