package io.github.lingqiqi5211.meowui.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.currentCompositionLocalContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import io.github.lingqiqi5211.meowui.core.MeowUiStyle
import io.github.lingqiqi5211.meowui.platform.MeowPlatformBackHandler
import io.github.lingqiqi5211.meowui.theme.LocalMeowMiuixGlassEnabled
import io.github.lingqiqi5211.meowui.theme.MeowStyleContent
import io.github.lingqiqi5211.meowui.theme.MeowTheme
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassShadows
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt
import androidx.compose.material3.Icon as MaterialIcon
import androidx.compose.material3.IconButton as MaterialIconButton
import androidx.compose.material3.IconButtonDefaults as MaterialIconButtonDefaults
import androidx.compose.material3.Surface as MaterialSurface
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.IconButton as MiuixIconButton
import top.yukonga.miuix.kmp.basic.InputField
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.icon.symbol.Close1
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.icon.symbol.SearchBoxClear
import top.yukonga.miuix.kmp.symbol.toImageVector

/**
 * 搜索框：折叠时是页面里的一条药丸形输入条，展开后整屏被搜索面接管。
 *
 * 动画照 常见设置页 的两套实现做同一个动作：输入条从它在页面里的位置飞到状态栏下方，
 * 底面淡入盖住页面，[content]（搜索结果）随后铺满整屏。常见设置页 的 Material 端用 M3
 * 的 contained search bar、Miuix 端手写 SearchPager，动作是同一个；这里两端合用一份
 * 骨架，外观各自原生——Material 前导图标换成返回按钮，Miuix 用上游 `InputField` 并在右侧滑入 [cancelText]。
 * Miuix Glass 例外：照上游 `GlassSearchOverlay`，页面淡出、顶栏缩小模糊，输入条从顶部落下，
 * 右侧缩放滑入圆形关闭按钮（[cancelText] 作为它的 contentDescription）。
 *
 * 展开态交给外层 [MeowScaffold] 的浮层插槽（因此本组件必须用在 MeowScaffold 内）：
 * 就地铺满整屏会被父级约束挡住、或把滚动容器按最大约束撑爆；开一个 Popup 则多一个窗口，
 * 它的 inset 与页面不同一套，顶底两条系统栏区要么漏出页面、要么多出一块空白。
 * 浮层起始位置取自折叠输入条在窗口中的实测坐标，所以两者重合，看上去是同一条输入条飞上去。
 *
 * 交互约定（两端相同）：
 * - 折叠时整条输入条可点，点按回调 `onExpandedChange(true)`，展开后自动抢焦点弹键盘
 *   （[autoFocus] 置 false 则不抢，用于搜索面已被别的页面盖住的场合）；
 * - 返回按钮 / 取消 / 系统返回键都等于「取消」——清空查询词并回调 `onExpandedChange(false)`；
 * - 查询词非空时行内出现清空按钮（缩放淡入），只清词不收起，焦点保留；
 * - [content] 自带容器：组件只管边距与系统栏/键盘让位，卡片形态由调用侧决定；
 * - 键盘上的搜索键回调 [onSearch] 后**只收键盘、不收起**——结果就在下方，收起反而看不到
 *   结果。需要提交后收起的场景由调用侧在 [onSearch] 里自己置 `expanded = false`。
 *
 * 展开状态与查询词都由调用侧持有，组件只负责回调。
 */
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
    /**
     * 展开的一刻要不要抢焦点弹键盘。只在展开那一瞬读取，翻回 true 不补抢。
     *
     * 调用侧把整页压在搜索面上时置 false：重建后浮层照样挂载，抢焦点就把键盘弹到了别人的页上。
     */
    autoFocus: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val density = LocalDensity.current
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val isExpanded by rememberUpdatedState(expanded)
    val overlayHost = LocalMeowOverlayHost.current
    val hostTop = with(density) { (overlayHost?.positionInWindow?.y ?: 0f).toDp() }
    // Miuix Glass 照上游 GlassSearchOverlay：页面淡出、输入条从顶部落下，不再从页面位置飞上去。
    val glassSearch = MeowTheme.style == MeowUiStyle.Miuix && LocalMeowMiuixGlassEnabled.current
    val isGlassSearch by rememberUpdatedState(glassSearch)

    // 折叠输入条在窗口中的位置：浮层里的输入条以它为动画起点，两者重合才不会有跳变。
    var collapsedTop by remember { mutableStateOf(0.dp) }
    // 收起动画播完之前浮层必须留着，否则输入条会瞬间消失而不是飞回原位。
    var overlayMounted by remember { mutableStateOf(expanded) }
    LaunchedEffect(expanded) { if (expanded) overlayMounted = true }

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val overlayTopInset = (statusBarTop - hostTop).coerceAtLeast(0.dp)
    val barTop =
        animateDpAsState(
            targetValue =
                if (expanded) {
                    overlayTopInset + OverlayBarTopGap
                } else {
                    (collapsedTop - hostTop).coerceAtLeast(0.dp)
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
    // 以下三条只给 Glass：几何进度、取消按钮材质、页面淡出，时长与曲线取自上游。
    val glassProgress =
        animateFloatAsState(
            targetValue = if (expanded) 1f else 0f,
            animationSpec = tween(GlassSearchMillis, easing = MeowGlassSearchEasing),
            label = "MeowGlassSearchGeometry",
            finishedListener = { if (!isExpanded && isGlassSearch) overlayMounted = false },
        )
    val glassCancelAlpha =
        animateFloatAsState(
            targetValue = if (expanded) 1f else 0f,
            animationSpec =
                tween(
                    durationMillis = GlassCancelFadeMillis,
                    delayMillis = if (expanded) GlassCancelDelayMillis else 0,
                    easing = LinearEasing,
                ),
            label = "MeowGlassSearchCancel",
        )
    // 上游把整页 alpha 降到 0；这里在页面上方盖一层同色底面，叠加结果与页面淡出一致，
    // 而且不必把搜索框的状态反向写进页面的绘制层。
    val glassCover =
        animateFloatAsState(
            targetValue = if (expanded) 1f else 0f,
            animationSpec =
                tween(
                    durationMillis = GlassPageFadeMillis,
                    easing = if (expanded) GlassPageFadeOutEasing else GlassPageFadeInEasing,
                ),
            label = "MeowGlassSearchPage",
        )

    val collapse: () -> Unit = {
        // 取消 = 放弃这次搜索,所以连查询词一起清掉,下次展开是干净的空框。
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

    // 展开着被整页弹栈时键盘会留在新页面上,这里兜底。
    DisposableEffect(Unit) {
        onDispose { if (isExpanded) keyboardController?.hide() }
    }

    // 折叠态的占位输入条：只负责显示和接点击，输入交给浮层里的那一条。
    // 浮层挂载期间隐藏（保留占位）：收起动画里浮层那条在飞回来，
    // 占位条同时画着的话屏幕上就是两条搜索框叠在一起。Glass 的输入条不飞，占位条随页面一起淡出。
    val hideCollapsed = overlayMounted && !glassSearch
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .onGloballyPositioned { coordinates ->
                    collapsedTop = with(density) { coordinates.positionInWindow().y.toDp() }
                }.graphicsLayer { alpha = if (hideCollapsed) 0f else 1f },
    ) {
        MeowStyleContent(
            materialExpressive = { MaterialCollapsedBar(placeholder = placeholder) },
            miuix = { MiuixCollapsedBar(placeholder = placeholder) },
        )
        Box(
            modifier =
                Modifier
                    .matchParentSize()
                    .clickable(enabled = !overlayMounted, interactionSource = null, indication = null) {
                        onExpandedChange(true)
                    },
        )
    }

    val localContext = currentCompositionLocalContext
    val overlayContent: @Composable () -> Unit = {
        MeowPlatformBackHandler(enabled = expanded, onBack = collapse)
        // 焦点在浮层自己的组合里要：输入框属于宿主的子树，搜索框那边发起的
        // requestFocus 会快一拍，报 FocusRequester is not initialized 并静默失败（键盘不弹）。
        // 经典 Miuix 的上游 InputField 自己抢焦点，不挂这个 requester。
        val ownsFocus = MeowTheme.style != MeowUiStyle.Miuix || glassSearch
        LaunchedEffect(expanded) {
            if (expanded && autoFocus && ownsFocus) focusRequester.requestFocus()
        }
        MeowStyleContent(
            materialExpressive = {
                val colorScheme = MaterialTheme.colorScheme
                SearchOverlay(
                    // 底面用与 MeowScaffold 页面同一个 role，结果卡片才能沿用库里已有的
                    // 页面/卡片对比（surfaceContainer 上放 surfaceBright）；刷 surface 的话卡片与底面同色。
                    surfaceColor = colorScheme.surfaceContainer,
                    surfaceAlpha = { surfaceAlpha.value },
                    barTop = { barTop.value },
                    expanded = expanded,
                    content = content,
                ) {
                    MaterialSurface(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = OverlayBarHorizontalPadding),
                        shape = CircleShape,
                        color = colorScheme.surfaceContainerHigh,
                        contentColor = colorScheme.onSurface,
                    ) {
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = MaterialBarHeight)
                                    .padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            // 前导槽位淡入淡出地换人（放大镜 ↔ 返回按钮）,而不是位移或直接替换：
                            // 位移会带着输入框里的文字一起抖,直接替换又缺了展开的仪式感。
                            AnimatedContent(
                                targetState = expanded,
                                transitionSpec = {
                                    fadeIn(tween(LeadingFadeMillis)) togetherWith
                                        fadeOut(tween(LeadingFadeMillis))
                                },
                                label = "MeowSearchBarLeading",
                            ) { showBack ->
                                if (showBack) {
                                    MaterialIconButton(
                                        onClick = collapse,
                                        colors =
                                            MaterialIconButtonDefaults.iconButtonColors(
                                                containerColor = colorScheme.surfaceContainerHighest,
                                                contentColor = colorScheme.onSurfaceVariant,
                                            ),
                                    ) {
                                        MaterialIcon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                            contentDescription = cancelText,
                                        )
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier.size(MaterialSlotSize),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        MaterialIcon(
                                            imageVector = Icons.Rounded.Search,
                                            contentDescription = null,
                                            tint = colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                            MeowSearchTextField(
                                query = query,
                                onQueryChange = onQueryChange,
                                placeholder = placeholder,
                                textStyle =
                                    MaterialTheme.typography.bodyLarge
                                        .copy(color = colorScheme.onSurface),
                                placeholderColor = colorScheme.onSurfaceVariant,
                                cursorColor = colorScheme.primary,
                                focusRequester = focusRequester,
                                onSubmit = submit,
                                modifier =
                                    Modifier
                                        .weight(1f)
                                        .padding(horizontal = 8.dp),
                            )
                            ClearAction(visible = query.isNotEmpty()) {
                                MaterialIconButton(onClick = { onQueryChange("") }) {
                                    MaterialIcon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = clearContentDescription,
                                    )
                                }
                            }
                        }
                    }
                }
            },
            miuix = {
                val colorScheme = MiuixTheme.colorScheme
                if (glassSearch) {
                    MiuixGlassSearchOverlay(
                        query = query,
                        onQueryChange = onQueryChange,
                        placeholder = placeholder,
                        cancelText = cancelText,
                        clearContentDescription = clearContentDescription,
                        focusRequester = focusRequester,
                        onSubmit = submit,
                        onCancel = collapse,
                        expanded = expanded,
                        topInset = overlayTopInset,
                        progress = { glassProgress.value },
                        cancelAlpha = { glassCancelAlpha.value },
                        coverAlpha = { glassCover.value },
                        content = content,
                    )
                } else {
                    SearchOverlay(
                        surfaceColor = colorScheme.surface,
                        surfaceAlpha = { surfaceAlpha.value },
                        barTop = { barTop.value },
                        expanded = expanded,
                        content = content,
                    ) {
                        // 上游 InputField 在 expanded 为 true 时自己抢焦点（含 API 26-27 的焦点绕行）。
                        // autoFocus 只在展开那一瞬读取：之后点输入框获得焦点时 InputField 回调 true，再跟上。
                        var fieldExpanded by remember { mutableStateOf(false) }
                        LaunchedEffect(expanded) { fieldExpanded = expanded && autoFocus }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            InputField(
                                query = query,
                                onQueryChange = onQueryChange,
                                onSearch = { submit() },
                                expanded = fieldExpanded,
                                onExpandedChange = { if (it) fieldExpanded = true },
                                label = placeholder,
                                leadingIcon = { MiuixSearchLeadingIcon() },
                                trailingIcon = {
                                    ClearAction(visible = query.isNotEmpty()) {
                                        MiuixIcon(
                                            imageVector = MiuixSearchCleanupVector,
                                            contentDescription = clearContentDescription,
                                            tint = colorScheme.onSurface,
                                            modifier =
                                                Modifier
                                                    .size(MiuixSlotSize)
                                                    .padding(start = 8.dp, end = 16.dp)
                                                    .clickable(
                                                        interactionSource = null,
                                                        indication = null,
                                                    ) { onQueryChange("") },
                                        )
                                    }
                                },
                                modifier =
                                    Modifier
                                        .weight(1f)
                                        .padding(horizontal = OverlayBarHorizontalPadding),
                            )
                            // 取消文字从右侧滑出来并把输入条挤窄，与上游示例 SearchPager 相同；
                            // Material 那端不做这个，它的返回箭头已经在输入条内部承担了同一职责。
                            AnimatedVisibility(
                                visible = expanded,
                                enter = expandHorizontally() + slideInHorizontally { it },
                                exit = shrinkHorizontally() + slideOutHorizontally { it },
                            ) {
                                MiuixText(
                                    text = cancelText,
                                    color = colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    modifier =
                                        Modifier
                                            .padding(start = 4.dp, end = 16.dp)
                                            .clickable(
                                                interactionSource = null,
                                                enabled = expanded,
                                                indication = null,
                                                onClick = collapse,
                                            ),
                                )
                            }
                        }
                    }
                }
            },
        )
    }
    val overlay: @Composable () -> Unit = {
        CompositionLocalProvider(localContext) { overlayContent() }
    }

    // 插槽是整个 scaffold 一份，而搜索框可能同时组合着好几个（页面常驻的 pager 里
    // 每个页面一个）。常见设置页 每个屏幕自带浮层不存在争抢；这里把同一语义搬进插槽：
    // 发布物身份稳定（内容经 rememberUpdatedState 透传，不靠反复重写来刷新），
    // 只有挂载中的实例写插槽，清空只能清自己的——否则任何一个折叠着的搜索框
    // 重组一次，就会把别人正展开的搜索面打掉（表现为搜索面反复消失又出现）。
    //
    // overlayMounted 在组合体里读：SideEffect 里的读取不订阅快照状态，
    // 只在那里读的话它置 true 也不会触发重组，插槽永远发不出去（展开没反应）。
    val latestOverlay by rememberUpdatedState(overlay)
    val slot: @Composable () -> Unit = remember { { latestOverlay() } }
    val mounted = overlayMounted
    val glassTopBarExpanded = glassSearch && expanded
    SideEffect {
        val host = overlayHost ?: return@SideEffect
        if (mounted) {
            host.content = slot
            host.glassSearchExpanded = glassTopBarExpanded
        } else if (host.content === slot) {
            host.content = null
            host.glassSearchExpanded = false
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

/**
 * 展开浮层的骨架：底面淡入、输入条从 [barTop] 处起飞、结果在落位后铺满剩余整屏。
 *
 * 结果晚于输入条出现（[expanded] 决定），飞行途中屏幕上只有一条正在上移的输入条，
 * 和 常见设置页 一样；结果一开始就画出来的话，飞行过程会变成一堆内容跟着抖。
 */
@Composable
private fun SearchOverlay(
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
                // 整层参与命中测试：没落在交互子节点上的触摸（尤其收起动画期间
                // 取消按钮正在退场那几帧）在这里被吞掉，不会穿透到下面的顶栏按钮。
                .pointerInput(Unit) {},
    ) {
        Box(
            modifier =
                Modifier.layout { measurable, constraints ->
                    val top = barTop().roundToPx().coerceIn(0, constraints.maxHeight)
                    val placeable = measurable.measure(constraints.offset(vertical = -top))
                    layout(placeable.width, placeable.height + top) { placeable.placeRelative(0, top) }
                },
        ) { bar() }
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(tween(ResultsFadeMillis)),
            exit = fadeOut(tween(ResultsFadeMillis)),
        ) {
            // 底面铺满整屏（含系统栏），所以结果自己让开导航栏和键盘。
            //
            // 结果容器交给调用侧：给整份结果套一层大卡片在这里不成立——列表项本身
            // 就是一块一块的卡片（MeowPreferenceSection / MeowCard），再包一层就是卡中卡。
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = OverlayBarHorizontalPadding, vertical = 8.dp),
                content = content,
            )
        }
    }
}

