package io.github.lingqiqi5211.meowui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.lingqiqi5211.meowui.theme.MeowStyleContent
import io.github.lingqiqi5211.meowui.theme.MeowTheme
import top.yukonga.miuix.kmp.theme.MiuixTheme
import androidx.compose.material3.ButtonDefaults as MaterialButtonDefaults
import androidx.compose.material3.Icon as MaterialIcon
import androidx.compose.material3.IconButton as MaterialIconButton
import androidx.compose.material3.LocalContentColor as MaterialLocalContentColor
import androidx.compose.material3.Surface as MaterialSurface
import androidx.compose.material3.Text as MaterialText
import androidx.compose.material3.TextButton as MaterialTextButton
import top.yukonga.miuix.kmp.basic.ButtonDefaults as MiuixButtonDefaults
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.CardColors as MiuixCardColors
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.IconButton as MiuixIconButton
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.basic.TextButton as MiuixTextButton
import top.yukonga.miuix.kmp.theme.LocalContentColor as MiuixLocalContentColor

enum class MeowTipStyle {
    Info,
    Success,
    Warning,
    Error,
}

/**
 * 页面内提示。纯文字使用 [message]；多段说明、列表或强调文字使用内容槽重载。
 *
 * [icon] 为 null 时采用 [style] 对应图标；[showIcon] 为 false 时不占用图标空间。
 * [actionText] 非 null 时必须提供 [onAction]，操作按钮始终在正文下方。
 *
 * [onDismissRequest] 非 null 时显示关闭按钮，且必须提供非空的、本地化的
 * [dismissContentDescription]。关闭只通知调用侧，不自行隐藏，不读写任何存储；
 * 是否展示、是否需要确认以及是否持久化均由调用侧决定。
 */
@Composable
fun MeowTip(
    message: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    style: MeowTipStyle = MeowTipStyle.Info,
    icon: ImageVector? = null,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    actionModifier: Modifier = Modifier,
    showIcon: Boolean = true,
    onDismissRequest: (() -> Unit)? = null,
    dismissContentDescription: String? = null,
) {
    MeowTip(
        modifier = modifier,
        title = title,
        style = style,
        icon = icon,
        actionText = actionText,
        onAction = onAction,
        actionModifier = actionModifier,
        showIcon = showIcon,
        onDismissRequest = onDismissRequest,
        dismissContentDescription = dismissContentDescription,
    ) {
        MeowStyleContent(
            materialExpressive = { MaterialText(message) },
            miuix = {
                MiuixText(
                    text = message,
                    style = MeowTheme.typography.summary,
                )
            },
        )
    }
}

/**
 * 带结构化正文的页面内提示。[content] 可以组合多段文字或其他内容，组件不解析 Markdown。
 *
 * 正文提供两套风格的内容色，以及适配当前风格的 Material `LocalTextStyle`；
 * 使用 Compose Material `Text` 无需自行分支。`BasicText` 不读取这些默认值，需显式设置样式。
 * Material 采用侧边图标徽标与文本列，Miuix 采用原生卡片、标题行与全宽正文。
 *
 * [icon] 为 null 时使用语义图标；[showIcon] 可隐藏图标。
 * [actionText] 必须与 [onAction] 配合；[actionModifier] 只应用到操作按钮。
 * [onDismissRequest] 仅发出关闭请求，要求非空的 [dismissContentDescription]。
 * 显隐状态、确认弹窗和持久化均由调用侧持有，两种风格遵循同一规则。
 */
