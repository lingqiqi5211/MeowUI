package io.github.lingqiqi5211.meowui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.theme.MeowStyleContent
import androidx.compose.material3.LoadingIndicator as MaterialLoadingIndicator
import androidx.compose.material3.pulltorefresh.PullToRefreshBox as MaterialPullToRefreshBox
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator as MiuixCircularProgressIndicator
import top.yukonga.miuix.kmp.basic.PullToRefresh as MiuixPullToRefresh

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MeowPullToRefresh(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    /**
     * Miuix 指示器下方的四条状态文案:下拉/到位/刷新中/完成。
     *
     * 默认为空(不显示文字)。miuix 的内置文案是英文,库里也没有本地化设施,
     * 需要文字的调用侧自己传本地化好的四条。Material 分支的指示器无文字,忽略。
     */
    refreshTexts: List<String> = emptyList(),
    /**
     * 所在 MeowScaffold 给内容区的内边距,用于把刷新指示器压到顶栏下方。
     *
     * 默认自动取当前 scaffold 的值。若调用侧已经自己把这份内边距应用到了内容上
     * （内容并不伸到顶栏底下），必须传 `PaddingValues(0.dp)`,否则顶栏高度会被
     * 叠加两次,指示器出现的位置明显偏低。
     */
    scaffoldPadding: PaddingValues = LocalMeowScaffoldContentPadding.current,
    content: @Composable () -> Unit,
) {
    // 刷新指示器从顶栏下方出现，而不是盖在顶栏上。
    val indicatorTopPadding =
        scaffoldPadding.calculateTopPadding() + contentPadding.calculateTopPadding()

    MeowStyleContent(
        materialExpressive = {
            val state = rememberPullToRefreshState()
            // 下拉到位响一下，与 miuix PullToRefresh 到达阈值时的反馈一致。
            // 刷新中指示器会自己动画到阈值，那不是手势，不响。
            val haptics = rememberMeowHaptics()
            val refreshing by rememberUpdatedState(isRefreshing)
            LaunchedEffect(state) {
                snapshotFlow { state.distanceFraction >= 1f }.collect { reached ->
                    if (reached && !refreshing) haptics.thresholdReached()
                }
            }
            MaterialPullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = onRefresh,
                modifier = modifier,
                state = state,
                // Expressive 形变加载指示器，替换默认的圆形箭头指示器。
                indicator = {
                    PullToRefreshDefaults.LoadingIndicator(
                        state = state,
                        isRefreshing = isRefreshing,
                        modifier =
                            Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = indicatorTopPadding),
                    )
                },
            ) {
                // 连接挂在内侧（比刷新逻辑更靠近列表）：顶栏折叠着时下拉，
                // 增量先喂给顶栏展开，展开完毕剩余才进入下拉刷新。
                Box(
                    modifier =
                        Modifier
                            .padding(contentPadding)
                            .meowScaffoldScroll(),
                ) {
                    content()
                }
            }
        },
        miuix = {
            // miuix 只用 contentPadding.top 偏移指示器，内容垫边由外层 Box 负责。
            MiuixPullToRefresh(
                isRefreshing = isRefreshing,
                onRefresh = onRefresh,
                modifier = modifier,
                contentPadding = PaddingValues(top = indicatorTopPadding),
                refreshTexts = refreshTexts,
                topAppBarScrollBehavior = LocalMeowScrollContext.current.miuixTopBar,
                content = {
                    // 同 Material 分支：下拉先展开折叠着的顶栏，再进入刷新。
                    Box(
                        modifier =
                            Modifier
                                .padding(contentPadding)
                                .meowScaffoldScroll(),
                    ) {
                        content()
                    }
                },
            )
        },
    )
}

/**
 * 忙碌指示器。内容还没读出来时摆在正中，比一行「读取中」更说明它在动。
 *
 * Material 一侧用 Expressive 的形变指示器，与下拉刷新那个是同一套动效；Miuix 一侧用它自己的圆环。
 * 两端尺寸对齐，换风格时这块不会跳大小。
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MeowLoadingIndicator(modifier: Modifier = Modifier) {
    MeowStyleContent(
        materialExpressive = {
            MaterialLoadingIndicator(modifier = modifier.size(LoadingIndicatorSize))
        },
        miuix = {
            MiuixCircularProgressIndicator(modifier = modifier, size = LoadingIndicatorSize)
        },
    )
}

private val LoadingIndicatorSize = 40.dp
