package io.github.lingqiqi5211.meowui.theme.miuix.glass

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.Close
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.symbol.toImageVector

/** 玻璃顶栏与搜索栏自用的图标。 */
internal object GlassIcons {
    val back: ImageVector by lazy { MiuixIcons.Symbol.Back.toImageVector() }
    val close: ImageVector by lazy { MiuixIcons.Symbol.Close.toImageVector() }
    val search: ImageVector by lazy { MiuixIcons.Symbol.Search.toImageVector(defaultSize = 20.dp) }
}
