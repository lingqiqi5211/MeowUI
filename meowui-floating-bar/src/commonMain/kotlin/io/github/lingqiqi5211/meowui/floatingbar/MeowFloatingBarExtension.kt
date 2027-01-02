package io.github.lingqiqi5211.meowui.floatingbar

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.lingqiqi5211.meowui.component.MeowFloatingNavigationBarOuterPadding
import io.github.lingqiqi5211.meowui.component.MeowNavigationItem
import io.github.lingqiqi5211.meowui.spi.LocalMeowBackdropHandle
import io.github.lingqiqi5211.meowui.spi.LocalMeowConfig
import io.github.lingqiqi5211.meowui.spi.LocalMeowScaffoldEffect
import io.github.lingqiqi5211.meowui.spi.LocalMeowThemeSuite
import io.github.lingqiqi5211.meowui.spi.MeowFloatingBarExtension
import io.github.lingqiqi5211.meowui.theme.LocalMeowDarkTheme
import io.github.lingqiqi5211.meowui.theme.MeowBlur
import io.github.lingqiqi5211.meowui.theme.MeowTheme
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * 创建 `:meowui-floating-bar` 跨主题悬浮胶囊底栏扩展实例，供 [io.github.lingqiqi5211.meowui.spi.MeowConfig] 注册。
 */
fun MeowFloatingBarExtension(): MeowFloatingBarExtension = DefaultMeowFloatingBarExtension

@Immutable
private object DefaultMeowFloatingBarExtension : MeowFloatingBarExtension {
    @Composable
    override fun RenderFloatingBar(
        items: List<MeowNavigationItem>,
        selectedIndex: Int,
        onSelectItem: (Int) -> Unit,
        modifier: Modifier,
        containerColorOverride: Color?,
        showLabels: Boolean,
    ) {
        if (items.isEmpty()) return
        MeowFloatingNavigationBar(
            items = items,
            selectedIndex = selectedIndex.coerceIn(0, items.lastIndex),
            onSelectItem = onSelectItem,
            modifier = modifier,
            containerColorOverride = containerColorOverride,
            showLabels = showLabels,
        )
    }
}

/**
 * 跨主题套件共用的悬浮胶囊底栏：等宽图文项胶囊栏 + 随选中项平滑滑动、支持横向拖动的指示器；
 * 指示器内部裁剪出高亮配色的同一行内容并反向平移，使内容颜色随胶囊滑动自然过渡。
 */
