package io.github.lingqiqi5211.meowui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.unit.IntOffset
import io.github.lingqiqi5211.meowui.spi.LocalMeowBackdropHandle
import io.github.lingqiqi5211.meowui.spi.LocalMeowBottomBarInset
import io.github.lingqiqi5211.meowui.spi.LocalMeowConfig
import io.github.lingqiqi5211.meowui.spi.LocalMeowDeferRailStartInset
import io.github.lingqiqi5211.meowui.spi.LocalMeowOverlayHost
import io.github.lingqiqi5211.meowui.spi.LocalMeowOverlayRailHost
import io.github.lingqiqi5211.meowui.spi.LocalMeowScaffoldContentPadding
import io.github.lingqiqi5211.meowui.spi.LocalMeowScaffoldEffect
import io.github.lingqiqi5211.meowui.spi.LocalMeowScrollContext
import io.github.lingqiqi5211.meowui.spi.LocalMeowThemeSuite
import io.github.lingqiqi5211.meowui.spi.MeowBackdropHandle
import io.github.lingqiqi5211.meowui.spi.MeowBlurExtension
import io.github.lingqiqi5211.meowui.spi.MeowBottomBarInset
import io.github.lingqiqi5211.meowui.spi.MeowOverlayHostState
import io.github.lingqiqi5211.meowui.spi.MeowOverlayRailHostState
import io.github.lingqiqi5211.meowui.theme.MeowBlur
import io.github.lingqiqi5211.meowui.theme.MeowTheme

@Stable
data class MeowScaffoldEffect(
    val contentModifier: Modifier = Modifier,
    val topBarModifier: Modifier = Modifier,
    val topBarContainerColor: Color? = null,
    val bottomBarModifier: Modifier = Modifier,
    val bottomBarContainerColor: Color? = null,
    val floatingBottomBarModifier: Modifier = bottomBarModifier,
    val floatingBottomBarContainerColor: Color? = bottomBarContainerColor,
)

/**
 * 把页面自己的滚动容器接到 [MeowScaffold] 顶栏的折叠行为上。
 *
 * `MeowPreferenceScreen`、`MeowPullToRefresh` 等库内容器自动接入；调用侧自建的滚动容器
 * （`LazyColumn` / `verticalScroll`）在其祖先上挂本 modifier 即可联动折叠顶栏。
 */
@Composable
fun Modifier.meowScaffoldScroll(): Modifier {
    val connection = LocalMeowScrollContext.current.nestedScrollConnection ?: return this
    return this.nestedScroll(connection)
}

@Composable
fun MeowScaffold(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String = "",
    onBackClick: (() -> Unit)? = null,
    navigationModifier: Modifier = Modifier,
    navigationIcon: (@Composable () -> Unit)? = null,
    actionItems: List<MeowTopBarAction> = emptyList(),
    bottomBar: @Composable () -> Unit = {},
    navigationRail: (@Composable () -> Unit)? = null,
    floatingActionButton: @Composable () -> Unit = {},
    snackbarState: MeowSnackbarState? = null,
    effect: MeowScaffoldEffect = MeowScaffoldEffect(),
    backContentDescription: String = "Back",
    content: @Composable (PaddingValues) -> Unit,
) {
    val blurExt = if (MeowBlur.isBlurActive()) LocalMeowConfig.current.blur else null
    val pageColor = MeowTheme.colors.page
    val backdrop = blurExt?.rememberBackdrop(pageColor)
    val overlayHost = remember { MeowOverlayHostState() }
    val bottomBarInset = remember { MeowBottomBarInset() }
    val suite = LocalMeowThemeSuite.current
    val ancestorOverlayRailHost = LocalMeowOverlayRailHost.current
    val useLocalOverlayRail =
        navigationRail != null &&
            ancestorOverlayRailHost == null &&
            suite.navigation.usesOverlayNavigationRail()
    val overlayRailHost =
        ancestorOverlayRailHost
            ?: if (useLocalOverlayRail) remember { MeowOverlayRailHostState() } else null

    CompositionLocalProvider(
        LocalMeowScaffoldEffect provides effect,
        LocalMeowBackdropHandle provides backdrop,
        LocalMeowOverlayHost provides overlayHost,
        LocalMeowOverlayRailHost provides overlayRailHost,
        LocalMeowBottomBarInset provides bottomBarInset,
    ) {
        Box(
            modifier =
                modifier
                    .fillMaxSize()
                    .background(pageColor)
                    .onGloballyPositioned {
                        overlayHost.positionInWindow = it.positionInWindow()
                        overlayHost.widthPx = it.size.width
                    },
        ) {
            val scaffoldBody: @Composable () -> Unit = {
                suite.layout.Scaffold(
                    title = title,
                    subtitle = subtitle,
                    onBackClick = onBackClick,
                    navigationModifier = navigationModifier,
                    navigationIcon = navigationIcon,
                    actionItems = actionItems,
                    bottomBar = bottomBar,
                    floatingActionButton = {
                        Box(
                            modifier =
                                Modifier.offset {
                                    IntOffset(x = 0, y = bottomBarInset.contentShift.roundToPx())
                                },
                        ) {
                            floatingActionButton()
                        }
                    },
                    snackbarHost = {
                        snackbarState?.let { MeowSnackbarHost(it) }
                    },
                    effect = effect,
                    backContentDescription = backContentDescription,
                    backdrop = backdrop,
                    glassSearchExpanded = overlayHost.glassSearchExpanded,
                    overlayNavigationRail = if (useLocalOverlayRail) navigationRail else null,
                ) { paddingValues ->
                    MeowScaffoldContent(
                        paddingValues = paddingValues,
                        backdrop = backdrop,
                        blurExt = blurExt,
                        effect = effect,
                        overlayRailHost = overlayRailHost,
                        content = content,
                    )
                }
            }
            if (navigationRail != null && !useLocalOverlayRail) {
                suite.navigation.PersistentRailHost(
                    rail = navigationRail,
                    modifier = Modifier.fillMaxSize(),
                    content = scaffoldBody,
                )
            } else {
                scaffoldBody()
            }
            overlayHost.content?.invoke()
        }
    }
}

@Composable
private fun MeowScaffoldContent(
    paddingValues: PaddingValues,
    backdrop: MeowBackdropHandle?,
    blurExt: MeowBlurExtension?,
    effect: MeowScaffoldEffect,
    overlayRailHost: MeowOverlayRailHostState?,
    content: @Composable (PaddingValues) -> Unit,
) {
    val pageColor = MeowTheme.colors.page
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .then(
                    if (backdrop != null && blurExt != null) {
                        blurExt.captureBackdrop(Modifier, backdrop)
                    } else {
                        Modifier
                    },
                ).background(pageColor)
                .then(effect.contentModifier),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .then(
                        if (overlayRailHost != null && !LocalMeowDeferRailStartInset.current) {
                            Modifier.windowInsetsPadding(overlayRailHost.startInsets)
                        } else {
                            Modifier
                        },
                    ),
        ) {
            CompositionLocalProvider(
                LocalMeowScaffoldContentPadding provides paddingValues,
                LocalMeowBackdropHandle provides null,
            ) {
                content(paddingValues)
            }
        }
    }
}