/**
 * Miuix Glass 搜索面，动作取自上游示例 `GlassSearchOverlay`：
 * - 下方页面在 150ms 内淡出（这里用同色底面盖住，见 [coverAlpha]），顶栏由 [MeowScaffold] 缩小并模糊；
 * - 整个搜索面随 [progress] 淡入，输入条从状态栏位置落到其下方，不从页面里的折叠条飞上去；
 * - 输入条右端让出 54dp，44dp 圆形关闭按钮从右侧滑入、由 0 缩放到 1，材质在 100ms 后淡入并去模糊；
 * - 结果与输入条同在一层，随同一个进度淡入淡出，没有单独的延迟。
 */
@Composable
private fun MiuixGlassSearchOverlay(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    cancelText: String,
    clearContentDescription: String,
    focusRequester: FocusRequester,
    onSubmit: () -> Unit,
    onCancel: () -> Unit,
    expanded: Boolean,
    topInset: Dp,
    progress: () -> Float,
    cancelAlpha: () -> Float,
    coverAlpha: () -> Float,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colorScheme = MiuixTheme.colorScheme
    val keyboardController = LocalSoftwareKeyboardController.current
    val direction = LocalLayoutDirection.current
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .drawBehind { drawRect(colorScheme.surface.copy(alpha = coverAlpha().coerceIn(0f, 1f))) }
                // 整层吞掉触摸：收起动画期间不会穿透到下面的顶栏；点空白处只收键盘。
                .pointerInput(Unit) { detectTapGestures { keyboardController?.hide() } },
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = progress().coerceIn(0f, 1f) }
                    .padding(top = topInset)
                    .imePadding(),
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = OverlayBarHorizontalPadding, vertical = GlassBarVerticalPadding)
                        .graphicsLayer { translationY = -topInset.toPx() * (1f - progress()) },
            ) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            // 输入条随进度让出关闭按钮的位置，而不是被按钮的出场挤窄。
                            .layout { measurable, constraints ->
                                val endSpace = (GlassCancelSpace.toPx() * progress()).toInt()
                                val width = (constraints.maxWidth - endSpace).coerceAtLeast(0)
                                val placeable =
                                    measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
                                layout(constraints.maxWidth, placeable.height) { placeable.placeRelative(0, 0) }
                            }.height(MiuixGlassBarHeight)
                            .background(colorScheme.surfaceContainerHigh, CircleShape)
                            .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MiuixIcon(
                        imageVector = MiuixSearchVector,
                        contentDescription = null,
                        tint = colorScheme.onSurfaceContainerHigh,
                        modifier = Modifier.size(MiuixGlassIconSize),
                    )
                    MeowSearchTextField(
                        query = query,
                        onQueryChange = onQueryChange,
                        placeholder = placeholder,
                        textStyle = MiuixTheme.textStyles.body1.copy(color = colorScheme.onSurface),
                        placeholderColor = colorScheme.onSurfaceContainerHigh,
                        cursorColor = colorScheme.primary,
                        focusRequester = focusRequester,
                        onSubmit = onSubmit,
                        modifier = Modifier.weight(1f),
                    )
                    // 上游的清空按钮随查询词直接出现，不做缩放动画。
                    if (query.isNotEmpty()) {
                        MiuixIconButton(
                            onClick = {
                                onQueryChange("")
                                focusRequester.requestFocus()
                            },
                            modifier = Modifier.size(24.dp),
                            minWidth = 24.dp,
                            minHeight = 24.dp,
                        ) {
                            MiuixIcon(
                                imageVector = MiuixSearchCleanupVector,
                                contentDescription = clearContentDescription,
                                tint = colorScheme.onSurfaceContainerHigh,
                                modifier = Modifier.size(GlassClearIconSize),
                            )
                        }
                    }
                }
                Box(
                    modifier =
                        Modifier
                            .align(Alignment.CenterEnd)
                            .graphicsLayer {
                                val fraction = progress()
                                val sign = if (direction == LayoutDirection.Ltr) 1f else -1f
                                translationX = GlassCancelSlide.toPx() * (1f - fraction) * sign
                                scaleX = fraction
                                scaleY = fraction
                                val materialAlpha = cancelAlpha().coerceIn(0f, 1f)
                                alpha = materialAlpha
                                val blur = GlassSearchBlurRadius * (1f - materialAlpha)
                                renderEffect = if (blur > 0.5f) BlurEffect(blur, blur, TileMode.Decal) else null
                            },
                ) {
                    MiuixIconButton(
                        onClick = onCancel,
                        enabled = expanded,
                        modifier = Modifier.size(MiuixGlassBarHeight),
                        minWidth = MiuixGlassBarHeight,
                        minHeight = MiuixGlassBarHeight,
                        cornerRadius = MiuixGlassBarHeight / 2,
                        backgroundColor = colorScheme.surfaceContainerHigh,
                    ) {
                        MiuixIcon(
                            imageVector = MiuixGlassCloseVector,
                            contentDescription = cancelText,
                            tint = colorScheme.onSurface,
                            modifier = Modifier.size(MiuixGlassIconSize),
                        )
                    }
                }
            }
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                        .padding(horizontal = OverlayBarHorizontalPadding, vertical = 8.dp),
                content = content,
            )
        }
    }
}

