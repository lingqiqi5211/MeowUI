package io.github.lingqiqi5211.meowui.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import io.github.lingqiqi5211.meowui.core.MeowUiStyle
import io.github.lingqiqi5211.meowui.theme.MeowStyleContent
import io.github.lingqiqi5211.meowui.theme.MeowTheme
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Add
import top.yukonga.miuix.kmp.icon.symbol.AddFolder
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.Close1
import top.yukonga.miuix.kmp.icon.symbol.Close2
import top.yukonga.miuix.kmp.icon.symbol.Copy
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.icon.symbol.File
import top.yukonga.miuix.kmp.icon.symbol.Filter
import top.yukonga.miuix.kmp.icon.symbol.Folder
import top.yukonga.miuix.kmp.icon.symbol.GridView
import top.yukonga.miuix.kmp.icon.symbol.Info
import top.yukonga.miuix.kmp.icon.symbol.Layers
import top.yukonga.miuix.kmp.icon.symbol.Next
import top.yukonga.miuix.kmp.icon.symbol.Ok
import top.yukonga.miuix.kmp.icon.symbol.Refresh
import top.yukonga.miuix.kmp.icon.symbol.Report
import top.yukonga.miuix.kmp.icon.symbol.Settings
import top.yukonga.miuix.kmp.icon.symbol.Share
import top.yukonga.miuix.kmp.icon.symbol.Sort1
import top.yukonga.miuix.kmp.icon.symbol.Tune
import top.yukonga.miuix.kmp.symbol.SymbolWeights
import top.yukonga.miuix.kmp.symbol.toImageVector
import androidx.compose.material3.Icon as MaterialIcon
import androidx.compose.material3.LocalContentColor as MaterialLocalContentColor
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.theme.LocalContentColor as MiuixLocalContentColor

/**
 * 「点进去」的行尾箭头，取当前风格自己的那一个。
 *
 * 偏好行（[MeowActionPreference] 的 `navigation`）自己会画箭头；这个是给数据列表里手写的
 * 行用的——那种行的构成由业务决定，走不了偏好行，但箭头不该因此退回某一套风格的图标。
 */
@Composable
fun MeowNavigateIcon(
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    tint: Color = Color.Unspecified,
) {
    MeowStyleIcon(
        material = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
        miuix = { MiuixSymbolVectors.Next },
        modifier = modifier,
        contentDescription = contentDescription,
        tint = tint,
    )
}

/**
 * 文件夹图标。文件列表在两套风格下各有各的画法，Material 用 M3 的实心文件夹，Miuix 用
 * miuix 自己那套线性图标——混用会让同一个列表看着来自两个应用。
 */
@Composable
fun MeowFolderIcon(
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    tint: Color = Color.Unspecified,
) {
    MeowStyleIcon(
        material = Icons.Rounded.Folder,
        miuix = { MiuixSymbolVectors.Folder },
        modifier = modifier,
        contentDescription = contentDescription,
        tint = tint,
    )
}

/** 文件图标，与 [MeowFolderIcon] 成对。 */
@Composable
fun MeowFileIcon(
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    tint: Color = Color.Unspecified,
) {
    MeowStyleIcon(
        material = Icons.Rounded.Description,
        miuix = { MiuixSymbolVectors.File },
        modifier = modifier,
        contentDescription = contentDescription,
        tint = tint,
    )
}

/** 排序图标，给顶栏的排序入口用。 */
@Composable
fun MeowSortIcon(
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    tint: Color = Color.Unspecified,
) {
    MeowStyleIcon(
        material = Icons.AutoMirrored.Rounded.Sort,
        miuix = { MiuixSymbolVectors.Sort },
        modifier = modifier,
        contentDescription = contentDescription,
        tint = tint,
    )
}

/**
 * 按当前风格解析的语义图标集。
 *
 * 顶栏动作、底栏与提示组件统一接收 `ImageVector`，这里按当前风格返回对应的 Material 或 Miuix
 * 矢量，避免在 Miuix 界面里混入 Material 图标。Miuix 矢量按需惰性读取，Material 风格下不触发构建。
 */
object MeowIcons {
    // 常用动作

