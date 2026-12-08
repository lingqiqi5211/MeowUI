package io.github.lingqiqi5211.meowui.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.core.MeowUiStyle
import io.github.lingqiqi5211.meowui.platform.MeowMaterialSlider
import io.github.lingqiqi5211.meowui.platform.rememberMeowSliderState
import io.github.lingqiqi5211.meowui.theme.LocalMeowDarkTheme
import io.github.lingqiqi5211.meowui.theme.LocalMeowMiuixGlassEnabled
import io.github.lingqiqi5211.meowui.theme.MeowStyleContent
import io.github.lingqiqi5211.meowui.theme.MeowTheme
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.DropdownArrowEndAction
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.glass.GlassCardDefaults
import top.yukonga.miuix.kmp.glass.GlassPopupDefaults
import top.yukonga.miuix.kmp.glass.glassSurface
import top.yukonga.miuix.kmp.overlay.OverlayCascadingListPopup
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.scrollEndHaptic
import kotlin.math.abs
import kotlin.math.roundToInt
import androidx.compose.material3.Button as MaterialButton
import androidx.compose.material3.Checkbox as MaterialCheckbox
import androidx.compose.material3.DropdownMenuGroup as MaterialDropdownMenuGroup
import androidx.compose.material3.Icon as MaterialIcon
import androidx.compose.material3.SegmentedListItem as MaterialSegmentedListItem
import androidx.compose.material3.SelectableDropdownMenuItem as MaterialDropdownMenuItem
import androidx.compose.material3.SliderDefaults as MaterialSliderDefaults
import androidx.compose.material3.Surface as MaterialSurface
import androidx.compose.material3.Switch as MaterialSwitch
import androidx.compose.material3.Text as MaterialText
import top.yukonga.miuix.kmp.basic.Button as MiuixButton
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.CardDefaults as MiuixCardDefaults
import top.yukonga.miuix.kmp.basic.Checkbox as MiuixCheckbox
import top.yukonga.miuix.kmp.basic.Slider as MiuixSlider
import top.yukonga.miuix.kmp.basic.SliderDefaults as MiuixSliderDefaults
import top.yukonga.miuix.kmp.basic.SmallTitle as MiuixSmallTitle
import top.yukonga.miuix.kmp.basic.Switch as MiuixSwitch
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.glass.GlassDropdownPreference as MiuixGlassDropdownPreference
import top.yukonga.miuix.kmp.preference.ArrowPreference as MiuixArrowPreference
import top.yukonga.miuix.kmp.preference.WindowSpinnerPreference as MiuixWindowSpinnerPreference

private val LocalMaterialPreferenceItemShapes = staticCompositionLocalOf<ListItemShapes?> { null }

/** 文本输入类组件"不允许为空"的统一默认错误文案。 */
internal const val MeowDefaultBlankErrorText = "Value cannot be empty"

object MeowPreferenceScreenDefaults {
    /** 正文内边距，按风格取值。Material 顶部为 0：大标题顶栏已把标题和正文隔开（常见设置页 同此）。 */
    @Composable
    fun contentPadding(): PaddingValues {
        val dimensions = MeowTheme.dimensions
        return when (MeowTheme.style) {
            MeowUiStyle.MaterialExpressive -> {
                PaddingValues(
                    start = dimensions.pageHorizontalPadding,
                    end = dimensions.pageHorizontalPadding,
                    bottom = dimensions.pageVerticalPadding,
                )
            }

            MeowUiStyle.Miuix -> {
                PaddingValues(
                    horizontal = dimensions.pageHorizontalPadding,
                    vertical = dimensions.pageVerticalPadding,
                )
            }
        }
    }
}

@Composable
fun MeowPreferenceScreen(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = MeowPreferenceScreenDefaults.contentPadding(),
    scaffoldPadding: PaddingValues = LocalMeowScaffoldContentPadding.current,
    content: @Composable ColumnScope.() -> Unit,
) {
    val layoutDirection = LocalLayoutDirection.current
    val scrollState = rememberScrollState()
    val scrollConnection = LocalMeowScrollContext.current.nestedScrollConnection
    val mergedPadding =
        PaddingValues(
            start =
                contentPadding.calculateStartPadding(layoutDirection) +
                    scaffoldPadding.calculateStartPadding(layoutDirection),
            top = contentPadding.calculateTopPadding() + scaffoldPadding.calculateTopPadding(),
            end =
                contentPadding.calculateEndPadding(layoutDirection) +
                    scaffoldPadding.calculateEndPadding(layoutDirection),
            bottom = contentPadding.calculateBottomPadding() + scaffoldPadding.calculateBottomPadding(),
        )
    val nestedScrollModifier = scrollConnection?.let { Modifier.nestedScroll(it) } ?: Modifier

    MeowStyleContent(
        materialExpressive = {
            // 甩到列表尽头轻响一下，与 Miuix 分支同一处反馈；overscroll 仍是 Material 自己的拉伸。
            PreferenceColumn(
                modifier =
                    modifier
                        .scrollEndHaptic()
                        .then(nestedScrollModifier),
                contentPadding = mergedPadding,
                sectionSpacing = 13.dp,
                scrollState = scrollState,
                content = content,
            )
        },
        miuix = {
            PreferenceColumn(
                modifier =
                    modifier
                        .scrollEndHaptic()
                        .overScrollVertical()
                        .then(nestedScrollModifier),
                contentPadding = mergedPadding,
                sectionSpacing = 12.dp,
                scrollState = scrollState,
                content = content,
            )
        },
    )
}

@Composable
private fun PreferenceColumn(
    modifier: Modifier,
    contentPadding: PaddingValues,
    sectionSpacing: Dp,
    scrollState: ScrollState,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(sectionSpacing),
        content = content,
    )
}