/**
 * Miuix Glass 搜索展开时顶栏的过渡，取自上游示例 `glassSearchBarTransition`：
 * 400ms 缩到 0.9，进入 150ms / 退出 120ms 线性模糊到 50px。
 *
 * 录制层四周留出阴影与最大模糊半径的余量，否则缩放和模糊时边缘的阴影会被裁掉。
 */
@Composable
internal fun Modifier.meowGlassSearchTopBarTransition(expanded: Boolean): Modifier {
    val density = LocalDensity.current
    val layerOutset =
        remember(density) {
            val shadow = GlassShadows.Regular
            val shadowOutset =
                ((shadow.radius + maxOf(abs(shadow.offsetX), abs(shadow.offsetY))) / GlassDefaults.SourceDensity).dp
            with(density) { shadowOutset.toPx() } + GlassSearchBlurRadius * 3f
        }
    val scale =
        animateFloatAsState(
            targetValue = if (expanded) 0.9f else 1f,
            animationSpec = tween(GlassSearchMillis, easing = MeowGlassSearchEasing),
            label = "MeowGlassSearchTopBarScale",
        )
    val blur =
        animateFloatAsState(
            targetValue = if (expanded) GlassSearchBlurRadius else 0f,
            animationSpec = tween(if (expanded) 150 else 120, easing = LinearEasing),
            label = "MeowGlassSearchTopBarBlur",
        )
    return drawWithCache {
        val layer = obtainGraphicsLayer()
        val halo = ceil(layerOutset).toInt()
        val layerSize = IntSize(size.width.toInt() + halo * 2, size.height.toInt() + halo * 2)
        onDrawWithContent {
            val currentScale = scale.value
            val currentBlur = blur.value
            if (currentScale == 1f && currentBlur == 0f) {
                drawContent()
            } else {
                layer.record(density = this@drawWithCache, size = layerSize) {
                    translate(halo.toFloat(), halo.toFloat()) { this@record.drawContent() }
                }
                layer.scaleX = currentScale
                layer.scaleY = currentScale
                layer.renderEffect =
                    if (currentBlur > 0.5f) BlurEffect(currentBlur, currentBlur, TileMode.Decal) else null
                translate(-halo.toFloat(), -halo.toFloat()) { drawLayer(layer) }
            }
        }
    }
}

