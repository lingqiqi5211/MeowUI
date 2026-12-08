package io.github.lingqiqi5211.meowui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.theme.MeowStyleContent
import io.github.lingqiqi5211.meowui.theme.MeowTheme
import top.yukonga.miuix.kmp.theme.MiuixTheme
import androidx.compose.material3.FilledTonalButton as MaterialFilledTonalButton
import androidx.compose.material3.Icon as MaterialIcon
import androidx.compose.material3.Text as MaterialText
import top.yukonga.miuix.kmp.basic.Button as MiuixButton
import top.yukonga.miuix.kmp.basic.Text as MiuixText

/**
 * 空态或加载失败占位视图，适用于规则列表、日志页、应用列表或搜索无结果场景。
 *
 * - Material 3 Expressive：居中展示圆形 tonal 图标徽标、标题、说明与可选按钮。
 * - Miuix：遵循 HyperOS 列表空态习惯，以克制的居中文字与可选按钮为主，不借用 Material 实心圆徽标。
 *
 * [actionText] 非 null 时必须提供 [onAction]；[actionModifier] 仅作用于操作按钮。
 */
@Composable
fun MeowEmptyState(
    title: String,
    modifier: Modifier = Modifier,
    message: String? = null,
    icon: ImageVector? = null,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    actionModifier: Modifier = Modifier,
) {
    require(actionText == null || onAction != null) {
        "onAction is required when actionText is provided"
    }
    val resolvedMessage = message?.takeIf(String::isNotBlank)

    MeowStyleContent(
        materialExpressive = {
            Column(
                modifier =
                    modifier
                        .fillMaxWidth()
                        .padding(horizontal = EmptyStateHorizontalPadding, vertical = EmptyStateVerticalPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                icon?.let {
                    Box(
                        modifier =
                            Modifier
                                .size(EmptyStateBadgeSize)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        MaterialIcon(
                            imageVector = it,
                            contentDescription = null,
                            modifier = Modifier.size(EmptyStateIconSize),
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                    Spacer(Modifier.height(EmptyStateIconSpacing))
                }
                MaterialText(
                    text = title,
                    modifier = Modifier.widthIn(max = EmptyStateMaxTextWidth),
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
                resolvedMessage?.let {
                    Spacer(Modifier.height(EmptyStateTextSpacing))
                    MaterialText(
                        text = it,
                        modifier = Modifier.widthIn(max = EmptyStateMaxTextWidth),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                    )
                }
                if (actionText != null) {
                    Spacer(Modifier.height(EmptyStateActionSpacing))
                    MaterialFilledTonalButton(
                        onClick = onAction!!,
                        modifier = actionModifier,
                    ) {
                        MaterialText(actionText)
                    }
                }
            }
        },
        miuix = {
            Column(
                modifier =
                    modifier
                        .fillMaxWidth()
                        .padding(horizontal = EmptyStateHorizontalPadding, vertical = EmptyStateVerticalPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                MiuixText(
                    text = title,
                    modifier = Modifier.widthIn(max = EmptyStateMaxTextWidth),
                    color = MiuixTheme.colorScheme.onSurface,
                    style = MeowTheme.typography.title,
                    textAlign = TextAlign.Center,
                )
                resolvedMessage?.let {
                    Spacer(Modifier.height(EmptyStateTextSpacing))
                    MiuixText(
                        text = it,
                        modifier = Modifier.widthIn(max = EmptyStateMaxTextWidth),
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        style = MeowTheme.typography.summary,
                        textAlign = TextAlign.Center,
                    )
                }
                if (actionText != null) {
                    Spacer(Modifier.height(EmptyStateActionSpacing))
                    MiuixButton(
                        onClick = onAction!!,
                        modifier = actionModifier,
                    ) {
                        MiuixText(
                            text = actionText,
                            style = MeowTheme.typography.button,
                        )
                    }
                }
            }
        },
    )
}

private val EmptyStateHorizontalPadding = 24.dp
private val EmptyStateVerticalPadding = 32.dp
private val EmptyStateBadgeSize = 72.dp
private val EmptyStateIconSize = 32.dp
private val EmptyStateIconSpacing = 16.dp
private val EmptyStateTextSpacing = 6.dp
private val EmptyStateActionSpacing = 16.dp
private val EmptyStateMaxTextWidth = 320.dp
