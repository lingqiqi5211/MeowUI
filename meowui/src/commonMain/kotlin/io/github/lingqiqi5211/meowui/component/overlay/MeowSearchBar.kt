package io.github.lingqiqi5211.meowui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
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
    val density = LocalDensity.current
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val isExpanded by rememberUpdatedState(expanded)
    val overlayHost = LocalMeowOverlayHost.current
    val hostPosition = overlayHost?.positionInWindow
    val hostLeftPx = hostPosition?.x ?: 0f
    val hostTop = with(density) { (hostPosition?.y ?: 0f).toDp() }
    val suite = LocalMeowThemeSuite.current
    val glassSearch = suite.overlay.usesGlassSearchTransition()
    val isGlassSearch by rememberUpdatedState(glassSearch)

    var collapsedTop by remember { mutableStateOf(0.dp) }
    var collapsedLeftPx by remember { mutableFloatStateOf(0f) }
    var collapsedWidthPx by remember { mutableIntStateOf(0) }
    var overlayMounted by remember { mutableStateOf(expanded) }
    if (expanded && !overlayMounted) {
        overlayMounted = true
    }

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val overlayTopInset = (statusBarTop - hostTop).coerceAtLeast(0.dp)
    val collapsedStartTop = (collapsedTop - hostTop).coerceAtLeast(0.dp)
    val barTop =
        animateDpAsState(
            targetValue =
                if (expanded) {
                    overlayTopInset + OverlayBarTopGap
                } else {
                    collapsedStartTop
                },
            animationSpec = tween(LiftMillis, easing = LinearOutSlowInEasing),
            label = "MeowSearchBarLift",
            finishedListener = { if (!isExpanded && !isGlassSearch) overlayMounted = false },
        )
    val surfaceAlpha =
        animateFloatAsState(
            targetValue = if (expanded) 1f else 0f,
            animationSpec = tween(SurfaceFadeMillis, easing = FastOutSlowInEasing),
            label = "MeowSearchBarSurface",
        )
    val glassTransition = updateTransition(targetState = expanded, label = "MeowGlassSearch")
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
    val glassCover =
        glassTransition.animateFloat(
            transitionSpec = {
                tween(
                    durationMillis = if (targetState) GlassCoverEnterMillis else GlassCoverExitMillis,
                    easing = FastOutSlowInEasing,
                )
            },
            label = "MeowGlassSearchPage",
        ) { if (it) 1f else 0f }
    val glassResultsAlpha =
        glassTransition.animateFloat(
            transitionSpec = {
                if (targetState) {
                    tween(
                        durationMillis = GlassResultsEnterMillis,
                        delayMillis = GlassResultsEnterDelayMillis,
                        easing = FastOutSlowInEasing,
                    )
                } else {
                    tween(
                        durationMillis = GlassResultsExitMillis,
                        easing = LinearEasing,
                    )
                }
            },
            label = "MeowGlassSearchResults",
        ) { if (it) 1f else 0f }
    LaunchedEffect(expanded, glassSearch, glassTransition.currentState, glassTransition.isRunning) {
        if (!expanded && glassSearch && !glassTransition.currentState && !glassTransition.isRunning) {
            overlayMounted = false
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
    val hideCollapsed = mounted
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .onGloballyPositioned { coordinates ->
                    if (!mounted || collapsedWidthPx == 0) {
                        val pos = coordinates.positionInWindow()
                        collapsedTop = with(density) { pos.y.toDp() }
                        collapsedLeftPx = pos.x
                        collapsedWidthPx = coordinates.size.width
                    }
                }.graphicsLayer { alpha = if (hideCollapsed) 0f else 1f },
    ) {
        suite.overlay.SearchBarCollapsed(placeholder = placeholder)
        Box(
            modifier =
                Modifier
                    .matchParentSize()
                    .clickable(enabled = !mounted, interactionSource = null, indication = null) {
                        onExpandedChange(true)
                    },
        )
    }

    val collapsedStartTopState = rememberUpdatedState(collapsedStartTop)
    val overlayTopInsetState = rememberUpdatedState(overlayTopInset)
    val collapsedLeftRelState = rememberUpdatedState((collapsedLeftPx - hostLeftPx).coerceAtLeast(0f))
    val collapsedWidthState = rememberUpdatedState(collapsedWidthPx)
    val geometry =
        remember {
            MeowSearchOverlayGeometry(
                glassBarTop = {
                    lerp(
                        collapsedStartTopState.value,
                        overlayTopInsetState.value + GlassExpandedTopGap,
                        glassProgress.value.coerceIn(0f, 1f),
                    )
                },
                collapsedLeftRelPx = { collapsedLeftRelState.value },
                collapsedWidthPx = { collapsedWidthState.value },
                resultsAlpha = { glassResultsAlpha.value },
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
        CompositionLocalProvider(LocalMeowSearchOverlayGeometry provides geometry) {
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
                glassCoverAlpha = { glassCover.value },
                content = content,
            )
        }
    }
    val overlay: @Composable () -> Unit = {
        CompositionLocalProvider(localContext) { overlayContent() }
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

@Stable
@InternalMeowUiApi
class MeowSearchOverlayGeometry(
    val glassBarTop: () -> Dp = { 0.dp },
    val collapsedLeftRelPx: () -> Float = { 0f },
    val collapsedWidthPx: () -> Int = { 0 },
    val resultsAlpha: () -> Float = { 1f },
)

@InternalMeowUiApi
val LocalMeowSearchOverlayGeometry = compositionLocalOf { MeowSearchOverlayGeometry() }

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
private const val GlassCoverEnterMillis = 200
private const val GlassCoverExitMillis = 160
private const val GlassResultsEnterMillis = 220
private const val GlassResultsEnterDelayMillis = 80
private const val GlassResultsExitMillis = 120
private val OverlayBarTopGap = 5.dp
private val GlassExpandedTopGap = 4.dp