/** 上游把一秒的弹簧运动（阻尼比 0.98、周期 0.75s）映射到 400ms 的搜索过渡上。 */
private val MeowGlassSearchEasing: Easing =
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

/** 清空按钮的出场：缩放淡入,只清词不收起。 */
@Composable
private fun ClearAction(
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

/** 折叠态的 Material 输入条：只是长得像搜索框的一块表面，输入在浮层里进行。 */
@Composable
private fun MaterialCollapsedBar(placeholder: String) {
    val colorScheme = MaterialTheme.colorScheme
    MaterialSurface(
        modifier = Modifier.fillMaxWidth(),
        shape = CircleShape,
        color = colorScheme.surfaceContainerHigh,
        contentColor = colorScheme.onSurface,
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = MaterialBarHeight)
                    .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.size(MaterialSlotSize), contentAlignment = Alignment.Center) {
                MaterialIcon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = colorScheme.onSurfaceVariant,
                )
            }
            BasicText(
                text = placeholder,
                style =
                    MaterialTheme.typography.bodyLarge
                        .copy(color = colorScheme.onSurfaceVariant),
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
        }
    }
}

/**
 * 折叠态的 Miuix 输入条：与上游示例 `SearchBarFake` 一样用禁用的 [InputField] 只做显示，
 * 点击由外层接管。Glass 换上 Glass 放大镜、44dp 高与 body1 字号，对齐展开后的输入条。
 */
