package io.github.lingqiqi5211.meowui.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.TargetedFlingBehavior
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerSnapDistance
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import io.github.lingqiqi5211.meowui.spi.InternalMeowUiApi
import io.github.lingqiqi5211.meowui.spi.LocalMeowDeferRailStartInset
import io.github.lingqiqi5211.meowui.spi.LocalMeowOptionalThemeSuite
import io.github.lingqiqi5211.meowui.spi.LocalMeowOverlayRailHost
import io.github.lingqiqi5211.meowui.spi.LocalMeowScaffoldScrollPageKey
import io.github.lingqiqi5211.meowui.spi.MeowPagerGestureConfig
import io.github.lingqiqi5211.meowui.theme.LocalMeowNavigationTransition
import io.github.lingqiqi5211.meowui.theme.MeowNavigationTransition
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.sqrt

/** 当前分页是否处于可见视口内；离屏保活页为 `false`，用于暂停无限动画避免无意义的整屏模糊重绘。 */
@InternalMeowUiApi
val LocalMeowPageVisible = compositionLocalOf { true }

@Composable
fun MeowNavigationPager(
    selection: MeowNavigationSelection,
    modifier: Modifier = Modifier,
    keepPagesAlive: Boolean = true,
    content: @Composable (Int) -> Unit,
) {
    val state = selection.pagerState
    val stateHolder = rememberSaveableStateHolder()
    val flingBehavior = MeowNavigationPagerDefaults.flingBehavior(state)
    val gestureConfig =
        LocalMeowOptionalThemeSuite.current?.navigation?.navigationPagerGestureConfig(
            modifier = Modifier,
            pagerState = state,
            flingBehavior = flingBehavior,
        ) ?: MeowPagerGestureConfig(modifier = Modifier)
    val defaultNestedScroll = PagerDefaults.pageNestedScrollConnection(state, Orientation.Horizontal)
    HorizontalPager(
        state = state,
        modifier =
            modifier
                .fillMaxSize()
                .graphicsLayer { alpha = selection.jumpAlpha.value }
                .then(gestureConfig.modifier),
        userScrollEnabled = gestureConfig.userScrollEnabled,
        pageNestedScrollConnection = gestureConfig.pageNestedScrollConnection ?: defaultNestedScroll,
        beyondViewportPageCount = if (keepPagesAlive) 1 else 0,
        flingBehavior = flingBehavior,
    ) { page ->
        // 离屏保活页在侧栏变形或窗口缩放期间冻结上次约束，避免多页同时重排与子组合。
        val hidden =
            remember(state, page) {
                derivedStateOf {
                    abs(page - state.currentPage - state.currentPageOffsetFraction) >= 1f
                }
            }
        val visible by remember(hidden) { derivedStateOf { !hidden.value } }
        val hideFromSemantics by remember(hidden, state) {
            derivedStateOf { hidden.value && !state.isScrollInProgress }
        }
        val frozenConstraints = remember(hidden) { Modifier.keepConstraintsWhile { hidden.value } }
        val deferRailStartInset = LocalMeowDeferRailStartInset.current
        val parentRailHost = LocalMeowOverlayRailHost.current
        val pageRailHost =
            parentRailHost?.let { host ->
                remember(host, hidden) { host.whenHidden { hidden.value } }
            }
        val parentVisible = LocalMeowPageVisible.current
        CompositionLocalProvider(
            LocalMeowPageVisible provides (parentVisible && visible),
            LocalMeowOverlayRailHost provides pageRailHost,
            LocalMeowDeferRailStartInset provides false,
            // 分页键只供外壳自身的顶栏使用，页面内嵌套的 MeowScaffold 不随切页保存或重置滚动偏移。
            LocalMeowScaffoldScrollPageKey provides null,
        ) {
            // 离屏页冻结侧栏边距与旧约束、裁边并移出无障碍树（静止态），避免横滑首帧重建无障碍节点或重排相邻页。
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .clipToBounds()
                        .then(frozenConstraints)
                        .then(
                            if (deferRailStartInset && pageRailHost != null) {
                                Modifier.windowInsetsPadding(pageRailHost.startInsets)
                            } else {
                                Modifier
                            },
                        ).then(if (hideFromSemantics) Modifier.clearAndSetSemantics {} else Modifier),
            ) {
                stateHolder.SaveableStateProvider(page) { content(page) }
            }
        }
    }
}

/** [frozen] 为真时复用上次可见时的测量约束，防止离屏页跟随悬浮侧栏逐帧重排。 */
private fun Modifier.keepConstraintsWhile(frozen: () -> Boolean): Modifier {
    var last: Constraints? = null
    return layout { measurable, constraints ->
        val held = last
        val used = if (held != null && frozen()) held else constraints.also { last = it }
        val placeable = measurable.measure(used)
        layout(
            constraints.constrainWidth(placeable.width),
            constraints.constrainHeight(placeable.height),
        ) {
            placeable.place(0, 0)
        }
    }
}

object MeowNavigationPagerDefaults {
    const val SnapThreshold = 0.5f