/**
 * 按当前风格排布的一组设置项。
 *
 * [content] 是普通构建器，每次组合都完整跑一趟，跑出来的就是这一帧最终可见的行：`if`、`for` 与
 * 空列表按普通 Kotlin 语义生效，Material 分支首次绘制就能按最终数量算分段圆角，Miuix 分支仍是
 * 原生卡片容器。
 *
 * 行通过 [MeowPreferenceSectionScope] 的 `info`、`action`、`switch`、`checkbox`、`slider`、`choice`、
 * `textInput`、`preference` 或 [MeowPreferenceSectionScope.item] 声明，每个可见行都要有唯一 id。叶子内容仍是
 * Composable，`stringResource`、`remember`、CompositionLocal 这类组合调用放在 [content] 之前，
 * 或放进行内自己写的叶子 Composable。
 */
@Composable
fun MeowPreferenceSection(
    modifier: Modifier = Modifier,
    title: String? = null,
    content: MeowPreferenceSectionScope.() -> Unit,
) {
    // 组合期间重建一份条目：不跨帧缓存，也就没有“这一趟只跑了一部分”的可能。
    val entries = MeowPreferenceSectionScope().apply(content).build()
    if (entries.isEmpty()) return

    // 直接按风格分发而不是经过 MeowStyleContent 的 lambda 槽位：
    // entries 每次组合都会重建，经 lambda 捕获后会被跳过更新，
    // 导致条目内容（如受控开关的 checked）停留在旧值，直到页面整体重建。
    when (MeowTheme.style) {
        MeowUiStyle.MaterialExpressive -> {
            MaterialPreferenceSection(
                modifier = modifier,
                title = title,
                entries = entries,
            )
        }

        MeowUiStyle.Miuix -> {
            MiuixPreferenceSection(
                modifier = modifier,
                title = title,
                entries = entries,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MaterialPreferenceSection(
    modifier: Modifier,
    title: String?,
    entries: List<MeowPreferenceSectionEntry>,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        title?.takeIf(String::isNotBlank)?.let {
            MaterialText(
                text = it,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
            )
        }
        Column(
            // 分区内条目增减（如外观页隐藏调色板选项）时高度平滑过渡。
            modifier = Modifier.animateSectionHeight(),
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
        ) {
            entries.forEachIndexed { index, entry ->
                key(entry.id) {
                    val shapes = meowSegmentedItemShapes(index, entries.size)
                    CompositionLocalProvider(
                        LocalMaterialPreferenceItemShapes provides shapes,
                    ) {
                        if (entry.container) {
                            // Material 分支的每个条目各自画容器,所以自定义条目要由分区
                            // 补上一层同色同圆角的卡片,否则它在分组里是一个透明缺口。
                            MaterialSurface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = shapes.shape,
                                color = MaterialTheme.colorScheme.surfaceBright,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                            ) {
                                entry.content()
                            }
                        } else {
                            entry.content()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiuixPreferenceSection(
    modifier: Modifier,
    title: String?,
    entries: List<MeowPreferenceSectionEntry>,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        title?.takeIf(String::isNotBlank)?.let {
            MiuixSmallTitle(
                text = it,
                insideMargin =
                    PaddingValues(
                        start = 12.dp,
                        top = 8.dp,
                        end = 12.dp,
                        bottom = 12.dp,
                    ),
            )
        }
        // 抽屉内分组卡按上游层级分流：Glass 用 GlassCard 色，经典深色抽屉抬高为 surfaceContainerHigh，
        // 经典浅色抽屉底色为 surface，分组卡保持白色 surfaceContainer。
        val cardColors = MiuixCardDefaults.defaultColors(color = meowMiuixCardContainerColor())
        MiuixCard(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .animateSectionHeight(),
            insideMargin = PaddingValues(0.dp),
            colors = cardColors,
        ) {
            entries.forEach { entry ->
                key(entry.id) { entry.content() }
            }
        }
    }
}

/**
 * 供 `LazyColumn` 等长列表使用的风格原生分组标题。
 *
 * 与 [MeowPreferenceSection] 的分组标题保持完全一致的排版、配色与留白。
 */
@Composable
fun MeowPreferenceSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
) {
    if (title.isBlank()) return
    MeowStyleContent(
        materialExpressive = {
            MaterialText(
                text = title,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleSmall,
                modifier = modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
            )
        },
        miuix = {
            MiuixSmallTitle(
                text = title,
                modifier = modifier,
                insideMargin =
                    PaddingValues(
                        start = 12.dp,
                        top = 8.dp,
                        end = 12.dp,
                        bottom = 12.dp,
                    ),
            )
        },
    )
}

/**
 * 供 `LazyColumn` 使用的分段设置行容器，保持每一行独立的 lazy item 粒度，同时拼出与
 * [MeowPreferenceSection] 一致的连续分组外观。
 *
 * - Material 3 Expressive：按 [index] / [count] 计算分段圆角与连接间距，并通过内部
 *   CompositionLocal 传递给 `MeowActionPreference`、`MeowSwitchPreference`、`MeowInfoPreference` 等行。
 * - Miuix：按首/中/末/单位置拼接连续的圆角卡片表面，避免把百行列表塞进单个 `MiuixCard`。
 *
 * @param index 当前行在分组内的位置（`0 until count`）。
 * @param count 当前分组的总行数（必须大于 0）。
 * @param container `true`（默认）时由容器绘制自定义内容的表面；放入自带容器的 `MeowXxxPreference`
 *   时传 `false`（与 `MeowPreferenceSectionScope.preference` 语义一致）。
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MeowPreferenceItemContainer(
    index: Int,
    count: Int,
    modifier: Modifier = Modifier,
    container: Boolean = true,
    content: @Composable () -> Unit,
) {
    require(count > 0) { "count must be positive" }
    require(index in 0 until count) { "index ($index) must be in 0 until $count" }

    when (MeowTheme.style) {
        MeowUiStyle.MaterialExpressive -> {
            val shapes = meowSegmentedItemShapes(index, count)
            val gapModifier = if (index > 0) Modifier.padding(top = ListItemDefaults.SegmentedGap) else Modifier
            Box(modifier = modifier.fillMaxWidth().then(gapModifier)) {
                CompositionLocalProvider(LocalMaterialPreferenceItemShapes provides shapes) {
                    if (container) {
                        MaterialSurface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = shapes.shape,
                            color = MaterialTheme.colorScheme.surfaceBright,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            content = content,
                        )
                    } else {
                        content()
                    }
                }
            }
        }

        MeowUiStyle.Miuix -> {
            val topCorner = if (index == 0) MiuixCardDefaults.CornerRadius else 0.dp
            val bottomCorner = if (index == count - 1) MiuixCardDefaults.CornerRadius else 0.dp
            val shape =
                RoundedCornerShape(
                    topStart = topCorner,
                    topEnd = topCorner,
                    bottomStart = bottomCorner,
                    bottomEnd = bottomCorner,
                )
            val backgroundColor = meowMiuixCardContainerColor()
            Box(
                modifier =
                    modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(backgroundColor),
            ) {
                content()
            }
        }
    }
}

@Composable
@ReadOnlyComposable
internal fun meowMiuixCardContainerColor(): Color =
    when {
        !LocalMeowOnSheet.current -> MiuixTheme.colorScheme.surfaceContainer
        LocalMeowMiuixGlassEnabled.current -> GlassCardDefaults.color()
        LocalMeowDarkTheme.current -> MiuixTheme.colorScheme.surfaceContainerHigh
        else -> MiuixTheme.colorScheme.surfaceContainer
    }

/**
 * 只读信息行。保留正常文字对比度，不提供点击、按压反馈或导航箭头。
 * [leading] 与 [trailing] 用于展示内容；需要操作时使用 [MeowActionPreference]。
 */
@Composable
fun MeowInfoPreference(
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    value: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    MeowStyleContent(
        materialExpressive = {
            MaterialPreferenceRow(
                title = title,
                modifier = modifier,
                summary = summary,
                value = value,
                enabled = true,
                leading = leading,
                trailing = trailing,
                onClick = null,
            )
        },
        miuix = {
            MiuixPreferenceRow(
                title = title,
                modifier = modifier,
                summary = summary,
                value = value,
                enabled = true,
                navigation = false,
                leading = leading,
                trailing = trailing,
                onClick = null,
            )
        },
    )
}

@Composable
fun MeowActionPreference(
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    value: String? = null,
    enabled: Boolean = true,
    /**
     * 行的动作是打开另一个页面时置 true：两种风格均追加各自原生的导航箭头。
     * false 表示就地操作，不显示导航箭头。
     */
    navigation: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
) {
    MeowStyleContent(
        materialExpressive = {
            MaterialPreferenceRow(
                title = title,
                modifier = modifier,
                summary = summary,
                value = value,
                enabled = enabled,
                navigation = navigation,
                leading = leading,
                trailing = trailing,
                onClick = onClick,
            )
        },
        miuix = {
            MiuixPreferenceRow(
                title = title,
                modifier = modifier,
                summary = summary,
                value = value,
                enabled = enabled,
                navigation = navigation,
                leading = leading,
                trailing = trailing,
                onClick = onClick,
            )
        },
    )
}

@Composable
fun MeowSwitchPreference(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
) {
    MeowStyleContent(
        materialExpressive = {
            MaterialSwitchPreference(
                title = title,
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = modifier,
                summary = summary,
                enabled = enabled,
                leading = leading,
            )
        },
        miuix = {
            MiuixTogglePreferenceRow(title, checked, onCheckedChange, modifier, summary, enabled, leading, Role.Switch) {
                MiuixSwitch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
            }
        },
    )
}

@Composable
fun MeowCheckboxPreference(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
) {
    MeowStyleContent(
        materialExpressive = {
            MaterialCheckboxPreference(
                title = title,
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = modifier,
                summary = summary,
                enabled = enabled,
                leading = leading,
            )
        },
        miuix = {
            MiuixTogglePreferenceRow(title, checked, onCheckedChange, modifier, summary, enabled, leading, Role.Checkbox) {
                MiuixCheckbox(state = ToggleableState(checked), onClick = null, enabled = enabled)
            }
        },
    )
}

@Composable
fun MeowSliderPreference(
    title: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    enabled: Boolean = true,
    valueText: (Float) -> String = { it.toString() },
    onValueChangeFinished: (() -> Unit)? = null,
    /** 整行可点（滑条仍归拖动）；两种风格都不加行尾箭头。 */
    onClick: (() -> Unit)? = null,
    /** 在滑条上标出默认值；null 不画。 */
    defaultValue: Float? = null,
    /** 拖到 [defaultValue] 附近时吸上去。 */
    snapToDefault: Boolean = true,
    /** 分档滑条是否画出每一档的刻度点。 */
    showSteps: Boolean = false,
    /** 值正好等于 [defaultValue] 时，行尾显示这段文字而不是数值；null 一直显示数值。 */
    defaultText: String? = "Default",
) {
    // 默认值正好落在两端时不标：拖到底就是它，点画出来只会跟滑块糊在一起。
    val marker =
        defaultValue?.takeIf {
            it in valueRange && it != valueRange.start && it != valueRange.endInclusive
        }
    val keyPoints =
        remember(valueRange, steps, showSteps, marker) {
            sliderKeyPoints(valueRange, steps, showSteps, marker)
        }
    val displayText =
        if (defaultText != null && defaultValue != null && value == defaultValue) {
            defaultText
        } else {
            valueText(value)
        }
    MeowStyleContent(
        materialExpressive = {
            MaterialSliderPreference(
                title = title,
                value = value,
                onValueChange = onValueChange,
                modifier = modifier,
                summary = summary,
                valueRange = valueRange,
                steps = steps,
                enabled = enabled,
                valueText = displayText,
                onValueChangeFinished = onValueChangeFinished,
                onClick = onClick,
                defaultValue = marker,
                snapToDefault = snapToDefault,
                showSteps = showSteps,
            )
        },
        miuix = {
            MiuixSliderRow(
                title = title,
                value = value,
                onValueChange = onValueChange,
                modifier = modifier,
                summary = summary,
                valueRange = valueRange,
                steps = steps,
                enabled = enabled,
                valueText = displayText,
                onValueChangeFinished = onValueChangeFinished,
                onClick = onClick,
                keyPoints = keyPoints,
                snapToDefault = snapToDefault,
            )
        },
    )
}

/** 滑条上要画、也要吸附的点；没有时返回 null。 */
private fun sliderKeyPoints(
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    showSteps: Boolean,
    defaultValue: Float?,
): List<Float>? {
    val points = mutableListOf<Float>()
    if (showSteps && steps > 0) {
        val span = valueRange.endInclusive - valueRange.start
        for (index in 0..steps + 1) {
            points += valueRange.start + span * index / (steps + 1)
        }
    }
    if (defaultValue != null && defaultValue in valueRange && points.none { it == defaultValue }) {
        points += defaultValue
    }
    return points.takeIf { it.isNotEmpty() }
}

/** 吸附半径，占取值范围的比例；同 miuix Slider 的默认值。 */
private const val SliderMagnetThreshold = 0.02f

/** 不用 miuix SliderPreference：它一给 onClick 就画行尾箭头。这里按它的结构自己拼。 */
@Composable
private fun MiuixSliderRow(
    title: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier,
    summary: String?,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    enabled: Boolean,
    valueText: String,
    onValueChangeFinished: (() -> Unit)?,
    onClick: (() -> Unit)?,
    keyPoints: List<Float>?,
    snapToDefault: Boolean,
) {
    BasicComponent(
        modifier = modifier,
        title = title,
        summary = summary,
        endActions = {
            MiuixText(
                text = valueText,
                modifier =
                    Modifier
                        .padding(end = 8.dp)
                        .align(Alignment.CenterVertically)
                        .weight(1f, fill = false),
                color =
                    if (enabled) {
                        MiuixTheme.colorScheme.onSurfaceVariantActions
                    } else {
                        MiuixTheme.colorScheme.disabledOnSecondaryVariant
                    },
                style = MeowTheme.typography.value,
            )
        },
        bottomAction = {
            MiuixSlider(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                enabled = enabled,
                valueRange = valueRange,
                steps = steps,
                onValueChangeFinished = onValueChangeFinished,
                // 有档或有标记点才响换档；连续滑条只响到端。
                hapticEffect =
                    if (steps > 0 || keyPoints != null) {
                        MiuixSliderDefaults.SliderHapticEffect.Step
                    } else {
                        MiuixSliderDefaults.SliderHapticEffect.Edge
                    },
                showKeyPoints = keyPoints != null,
                keyPoints = keyPoints,
                magnetThreshold = if (snapToDefault) SliderMagnetThreshold else 0f,
            )
        },
        onClick = onClick,
        enabled = enabled,
    )
}

/**
 * Style-native popup preference for choosing one value.
 *
 * 选项可附图标（[optionLeading]）、副文本（[optionSummary]）与单项禁用
 * （[optionEnabled]）；[groups] 非空时每个子列表为一组（组间分隔，
 * [options] 被忽略）；[collapseOnSelection] 为 false 时选择后弹窗不收起。
 */
@Composable
fun <T> MeowPopupPreference(
    title: String,
    value: T,
    options: List<T>,
    onValueChange: (T) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
    optionLabel: (T) -> String = { it.toString() },
    optionSummary: ((T) -> String?)? = null,
    optionEnabled: ((T) -> Boolean)? = null,
    optionLeading: (@Composable (T) -> Unit)? = null,
    groups: List<List<T>> = emptyList(),
    collapseOnSelection: Boolean = true,
) {
    val resolvedGroups = groups.filter { it.isNotEmpty() }.ifEmpty { listOf(options) }
    require(resolvedGroups.any { it.isNotEmpty() }) { "options must not be empty" }

    MeowStyleContent(
        materialExpressive = {
            MaterialChoicePreference(
                title = title,
                value = value,
                groups = resolvedGroups,
                onValueChange = onValueChange,
                modifier = modifier,
                summary = summary,
                enabled = enabled,
                optionLabel = optionLabel,
                optionSummary = optionSummary,
                optionEnabled = optionEnabled,
                optionLeading = optionLeading,
                collapseOnSelection = collapseOnSelection,
            )
        },
        miuix = {
            MiuixChoicePreference(
                title = title,
                value = value,
                groups = resolvedGroups,
                onValueChange = onValueChange,
                modifier = modifier,
                summary = summary,
                enabled = enabled,
                optionLabel = optionLabel,
                optionSummary = optionSummary,
                optionEnabled = optionEnabled,
                optionLeading = optionLeading,
                collapseOnSelection = collapseOnSelection,
            )
        },
    )
}

/**
 * 多选设置行：点击打开 [MeowMultiChoiceDialog]，确认后一次性提交完整集合。
 *
 * 取消或点外部关闭不修改原值；[valueText] 控制行尾摘要展示，默认按 [options] 顺序拼接已选项标签。
 */
@Composable
fun <T> MeowMultiChoicePreference(
    title: String,
    selected: Set<T>,
    options: List<T>,
    onSelectedChange: (Set<T>) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
    optionLabel: (T) -> String = { it.toString() },
    valueText: (Set<T>) -> String = { values ->
        options.filter { it in values }.joinToString(", ", transform = optionLabel)
    },
    confirmText: String = "OK",
    cancelText: String = "Cancel",
) {
    require(options.isNotEmpty()) { "options must not be empty" }
    var showDialog by remember { mutableStateOf(false) }

    MeowActionPreference(
        title = title,
        modifier = modifier,
        summary = summary,
        value = valueText(selected),
        enabled = enabled,
        onClick = { showDialog = true },
    )
    MeowMultiChoiceDialog(
        show = showDialog,
        title = title,
        selected = selected,
        options = options,
        onConfirmed = {
            onSelectedChange(it)
            showDialog = false
        },
        onDismissRequest = { showDialog = false },
        optionLabel = optionLabel,
        confirmText = confirmText,
        cancelText = cancelText,
    )
}

@Composable
fun MeowTextInputPreference(
    title: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
    placeholder: String = "",
    singleLine: Boolean = true,
    minLines: Int = if (singleLine) 1 else 3,
    maxLines: Int = if (singleLine) 1 else 6,
    allowBlank: Boolean = true,
    blankErrorText: String = MeowDefaultBlankErrorText,
    confirmText: String = "OK",
    cancelText: String = "Cancel",
    validator: (String) -> String? = { null },
) {
    var showDialog by remember { mutableStateOf(false) }
    MeowActionPreference(
        title = title,
        modifier = modifier,
        summary = summary,
        value = value,
        enabled = enabled,
        onClick = { showDialog = true },
    )
    MeowTextInputDialog(
        show = showDialog,
        title = title,
        initialValue = value,
        placeholder = placeholder,
        singleLine = singleLine,
        minLines = minLines,
        maxLines = maxLines,
        allowBlank = allowBlank,
        blankErrorText = blankErrorText,
        confirmText = confirmText,
        cancelText = cancelText,
        validator = validator,
        onConfirm = {
            onValueChange(it)
            showDialog = false
        },
        onDismissRequest = { showDialog = false },
    )
}

@Composable
fun MeowButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    MeowStyleContent(
        materialExpressive = {
            MaterialButton(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
            ) {
                MaterialText(text)
            }
        },
        miuix = {
            MiuixButton(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
            ) {
                MeowText(
                    text = text,
                    color = Color.Unspecified,
                    style = MeowTheme.typography.button,
                )
            }
        },
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun <T> MaterialChoicePreference(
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
) {
    var expanded by remember { mutableStateOf(false) }
    val haptics = rememberMeowHaptics()

    MaterialPreferenceRow(
        title = title,
        modifier = modifier,
        summary = summary,
        value = optionLabel(value),
        enabled = enabled,
        // Popup 锚定在行尾的箭头处弹出，靠右展开，与 Miuix spinner 的弹出位置语义一致。
        trailing = {
            Box {
                MaterialIcon(
                    imageVector = Icons.Filled.ArrowDropDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                MeowMaterialMenuPopup(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                ) {
                    // 每组一个大圆角容器，组间用官方间距，与 miuix 的 DropdownEntry 分组语义对齐。
                    groups.forEachIndexed { groupIndex, groupOptions ->
                        if (groupIndex > 0) {
                            Spacer(Modifier.height(MenuDefaults.GroupSpacing))
                        }
                        MaterialDropdownMenuGroup(
                            shapes = MenuDefaults.groupShapes(),
                        ) {
                            groupOptions.forEachIndexed { index, option ->
                                key(index, option) {
                                    // 分段项间隙：相邻选中 pill 不再贴成一块。
                                    if (index > 0) {
                                        Spacer(Modifier.height(ListItemDefaults.SegmentedGap))
                                    }
                                    MaterialDropdownMenuItem(
                                        // 选中态交给 selected 的容器样式，不自己画 ✓。
                                        text = { MaterialText(optionLabel(option)) },
                                        supportingText =
                                            optionSummary
                                                ?.invoke(option)
                                                ?.takeIf(String::isNotBlank)
                                                ?.let { text -> { MaterialText(text) } },
                                        onClick = {
                                            haptics.picked()
                                            onValueChange(option)
                                            if (collapseOnSelection) expanded = false
                                        },
                                        enabled =
                                            enabled &&
                                                (optionEnabled?.invoke(option) ?: true),
                                        selected = option == value,
                                        leadingIcon =
                                            optionLeading?.let { leading ->
                                                { leading(option) }
                                            },
                                        shapes =
                                            MenuDefaults.itemShape(
                                                index = index,
                                                count = groupOptions.size,
                                            ),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        onClick = {
            haptics.menuOpened()
            expanded = true
        },
    )
}

@Composable
private fun <T> MiuixChoicePreference(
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
) {
    fun item(option: T): DropdownItem =
        DropdownItem(
            text = optionLabel(option),
            summary = optionSummary?.invoke(option),
            enabled = enabled && (optionEnabled?.invoke(option) ?: true),
            selected = option == value,
            onClick = { if (enabled) onValueChange(option) },
            icon =
                optionLeading?.let { leading ->
                    { iconModifier -> Box(modifier = iconModifier) { leading(option) } }
                },
        )

    val glass = meowGlassOverlayBackdrop
    val singleGroup = groups.singleOrNull()
    if (glass != null) {
        if (
            singleGroup != null &&
            optionSummary == null &&
            optionEnabled == null &&
            optionLeading == null &&
            collapseOnSelection
        ) {
            val selectedIndex = singleGroup.indexOf(value)
            MiuixGlassDropdownPreference(
                onSelectedIndexChange = { index ->
                    if (enabled) singleGroup.getOrNull(index)?.let(onValueChange)
                },
                items = singleGroup.map(optionLabel),
                selectedIndex = selectedIndex,
                title = title,
                backdrop = glass,
                modifier = modifier,
                enabled = enabled,
                showValue = selectedIndex >= 0,
                renderInRootScaffold = false,
                summary = summary,
            )
            return
        }

        // 分组、带副文本/图标或选完不收的下拉项：复用 OverlayCascadingListPopup 的 Glass surface。
        val haptics = rememberMeowHaptics()
        var expanded by remember { mutableStateOf(false) }
        val entries =
            groups.map { group ->
                DropdownEntry(
                    items =
                        group.map { option ->
                            DropdownItem(
                                text = optionLabel(option),
                                summary = optionSummary?.invoke(option),
                                enabled = enabled && (optionEnabled?.invoke(option) ?: true),
                                selected = option == value,
                                onClick = {
                                    if (enabled) {
                                        haptics.picked()
                                        onValueChange(option)
                                    }
                                },
                                icon =
                                    optionLeading?.let { leading ->
                                        { iconModifier -> Box(modifier = iconModifier) { leading(option) } }
                                    },
                            )
                        },
                )
            }
        val selectedLabel =
            groups
                .asSequence()
                .flatten()
                .firstOrNull { it == value }
                ?.let(optionLabel)
        val actionColor =
            if (enabled) {
                MiuixTheme.colorScheme.onSurfaceVariantActions
            } else {
                MiuixTheme.colorScheme.disabledOnSecondaryVariant
            }
        BasicComponent(
            modifier = modifier,
            title = title,
            summary = summary,
            enabled = enabled,
            onClick = {
                haptics.menuOpened()
                expanded = true
            },
            endActions = {
                if (!selectedLabel.isNullOrBlank()) {
                    MiuixText(
                        text = selectedLabel,
                        modifier = Modifier.padding(end = 8.dp).weight(1f, fill = false),
                        color = actionColor,
                        style = MeowTheme.typography.value,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End,
                    )
                }
                DropdownArrowEndAction(actionColor = actionColor)
                OverlayCascadingListPopup(
                    show = expanded,
                    surface = glassSurface(glass, GlassPopupDefaults.visuals()),
                    entries = entries,
                    onDismissRequest = { expanded = false },
                    renderInRootScaffold = false,
                    collapseOnSelection = collapseOnSelection,
                )
            },
        )
        return
    }

    // 单组和分组共用原生 entries 入口：只由选项回调提交，避免索引回调重复写入。
    MiuixWindowSpinnerPreference(
        entries = groups.map { group -> DropdownEntry(items = group.map(::item)) },
        title = title,
        modifier = modifier,
        summary = summary,
        enabled = enabled,
        collapseOnSelection = collapseOnSelection,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MaterialPreferenceRow(
    title: String,
    modifier: Modifier,
    summary: String?,
    value: String? = null,
    enabled: Boolean,
    navigation: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)?,
) {
    val supportingContent: (@Composable () -> Unit)? =
        summary?.takeIf(String::isNotBlank)?.let { text ->
            { MaterialPreferenceSupportingText(text) }
        }
    val headline: @Composable () -> Unit = {
        MaterialPreferenceHeadline(
            text = title,
            hasSupportingContent = !summary.isNullOrBlank(),
        )
    }
    val trailingContent = materialTrailingContent(value, trailing, navigation)
    if (onClick == null) {
        MaterialSegmentedListItem(
            shapes = materialPreferenceItemShapes(),
            modifier = modifier.fillMaxWidth(),
            enabled = enabled,
            leadingContent = leading,
            trailingContent = trailingContent,
            supportingContent = supportingContent,
            verticalAlignment = Alignment.CenterVertically,
            colors = materialPreferenceItemColors(),
            content = headline,
        )
    } else {
        MaterialSegmentedListItem(
            onClick = onClick,
            shapes = materialPreferenceItemShapes(),
            modifier = modifier.fillMaxWidth(),
            enabled = enabled,
            leadingContent = leading,
            trailingContent = trailingContent,
            supportingContent = supportingContent,
            verticalAlignment = Alignment.CenterVertically,
            colors = materialPreferenceItemColors(),
            content = headline,
        )
    }
}

@Composable
private fun MiuixPreferenceRow(
    title: String,
    modifier: Modifier,
    summary: String?,
    value: String?,
    enabled: Boolean,
    navigation: Boolean,
    leading: (@Composable () -> Unit)?,
    trailing: (@Composable () -> Unit)?,
    onClick: (() -> Unit)?,
) {
    val rowModifier =
        if (onClick == null) {
            modifier
        } else {
            modifier.semantics(mergeDescendants = true) {
                role = Role.Button
                if (!enabled) disabled()
            }
        }
    val endActions: (@Composable RowScope.() -> Unit)? =
        if (value.isNullOrBlank() && trailing == null) {
            null
        } else {
            {
                value?.takeIf(String::isNotBlank)?.let {
                    MiuixText(
                        text = it,
                        color =
                            if (enabled) {
                                MiuixTheme.colorScheme.onSurfaceVariantActions
                            } else {
                                MiuixTheme.colorScheme.disabledOnSecondaryVariant
                            },
                        style = MeowTheme.typography.value,
                        maxLines = 1,
                        textAlign = TextAlign.End,
                    )
                }
                trailing?.invoke()
            }
        }
    if (navigation) {
        MiuixArrowPreference(
            title = title,
            modifier = rowModifier,
            summary = summary,
            startAction = miuixStartAction(leading),
            endActions = { endActions?.invoke(this) },
            onClick = onClick,
            enabled = enabled,
        )
    } else {
        BasicComponent(
            title = title,
            modifier = rowModifier,
            summary = summary,
            startAction = miuixStartAction(leading),
            endActions = endActions,
            onClick = onClick,
            enabled = enabled,
        )
    }
}

@Composable
private fun MiuixTogglePreferenceRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier,
    summary: String?,
    enabled: Boolean,
    leading: (@Composable () -> Unit)?,
    controlRole: Role,
    control: @Composable () -> Unit,
) {
    val haptics = rememberMeowHaptics()
    BasicComponent(
        title = title,
        summary = summary,
        modifier = modifier.semantics(mergeDescendants = true) {
            role = controlRole
            toggleableState = ToggleableState(checked)
            if (!enabled) disabled()
        },
        enabled = enabled,
        startAction = miuixStartAction(leading),
        endActions = {
            // The row owns focus and accessibility. The native switch still accepts drags.
            Box(Modifier.focusProperties { canFocus = false }.clearAndSetSemantics {}) { control() }
        },
        onClick = {
            haptics.toggled(!checked)
            onCheckedChange(!checked)
        },
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MaterialSwitchPreference(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier,
    summary: String?,
    enabled: Boolean,
    leading: (@Composable () -> Unit)?,
) {
    val haptics = rememberMeowHaptics()
    val interactionSource = remember { MutableInteractionSource() }
    val updateChecked: (Boolean) -> Unit = { newValue ->
        haptics.toggled(newValue)
        onCheckedChange(newValue)
    }

    MaterialSegmentedListItem(
        onClick = { updateChecked(!checked) },
        shapes = materialPreferenceItemShapes(),
        modifier =
            modifier
                .fillMaxWidth()
                .semantics(mergeDescendants = true) {
                    role = Role.Switch
                    toggleableState = if (checked) ToggleableState.On else ToggleableState.Off
                },
        enabled = enabled,
        leadingContent = leading,
        interactionSource = interactionSource,
        trailingContent = {
            MaterialSwitch(
                checked = checked,
                onCheckedChange = null,
                modifier = Modifier.clearAndSetSemantics {},
                enabled = enabled,
                interactionSource = interactionSource,
                colors =
                    SwitchDefaults.colors(
                        checkedIconColor = MaterialTheme.colorScheme.primary,
                        uncheckedIconColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        disabledCheckedThumbColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.38f),
                        disabledCheckedTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                        disabledCheckedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                        disabledUncheckedThumbColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.38f),
                        disabledUncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.12f),
                        disabledUncheckedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                        disabledUncheckedIconColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    ),
                thumbContent =
                    if (checked || enabled) {
                        {
                            MaterialIcon(
                                imageVector = if (checked) Icons.Filled.Check else Icons.Filled.Close,
                                contentDescription = null,
                                modifier = Modifier.size(SwitchDefaults.IconSize),
                            )
                        }
                    } else {
                        null
                    },
            )
        },
        supportingContent =
            summary?.takeIf(String::isNotBlank)?.let { text ->
                { MaterialPreferenceSupportingText(text) }
            },
        verticalAlignment = Alignment.CenterVertically,
        colors = materialPreferenceItemColors(),
    ) {
        MaterialPreferenceHeadline(
            text = title,
            hasSupportingContent = !summary.isNullOrBlank(),
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MaterialCheckboxPreference(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier,
    summary: String?,
    enabled: Boolean,
    leading: (@Composable () -> Unit)?,
) {
    val haptics = rememberMeowHaptics()
    MaterialSegmentedListItem(
        checked = checked,
        onCheckedChange = { newValue ->
            haptics.toggled(newValue)
            onCheckedChange(newValue)
        },
        shapes = materialPreferenceItemShapes(),
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        leadingContent = leading,
        trailingContent = {
            MaterialCheckbox(
                checked = checked,
                onCheckedChange = null,
                enabled = enabled,
            )
        },
        supportingContent =
            summary?.takeIf(String::isNotBlank)?.let { text ->
                { MaterialPreferenceSupportingText(text) }
            },
        verticalAlignment = Alignment.CenterVertically,
        colors = materialPreferenceItemColors(),
    ) {
        MaterialPreferenceHeadline(
            text = title,
            hasSupportingContent = !summary.isNullOrBlank(),
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MaterialSliderPreference(
    title: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier,
    summary: String?,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    enabled: Boolean,
    valueText: String,
    onValueChangeFinished: (() -> Unit)?,
    onClick: (() -> Unit)?,
    defaultValue: Float?,
    snapToDefault: Boolean,
    showSteps: Boolean,
) {
    val haptics = rememberMeowHaptics()
    val sliderHaptic = rememberSliderHaptic(value, valueRange)
    // 分档滑条已落在档上，只有连续滑条需要吸附。
    val snap: (Float) -> Float = { newValue ->
        val span = valueRange.endInclusive - valueRange.start
        if (snapToDefault && defaultValue != null && steps == 0 &&
            abs(newValue - defaultValue) <= span * SliderMagnetThreshold
        ) {
            defaultValue
        } else {
            newValue
        }
    }
    val defaultColors = MaterialSliderDefaults.colors()
    val sliderColors =
        if (showSteps) {
            defaultColors
        } else {
            defaultColors.copy(
                activeTickColor = Color.Transparent,
                inactiveTickColor = Color.Transparent,
                disabledActiveTickColor = Color.Transparent,
                disabledInactiveTickColor = Color.Transparent,
            )
        }
    val supportingContent: @Composable () -> Unit = {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = materialPreferenceInternalPadding()),
        ) {
            summary?.takeIf(String::isNotBlank)?.let {
                MaterialPreferenceSupportingText(it, bottomPadding = false)
            }
            Spacer(Modifier.height(12.dp))
            val sliderState = rememberMeowSliderState(value, steps, valueRange)
            sliderState.value = value
            MeowMaterialSlider(
                state = sliderState,
                onValueChange = { rawValue ->
                    val newValue = snap(rawValue)
                    sliderHaptic.onValueChange(newValue, valueRange, steps, defaultValue, haptics)
                    onValueChange(newValue)
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = enabled,
                onValueChangeFinished = onValueChangeFinished,
                colors = sliderColors,
                track = { state: SliderState ->
                    MaterialSliderDefaults.Track(
                        sliderState = state,
                        modifier =
                            if (defaultValue != null) {
                                Modifier.drawDefaultValueMarker(
                                    fraction =
                                        (defaultValue - valueRange.start) /
                                            (valueRange.endInclusive - valueRange.start),
                                    valueFraction = { state.coercedValueAsFraction },
                                    activeColor =
                                        if (enabled) {
                                            defaultColors.activeTickColor
                                        } else {
                                            defaultColors.disabledActiveTickColor
                                        },
                                    inactiveColor =
                                        if (enabled) {
                                            defaultColors.inactiveTickColor
                                        } else {
                                            defaultColors.disabledInactiveTickColor
                                        },
                                )
                            } else {
                                Modifier
                            },
                        enabled = enabled,
                        colors = sliderColors,
                    )
                },
            )
        }
    }
    val headline: @Composable () -> Unit = {
        // 数值文本与标题同行显示，而不是放 trailing 槽位：
        // trailing 会占满整行右侧，把下方的滑条挤得不足全宽。
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.weight(1f)) {
                MaterialPreferenceHeadline(
                    text = title,
                    hasSupportingContent = true,
                )
            }
            MaterialText(
                text = valueText,
                modifier = Modifier.padding(top = materialPreferenceInternalPadding()),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
    if (onClick != null) {
        MaterialSegmentedListItem(
            onClick = onClick,
            shapes = materialPreferenceItemShapes(),
            modifier = modifier.fillMaxWidth(),
            enabled = enabled,
            supportingContent = supportingContent,
            colors = materialPreferenceItemColors(),
            content = headline,
        )
    } else {
        MaterialSegmentedListItem(
            shapes = materialPreferenceItemShapes(),
            modifier = modifier.fillMaxWidth(),
            enabled = enabled,
            supportingContent = supportingContent,
            colors = materialPreferenceItemColors(),
            content = headline,
        )
    }
}

/** 在轨道上画默认值标记，大小同 M3 刻度点；已滑过的一侧用活动刻度色。 */
private fun Modifier.drawDefaultValueMarker(
    fraction: Float,
    valueFraction: () -> Float,
    activeColor: Color,
    inactiveColor: Color,
): Modifier =
    drawWithContent {
        drawContent()
        val rtl = layoutDirection == LayoutDirection.Rtl
        val x = (if (rtl) 1f - fraction else fraction) * size.width
        val covered = fraction <= valueFraction()
        drawCircle(
            color = if (covered) activeColor else inactiveColor,
            radius = 2.dp.toPx(),
            center = Offset(x, size.height / 2f),
        )
    }

@Composable
private fun MaterialPreferenceHeadline(
    text: String,
    hasSupportingContent: Boolean,
) {
    val padding = materialPreferenceInternalPadding()
    MaterialText(
        text = text,
        modifier =
            Modifier.padding(
                top = padding,
                bottom = if (hasSupportingContent) 0.dp else padding,
            ),
        style = MaterialTheme.typography.titleMedium,
    )
}

@Composable
private fun MaterialPreferenceSupportingText(
    text: String,
    bottomPadding: Boolean = true,
) {
    MaterialText(
        text = text,
        modifier =
            Modifier.padding(
                bottom = if (bottomPadding) materialPreferenceInternalPadding() else 0.dp,
            ),
        style = MaterialTheme.typography.bodyMedium,
    )
}

@Composable
private fun materialPreferenceInternalPadding() = (4 * LocalDensity.current.fontScale).dp

/**
 * Miuix 分支的 leading 图标与标题间距。
 * Miuix 原生 startAction 与文字几乎贴着，参考 常见设置页 的做法补 6dp 尾距；
 * Material 分支的间距由 SegmentedListItem 自身提供，不需要处理。
 */
private fun miuixStartAction(leading: (@Composable () -> Unit)?): (@Composable () -> Unit)? =
    leading?.let { icon ->
        {
            Box(modifier = Modifier.padding(end = 6.dp)) {
                icon()
            }
        }
    }

@Composable
private fun materialTrailingContent(
    value: String?,
    trailing: (@Composable () -> Unit)?,
    navigation: Boolean = false,
): (@Composable () -> Unit)? {
    if (value.isNullOrBlank() && trailing == null && !navigation) return null

    return {
        Row(verticalAlignment = Alignment.CenterVertically) {
            value?.takeIf(String::isNotBlank)?.let {
                MaterialText(
                    text = it,
                    modifier = Modifier.widthAtMostFraction(MaterialValueMaxWidthFraction),
                    style = MaterialTheme.typography.labelLarge,
                    textAlign = TextAlign.End,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (!value.isNullOrBlank() && trailing != null) {
                Spacer(Modifier.width(12.dp))
            }
            trailing?.invoke()
            if (navigation) {
                // 导航行的 > 箭头：与 miuix ArrowPreference 的右侧箭头对齐。
                MaterialIcon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** 行尾值文本最多占可用宽度的比例，取自 miuix BasicComponent 对 end 区域的上限。 */
private const val MaterialValueMaxWidthFraction = 0.6f

/** 宽度上限取可用宽度的一部分，本身只占内容宽度：长值换行，不挤掉标题。 */
private fun Modifier.widthAtMostFraction(fraction: Float): Modifier =
    layout { measurable, constraints ->
        val cap =
            if (constraints.hasBoundedWidth) {
                (constraints.maxWidth * fraction).roundToInt()
            } else {
                constraints.maxWidth
            }
        val placeable = measurable.measure(constraints.copy(minWidth = 0, maxWidth = cap))
        layout(placeable.width, placeable.height) { placeable.placeRelative(0, 0) }
    }

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun materialPreferenceItemShapes(): ListItemShapes = LocalMaterialPreferenceItemShapes.current ?: meowSegmentedItemShapes(0, 1)

/**
 * material3 的 `segmentedShapes(count = 1)` 会回退到普通 item 的 4dp 小圆角，
 * 与多项分组 16dp 的外圈圆角不一致；单项分组时统一改用外圈大圆角。
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun meowSegmentedItemShapes(
    index: Int,
    count: Int,
): ListItemShapes {
    val shapes = ListItemDefaults.segmentedShapes(index, count)
    if (count != 1) return shapes
    return shapes.copy(shape = MaterialTheme.shapes.large)
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun materialPreferenceItemColors(): ListItemColors =
    ListItemDefaults.segmentedColors(
        containerColor = MaterialTheme.colorScheme.surfaceBright,
        disabledContainerColor = MaterialTheme.colorScheme.surfaceBright,
        supportingContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    )

@Composable
internal fun MeowText(
    text: String,
    color: Color,
    style: TextStyle,
    modifier: Modifier = Modifier,
    maxLines: Int = Int.MAX_VALUE,
) {
    MaterialText(
        text = text,
        modifier = modifier,
        color = color,
        style = style,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
    )
}

/**
 * 只过渡高度，宽度立即跟随。
 *
 * [androidx.compose.animation.animateContentSize] 连宽度一起做动画，并按动画中的尺寸裁剪。
 * 外层宽度一变——侧边导航栏展开收起就是——分区会有几帧比实际窄一截：行内右侧的开关被裁掉
 * 半个，右边露出页面底色，等侧栏动画走完才一起回位。分区要的只是条目增减时那段高度过渡。
 *
 * 高度在测量后写回状态，只有真的变了才写，所以不会自激。第一次量到直接落位：没有起点可
 * 过渡，走动画会让分区从零展开一次。
 */
@Composable
internal fun Modifier.animateSectionHeight(): Modifier {
    var measured by remember { mutableIntStateOf(UnmeasuredSectionHeight) }
    val height = remember { Animatable(UnmeasuredSectionHeight, Int.VectorConverter) }
    LaunchedEffect(measured) {
        if (measured == UnmeasuredSectionHeight) return@LaunchedEffect
        if (height.value == UnmeasuredSectionHeight) {
            height.snapTo(measured)
        } else {
            height.animateTo(measured)
        }
    }
    return this
        .clipToBounds()
        .layout { measurable, constraints ->
            val placeable = measurable.measure(constraints)
            if (measured != placeable.height) measured = placeable.height
            val resolved =
                height.value.takeIf { it != UnmeasuredSectionHeight }
                    ?: placeable.height
            layout(placeable.width, resolved) { placeable.place(0, 0) }
        }
}

private const val UnmeasuredSectionHeight = -1
