package io.github.lingqiqi5211.meowui.theme.material

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventDispatcherOwner
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.NavigationEventTransitionState
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import kotlinx.coroutines.launch

/**
 * 零 `miuix-nav` 依赖的 Material 页面栈转场与预测式返回宿主：
 * - 350ms `CubicBezierEasing(0.2f, 0f, 0f, 1f)` Activity 式推入/弹出；
 * - 新页全宽滑入，被盖住页向起始侧视差 1/4 宽并压暗至 `0.75f` alpha，支持 RTL；
 * - 每页绘制不透明 [pageColor] 底色并通过 `rememberSaveableStateHolder` 保存页面状态；
 * - 开启 [predictiveBackEnabled] 时跟手拖拽返回进度，松手提交顺势收敛或取消弹回；关闭时冻结拖拽画面并按定时曲线出栈。
 */
@Composable
internal fun <T : Any> MaterialNavHostDisplay(
    backStack: List<T>,
    modifier: Modifier,
    onBack: (() -> Unit)?,
    predictiveBackEnabled: Boolean,
    pageColor: Color,
    instantTransition: Boolean = false,
    content: @Composable (T) -> Unit,
) {
    require(backStack.isNotEmpty()) { "backStack must not be empty" }
    val seenPages = HashSet<T>(backStack.size)
    val seenSaveableKeys = HashMap<String, T>(backStack.size)
    for (entry in backStack) {
        require(seenPages.add(entry)) {
            "Duplicate entry in MeowNavHost backStack: $entry. Every entry on backStack must be unique."
        }
        val saveableKey = materialNavSaveableKey(entry)
        val previous = seenSaveableKeys.put(saveableKey, entry)
        require(previous == null) {
            "Distinct backStack entries collapse to the same saveable-state key \"$saveableKey\": $previous and $entry."
        }
    }

    val saveableStateHolder = rememberSaveableStateHolder()
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val currentContent by rememberUpdatedState(content)
    val currentPageColor by rememberUpdatedState(pageColor)
    val currentOnBack by rememberUpdatedState(onBack)
    val currentPredictiveEnabled by rememberUpdatedState(predictiveBackEnabled)
    val currentInstantTransition by rememberUpdatedState(instantTransition)

    val animatedTop = remember { Animatable(backStack.lastIndex.toFloat()) }
    val previousStackRef = remember { NavValueRef(backStack) }
    val lastGestureProgressRef = remember { NavFloatRef(0f) }
    val pendingCommitTopRef = remember { NavFloatRef(Float.NaN) }
    var retainedLeaving by remember { mutableStateOf<List<LeavingNavEntry<T>>>(emptyList()) }

    val previousStack = previousStackRef.value
    val previousTop = previousStack.lastOrNull()
    val survivingLeaving =
        if (instantTransition) {
            emptyList()
        } else {
            retainedLeaving.filter { leaving ->
                leaving.page !in seenPages && leaving.index >= backStack.size
            }
        }
    val effectiveLeaving =
        if (!instantTransition &&
            previousTop != null &&
            previousTop !in seenPages &&
            previousStack.size > backStack.size &&
            survivingLeaving.none { it.page == previousTop }
        ) {
            survivingLeaving +
                LeavingNavEntry(
                    page = previousTop,
                    saveableKey = materialNavSaveableKey(previousTop),
                    index = backStack.size,
                )
        } else {
            survivingLeaving
        }

    SideEffect {
        val currentTop = backStack.last()
        if (previousTop != null && previousTop != currentTop) {
            focusManager.clearFocus()
        }
        val leavingKeys = effectiveLeaving.asSequence().map { it.saveableKey }.toSet()
        for (oldEntry in previousStack) {
            if (oldEntry !in seenPages) {
                val oldKey = materialNavSaveableKey(oldEntry)
                if (oldKey !in leavingKeys) {
                    saveableStateHolder.removeState(oldKey)
                }
            }
        }
        for (oldLeaving in retainedLeaving) {
            if (oldLeaving.saveableKey !in leavingKeys && oldLeaving.page !in seenPages) {
                saveableStateHolder.removeState(oldLeaving.saveableKey)
            }
        }
        previousStackRef.value = backStack
        if (retainedLeaving != effectiveLeaving) {
            retainedLeaving = effectiveLeaving
        }
    }

    val navEventState =
        rememberNavigationEventState(
            currentInfo = NavigationEventInfo.None,
        )
    val canHandleBack = onBack != null && backStack.size > 1
    val canHandleBackState by rememberUpdatedState(canHandleBack)
    val topIndexState by rememberUpdatedState(backStack.lastIndex)

    NavigationBackHandler(
        state = navEventState,
        isBackEnabled = canHandleBack,
        onBackCancelled = {
            val progress = lastGestureProgressRef.value
            lastGestureProgressRef.value = 0f
            if (currentPredictiveEnabled && progress > 0f) {
                val top = topIndexState.toFloat()
                scope.launch {
                    animatedTop.snapTo((top - progress).coerceAtLeast(0f))
                    animatedTop.animateTo(
                        targetValue = top,
                        animationSpec = PredictiveSettleSpring,
                    )
                }
            }
        },
        onBackCompleted = {
            val progress = lastGestureProgressRef.value
            lastGestureProgressRef.value = 0f
            if (currentPredictiveEnabled && progress > 0f) {
                pendingCommitTopRef.value = (topIndexState.toFloat() - progress).coerceAtLeast(0f)
            }
            currentOnBack?.invoke()
        },
    )

    LaunchedEffect(navEventState, backStack.lastIndex, predictiveBackEnabled, canHandleBack) {
        if (!predictiveBackEnabled || !canHandleBack) {
            lastGestureProgressRef.value = 0f
            return@LaunchedEffect
        }
        val top = backStack.lastIndex.toFloat()
        snapshotFlow { navEventState.transitionState }.collect { ts ->
            if (ts is NavigationEventTransitionState.InProgress &&
                ts.direction == NavigationEventTransitionState.TRANSITIONING_BACK
            ) {
                val progress = ts.latestEvent.progress.coerceIn(0f, MaxPredictiveFingerProgress)
                lastGestureProgressRef.value = progress
                animatedTop.snapTo((top - progress).coerceAtLeast(0f))
            }
        }
    }

    val targetTop = backStack.lastIndex.toFloat()
    LaunchedEffect(targetTop, instantTransition) {
        val pendingCommitStart = pendingCommitTopRef.value
        pendingCommitTopRef.value = Float.NaN
        if (instantTransition) {
            animatedTop.snapTo(targetTop)
            retainedLeaving = emptyList()
            return@LaunchedEffect
        }
        val fromPredictiveCommit = !pendingCommitStart.isNaN()
        if (fromPredictiveCommit && pendingCommitStart < animatedTop.value && pendingCommitStart >= targetTop) {
            animatedTop.snapTo(pendingCommitStart)
        } else if (animatedTop.value > targetTop + 1f) {
            animatedTop.snapTo(targetTop + 1f)
        }
        if (animatedTop.value != targetTop) {
            val spec =
                if (fromPredictiveCommit) {
                    PredictiveSettleSpring
                } else {
                    tween(durationMillis = MaterialNavDurationMillis, easing = NavEasing)
                }
            animatedTop.animateTo(targetValue = targetTop, animationSpec = spec)
        }
    }

    val readVisualTop: () -> Float =
        remember(navEventState, animatedTop) {
            {
                if (currentInstantTransition) {
                    topIndexState.toFloat()
                } else {
                    val ts = navEventState.transitionState
                    if (currentPredictiveEnabled &&
                        canHandleBackState &&
                        ts is NavigationEventTransitionState.InProgress &&
                        ts.direction == NavigationEventTransitionState.TRANSITIONING_BACK
                    ) {
                        val progress = ts.latestEvent.progress.coerceIn(0f, MaxPredictiveFingerProgress)
                        lastGestureProgressRef.value = progress
                        (topIndexState.toFloat() - progress).coerceAtLeast(0f)
                    } else {
                        animatedTop.value
                    }
                }
            }
        }

    val finishedLeaving by remember(animatedTop, backStack) {
        derivedStateOf {
            val top = readVisualTop()
            retainedLeaving.filter { leaving -> top - leaving.index <= -1f }
        }
    }
    if (finishedLeaving.isNotEmpty()) {
        SideEffect {
            val doneKeys = finishedLeaving.asSequence().map { it.saveableKey }.toSet()
            for (done in finishedLeaving) {
                if (done.page !in seenPages) {
                    saveableStateHolder.removeState(done.saveableKey)
                }
            }
            retainedLeaving = retainedLeaving.filterNot { it.saveableKey in doneKeys }
        }
    }

    val visibleEntries by remember(backStack, effectiveLeaving) {
        derivedStateOf {
            val top = readVisualTop()
            buildList {
                backStack.forEachIndexed { index, page ->
                    val depth = top - index
                    if (index >= backStack.lastIndex - 1 || (depth > -1f && depth <= 1f)) {
                        add(
                            RenderNavEntry(
                                page = page,
                                saveableKey = materialNavSaveableKey(page),
                                index = index,
                                isTop = index == backStack.lastIndex,
                            ),
                        )
                    }
                }
                effectiveLeaving.forEach { leaving ->
                    if (top - leaving.index > -1f) {
                        add(
                            RenderNavEntry(
                                page = leaving.page,
                                saveableKey = leaving.saveableKey,
                                index = leaving.index,
                                isTop = false,
                            ),
                        )
                    }
                }
                sortBy { it.index }
            }
        }
    }

    val layoutDirection = LocalLayoutDirection.current
    val parentDispatcher = LocalNavigationEventDispatcherOwner.current?.navigationEventDispatcher

    Box(modifier = modifier.clipToBounds()) {
        visibleEntries.forEach { entry ->
            key(entry.saveableKey) {
                val entryOwner =
                    if (parentDispatcher != null) {
                        rememberEntryDispatcherOwner(
                            parent = parentDispatcher,
                            enabled = entry.isTop,
                        )
                    } else {
                        null
                    }
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                val width = size.width
                                val depth = readVisualTop() - entry.index
                                val rtl = layoutDirection == LayoutDirection.Rtl
                                if (depth <= 0f) {
                                    translationX = (if (rtl) -1f else 1f) * (-depth).coerceIn(0f, 1f) * width
                                    alpha = 1f
                                } else if (depth >= 1f) {
                                    // 完全被顶页覆盖且无返回手势时隐去底层，避免多余重绘与离屏模糊采样。
                                    translationX = 0f
                                    alpha = 0f
                                } else {
                                    val covered = depth.coerceIn(0f, 1f)
                                    translationX =
                                        (if (rtl) 1f else -1f) * covered * width * CoveredParallaxFraction
                                    alpha = 1f - (1f - CoveredAlpha) * covered
                                }
                            }.drawBehind { drawRect(currentPageColor) }
                            .then(
                                if (entry.isTop) {
                                    OpaqueTouchModifier
                                } else {
                                    BlockTouchModifier
                                },
                            ),
                ) {
                    saveableStateHolder.SaveableStateProvider(entry.saveableKey) {
                        @Suppress("UNCHECKED_CAST")
                        val typedPage = entry.page as T
                        if (entryOwner != null) {
                            CompositionLocalProvider(
                                LocalNavigationEventDispatcherOwner provides entryOwner,
                            ) {
                                currentContent(typedPage)
                            }
                        } else {
                            currentContent(typedPage)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun rememberEntryDispatcherOwner(
    parent: NavigationEventDispatcher,
    enabled: Boolean,
): NavigationEventDispatcherOwner {
    val dispatcher =
        remember(parent) {
            NavigationEventDispatcher(parent).also { it.isEnabled = enabled }
        }
    SideEffect {
        try {
            dispatcher.isEnabled = enabled
        } catch (_: IllegalStateException) {
            // 父级在同一轮退出中可能已级联释放该子分发器。
        }
    }
    DisposableEffect(dispatcher) {
        onDispose {
            try {
                dispatcher.dispose()
            } catch (_: IllegalStateException) {
                // 父级级联释放后忽略重复释放异常。
            }
        }
    }
    return remember(dispatcher) {
        object : NavigationEventDispatcherOwner {
            override val navigationEventDispatcher: NavigationEventDispatcher = dispatcher
        }
    }
}

private fun materialNavSaveableKey(page: Any): String =
    "${page::class.qualifiedName ?: page::class.simpleName ?: "Entry"}:$page"

@Immutable
private data class LeavingNavEntry<T : Any>(
    val page: T,
    val saveableKey: String,
    val index: Int,
)

@Immutable
private data class RenderNavEntry<T : Any>(
    val page: T,
    val saveableKey: String,
    val index: Int,
    val isTop: Boolean,
)

private class NavValueRef<V>(
    var value: V,
)

private class NavFloatRef(
    var value: Float,
)

private val BlockTouchModifier =
    Modifier.pointerInput("meow_material_nav_block_input") {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                event.changes.forEach { it.consume() }
            }
        }
    }

private val OpaqueTouchModifier =
    Modifier.pointerInput("meow_material_nav_opaque_input") {
        awaitPointerEventScope {
            while (true) {
                awaitPointerEvent()
            }
        }
    }

private val NavEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
private val PredictiveSettleSpring =
    spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow,
    )
private const val CoveredAlpha = 0.75f
private const val CoveredParallaxFraction = 0.25f
private const val MaterialNavDurationMillis = 350
private const val MaxPredictiveFingerProgress = 0.98f
