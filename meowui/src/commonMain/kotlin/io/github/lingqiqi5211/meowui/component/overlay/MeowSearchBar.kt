package io.github.lingqiqi5211.meowui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.currentCompositionLocalContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import io.github.lingqiqi5211.meowui.platform.MeowPlatformBackHandler
import io.github.lingqiqi5211.meowui.spi.InternalMeowUiApi
import io.github.lingqiqi5211.meowui.spi.LocalMeowOverlayHost
import io.github.lingqiqi5211.meowui.spi.LocalMeowThemeSuite
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * 搜索展开面与内联折叠态搜索框之间的几何桥接，供主题套件区分内联飞入与按钮触发两种动画。
 */
@Stable
@InternalMeowUiApi
class MeowSearchOverlayGeometry(
    val inline: Boolean,
    val collapsedStartTop: () -> Dp,
    val collapsedLeftRelPx: () -> Float,
    val collapsedWidthPx: () -> Int,
)

@InternalMeowUiApi
val LocalMeowSearchOverlayGeometry = compositionLocalOf<MeowSearchOverlayGeometry?> { null }

/**
 * [MeowSearchOverlay] 提供给结果列表的内边距。
 *
 * 在 Miuix Glass 下结果区全高铺开以便内容滑过搜索胶囊与渐进模糊带下方，由该内边距留出顶部栏位；
 * 在 Material 3 Expressive 与经典 Miuix 下结果区本身位于搜索栏下方，返回 `PaddingValues(0.dp)`。
 */
@InternalMeowUiApi
val LocalMeowSearchOverlayContentPadding = compositionLocalOf { PaddingValues(0.dp) }

@Composable
fun MeowSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search",
    cancelText: String = "Cancel",
    clearContentDescription: String = "Clear",
    onSearch: (String) -> Unit = {},
    autoFocus: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    MeowSearchBarImpl(
        query = query,
        onQueryChange = onQueryChange,
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        inline = true,
        modifier = modifier,
        placeholder = placeholder,
        cancelText = cancelText,
        clearContentDescription = clearContentDescription,
        onSearch = onSearch,
        autoFocus = autoFocus,
        content = content,
    )
}

/**
 * 由顶栏搜索按钮等外部入口触发的全屏搜索面，不渲染折叠态内联搜索框。
 *
 * 在 Miuix Glass 下对齐上游 `GlassSearchOverlay` 的淡入轻落与滚动玻璃过渡，结果区全高铺开，
 * 通过 [content] 传入的 [PaddingValues] 为顶部搜索栏与渐进模糊带留白，使列表项可从玻璃胶囊下方滚过；
 * 在 Material 3 Expressive 与经典 Miuix 下直接于顶部展开。
 */
@Composable
fun MeowSearchOverlay(
    query: String,
    onQueryChange: (String) -> Unit,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    placeholder: String = "Search",
    cancelText: String = "Cancel",
    clearContentDescription: String = "Clear",
    onSearch: (String) -> Unit = {},
    autoFocus: Boolean = true,
    content: @Composable ColumnScope.(PaddingValues) -> Unit,
) {
    MeowSearchBarImpl(
        query = query,
        onQueryChange = onQueryChange,
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        inline = false,
        modifier = Modifier,
        placeholder = placeholder,
        cancelText = cancelText,
        clearContentDescription = clearContentDescription,
        onSearch = onSearch,
        autoFocus = autoFocus,
        content = { content(LocalMeowSearchOverlayContentPadding.current) },
    )
}

