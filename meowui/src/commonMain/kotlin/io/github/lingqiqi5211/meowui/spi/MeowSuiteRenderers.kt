package io.github.lingqiqi5211.meowui.spi

import androidx.compose.foundation.gestures.TargetedFlingBehavior
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.component.MeowAlertStyle
import io.github.lingqiqi5211.meowui.component.MeowBreadcrumbItem
import io.github.lingqiqi5211.meowui.component.MeowMenuCascade
import io.github.lingqiqi5211.meowui.component.MeowMenuItem
import io.github.lingqiqi5211.meowui.component.MeowNavigationItem
import io.github.lingqiqi5211.meowui.component.MeowNavigationRailState
import io.github.lingqiqi5211.meowui.component.MeowPreferenceSectionEntry
import io.github.lingqiqi5211.meowui.component.MeowScaffoldEffect
import io.github.lingqiqi5211.meowui.component.MeowTabRowStyle
import io.github.lingqiqi5211.meowui.component.MeowTipStyle
import io.github.lingqiqi5211.meowui.component.MeowTopBarAction
import io.github.lingqiqi5211.meowui.theme.MeowDimensions

/** 主导航分页的手势与嵌套滚动配置，供各主题套件接入原生跨轴接管能力。 */
@Immutable
@InternalMeowUiApi
data class MeowPagerGestureConfig(
    val modifier: Modifier = Modifier,
    val userScrollEnabled: Boolean = true,
    val pageNestedScrollConnection: NestedScrollConnection? = null,
)

/** 页面外壳、顶栏、锚定菜单与下拉刷新渲染契约。 */
interface MeowLayoutRenderer {
    @Composable
    fun Scaffold(
        title: String,
        subtitle: String,
        onBackClick: (() -> Unit)?,
        navigationModifier: Modifier,
        navigationIcon: (@Composable () -> Unit)?,
        actionItems: List<MeowTopBarAction>,
        bottomBar: @Composable () -> Unit,
        floatingActionButton: @Composable () -> Unit,
        snackbarHost: @Composable () -> Unit,
        effect: MeowScaffoldEffect,
        backContentDescription: String,
        backdrop: MeowBackdropHandle?,
        glassSearchExpanded: Boolean,
        overlayNavigationRail: (@Composable () -> Unit)? = null,
        content: @Composable (PaddingValues) -> Unit,
    )

    @Composable
    fun TopBar(
        title: String,
        modifier: Modifier,
        subtitle: String,
        onBackClick: (() -> Unit)?,
        navigationModifier: Modifier,
        navigationIcon: (@Composable () -> Unit)?,
        actionItems: List<MeowTopBarAction>,
        backContentDescription: String,
    )

    @Composable
    fun AnchoredMenu(
        expanded: Boolean,
        onDismissRequest: () -> Unit,
        groups: List<List<MeowMenuItem>>,
        cascade: MeowMenuCascade,
        collapseOnSelection: Boolean,
    )

    @Composable
    fun PullToRefresh(
        isRefreshing: Boolean,
        onRefresh: () -> Unit,
        modifier: Modifier,
        contentPadding: PaddingValues,
        indicatorTopPadding: Dp,
        refreshTexts: List<String>,
        content: @Composable () -> Unit,
    )
}

/** 导航栈、TabRow、底栏、侧栏与面包屑渲染契约。 */
interface MeowNavigationRenderer {
    val collapsedRailWidth: Dp
    val expandedRailWidth: Dp

    /** 运行时实际展开宽度（如 Miuix Glass 展开为 `250.dp`）；默认回退 [expandedRailWidth]。 */
    @Composable
    fun currentExpandedRailWidth(): Dp = expandedRailWidth

    @Composable
    fun <T : Any> NavHostDisplay(
        backStack: List<T>,
        modifier: Modifier,
        onBack: (() -> Unit)?,
        predictiveBackEnabled: Boolean,
        pageColor: Color,
        instantTransition: Boolean,
        content: @Composable (T) -> Unit,
    )

    @Composable
    fun TabRow(
        tabs: List<String>,
        selectedIndex: Int,
        onTabSelected: (Int) -> Unit,
        modifier: Modifier,
        style: MeowTabRowStyle,
    )

    @Composable
    fun StandardNavigationBar(
        items: List<MeowNavigationItem>,
        selectedIndex: Int,
        onSelectItem: (Int) -> Unit,
        modifier: Modifier,
        containerColorOverride: Color?,
    )