@Composable
fun MeowTip(
    modifier: Modifier = Modifier,
    title: String? = null,
    style: MeowTipStyle = MeowTipStyle.Info,
    icon: ImageVector? = null,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    actionModifier: Modifier = Modifier,
    showIcon: Boolean = true,
    onDismissRequest: (() -> Unit)? = null,
    dismissContentDescription: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    require(actionText == null || onAction != null) {
        "onAction is required when actionText is provided"
    }
    require(onDismissRequest == null || !dismissContentDescription.isNullOrBlank()) {
        "dismissContentDescription is required when onDismissRequest is provided"
    }
    val resolvedIcon = if (showIcon) icon ?: style.defaultIcon() else null
    val resolvedTitle = title?.takeIf(String::isNotBlank)

    MeowStyleContent(
        materialExpressive = {
            val (containerColor, contentColor) = materialTipColors(style)
            MaterialSurface(
                modifier = modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                color = containerColor,
                contentColor = contentColor,
            ) {
                Row(modifier = Modifier.padding(TipPadding)) {
                    resolvedIcon?.let {
                        Box(
                            modifier =
                                Modifier
                                    .size(TipMaterialBadgeSize)
                                    .clip(CircleShape)
                                    .background(contentColor.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            MaterialIcon(
                                imageVector = it,
                                contentDescription = null,
                                modifier = Modifier.size(TipIconSize),
                                tint = contentColor,
                            )
                        }
                        Spacer(Modifier.width(TipIconSpacing))
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(TipContentSpacing),
                    ) {
                        if (resolvedTitle != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                MaterialText(
                                    text = resolvedTitle,
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                if (onDismissRequest != null) {
                                    MaterialTipCloseButton(
                                        onClick = onDismissRequest,
                                        contentDescription = dismissContentDescription!!,
                                        tint = contentColor,
                                    )
                                }
                            }
                            TipBody(
                                color = contentColor.copy(alpha = 0.90f),
                                textStyle = MaterialTheme.typography.bodyMedium,
                                content = content,
                            )
                        } else if (onDismissRequest != null) {
                            Row(verticalAlignment = Alignment.Top) {
                                Box(
                                    modifier =
                                        Modifier
                                            .weight(1f)
                                            .padding(top = TipUntitledBodyTopOffset),
                                ) {
                                    TipBody(
                                        color = contentColor.copy(alpha = 0.90f),
                                        textStyle = MaterialTheme.typography.bodyMedium,
                                        content = content,
                                    )
                                }
                                MaterialTipCloseButton(
                                    onClick = onDismissRequest,
                                    contentDescription = dismissContentDescription!!,
                                    tint = contentColor,
                                )
                            }
                        } else {
                            TipBody(
                                color = contentColor.copy(alpha = 0.90f),
                                textStyle = MaterialTheme.typography.bodyMedium,
                                content = content,
                            )
                        }
                        if (actionText != null) {
                            MaterialTextButton(
                                onClick = onAction!!,
                                modifier = actionModifier.align(Alignment.End),
                                colors =
                                    MaterialButtonDefaults.textButtonColors(
                                        contentColor = contentColor,
                                    ),
                            ) {
                                MaterialText(actionText)
                            }
                        }
                    }
                }
            }
        },
        miuix = {
            val colors = miuixTipColors(style)
            MiuixCard(
                modifier = modifier.fillMaxWidth(),
                insideMargin = TipPadding,
                colors =
                    MiuixCardColors(
                        color = colors.container,
                        contentColor = colors.content,
                    ),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(TipContentSpacing)) {
                    if (resolvedIcon != null || resolvedTitle != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            resolvedIcon?.let {
                                MiuixIcon(
                                    imageVector = it,
                                    contentDescription = null,
                                    modifier = Modifier.size(TipIconSize),
                                    tint = colors.accent,
                                )
                                Spacer(Modifier.width(TipIconSpacing))
                            }
                            if (resolvedTitle != null) {
                                MiuixText(
                                    text = resolvedTitle,
                                    modifier = Modifier.weight(1f),
                                    color = colors.content,
                                    style = MeowTheme.typography.title,
                                )
                            } else {
                                Spacer(Modifier.weight(1f))
                            }
                            if (onDismissRequest != null) {
                                MiuixTipCloseButton(
                                    onClick = onDismissRequest,
                                    contentDescription = dismissContentDescription!!,
                                    tint = colors.content,
                                )
                            }
                        }
                        TipBody(
                            color = colors.body,
                            textStyle = MeowTheme.typography.summary,
                            content = content,
                        )
                    } else if (onDismissRequest != null) {
                        Row(verticalAlignment = Alignment.Top) {
                            Box(
                                modifier =
                                    Modifier
                                        .weight(1f)
                                        .padding(top = TipUntitledBodyTopOffset),
                            ) {
                                TipBody(
                                    color = colors.body,
                                    textStyle = MeowTheme.typography.summary,
                                    content = content,
                                )
                            }
                            MiuixTipCloseButton(
                                onClick = onDismissRequest,
                                contentDescription = dismissContentDescription!!,
                                tint = colors.content,
                            )
                        }
                    } else {
                        TipBody(
                            color = colors.body,
                            textStyle = MeowTheme.typography.summary,
                            content = content,
                        )
                    }
                    if (actionText != null) {
                        MiuixTextButton(
                            text = actionText,
                            onClick = onAction!!,
                            modifier = actionModifier.align(Alignment.End),
                            cornerRadius = 8.dp,
                            minWidth = 0.dp,
                            minHeight = 32.dp,
                            insideMargin = TipMiuixActionPadding,
                            colors =
                                MiuixButtonDefaults.textButtonColors(
                                    color = Color.Transparent,
                                    disabledColor = Color.Transparent,
                                    textColor = colors.accent,
                                ),
                            textStyle = MeowTheme.typography.title.copy(fontSize = 14.sp),
                        )
                    }
                }
            }
        },
    )
}