@Composable
private fun MiuixCollapsedBar(placeholder: String) {
    val glass = LocalMeowMiuixGlassEnabled.current
    InputField(
        query = "",
        onQueryChange = {},
        onSearch = {},
        expanded = false,
        onExpandedChange = {},
        label = placeholder,
        enabled = false,
        textStyle = if (glass) MiuixTheme.textStyles.body1 else null,
        leadingIcon = {
            if (glass) {
                MiuixIcon(
                    imageVector = MiuixSearchVector,
                    contentDescription = null,
                    tint = MiuixTheme.colorScheme.onSurfaceContainerHigh,
                    modifier =
                        Modifier
                            .padding(start = 16.dp, end = 8.dp)
                            .size(MiuixGlassIconSize),
                )
            } else {
                MiuixSearchLeadingIcon()
            }
        },
        modifier = if (glass) Modifier.fillMaxWidth().height(MiuixGlassBarHeight) else Modifier.fillMaxWidth(),
    )
}

/** 经典 Miuix 输入条的前导放大镜，尺寸与上游示例 `SuperSearchBar` 一致。 */
@Composable
private fun MiuixSearchLeadingIcon() {
    MiuixIcon(
        imageVector = MiuixSearchVector,
        contentDescription = null,
        tint = MiuixTheme.colorScheme.onSurfaceContainerHigh,
        modifier =
            Modifier
                .size(MiuixSlotSize)
                .padding(start = 16.dp, end = 8.dp),
    )
}