    /** 与上游 Miuix `PagerNavigationSpringSpec` 对齐的切页与横滑落位弹簧（像素阈值为 0.5px，避免长尾拖慢收尾）。 */
    internal val NavigationSpringSpec: SpringSpec<Float> =
        spring(
            stiffness = 322.2f,
            dampingRatio = 32.31f / (2f * sqrt(322.2f)),
            visibilityThreshold = 0.5f,
        )

    @Composable
    fun flingBehavior(state: PagerState): TargetedFlingBehavior =
        PagerDefaults.flingBehavior(
            state = state,
            pagerSnapDistance = SnapDistance,
            snapAnimationSpec = NavigationSpringSpec,
            snapPositionalThreshold = SnapThreshold,
        )

    private val SnapDistance = PagerSnapDistance.atMost(1)
}

@Stable
class MeowNavigationSelection internal constructor(
    @property:InternalMeowUiApi val pagerState: PagerState,
    private val scope: CoroutineScope,
    initialTransition: MeowNavigationTransition = MeowNavigationTransition.Slide,
) {
    var index: Int by mutableIntStateOf(pagerState.currentPage)
        internal set

    @InternalMeowUiApi
    val jumpAlpha = Animatable(1f)

    @InternalMeowUiApi
    var selecting by mutableStateOf(false)
        private set

    internal var defaultTransition: MeowNavigationTransition by mutableStateOf(initialTransition)
    internal var overrideTransition: MeowNavigationTransition? by mutableStateOf(null)

    /** 当前生效的导航切页过渡方式；支持在调用侧固定或跟随 `MeowAppearance.navigationTransition`。 */
    val transition: MeowNavigationTransition
        get() = overrideTransition ?: defaultTransition

    private var selectionJob: Job? = null
    private var selectionVersion = 0

    fun select(target: Int) {
        if (target !in 0 until pagerState.pageCount) return
        if (
            target == index &&
            !selecting &&
            pagerState.currentPage == target &&
            pagerState.currentPageOffsetFraction == 0f
        ) {
            return
        }
        val version = ++selectionVersion
        val previousJob = selectionJob
        previousJob?.cancel()
        selecting = true
        index = target
        val activeTransition = transition
        selectionJob =
            scope.launch {
                try {
                    previousJob?.join()
                    jumpAlpha.snapTo(1f)
                    when (activeTransition) {
                        MeowNavigationTransition.Instant -> {
                            pagerState.scrollToPage(target)
                        }

                        MeowNavigationTransition.Fade -> {
                            if (target != pagerState.currentPage || pagerState.currentPageOffsetFraction != 0f) {
                                jumpAlpha.animateTo(0f, tween(JumpFadeOutMillis, easing = EaseInOut))
                                pagerState.scrollToPage(target)
                                jumpAlpha.animateTo(1f, tween(JumpFadeInMillis, easing = EaseInOut))
                            }
                        }

                        MeowNavigationTransition.Slide -> {
                            pagerState.animateScrollToPage(
                                page = target,
                                animationSpec = MeowNavigationPagerDefaults.NavigationSpringSpec,
                            )
                            // visibilityThreshold = 0.5px 会在落位末尾留下 ≤1px 残差，对齐上游在结束后收齐到整页 0 偏移。
                            if (pagerState.currentPage != target || pagerState.currentPageOffsetFraction != 0f) {
                                pagerState.scrollToPage(target)
                            }
                        }
                    }
                } finally {
                    if (version == selectionVersion) {
                        withContext(NonCancellable) { jumpAlpha.snapTo(1f) }
                        selecting = false
                        if (pagerState.currentPage != index) {
                            index = pagerState.currentPage
                        }
                    }
                }
            }
    }
}

@Composable
fun rememberMeowNavigationSelection(
    state: PagerState,
    onSettled: (Int) -> Unit = {},
    transition: MeowNavigationTransition? = null,
): MeowNavigationSelection {
    val scope = rememberCoroutineScope()
    val resolvedTransition = transition ?: LocalMeowNavigationTransition.current
    val selection =
        remember(state, scope) {
            MeowNavigationSelection(state, scope, initialTransition = resolvedTransition)
        }
    SideEffect {
        selection.defaultTransition = resolvedTransition
    }
    val currentOnSettled by rememberUpdatedState(onSettled)
    // 横滑过半切页时立即同步高亮索引与顶栏标题，不等回弹尾帧结束。
    LaunchedEffect(state, selection) {
        snapshotFlow { selection.selecting to state.currentPage }
            .collect { (selecting, page) ->
                if (!selecting && selection.index != page) {
                    selection.index = page
                }
            }
    }
    LaunchedEffect(state, selection) {
        var settled = state.currentPage
        snapshotFlow { (selection.selecting || state.isScrollInProgress) to state.currentPage }
            .collect { (scrolling, page) ->
                if (scrolling) return@collect
                selection.index = page
                if (page != settled) {
                    settled = page
                    currentOnSettled(page)
                }
            }
    }
    return selection
}

private const val JumpFadeOutMillis = 90
private const val JumpFadeInMillis = 120