@Composable
private fun MaterialTipCloseButton(
    onClick: () -> Unit,
    contentDescription: String,
    tint: Color,
) {
    MaterialIconButton(
        onClick = onClick,
        modifier = Modifier.size(TipCloseButtonSize),
    ) {
        MaterialIcon(
            imageVector = MeowIcons.Remove,
            contentDescription = contentDescription,
            modifier = Modifier.size(TipCloseIconSize),
            tint = tint.copy(alpha = 0.80f),
        )
    }
}

@Composable
private fun MiuixTipCloseButton(
    onClick: () -> Unit,
    contentDescription: String,
    tint: Color,
) {
    MiuixIconButton(
        onClick = onClick,
        modifier = Modifier.size(TipCloseButtonSize),
    ) {
        MiuixIcon(
            imageVector = MeowIcons.Remove,
            contentDescription = contentDescription,
            modifier = Modifier.size(TipCloseIconSize),
            tint = tint.copy(alpha = 0.80f),
        )
    }
}

@Composable
private fun TipBody(
    color: Color,
    textStyle: TextStyle,
    content: @Composable ColumnScope.() -> Unit,
) {
    CompositionLocalProvider(
        MaterialLocalContentColor provides color,
        MiuixLocalContentColor provides color,
        LocalTextStyle provides textStyle.copy(color = Color.Unspecified),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(TipContentSpacing),
            content = content,
        )
    }
}

@Composable
private fun materialTipColors(style: MeowTipStyle): Pair<Color, Color> =
    when (style) {
        MeowTipStyle.Info -> {
            MaterialTheme.colorScheme.primaryContainer to
                MaterialTheme.colorScheme.onPrimaryContainer
        }

        MeowTipStyle.Success -> {
            MaterialTheme.colorScheme.tertiaryContainer to
                MaterialTheme.colorScheme.onTertiaryContainer
        }

        MeowTipStyle.Warning -> {
            MaterialTheme.colorScheme.secondaryContainer to
                MaterialTheme.colorScheme.onSecondaryContainer
        }

        MeowTipStyle.Error -> {
            MaterialTheme.colorScheme.errorContainer to
                MaterialTheme.colorScheme.onErrorContainer
        }
    }

private data class MiuixTipColors(
    val container: Color,
    val content: Color,
    val body: Color,
    val accent: Color,
)

@Composable
private fun miuixTipColors(style: MeowTipStyle): MiuixTipColors {
    val colors = MiuixTheme.colorScheme
    return when (style) {
        MeowTipStyle.Info -> {
            MiuixTipColors(
                container = colors.surfaceContainer,
                content = colors.onSurface,
                body = colors.onSurfaceVariantSummary,
                accent = colors.primary,
            )
        }

        MeowTipStyle.Success -> {
            MiuixTipColors(
                container = colors.primaryContainer,
                content = colors.onPrimaryContainer,
                body = colors.onPrimaryContainer,
                accent = colors.onPrimaryContainer,
            )
        }

        // Miuix 没有独立的 warning 色对，采用其 secondaryVariant 表面，
        // 由警告图标和调用侧文案表达语义，不额外硬编码黄/棕色板。
        MeowTipStyle.Warning -> {
            MiuixTipColors(
                container = colors.secondaryVariant,
                content = colors.onSecondaryVariant,
                body = colors.onSecondaryVariant,
                accent = colors.onSecondaryVariant,
            )
        }

        MeowTipStyle.Error -> {
            MiuixTipColors(
                container = colors.errorContainer,
                content = colors.onErrorContainer,
                body = colors.onErrorContainer,
                accent = colors.onErrorContainer,
            )
        }
    }
}

@Composable
@ReadOnlyComposable
private fun MeowTipStyle.defaultIcon(): ImageVector =
    when (this) {
        MeowTipStyle.Info -> MeowIcons.Info
        MeowTipStyle.Success -> MeowIcons.Success
        MeowTipStyle.Warning -> MeowIcons.Warning
        MeowTipStyle.Error -> MeowIcons.Error
    }

private val TipPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp)
private val TipContentSpacing = 6.dp
private val TipUntitledBodyTopOffset = 4.dp
private val TipIconSpacing = 12.dp
private val TipMaterialBadgeSize = 36.dp
private val TipIconSize = 20.dp
private val TipCloseButtonSize = 36.dp
private val TipCloseIconSize = 18.dp
private val TipMiuixActionPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
