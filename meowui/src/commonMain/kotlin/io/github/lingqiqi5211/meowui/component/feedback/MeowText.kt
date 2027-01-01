package io.github.lingqiqi5211.meowui.component

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import io.github.lingqiqi5211.meowui.theme.LocalMeowContentColor
import io.github.lingqiqi5211.meowui.theme.LocalMeowTextStyle
import io.github.lingqiqi5211.meowui.theme.MeowTheme

/**
 * 跨主题统一的轻量文本组件。
 *
 * 自动继承当前主题或外层容器（如 [MeowTip]、[MeowCard]）注入的 [LocalMeowTextStyle] 与 [LocalMeowContentColor]，
 * 调用侧无需直接引入 `androidx.compose.material3.Text` 或 `top.yukonga.miuix.kmp.basic.Text`。
 */
@Composable
fun MeowText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    style: TextStyle = LocalMeowTextStyle.current,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
) {
    val textColor =
        color.takeOrElse {
            style.color.takeOrElse {
                LocalMeowContentColor.current.takeOrElse { MeowTheme.colors.onSurface }
            }
        }
    BasicText(
        text = text,
        modifier = modifier,
        style = style.copy(color = textColor),
        maxLines = maxLines,
        overflow = overflow,
        onTextLayout = onTextLayout,
    )
}