/**
 * 两端共用的输入内核：占位符自己画在下层，省掉一个只为显示提示文字的假搜索框组件。
 *
 * 选区由本地的 [TextFieldValue] 持有，而不是用 `BasicTextField` 的 String 重载：查询词
 * 是调用侧持有的，每次回流都会重建一个选区在 0 的值，光标于是钉在最前面，打字变成倒着插。
 * 外部值真的变了（清空、程序化赋值）才同步，并把光标放到末尾。
 */
@Composable
private fun MeowSearchTextField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    textStyle: TextStyle,
    placeholderColor: Color,
    cursorColor: Color,
    focusRequester: FocusRequester,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var fieldValue by remember {
        mutableStateOf(TextFieldValue(query, TextRange(query.length)))
    }
    LaunchedEffect(query) {
        if (fieldValue.text != query) {
            fieldValue = TextFieldValue(query, TextRange(query.length))
        }
    }

    BasicTextField(
        value = fieldValue,
        onValueChange = { value ->
            fieldValue = value
            if (value.text != query) onQueryChange(value.text)
        },
        modifier = modifier.focusRequester(focusRequester),
        singleLine = true,
        textStyle = textStyle,
        cursorBrush = SolidColor(cursorColor),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
        decorationBox = { innerTextField ->
            Box(contentAlignment = Alignment.CenterStart) {
                if (fieldValue.text.isEmpty()) {
                    BasicText(
                        text = placeholder,
                        style = textStyle.copy(color = placeholderColor),
                        maxLines = 1,
                    )
                }
                innerTextField()
            }
        },
    )
}