@Composable
private fun MeowFloatingNavigationBar(
    items: List<MeowNavigationItem>,
    selectedIndex: Int,
    onSelectItem: (Int) -> Unit,
    modifier: Modifier,
    containerColorOverride: Color?,
    showLabels: Boolean,
) {
    val suite = LocalMeowThemeSuite.current
    val effect = LocalMeowScaffoldEffect.current
    val isDark = LocalMeowDarkTheme.current
    val backdrop = LocalMeowBackdropHandle.current
    val blurExt = LocalMeowConfig.current.blur
    val blurActive = MeowBlur.isBlurActive()

    val containerColor = containerColorOverride ?: MeowTheme.colors.surfaceVariant
    val contentColor = MeowTheme.colors.onSurface
    val activeContentColor = MeowTheme.colors.primary

    val suiteDecoratedSurface =
        suite.navigation.decorateFloatingBarSurface(
            modifier = Modifier,
            backdrop = backdrop,
            shape = CircleShape,
        )
    val surfaceModifier =
        when {
            suiteDecoratedSurface != null -> suiteDecoratedSurface
            blurActive && backdrop != null && blurExt != null ->
                blurExt.drawFrostedSurface(
                    modifier = Modifier,
                    handle = backdrop,
                    shape = CircleShape,
                    surfaceColor = containerColor,
                )

            else -> Modifier.background(containerColor)
        }

    val density = LocalDensity.current
    val initialWidthPx = LocalWindowInfo.current.containerSize.width
    var measuredWidthPx by remember { mutableStateOf<Int?>(null) }
    val outerHorizontalPx = with(density) { (FloatingNavigationBarOuterHorizontalPadding * 2).toPx() }
    val maxWidth =
        with(density) {
            (measuredWidthPx?.toFloat() ?: (initialWidthPx - outerHorizontalPx).coerceAtLeast(0f)).toDp()
        }
    val barWidth =
        minOf(
            maxWidth.takeIf { it > 0.dp } ?: 420.dp,
            420.dp,
            FloatingNavigationItemWidth * items.size + FloatingNavigationBarPadding * 2,
        )
    val tabWidth = (barWidth - FloatingNavigationBarPadding * 2) / items.size
    val tabWidthPx = with(density) { tabWidth.toPx() }
    val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr

    val animationScope = rememberCoroutineScope()
    val settleSpec = remember { spring<Float>(dampingRatio = 0.85f, stiffness = 550f) }
    val indicatorProgress = remember { Animatable(selectedIndex.toFloat()) }
    var dragProgress by remember { mutableFloatStateOf(selectedIndex.toFloat()) }
    var dragging by remember { mutableStateOf(false) }
    val currentSelectedIndex by rememberUpdatedState(selectedIndex)
    val currentOnSelectItem by rememberUpdatedState(onSelectItem)
    val currentItems by rememberUpdatedState(items)
    val indicatorPath = remember { Path() }

    LaunchedEffect(selectedIndex) {
        if (!dragging) {
            indicatorProgress.animateTo(selectedIndex.toFloat(), settleSpec)
        }
    }

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(
                    horizontal = FloatingNavigationBarOuterHorizontalPadding,
                    vertical = MeowFloatingNavigationBarOuterPadding,
                ).onSizeChanged { size ->
                    if (measuredWidthPx != size.width) measuredWidthPx = size.width
                },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier =
                Modifier
                    .size(width = barWidth, height = FloatingNavigationBarHeight)
                    .dropShadow(
                        shape = CircleShape,
                        shadow =
                            Shadow(
                                radius = 10.dp,
                                color = Color.Black,
                                alpha = if (isDark) 0.2f else 0.1f,
                            ),
                    ).clip(CircleShape)
                    .then(effect.floatingBottomBarModifier)
                    .then(surfaceModifier)
                    .pointerInput(items.size, tabWidthPx, isLtr) {
                        detectHorizontalDragGestures(
                            onDragStart = {
                                dragProgress = indicatorProgress.value
                                dragging = true
                                animationScope.launch { indicatorProgress.stop() }
                            },
                            onDragEnd = {
                                val releasedProgress = dragProgress
                                val target =
                                    releasedProgress
                                        .roundToInt()
                                        .coerceIn(0, items.lastIndex)
                                val resolved =
                                    if (currentItems.getOrNull(target)?.enabled == true) {
                                        target
                                    } else {
                                        currentSelectedIndex
                                    }
                                animationScope.launch {
                                    indicatorProgress.snapTo(releasedProgress)
                                    dragging = false
                                    indicatorProgress.animateTo(resolved.toFloat(), settleSpec)
                                }
                                if (resolved != currentSelectedIndex) {
                                    currentOnSelectItem(resolved)
                                }
                            },
                            onDragCancel = {
                                animationScope.launch {
                                    indicatorProgress.snapTo(dragProgress)
                                    dragging = false
                                    indicatorProgress.animateTo(
                                        currentSelectedIndex.toFloat(),
                                        settleSpec,
                                    )
                                }
                            },
                        ) { change, dragAmount ->
                            change.consume()
                            if (tabWidthPx <= 0f) return@detectHorizontalDragGestures
                            val deltaTabs = dragAmount / tabWidthPx * if (isLtr) 1f else -1f
                            dragProgress =
                                (dragProgress + deltaTabs)
                                    .coerceIn(0f, items.lastIndex.toFloat())
                        }
                    },
            contentAlignment = Alignment.CenterStart,
        ) {
            // 底层：未选中配色的整行，承载点击、无障碍语义与调用侧传入的 item.modifier。
            // 胶囊覆盖的区域不绘制底层内容，否则 selectedIcon 与 icon 轮廓不同时会从镂空处透出旧图标。
            Row(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(FloatingNavigationBarPadding)
                        .drawWithContent {
                            val position = if (dragging) dragProgress else indicatorProgress.value
                            val offset = (position * tabWidthPx).roundToInt().toFloat()
                            val indicatorHeight = FloatingNavigationItemHeight.toPx()
                            val indicator =
                                Rect(
                                    offset =
                                        Offset(
                                            x = if (isLtr) offset else size.width - tabWidthPx - offset,
                                            y = (size.height - indicatorHeight) / 2f,
                                        ),
                                    size = Size(tabWidthPx, indicatorHeight),
                                )
                            indicatorPath.rewind()
                            indicatorPath.addRoundRect(RoundRect(indicator, CornerRadius(indicator.minDimension / 2f)))
                            clipPath(indicatorPath, ClipOp.Difference) { this@drawWithContent.drawContent() }
                        }
                        .selectableGroup(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEachIndexed { index, item ->
                    MeowFloatingNavigationItem(
                        item = item,
                        selected = index == selectedIndex,
                        useSelectedIcon = false,
                        onClick = { onSelectItem(index) },
                        tint = contentColor,
                        showLabel = showLabels,
                        modifier =
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .then(item.modifier),
                    )
                }
            }

            // 滑动胶囊指示器，内部反向平移裁剪出高亮配色的同一行装饰内容（不重复挂载 item.modifier）。
            Box(
                modifier =
                    Modifier
                        .padding(horizontal = FloatingNavigationBarPadding)
                        .graphicsLayer {
                            val position = if (dragging) dragProgress else indicatorProgress.value
                            val offset = (position * tabWidthPx).roundToInt().toFloat()
                            translationX = if (isLtr) offset else -offset
                        }.clip(CircleShape)
                        .background(activeContentColor.copy(alpha = 0.15f))
                        .size(width = tabWidth, height = FloatingNavigationItemHeight),
                contentAlignment = Alignment.CenterStart,
            ) {
                Row(
                    modifier =
                        Modifier
                            .clearAndSetSemantics {}
                            .wrapContentWidth(align = Alignment.Start, unbounded = true)
                            .requiredWidth(barWidth - FloatingNavigationBarPadding * 2)
                            .height(FloatingNavigationItemHeight)
                            .graphicsLayer {
                                val position = if (dragging) dragProgress else indicatorProgress.value
                                val offset = (position * tabWidthPx).roundToInt().toFloat()
                                translationX = if (isLtr) -offset else offset
                            },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    items.forEach { item ->
                        MeowFloatingNavigationItem(
                            item = item,
                            selected = false,
                            useSelectedIcon = true,
                            onClick = null,
                            tint = activeContentColor,
                            showLabel = showLabels,
                            modifier =
                                Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MeowFloatingNavigationItem(
    item: MeowNavigationItem,
    selected: Boolean,
    useSelectedIcon: Boolean,
    onClick: (() -> Unit)?,
    tint: Color,
    showLabel: Boolean,
    modifier: Modifier = Modifier,
) {
    val resolvedTint = if (item.enabled) tint else tint.copy(alpha = 0.38f)

    Column(
        modifier =
            modifier
                .clip(CircleShape)
                .then(
                    if (onClick != null) {
                        Modifier.selectable(
                            selected = selected,
                            interactionSource = null,
                            indication = null,
                            enabled = item.enabled,
                            role = Role.Tab,
                            onClick = onClick,
                        )
                    } else {
                        Modifier
                    },
                ),
        verticalArrangement = Arrangement.spacedBy(1.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        MeowFloatingNavigationIcon(item = item, selected = useSelectedIcon, tint = resolvedTint)
        if (showLabel) {
            BasicText(
                text = item.label,
                style =
                    MeowTheme.typography.button.copy(
                        color = resolvedTint,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                    ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun MeowFloatingNavigationIcon(
    item: MeowNavigationItem,
    selected: Boolean,
    tint: Color,
) {
    val suite = LocalMeowThemeSuite.current
    val painter = item.resolveIcon(selected).rememberPainter()
    val icon: @Composable () -> Unit = {
        suite.feedback.Icon(
            painter = painter,
            contentDescription = item.label,
            modifier = Modifier.size(26.dp),
            tint = tint,
        )
    }
    val badge = item.badge?.takeIf(String::isNotEmpty)
    if (badge == null) {
        icon()
        return
    }

    val alphaScale = if (item.enabled) 1f else 0.38f
    val badgeContainerColor = MeowTheme.colors.error.let { if (alphaScale < 1f) it.copy(alpha = alphaScale) else it }
    val badgeContentColor = MeowTheme.colors.onError.let { if (alphaScale < 1f) it.copy(alpha = alphaScale) else it }

    FloatingBadgedIconLayout(
        icon = icon,
        badge = {
            Box(
                modifier =
                    Modifier
                        .defaultMinSize(minWidth = 16.dp, minHeight = 16.dp)
                        .clip(CircleShape)
                        .background(badgeContainerColor)
                        .padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                BasicText(
                    text = badge,
                    style =
                        MeowTheme.typography.button.copy(
                            color = badgeContentColor,
                            fontSize = 10.sp,
                            lineHeight = 12.sp,
                        ),
                    maxLines = 1,
                )
            }
        },
    )
}

/**
 * 保持与无角标项完全一致的 26dp 图标尺寸与坐标，把胶囊角标叠在图标右上角（RTL 自动镜像至左上角），
 * 确保底层与指示器裁剪层像素级重合。
 */
@Composable
private fun FloatingBadgedIconLayout(
    icon: @Composable () -> Unit,
    badge: @Composable () -> Unit,
) {
    Layout(
        content = {
            icon()
            badge()
        },
    ) { measurables, constraints ->
        val iconPlaceable = measurables[0].measure(constraints)
        val badgePlaceable = measurables[1].measure(Constraints())
        layout(iconPlaceable.width, iconPlaceable.height) {
            iconPlaceable.placeRelative(0, 0)
            val badgeX = iconPlaceable.width - 10.dp.roundToPx()
            val badgeY = (-2).dp.roundToPx()
            badgePlaceable.placeRelative(badgeX, badgeY)
        }
    }
}

private val FloatingNavigationBarOuterHorizontalPadding = 20.dp
private val FloatingNavigationBarHeight = 64.dp
private val FloatingNavigationBarPadding = 4.dp
private val FloatingNavigationItemHeight = 56.dp
private val FloatingNavigationItemWidth = 76.dp