    /** 标准底栏切换到悬浮胶囊底栏时顶部预留的阴影余量（例如 Miuix 标准栏向上阴影需预留 `12.dp`）。 */
    val floatingBarShadowHeadroom: Dp
        get() = 0.dp

    /**
     * 若当前套件接管整个悬浮底栏组件返回 `true`；常规主题返回 `false`，交由 `:meowui-floating-bar` 渲染。
     */
    @Composable
    fun hasNativeFloatingNavigationBar(): Boolean = false

    /**
     * 当前风格是否只提供悬浮底栏（如 Miuix Glass 只有 `GlassNavigationBar`）；
     * 返回 `true` 时忽略 `Standard` 形态并在外观页隐藏「悬浮底栏」开关。
     */
    @Composable
    fun forcesFloatingNavigationBar(): Boolean = false

    @Composable
    fun NativeFloatingNavigationBar(
        items: List<MeowNavigationItem>,
        selectedIndex: Int,
        onSelectItem: (Int) -> Unit,
        modifier: Modifier,
        containerColorOverride: Color?,
        showLabels: Boolean,
    ) {}

    /**
     * 为 `:meowui-floating-bar` 的悬浮胶囊提供主题专属表面材质（如 Miuix Glass 的 `glassPanel`）；
     * 返回 `null` 时走通用的 `:meowui-blur` 磨砂或不透明底色。
     */
    @Composable
    fun decorateFloatingBarSurface(
        modifier: Modifier,
        backdrop: MeowBackdropHandle?,
        shape: Shape,
    ): Modifier? = null

    /**
     * 当前主题的侧边导航栏是否以悬浮覆盖层呈现（如 Miuix Glass 的 `GlassNavigationRail`）。
     * 返回 `true` 时，`MeowScaffold` 不再把侧栏放进传统横向分栏，而是叠在页面上方并由内容让位。
     */
    @Composable
    fun usesOverlayNavigationRail(): Boolean = false

    /**
     * 包在页面/导航栈外层的持久侧栏宿主；传统侧栏横向排布，Miuix Glass 在外层 `Scaffold` 上
     * 录制单层 `railBackdrop` 并叠加悬浮 `GlassNavigationRail`。
     *
     * [rail] 在宽屏显示与隐藏之间切换时保持 [content] 处于同一组合槽位，避免触发导航栈重建或跨 `SubcomposeLayout` 移动。
     */
    @Composable
    fun PersistentRailHost(
        rail: (@Composable () -> Unit)?,
        modifier: Modifier,
        content: @Composable () -> Unit,
    ) {
        Row(modifier = modifier) {
            if (rail != null) {
                rail()
            }
            Box(
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .then(
                            if (rail != null) {
                                Modifier.consumeWindowInsets(
                                    WindowInsets.safeDrawing.only(WindowInsetsSides.Start),
                                )
                            } else {
                                Modifier
                            },
                        ).clipToBounds(),
            ) {
                content()
            }
        }
    }

    @Composable
    fun navigationPagerGestureConfig(
        modifier: Modifier,
        pagerState: PagerState,
        flingBehavior: TargetedFlingBehavior,
    ): MeowPagerGestureConfig = MeowPagerGestureConfig(modifier = modifier)

    @Composable
    fun NavigationRail(
        items: List<MeowNavigationItem>,
        selectedIndex: Int,
        onSelectItem: (Int) -> Unit,
        modifier: Modifier,
        state: MeowNavigationRailState?,
        expandContentDescription: String,
        collapseContentDescription: String,
        header: (@Composable ColumnScope.() -> Unit)?,
        secondaryItems: List<MeowNavigationItem>,
        selectedSecondaryIndex: Int,
        onSelectSecondaryItem: ((Int) -> Unit)?,
    )

    @Composable
    fun BreadcrumbBar(
        items: List<MeowBreadcrumbItem>,
        onItemClick: (Int) -> Unit,
        modifier: Modifier,
        highlightIndex: Int,
        enabled: Boolean,
        itemMaxWidth: Dp,
        contentPadding: PaddingValues,
        edgeFadeWidth: Dp,
        edgeFadeInset: Dp,
    )
}

/** 设置屏幕、分组容器与基础设置行渲染契约。 */
interface MeowPreferenceRenderer {
    fun defaultScreenContentPadding(dimensions: MeowDimensions): PaddingValues