private const val LeadingFadeMillis = 120
private const val LiftMillis = 300
private const val SurfaceFadeMillis = 200
private const val ResultsFadeMillis = 200
private val OverlayBarTopGap = 5.dp
private val OverlayBarHorizontalPadding = 12.dp
private val MaterialBarHeight = 56.dp
private val MaterialSlotSize = 48.dp
private val MiuixSlotSize = 44.dp
private val MiuixGlassBarHeight = 44.dp
// 上游 GlassSearchOverlay 的图标尺寸：放大镜与关闭 28dp，清空 16dp × 7/6。
private val MiuixGlassIconSize = 28.dp
private val GlassClearIconSize = 16.dp * (7f / 6f)

// Miuix Glass 搜索过渡，数值与上游 GlassSearchOverlay 一致。
private const val GlassSearchMillis = 400
private const val GlassCancelFadeMillis = 150
private const val GlassCancelDelayMillis = 100
private const val GlassPageFadeMillis = 150
private const val GlassSearchBlurRadius = 50f
private val GlassPageFadeOutEasing = CubicBezierEasing(0f, 0f, 0.67f, 1f)
private val GlassPageFadeInEasing = CubicBezierEasing(0.26f, 0f, 0.6f, 0.2f)
private val GlassBarVerticalPadding = 4.dp
private val GlassCancelSpace = 54.dp
private val GlassCancelSlide = 66.dp

private val MiuixSearchVector by lazy { MiuixIcons.Symbol.Search.toImageVector(defaultSize = 20.dp) }
private val MiuixSearchCleanupVector by lazy { MiuixIcons.Symbol.SearchBoxClear.toImageVector() }
private val MiuixGlassCloseVector by lazy { MiuixIcons.Symbol.Close1.toImageVector() }
