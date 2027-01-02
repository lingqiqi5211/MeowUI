package io.github.lingqiqi5211.meowui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventDispatcherOwner
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import io.github.lingqiqi5211.meowui.spi.LocalMeowOverlayRailHost
import io.github.lingqiqi5211.meowui.spi.LocalMeowRailPrimaryRoute
import io.github.lingqiqi5211.meowui.spi.LocalMeowThemeSuite
import io.github.lingqiqi5211.meowui.theme.MeowTheme

/**
 * 页面栈宿主：按当前激活主题套件渲染 [backStack] 栈顶页面，并接管推入/弹出视差转场与（预测式）返回手势。
 */
@Composable
fun <T : Any> MeowNavHost(
    backStack: List<T>,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    predictiveBackEnabled: Boolean = true,
    instantTransition: Boolean = false,
    content: @Composable (T) -> Unit,
) {
    require(backStack.isNotEmpty()) { "backStack must not be empty" }
    val suite = LocalMeowThemeSuite.current
    val pageColor = MeowTheme.colors.page
    val owner = rememberNavHostDispatcherOwner(enabled = onBack != null)
    val rootRoute = backStack.first()
    val topRoute = backStack.last()

    CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides owner) {
        suite.navigation.NavHostDisplay(
            backStack = backStack,
            modifier = modifier,
            onBack = onBack,
            predictiveBackEnabled = predictiveBackEnabled,
            pageColor = pageColor,
            instantTransition = instantTransition,
        ) { route ->
            val isTopRoute = route == topRoute
            val isTopRouteState = rememberUpdatedState(isTopRoute)
            val parentRailHost = LocalMeowOverlayRailHost.current
            // 非栈顶路由冻结悬浮侧栏边距并移出无障碍树，避免在二级页变形侧栏或滚动时把底层整个分页壳一并重排与排序。
            val routeRailHost =
                parentRailHost?.let { host ->
                    remember(host) { host.whenHidden { !isTopRouteState.value } }
                }
            val parentPageVisible = LocalMeowPageVisible.current
            CompositionLocalProvider(
                LocalMeowPageVisible provides (parentPageVisible && isTopRoute),
                LocalMeowRailPrimaryRoute provides (route == rootRoute),
                LocalMeowOverlayRailHost provides routeRailHost,
            ) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .then(if (!isTopRoute) Modifier.clearAndSetSemantics {} else Modifier),
                ) {
                    content(route)
                }
            }
        }
    }
}

/** 宿主不接管返回时禁用整棵子分发树，让事件交给外层处理器。 */
@Composable
private fun rememberNavHostDispatcherOwner(enabled: Boolean): NavigationEventDispatcherOwner {
    val parent = LocalNavigationEventDispatcherOwner.current?.navigationEventDispatcher
    check(!enabled || parent != null) { "MeowNavHost requires a NavigationEventDispatcherOwner" }
    val dispatcher =
        remember(parent) {
            val child = if (parent == null) NavigationEventDispatcher() else NavigationEventDispatcher(parent)
            child.also { it.isEnabled = enabled }
        }
    SideEffect {
        try {
            dispatcher.isEnabled = enabled
        } catch (_: IllegalStateException) {
            // 父级可能已在同一轮退出中级联释放此分发器。
        }
    }
    DisposableEffect(dispatcher) {
        onDispose {
            try {
                dispatcher.dispose()
            } catch (_: IllegalStateException) {
                // 父级级联释放后，子级的清理仍需安全完成。
            }
        }
    }
    return remember(dispatcher) {
        object : NavigationEventDispatcherOwner {
            override val navigationEventDispatcher: NavigationEventDispatcher = dispatcher
        }
    }
}