    @Composable
    fun PreferenceScreen(
        modifier: Modifier,
        mergedPadding: PaddingValues,
        content: @Composable ColumnScope.() -> Unit,
    )

    @Composable
    fun PreferenceSection(
        modifier: Modifier,
        title: String?,
        entries: List<MeowPreferenceSectionEntry>,
    )

    @Composable
    fun PreferenceSectionHeader(
        title: String,
        modifier: Modifier,
    )

    @Composable
    fun PreferenceItemContainer(
        index: Int,
        count: Int,
        modifier: Modifier,
        container: Boolean,
        content: @Composable () -> Unit,
    )

    @Composable
    fun InfoPreference(
        title: String,
        modifier: Modifier,
        summary: String?,
        value: String?,
        leading: (@Composable () -> Unit)?,
        trailing: (@Composable () -> Unit)?,
    )

    @Composable
    fun ActionPreference(
        title: String,
        modifier: Modifier,
        summary: String?,
        value: String?,
        enabled: Boolean,
        navigation: Boolean,
        leading: (@Composable () -> Unit)?,
        trailing: (@Composable () -> Unit)?,
        onClick: () -> Unit,
    )

    @Composable
    fun SwitchPreference(
        title: String,
        checked: Boolean,
        onCheckedChange: (Boolean) -> Unit,
        modifier: Modifier,
        summary: String?,
        enabled: Boolean,
        leading: (@Composable () -> Unit)?,
    )

    @Composable
    fun CheckboxPreference(
        title: String,
        checked: Boolean,
        onCheckedChange: (Boolean) -> Unit,
        modifier: Modifier,
        summary: String?,
        enabled: Boolean,
        leading: (@Composable () -> Unit)?,
    )

    @Composable
    fun SliderPreference(
        title: String,
        value: Float,
        onValueChange: (Float) -> Unit,
        modifier: Modifier,
        summary: String?,
        valueRange: ClosedFloatingPointRange<Float>,
        steps: Int,
        enabled: Boolean,
        displayText: String,
        onValueChangeFinished: (() -> Unit)?,
        onClick: (() -> Unit)?,
        marker: Float?,
        keyPoints: List<Float>,
        snapToDefault: Boolean,
        showSteps: Boolean,
    )

    @Composable
    fun <T> PopupPreference(
        title: String,
        value: T,
        groups: List<List<T>>,
        onValueChange: (T) -> Unit,
        modifier: Modifier,
        summary: String?,
        enabled: Boolean,
        optionLabel: (T) -> String,
        optionSummary: ((T) -> String?)?,
        optionEnabled: ((T) -> Boolean)?,
        optionLeading: (@Composable (T) -> Unit)?,
        collapseOnSelection: Boolean,
        leading: (@Composable () -> Unit)? = null,
    )

    @Composable
    fun Button(
        text: String,
        onClick: () -> Unit,
        modifier: Modifier,
        enabled: Boolean,
    )
}

/** 弹窗、底部抽屉与搜索框渲染契约。 */
interface MeowOverlayRenderer {
    @Composable
    fun AlertDialog(
        show: Boolean,
        title: String,
        message: String,
        confirmText: String,
        cancelText: String?,
        style: MeowAlertStyle,
        confirmEnabled: Boolean,
        confirmModifier: Modifier,
        cancelModifier: Modifier,
        onConfirm: () -> Unit,
        onCancel: () -> Unit,
        onDismissRequest: () -> Unit,
    )

    @Composable
    fun <T> SingleChoiceDialog(
        show: Boolean,
        title: String,
        selected: T,
        options: List<T>,
        optionLabel: (T) -> String,
        confirmText: String,
        cancelText: String,
        confirmEnabled: Boolean,
        confirmModifier: Modifier,
        cancelModifier: Modifier,
        onSelected: (T) -> Unit,
        onConfirm: () -> Unit,
        onDismissRequest: () -> Unit,
    )

    @Composable
    fun <T> MultiChoiceDialog(
        show: Boolean,
        title: String,
        selected: Set<T>,
        options: List<T>,
        optionLabel: (T) -> String,
        confirmText: String,
        cancelText: String,
        confirmModifier: Modifier,
        cancelModifier: Modifier,
        onToggled: (T) -> Unit,
        onConfirm: () -> Unit,
        onDismissRequest: () -> Unit,
    )

