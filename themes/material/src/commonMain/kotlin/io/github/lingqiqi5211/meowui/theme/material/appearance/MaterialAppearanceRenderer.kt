package io.github.lingqiqi5211.meowui.theme.material.appearance

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon as MaterialIcon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text as MaterialText
import androidx.compose.material3.ToggleButton as MaterialToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.spi.MeowAppearancePreviewState
import io.github.lingqiqi5211.meowui.spi.MeowAppearanceRenderer
import io.github.lingqiqi5211.meowui.spi.MeowColorSwatch
import io.github.lingqiqi5211.meowui.spi.MeowColorSwatchKind
import io.github.lingqiqi5211.meowui.spi.MeowSwatchLayout
import io.github.lingqiqi5211.meowui.theme.MeowThemeMode

/** Material 3 Expressive 外观页：tonal 预览舞台、带图标的连接按钮组与三色拼盘色票。 */
internal object MaterialAppearanceRenderer : MeowAppearanceRenderer {
    override val swatchLayout: MeowSwatchLayout =
        MeowSwatchLayout(
            minSize = 56.dp,
            maxSize = 72.dp,
            spacing = 6.dp,
            horizontalPadding = 12.dp,
            topPadding = 12.dp,
            bottomPadding = 12.dp,
            visibleCount = 5.4f,
        )

    @Composable
    override fun Preview(
        state: MeowAppearancePreviewState,
        modifier: Modifier,
    ) {
        Box(
            modifier =
                modifier
                    .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(28.dp))
                    .padding(horizontal = 16.dp, vertical = 18.dp),
        ) {
            MaterialPreviewDevice(state)
        }
    }

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    @Composable
    override fun ThemeModeSelector(
        selected: MeowThemeMode,
        label: (MeowThemeMode) -> String,
        onSelect: (MeowThemeMode) -> Unit,
        modifier: Modifier,
    ) {
        val modes = MeowThemeMode.entries
        Row(
            modifier = modifier.selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
        ) {
            modes.forEachIndexed { index, mode ->
                MaterialToggleButton(
                    checked = mode == selected,
                    onCheckedChange = { checked -> if (checked) onSelect(mode) },
                    modifier =
                        Modifier
                            .weight(1f)
                            .height(56.dp)
                            .semantics { role = Role.RadioButton },
                    colors = ToggleButtonDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceBright),
                    shapes =
                        when (index) {
                            0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                            modes.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                            else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                        },
                    contentPadding = PaddingValues(horizontal = 6.dp),
                ) {
                    MaterialIcon(mode.icon, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    MaterialText(label(mode), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }

    @Composable
    override fun ColorSwatch(
        swatch: MeowColorSwatch,
        modifier: Modifier,
    ) {
        val selection by animateFloatAsState(
            targetValue = if (swatch.selected) 1f else 0f,
            label = "materialSwatchSelection",
        )
        val accent = MaterialTheme.colorScheme.primary
        val colors = swatch.colors
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .matchParentSize()
                    .graphicsLayer { alpha = selection }
                    .border(3.dp, accent, CircleShape),
            )
            Canvas(Modifier.matchParentSize().padding(4.dp)) {
                // 选中时拼盘向内收 2dp，与外圈拉开间隙。
                val inset = 2.dp.toPx() * selection
                val diameter = this.size.minDimension - inset * 2
                val topLeft = Offset(inset, inset)
                val arcSize = Size(diameter, diameter)
                if (swatch.kind == MeowColorSwatchKind.Custom) {
                    drawArc(CustomSwatchBrush, 0f, 360f, true, topLeft, arcSize)
                } else {
                    drawArc(colors.primaryContainer, 180f, 180f, true, topLeft, arcSize)
                    drawArc(colors.secondaryContainer, 90f, 90f, true, topLeft, arcSize)
                    drawArc(colors.tertiaryContainer, 0f, 90f, true, topLeft, arcSize)
                }
            }
            swatch.icon?.let { icon ->
                SwatchBadge(
                    icon = icon,
                    container = colors.surfaceContainer,
                    content = colors.primary,
                    modifier = Modifier.graphicsLayer { alpha = 1f - selection },
                )
            }
            val custom = swatch.kind == MeowColorSwatchKind.Custom
            SwatchBadge(
                icon = Icons.Rounded.Check,
                container = if (custom) swatch.seed else accent,
                content =
                    when {
                        !custom -> MaterialTheme.colorScheme.onPrimary
                        swatch.seed.luminance() > 0.5f -> Color.Black
                        else -> Color.White
                    },
                modifier =
                    Modifier.graphicsLayer {
                        alpha = selection
                        scaleX = 0.8f + 0.2f * selection
                        scaleY = 0.8f + 0.2f * selection
                    },
            )
        }
    }

    @Composable
    override fun SeedColorEditor(
        color: Color,
        onColorChange: (Color) -> Unit,
        modifier: Modifier,
        fallback: @Composable () -> Unit,
    ) = fallback()
}

@Composable
private fun SwatchBadge(
    icon: ImageVector,
    container: Color,
    content: Color,
    modifier: Modifier,
) {
    Box(
        modifier = modifier.size(24.dp).background(container, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        MaterialIcon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = content)
    }
}

private val MeowThemeMode.icon: ImageVector
    get() =
        when (this) {
            MeowThemeMode.System -> Icons.Rounded.BrightnessAuto
            MeowThemeMode.Light -> Icons.Rounded.LightMode
            MeowThemeMode.Dark -> Icons.Rounded.DarkMode
        }

private val CustomSwatchBrush =
    Brush.sweepGradient(
        listOf(
            Color(0xFFE57373),
            Color(0xFFFFD54F),
            Color(0xFF81C784),
            Color(0xFF4DD0E1),
            Color(0xFF7986CB),
            Color(0xFFBA68C8),
            Color(0xFFE57373),
        ),
    )
