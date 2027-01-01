package io.github.lingqiqi5211.meowui.theme.material

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.component.MeowHaptics
import io.github.lingqiqi5211.meowui.component.MeowPreferenceSectionEntry
import io.github.lingqiqi5211.meowui.component.rememberMeowHaptics
import io.github.lingqiqi5211.meowui.spi.MeowPreferenceRenderer
import io.github.lingqiqi5211.meowui.theme.MeowDimensions
import kotlin.math.abs
import androidx.compose.material3.Button as MaterialButton
import androidx.compose.material3.Surface as MaterialSurface
import androidx.compose.material3.Text as MaterialText

/**
 * Material 3 Expressive 设置页、分段容器与设置行分发实现。
 */
internal object MaterialPreferenceRenderer : MeowPreferenceRenderer {
    override fun defaultScreenContentPadding(dimensions: MeowDimensions): PaddingValues =
        PaddingValues(
            start = dimensions.pageHorizontalPadding,
            end = dimensions.pageHorizontalPadding,
            bottom = dimensions.pageVerticalPadding,
        )

    @Composable
    override fun PreferenceScreen(
        modifier: Modifier,
        mergedPadding: PaddingValues,
        content: @Composable ColumnScope.() -> Unit,
    ) {
        val scrollState = rememberScrollState()
        val haptics = rememberMeowHaptics()
        val scrollEndHaptic = remember(haptics) { MaterialScrollEndHapticConnection(haptics) }
        Column(
            modifier =
                modifier
                    .nestedScroll(scrollEndHaptic)
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(mergedPadding),
            verticalArrangement = Arrangement.spacedBy(13.dp),
            content = content,
        )
    }

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    @Composable
    override fun PreferenceSection(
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
                modifier = Modifier.animateMaterialSectionHeight(),
                verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
            ) {
                entries.forEachIndexed { index, entry ->
                    key(entry.id) {
                        val shapes = meowSegmentedItemShapes(index, entries.size)
                        CompositionLocalProvider(
                            LocalMaterialPreferenceItemShapes provides shapes,
                        ) {
                            if (entry.container) {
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
    override fun PreferenceSectionHeader(
        title: String,
        modifier: Modifier,
    ) {
        MaterialText(
            text = title,
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.titleSmall,
            modifier = modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
        )
    }

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    @Composable
    override fun PreferenceItemContainer(
        index: Int,
        count: Int,
        modifier: Modifier,
        container: Boolean,
        content: @Composable () -> Unit,
    ) {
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

    @Composable
    override fun InfoPreference(
        title: String,
        modifier: Modifier,
        summary: String?,
        value: String?,
        leading: (@Composable () -> Unit)?,
        trailing: (@Composable () -> Unit)?,
    ) {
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
    }

    @Composable
    override fun ActionPreference(
        title: String,
        modifier: Modifier,
        summary: String?,
        value: String?,
        enabled: Boolean,
        navigation: Boolean,
        leading: (@Composable () -> Unit)?,
        trailing: (@Composable () -> Unit)?,
        onClick: () -> Unit,
    ) {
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
    }

    @Composable
    override fun SwitchPreference(
        title: String,
        checked: Boolean,
        onCheckedChange: (Boolean) -> Unit,
        modifier: Modifier,
        summary: String?,
        enabled: Boolean,
        leading: (@Composable () -> Unit)?,
    ) {
        MaterialSwitchPreferenceImpl(
            title = title,
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier,
            summary = summary,
            enabled = enabled,
            leading = leading,
        )
    }

    @Composable
    override fun CheckboxPreference(
        title: String,
        checked: Boolean,
        onCheckedChange: (Boolean) -> Unit,
        modifier: Modifier,
        summary: String?,
        enabled: Boolean,
        leading: (@Composable () -> Unit)?,
    ) {
        MaterialCheckboxPreferenceImpl(
            title = title,
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier,
            summary = summary,
            enabled = enabled,
            leading = leading,
        )
    }

    @Composable
    override fun SliderPreference(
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
    ) {
        MaterialSliderPreferenceImpl(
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
    }

    @Composable
    override fun <T> PopupPreference(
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
        MaterialChoicePreferenceImpl(
            title = title,
            value = value,
            groups = groups,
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
    }

    @Composable
    override fun Button(
        text: String,
        onClick: () -> Unit,
        modifier: Modifier,
        enabled: Boolean,
    ) {
        MaterialButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
        ) {
            MaterialText(text)
        }
    }
}

@Composable
private fun Modifier.animateMaterialSectionHeight(): Modifier {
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

/**
 * 纯 Compose 实现的列表惯性滚动到顶/底触觉反馈（零 `miuix-ui` 依赖）。
 */
private class MaterialScrollEndHapticConnection(
    private val haptics: MeowHaptics,
) : NestedScrollConnection {
    private enum class BoundaryState {
        Idle,
        TopHit,
        BottomHit,
    }

    private var state = BoundaryState.Idle

    override fun onPreScroll(
        available: Offset,
        source: NestedScrollSource,
    ): Offset {
        if (state == BoundaryState.TopHit && available.y < -PreScrollResetThreshold) {
            state = BoundaryState.Idle
        } else if (state == BoundaryState.BottomHit && available.y > PreScrollResetThreshold) {
            state = BoundaryState.Idle
        }
        return Offset.Zero
    }

    override suspend fun onPostFling(
        consumed: Velocity,
        available: Velocity,
    ): Velocity {
        if (abs(consumed.y) >= PostFlingConsumedVelocityThreshold) {
            if (available.y > PostFlingAvailableVelocityThreshold && state != BoundaryState.TopHit) {
                haptics.tick()
                state = BoundaryState.TopHit
            } else if (available.y < -PostFlingAvailableVelocityThreshold && state != BoundaryState.BottomHit) {
                haptics.tick()
                state = BoundaryState.BottomHit
            }
        }
        return Velocity.Zero
    }
}

private const val UnmeasuredSectionHeight = -1
private const val PreScrollResetThreshold = 1.0f
private const val PostFlingAvailableVelocityThreshold = 1.0f
private const val PostFlingConsumedVelocityThreshold = 25.0f