    /** 新增/添加。 */
    val Add: ImageVector
        @Composable @ReadOnlyComposable
        get() = byStyle(Icons.Rounded.Add) { MiuixSymbolVectors.Add }

    /** 返回上一步——页内的一步，不是页面级返回（那个由顶栏自己画）。 */
    val Back: ImageVector
        @Composable @ReadOnlyComposable
        get() = byStyle(Icons.AutoMirrored.Rounded.ArrowBack) { MiuixSymbolVectors.Back }

    /** 确认/提交，常用于顶栏右上角。 */
    val Confirm: ImageVector
        @Composable @ReadOnlyComposable
        get() = byStyle(Icons.Rounded.Check) { MiuixSymbolVectors.Ok }

    val Copy: ImageVector
        @Composable @ReadOnlyComposable
        get() = byStyle(Icons.Rounded.ContentCopy) { MiuixSymbolVectors.Copy }

    /** 新建文件夹。 */
    val CreateFolder: ImageVector
        @Composable @ReadOnlyComposable
        get() = byStyle(Icons.Rounded.CreateNewFolder) { MiuixSymbolVectors.AddFolder }

    /** 删除。 */
    val Delete: ImageVector
        @Composable @ReadOnlyComposable
        get() = byStyle(Icons.Rounded.Delete) { MiuixSymbolVectors.Delete }

    val Filter: ImageVector
        @Composable @ReadOnlyComposable
        get() = byStyle(Icons.Rounded.FilterList) { MiuixSymbolVectors.Filter }

    /** 选项/调节，多用于顶栏的设置类菜单入口。 */
    val Options: ImageVector
        @Composable @ReadOnlyComposable
        get() = byStyle(Icons.Rounded.Tune) { MiuixSymbolVectors.Tune }

    val Refresh: ImageVector
        @Composable @ReadOnlyComposable
        get() = byStyle(Icons.Rounded.Refresh) { MiuixSymbolVectors.Refresh }

    /** 关闭或从列表里移除一项。 */
    val Remove: ImageVector
        @Composable @ReadOnlyComposable
        get() = byStyle(Icons.Rounded.Close) { MiuixSymbolVectors.Close }

    val Share: ImageVector
        @Composable @ReadOnlyComposable
        get() = byStyle(Icons.Rounded.Share) { MiuixSymbolVectors.Share }

    val Sort: ImageVector
        @Composable @ReadOnlyComposable
        get() = byStyle(Icons.AutoMirrored.Rounded.Sort) { MiuixSymbolVectors.Sort }

    // 导航与文件

    val Apps: ImageVector
        @Composable @ReadOnlyComposable
        get() = byStyle(Icons.Outlined.Apps) { MiuixSymbolVectors.GridView }

    val AppsSelected: ImageVector
        @Composable @ReadOnlyComposable
        get() = byStyle(Icons.Rounded.Apps) { MiuixSymbolVectors.GridViewSelected }

    val File: ImageVector
        @Composable @ReadOnlyComposable
        get() = byStyle(Icons.Rounded.Description) { MiuixSymbolVectors.File }

    val Folder: ImageVector
        @Composable @ReadOnlyComposable
        get() = byStyle(Icons.Rounded.Folder) { MiuixSymbolVectors.Folder }

    val Home: ImageVector
        @Composable @ReadOnlyComposable
        get() = byStyle(Icons.Outlined.Home) { MiuixSymbolVectors.Layers }

    val HomeSelected: ImageVector
        @Composable @ReadOnlyComposable
        get() = byStyle(Icons.Rounded.Home) { MiuixSymbolVectors.LayersSelected }

    val NavigateInto: ImageVector
        @Composable @ReadOnlyComposable
        get() = byStyle(Icons.AutoMirrored.Rounded.KeyboardArrowRight) { MiuixSymbolVectors.Next }

    val Settings: ImageVector
        @Composable @ReadOnlyComposable
        get() = byStyle(Icons.Outlined.Settings) { MiuixSymbolVectors.Settings }

    val SettingsSelected: ImageVector
        @Composable @ReadOnlyComposable
        get() = byStyle(Icons.Rounded.Settings) { MiuixSymbolVectors.SettingsSelected }

    // 语义状态