    @Composable
    fun TextInputDialog(
        show: Boolean,
        title: String,
        value: String,
        placeholder: String,
        validationError: String?,
        confirmText: String,
        cancelText: String,
        singleLine: Boolean,
        minLines: Int,
        maxLines: Int,
        confirmEnabled: Boolean,
        confirmModifier: Modifier,
        cancelModifier: Modifier,
        fieldModifier: Modifier,
        onValueChange: (String) -> Unit,
        onConfirm: () -> Unit,
        onDismissRequest: () -> Unit,
    )

    @Composable
    fun LoadingDialog(
        show: Boolean,
        title: String?,
        message: String?,
        onDismissRequest: (() -> Unit)?,
    )

    /** 通用自定义内容弹窗，供 `:meowui-color` 等可选模块以当前主题原生弹窗承载自定义组件。 */
    @Composable
    fun CustomDialog(
        show: Boolean,
        title: String,
        confirmText: String,
        cancelText: String?,
        confirmEnabled: Boolean = true,
        confirmModifier: Modifier = Modifier,
        cancelModifier: Modifier = Modifier,
        onConfirm: () -> Unit,
        onCancel: () -> Unit,
        onDismissRequest: () -> Unit,
        content: @Composable () -> Unit,
    )

    @Composable
    fun BottomSheet(
        show: Boolean,
        onDismissRequest: () -> Unit,
        modifier: Modifier,
        title: String,
        startAction: (@Composable () -> Unit)?,
        endAction: (@Composable () -> Unit)?,
        fullHeight: Boolean,
        content: @Composable ColumnScope.() -> Unit,
    )

    /** 是否采用自定义整页过渡搜索面（如 Miuix Glass 的 `GlassSearchOverlay` 动效）。 */
    @Composable
    fun usesGlassSearchTransition(): Boolean = false

    /** 展开搜索面是否自行管理焦点（例如经典 Miuix 的 `InputField` 自己抢焦点）。 */
    @Composable
    fun searchOverlayManagesOwnFocus(): Boolean = false

    @Composable
    fun SearchBarCollapsed(placeholder: String)

    @Composable
    fun SearchBarExpandedOverlay(
        query: String,
        onQueryChange: (String) -> Unit,
        placeholder: String,
        cancelText: String,
        clearContentDescription: String,
        expanded: Boolean,
        focusRequester: FocusRequester,
        onSubmit: () -> Unit,
        onCancel: () -> Unit,
        topInset: Dp,
        barTop: () -> Dp,
        surfaceAlpha: () -> Float,
        glassProgress: () -> Float,
        glassCancelAlpha: () -> Float,
        content: @Composable ColumnScope.() -> Unit,
    )
}

/** 卡片、Tip、空状态、FAB、加载指示器、图标与 SnackbarHost 渲染契约。 */
interface MeowFeedbackRenderer {
    @Composable
    fun Card(
        modifier: Modifier,
        index: Int,
        count: Int,
        containerColor: Color,
        contentColor: Color,
        contentPadding: PaddingValues,
        onClick: (() -> Unit)?,
        onLongClick: (() -> Unit)?,
        content: @Composable ColumnScope.() -> Unit,
    )

    @Composable
    fun TipText(message: String)

    @Composable
    fun Tip(
        modifier: Modifier,
        title: String?,
        style: MeowTipStyle,
        icon: Painter?,
        actionText: String?,
        onAction: (() -> Unit)?,
        actionModifier: Modifier,
        onDismissRequest: (() -> Unit)?,
        dismissContentDescription: String?,
        content: @Composable ColumnScope.() -> Unit,
    )

    @Composable
    fun EmptyState(
        title: String,
        modifier: Modifier,
        message: String?,
        icon: Painter?,
        actionText: String?,
        onAction: (() -> Unit)?,
        actionModifier: Modifier,
    )

    @Composable
    fun Fab(
        icon: Painter,
        contentDescription: String,
        onClick: () -> Unit,
        modifier: Modifier,
    )

    @Composable
    fun LoadingIndicator(modifier: Modifier)

    @Composable
    fun Icon(
        painter: Painter,
        contentDescription: String?,
        modifier: Modifier,
        tint: Color,
    )

    @Composable
    fun SnackbarHost(driver: MeowSnackbarDriver)
}