@Composable
private fun MeowSearchBarImpl(
    query: String,
    onQueryChange: (String) -> Unit,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    inline: Boolean,
    modifier: Modifier,
    placeholder: String,
    cancelText: String,
    clearContentDescription: String,
    onSearch: (String) -> Unit,
    autoFocus: Boolean,
    content: @Composable ColumnScope.() -> Unit,
) {
    val density = LocalDensity.current
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val isExpanded by rememberUpdatedState(expanded)
    val overlayHost = LocalMeowOverlayHost.current
    val suite = LocalMeowThemeSuite.current
    val glassSearch = suite.overlay.usesGlassSearchTransition()

    var collapsedTop by remember { mutableStateOf(0.dp) }
    var collapsedLeftRelPx by remember { mutableFloatStateOf(0f) }
    var collapsedWidthPx by remember { mutableIntStateOf(0) }
    var hostTopSnapshot by remember { mutableStateOf(0.dp) }
    var collapsedCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var overlayMounted by remember { mutableStateOf(expanded) }
    if (expanded && !overlayMounted) {
        overlayMounted = true
    }

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val overlayTopInset = (statusBarTop - hostTopSnapshot).coerceAtLeast(0.dp)
    val collapsedStartTop = (collapsedTop - hostTopSnapshot).coerceAtLeast(0.dp)
    val currentCollapsedStartTop by rememberUpdatedState(collapsedStartTop)

    val captureCollapsedBounds: (LayoutCoordinates) -> Unit = { coordinates ->
        val pos = coordinates.positionInWindow()
        val hostPos = overlayHost?.positionInWindow
        hostTopSnapshot = with(density) { (hostPos?.y ?: 0f).toDp() }
        collapsedTop = with(density) { pos.y.toDp() }
        collapsedLeftRelPx = (pos.x - (hostPos?.x ?: 0f)).coerceAtLeast(0f)
        collapsedWidthPx = coordinates.size.width
    }
    LaunchedEffect(expanded) {
        if (expanded) {
            hostTopSnapshot = with(density) { (overlayHost?.positionInWindow?.y ?: 0f).toDp() }
        }
    }

    val nonGlassTransition = updateTransition(targetState = if (glassSearch) false else expanded, label = "MeowSearchBar")
    val barTop =
        nonGlassTransition.animateDp(
            transitionSpec = { tween(LiftMillis, easing = LinearOutSlowInEasing) },
            label = "MeowSearchBarLift",
        ) { isOpen ->
            if (isOpen || !inline) {
                overlayTopInset + OverlayBarTopGap
            } else {
                collapsedStartTop
            }
        }
    val surfaceAlpha =
        nonGlassTransition.animateFloat(
            transitionSpec = { tween(SurfaceFadeMillis, easing = FastOutSlowInEasing) },
            label = "MeowSearchBarSurface",
        ) { if (it) 1f else 0f }

    val glassTransition = updateTransition(targetState = if (glassSearch) expanded else false, label = "MeowGlassSearch")
    val glassProgress =
        glassTransition.animateFloat(
            transitionSpec = { tween(MeowGlassSearchMillis, easing = MeowGlassSearchEasing) },
            label = "MeowGlassSearchGeometry",
        ) { if (it) 1f else 0f }
    val glassCancelAlpha =
        glassTransition.animateFloat(
            transitionSpec = {
                tween(
                    durationMillis = GlassCancelFadeMillis,
                    delayMillis = if (targetState) GlassCancelDelayMillis else 0,
                    easing = LinearEasing,
                )
            },
            label = "MeowGlassSearchCancel",
        ) { if (it) 1f else 0f }

    LaunchedEffect(
        expanded,
        glassSearch,
        glassTransition.currentState,
        glassTransition.isRunning,
        nonGlassTransition.currentState,
        nonGlassTransition.isRunning,
    ) {
        if (!expanded) {
            val done =
                if (glassSearch) {
                    !glassTransition.currentState && !glassTransition.isRunning
                } else {
                    !nonGlassTransition.currentState && !nonGlassTransition.isRunning
                }
            if (done) {
                overlayMounted = false
            }
        }
    }

    val collapse: () -> Unit = {
        onQueryChange("")
        onExpandedChange(false)
        focusManager.clearFocus()
        keyboardController?.hide()
    }
    val submit: () -> Unit = {
        onSearch(query)
        focusManager.clearFocus()
        keyboardController?.hide()
    }

    DisposableEffect(Unit) {
        onDispose { if (isExpanded) keyboardController?.hide() }
    }

    val mounted = expanded || overlayMounted
    if (inline) {
        Box(
            modifier =
                modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { coordinates ->
                        collapsedCoordinates = coordinates
                        if (!mounted) {
                            captureCollapsedBounds(coordinates)
                        }
                    }.graphicsLayer { alpha = if (mounted) 0f else 1f },
        ) {
            suite.overlay.SearchBarCollapsed(placeholder = placeholder)
            Box(
                modifier =
                    Modifier
                        .matchParentSize()
                        .clickable(enabled = !mounted, interactionSource = null, indication = null) {
                            collapsedCoordinates?.takeIf { it.isAttached }?.let(captureCollapsedBounds)
                            onExpandedChange(true)
                        },
            )
        }
    }

    val geometry =
        remember(inline) {
            MeowSearchOverlayGeometry(
                inline = inline,
                collapsedStartTop = { currentCollapsedStartTop },
                collapsedLeftRelPx = { collapsedLeftRelPx },
                collapsedWidthPx = { collapsedWidthPx },
            )
        }

    val localContext = currentCompositionLocalContext
    val overlayContent: @Composable () -> Unit = {
        MeowPlatformBackHandler(enabled = expanded, onBack = collapse)
        val activeOverlay = LocalMeowThemeSuite.current.overlay
        val ownsFocus = !activeOverlay.searchOverlayManagesOwnFocus()
        LaunchedEffect(expanded) {
            if (expanded) {
                if (autoFocus && ownsFocus) {
                    focusRequester.requestFocus()
                    keyboardController?.show()
                }
            } else {
                focusManager.clearFocus()
                keyboardController?.hide()
            }
        }
        activeOverlay.SearchBarExpandedOverlay(
            query = query,
            onQueryChange = onQueryChange,
            placeholder = placeholder,
            cancelText = cancelText,
            clearContentDescription = clearContentDescription,
            expanded = expanded,
            focusRequester = focusRequester,
            onSubmit = submit,
            onCancel = collapse,
            topInset = overlayTopInset,
            barTop = { barTop.value },
            surfaceAlpha = { surfaceAlpha.value },
            glassProgress = { glassProgress.value },
            glassCancelAlpha = { glassCancelAlpha.value },
            content = content,
        )
    }
    val overlay: @Composable () -> Unit = {
        CompositionLocalProvider(localContext) {
            CompositionLocalProvider(LocalMeowSearchOverlayGeometry provides geometry) {
                overlayContent()
            }
        }
    }

    val latestOverlay by rememberUpdatedState(overlay)
    val slot: @Composable () -> Unit = remember { { latestOverlay() } }
    val glassTopBarExpanded = glassSearch && expanded
    if (overlayHost != null) {
        if (mounted) {
            if (overlayHost.content !== slot) {
                overlayHost.content = slot
            }
            if (overlayHost.glassSearchExpanded != glassTopBarExpanded) {
                overlayHost.glassSearchExpanded = glassTopBarExpanded
            }
        } else if (overlayHost.content === slot) {
            overlayHost.content = null
            if (overlayHost.glassSearchExpanded) {
                overlayHost.glassSearchExpanded = false
            }
        }
    }
    DisposableEffect(overlayHost) {
        onDispose {
            if (overlayHost?.content === slot) {
                overlayHost.content = null
                overlayHost.glassSearchExpanded = false
            }
        }
    }
}