    val Info: ImageVector
        @Composable @ReadOnlyComposable
        get() = byStyle(Icons.Rounded.Info) { MiuixSymbolVectors.Info }

    val Success: ImageVector
        @Composable @ReadOnlyComposable
        get() = byStyle(Icons.Rounded.CheckCircle) { MiuixSymbolVectors.Ok }

    val Warning: ImageVector
        @Composable @ReadOnlyComposable
        get() = byStyle(Icons.Rounded.WarningAmber) { MiuixSymbolVectors.Report }

    val Error: ImageVector
        @Composable @ReadOnlyComposable
        get() = byStyle(Icons.Rounded.ErrorOutline) { MiuixSymbolVectors.Close2 }
}

private object MiuixSymbolVectors {
    val Add by lazy { MiuixIcons.Symbol.Add.toImageVector() }
    val AddFolder by lazy { MiuixIcons.Symbol.AddFolder.toImageVector() }
    val Back by lazy { MiuixIcons.Symbol.Back.toImageVector() }
    val Close by lazy { MiuixIcons.Symbol.Close1.toImageVector() }
    val Close2 by lazy { MiuixIcons.Symbol.Close2.toImageVector() }
    val Copy by lazy { MiuixIcons.Symbol.Copy.toImageVector() }
    val Delete by lazy { MiuixIcons.Symbol.Delete.toImageVector() }
    val File by lazy { MiuixIcons.Symbol.File.toImageVector() }
    val Filter by lazy { MiuixIcons.Symbol.Filter.toImageVector() }
    val Folder by lazy { MiuixIcons.Symbol.Folder.toImageVector() }
    val GridView by lazy { MiuixIcons.Symbol.GridView.toImageVector(weight = SymbolWeights.Normal) }
    val GridViewSelected by lazy { MiuixIcons.Symbol.GridView.toImageVector(weight = SymbolWeights.Demibold) }
    val Info by lazy { MiuixIcons.Symbol.Info.toImageVector() }
    val Layers by lazy { MiuixIcons.Symbol.Layers.toImageVector(weight = SymbolWeights.Normal) }
    val LayersSelected by lazy { MiuixIcons.Symbol.Layers.toImageVector(weight = SymbolWeights.Demibold) }
    val Next by lazy { MiuixIcons.Symbol.Next.toImageVector(weight = SymbolWeights.Light) }
    val Ok by lazy { MiuixIcons.Symbol.Ok.toImageVector() }
    val Refresh by lazy { MiuixIcons.Symbol.Refresh.toImageVector() }
    val Report by lazy { MiuixIcons.Symbol.Report.toImageVector() }
    val Settings by lazy { MiuixIcons.Symbol.Settings.toImageVector(weight = SymbolWeights.Normal) }
    val SettingsSelected by lazy { MiuixIcons.Symbol.Settings.toImageVector(weight = SymbolWeights.Demibold) }
    val Share by lazy { MiuixIcons.Symbol.Share.toImageVector() }
    val Sort by lazy { MiuixIcons.Symbol.Sort1.toImageVector() }
    val Tune by lazy { MiuixIcons.Symbol.Tune.toImageVector() }
}

@Composable
@ReadOnlyComposable
private inline fun byStyle(
    material: ImageVector,
    miuix: () -> ImageVector,
): ImageVector =
    when (MeowTheme.style) {
        MeowUiStyle.MaterialExpressive -> material
        MeowUiStyle.Miuix -> miuix()
    }

@Composable
private fun MeowStyleIcon(
    material: ImageVector,
    miuix: () -> ImageVector,
    modifier: Modifier,
    contentDescription: String?,
    tint: Color,
) {
    MeowStyleContent(
        materialExpressive = {
            MaterialIcon(
                imageVector = material,
                contentDescription = contentDescription,
                modifier = modifier,
                tint = tint.takeIf { it != Color.Unspecified } ?: MaterialLocalContentColor.current,
            )
        },
        miuix = {
            MiuixIcon(
                imageVector = miuix(),
                contentDescription = contentDescription,
                modifier = modifier,
                tint = tint.takeIf { it != Color.Unspecified } ?: MiuixLocalContentColor.current,
            )
        },
    )
}
