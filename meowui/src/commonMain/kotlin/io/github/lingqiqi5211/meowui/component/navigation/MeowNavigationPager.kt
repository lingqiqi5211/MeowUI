package io.github.lingqiqi5211.meowui.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.TargetedFlingBehavior
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerSnapDistance
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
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
import androidx.compose.ui.graphics.graphicsLayer
import io.github.lingqiqi5211.meowui.spi.InternalMeowUiApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs

@Composable
fun MeowNavigationPager(
    selection: MeowNavigationSelection,
    modifier: Modifier = Modifier,
    keepPagesAlive: Boolean = true,
    content: @Composable (Int) -> Unit,
) {
    val state = selection.pagerState
    val stateHolder = rememberSaveableStateHolder()
    HorizontalPager(
        state = state,
        modifier =
            modifier
                .fillMaxSize()
                .graphicsLayer { alpha = selection.jumpAlpha.value },
        beyondViewportPageCount = if (keepPagesAlive) (state.pageCount - 1).coerceAtLeast(0) else 0,
        flingBehavior = MeowNavigationPagerDefaults.flingBehavior(state),
    ) { page ->
        stateHolder.SaveableStateProvider(page) { content(page) }
    }
}

object MeowNavigationPagerDefaults {
    const val SnapThreshold = 0.65f

    @Composable
    fun flingBehavior(state: PagerState): TargetedFlingBehavior =
        PagerDefaults.flingBehavior(
            state = state,
            pagerSnapDistance = SnapDistance,
            snapAnimationSpec = SnapSpec,
            snapPositionalThreshold = SnapThreshold,
        )

    private val SnapDistance = PagerSnapDistance.atMost(1)

    private val SnapSpec =
        spring<Float>(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow,
        )
}

@Stable
class MeowNavigationSelection internal constructor(
    @property:InternalMeowUiApi val pagerState: PagerState,
    private val scope: CoroutineScope,
) {
    var index: Int by mutableIntStateOf(pagerState.currentPage)
        internal set

    @InternalMeowUiApi
    val jumpAlpha = Animatable(1f)

    @InternalMeowUiApi
    var selecting by mutableStateOf(false)
        private set
    private var selectionJob: Job? = null
    private var selectionVersion = 0

    fun select(target: Int) {
        if (target !in 0 until pagerState.pageCount) return
        val version = ++selectionVersion
        val previousJob = selectionJob
        previousJob?.cancel()
        selecting = true
        index = target
        selectionJob =
            scope.launch {
                try {
                    previousJob?.join()
                    jumpAlpha.snapTo(1f)
                    if (abs(target - pagerState.currentPage) <= 1) {
                        pagerState.animateScrollToPage(target, animationSpec = tween(SlideMillis, easing = EaseInOut))
                    } else {
                        jumpAlpha.animateTo(0f, tween(JumpFadeOutMillis, easing = EaseInOut))
                        pagerState.scrollToPage(target)
                        jumpAlpha.animateTo(1f, tween(JumpFadeInMillis, easing = EaseInOut))
                    }
                } finally {
                    if (version == selectionVersion) {
                        withContext(NonCancellable) { jumpAlpha.snapTo(1f) }
                        selecting = false
                    }
                }
            }
    }
}

@Composable
fun rememberMeowNavigationSelection(
    state: PagerState,
    onSettled: (Int) -> Unit = {},
): MeowNavigationSelection {
    val scope = rememberCoroutineScope()
    val selection = remember(state, scope) { MeowNavigationSelection(state, scope) }
    val currentOnSettled by rememberUpdatedState(onSettled)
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

private const val SlideMillis = 280
private const val JumpFadeOutMillis = 90
private const val JumpFadeInMillis = 120