@Composable
@InternalMeowUiApi
fun MeowSearchOverlayFrame(
    surfaceColor: Color,
    surfaceAlpha: () -> Float,
    barTop: () -> Dp,
    expanded: Boolean,
    content: @Composable ColumnScope.() -> Unit,
    bar: @Composable () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .drawBehind { drawRect(surfaceColor.copy(alpha = surfaceAlpha())) }
                .pointerInput(Unit) {},
    ) {
        Box(
            modifier =
                Modifier.layout { measurable, constraints ->
                    val top = barTop().roundToPx().coerceIn(0, constraints.maxHeight)
                    val placeable = measurable.measure(constraints.offset(vertical = -top))
                    layout(placeable.width, placeable.height + top) { placeable.placeRelative(0, top) }
                },
        ) {
            bar()
        }
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(tween(ResultsFadeMillis)),
            exit = fadeOut(tween(ResultsFadeMillis)),
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = MeowSearchOverlayHorizontalPadding, vertical = 8.dp),
                content = content,
            )
        }
    }
}

@Composable
@InternalMeowUiApi
fun MeowSearchClearAction(
    visible: Boolean,
    content: @Composable () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + scaleIn(),
        exit = fadeOut() + scaleOut(),
    ) {
        content()
    }
}

@InternalMeowUiApi
const val MeowGlassSearchMillis = 400

@InternalMeowUiApi
val MeowSearchOverlayHorizontalPadding = 12.dp

@InternalMeowUiApi
val MeowGlassSearchEasing: Easing =
    run {
        val omega = 2.0 * PI / 0.75f
        val stiffness = (omega * omega).toFloat()
        val damping = (0.98f * 2.0 * omega).toFloat()
        val decay = -damping / 2f
        val frequency = sqrt(-(damping.toDouble() * damping - stiffness.toDouble() * 4)).toFloat() / 2f
        val sineCoefficient = decay / frequency
        Easing { fraction ->
            (
                1.0 +
                    exp((decay * fraction).toDouble()) *
                    (
                        -cos((frequency * fraction).toDouble()) +
                            sineCoefficient * sin((frequency * fraction).toDouble())
                    )
            ).toFloat()
        }
    }

private const val LiftMillis = 300
private const val SurfaceFadeMillis = 200
private const val ResultsFadeMillis = 200
private const val GlassCancelFadeMillis = 150
private const val GlassCancelDelayMillis = 100
private val OverlayBarTopGap = 5.dp
