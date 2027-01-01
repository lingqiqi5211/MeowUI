package io.github.lingqiqi5211.meowui.theme.miuix

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.spi.MeowIconCatalog
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.Close
import top.yukonga.miuix.kmp.icon.symbol.Error
import top.yukonga.miuix.kmp.icon.symbol.Info
import top.yukonga.miuix.kmp.icon.symbol.Ok
import top.yukonga.miuix.kmp.icon.symbol.Report
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.icon.symbol.SearchBoxClear
import top.yukonga.miuix.kmp.symbol.toImageVector

internal object MiuixIconCatalog : MeowIconCatalog {
    override val confirm: ImageVector by lazy { MiuixIcons.Symbol.Ok.toImageVector() }
    override val info: ImageVector by lazy { MiuixIcons.Symbol.Info.toImageVector() }
    override val success: ImageVector get() = confirm
    override val warning: ImageVector by lazy { MiuixIcons.Symbol.Report.toImageVector() }
    override val error: ImageVector by lazy { MiuixIcons.Symbol.Error.toImageVector() }

    // 以下仅供本套件的顶栏、提示与搜索栏使用，不属于公共契约。
    val back: ImageVector by lazy { MiuixIcons.Symbol.Back.toImageVector() }
    val close: ImageVector by lazy { MiuixIcons.Symbol.Close.toImageVector() }
    val search: ImageVector by lazy { MiuixIcons.Symbol.Search.toImageVector(defaultSize = 20.dp) }
    val searchClear: ImageVector by lazy { MiuixIcons.Symbol.SearchBoxClear.toImageVector() }
}
