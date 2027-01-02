package io.github.lingqiqi5211.meowui.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import io.github.lingqiqi5211.meowui.core.MeowUiStyle
import io.github.lingqiqi5211.meowui.spi.InternalMeowUiApi
import io.github.lingqiqi5211.meowui.spi.LocalMeowMiuixGlassActive
import io.github.lingqiqi5211.meowui.spi.LocalMeowThemeSuite
import io.github.lingqiqi5211.meowui.theme.MeowTheme

/**
 * 单个图标源抽象（位于 `:meowui`，不依赖任何第三方图标库）。
 *
 * - 内置 [Vector] 承载任意 Compose [ImageVector]（如 Material Icons、自定义矢量）；
 * - `:themes:meowui-miuix` 通过实现本接口接入 `VariableSymbol`，在普通图标位走 `rememberSymbolPainter`
 *   保留连续字重，在底栏/侧栏等硬性要求 [ImageVector] 的槽位走进程级缓存快照。
 */
@Stable
interface MeowIconSource {
    /** 渲染为 [Painter]，供设置行、顶栏、菜单、FAB、Tip 与 [MeowIcon] 等普通图标位使用。 */
    @Composable
    fun rememberPainter(): Painter

    /** 渲染为 [ImageVector]，仅用于底层组件硬性要求 [ImageVector] 的槽位（如 Miuix / Glass 导航项）。 */
    @Composable
    fun rememberImageVector(): ImageVector

    @Immutable
    data class Vector(
        val imageVector: ImageVector,
    ) : MeowIconSource {
        @Composable
        override fun rememberPainter(): Painter = rememberVectorPainter(imageVector)

        @Composable
        override fun rememberImageVector(): ImageVector = imageVector
    }
}

/**
 * 跨风格图标描述器：库不做图标映射，由调用侧分别填入 Material 3 Expressive 与 Miuix 图标。
 *
 * - **可选图标位**（设置列表行、菜单项、Tip、EmptyState、[MeowIcon]）：调用 [resolveOrNull]，
 *   当前风格未填时返回 `null`，完全不渲染也不留占位缩进。
 * - **必填图标位**（底栏、侧栏、顶栏动作、FAB）：调用 [resolveRequired]，
 *   只填了一侧时自动将该侧当作两套共用图标（等同 `same`）。
 * - [miuixGlass] 默认跟随 [miuix]，仅在经典 Miuix 与 Miuix Glass 需要区分实心/空心或字重时单独覆盖。
 */
@Immutable
data class MeowIconSpec(
    val material: MeowIconSource? = null,
    val miuix: MeowIconSource? = null,
    val miuixGlass: MeowIconSource? = miuix,
) {
    /** 按当前风格解析图标源；当前风格未填时返回 `null`（不跨风格回退）。 */
    fun resolveOrNull(
        style: MeowUiStyle,
        isGlass: Boolean = false,
    ): MeowIconSource? =
        when (style) {
            MeowUiStyle.MaterialExpressive -> material
            MeowUiStyle.Miuix -> if (isGlass) miuixGlass else miuix
        }

    /** 必填槽位解析：优先取当前风格；当前风格未填时回退到已填的一侧（当作共用图标）。 */
    fun resolveRequired(
        style: MeowUiStyle,
        isGlass: Boolean = false,
    ): MeowIconSource =
        resolveOrNull(style, isGlass)
            ?: when (style) {
                MeowUiStyle.MaterialExpressive -> miuix ?: miuixGlass
                MeowUiStyle.Miuix -> (if (isGlass) miuix else miuixGlass) ?: material
            }
            ?: error("MeowIconSpec requires at least one non-null icon source for required slots")

    companion object {
        /** 两套主题共用同一个 [ImageVector]。 */
        fun same(icon: ImageVector): MeowIconSpec {
            val source = MeowIconSource.Vector(icon)
            return MeowIconSpec(material = source, miuix = source, miuixGlass = source)
        }

        /** 两套主题共用同一个 [MeowIconSource]。 */
        fun same(source: MeowIconSource): MeowIconSpec =
            MeowIconSpec(material = source, miuix = source, miuixGlass = source)

        /** 仅在 Material 3 Expressive 显示，Miuix（含 Glass）下不显示且不占位。 */
        fun materialOnly(icon: ImageVector): MeowIconSpec =
            MeowIconSpec(material = MeowIconSource.Vector(icon), miuix = null, miuixGlass = null)

        /** 仅在 Miuix（含 Glass）显示，Material 3 Expressive 下不显示且不占位。 */
        fun miuixOnly(icon: ImageVector): MeowIconSpec {
            val source = MeowIconSource.Vector(icon)
            return MeowIconSpec(material = null, miuix = source, miuixGlass = source)
        }
    }
}

/** 将 [ImageVector] 包装为 [MeowIconSource]。 */
fun ImageVector.asMeowIconSource(): MeowIconSource = MeowIconSource.Vector(this)

/** 使用 [ImageVector] 构造 [MeowIconSpec]；任一侧留空即表示该风格不填图标（必填位自动回退到已填一侧）。 */
fun meowIcon(
    material: ImageVector? = null,
    miuix: ImageVector? = null,
    miuixGlass: ImageVector? = miuix,
): MeowIconSpec =
    MeowIconSpec(
        material = material?.let(MeowIconSource::Vector),
        miuix = miuix?.let(MeowIconSource::Vector),
        miuixGlass = miuixGlass?.let(MeowIconSource::Vector),
    )

/** 按当前主题上下文（风格 + 是否激活 Miuix Glass）解析可选图标源；未填则返回 `null`。 */
@Composable
@ReadOnlyComposable
fun MeowIconSpec.resolveCurrentOrNull(): MeowIconSource? =
    resolveOrNull(
        style = MeowTheme.style,
        isGlass = LocalMeowMiuixGlassActive.current,
    )

/** 按当前主题上下文解析必填图标源；只填一侧时自动回退到该侧。 */
@Composable
@ReadOnlyComposable
fun MeowIconSpec.resolveCurrentRequired(): MeowIconSource =
    resolveRequired(
        style = MeowTheme.style,
        isGlass = LocalMeowMiuixGlassActive.current,
    )

/**
 * 跨风格独立图标绘制组件。
 *
 * 当前激活风格在 [icon] 中未提供图标源时不渲染且不占位；[tint] 为 [Color.Unspecified] 时跟随当前主题内容色。
 */
@Composable
fun MeowIcon(
    icon: MeowIconSpec,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
) {
    val source = icon.resolveCurrentOrNull() ?: return
    LocalMeowThemeSuite.current.feedback.Icon(
        painter = source.rememberPainter(),
        contentDescription = contentDescription,
        modifier = modifier,
        tint = tint,
    )
}

/** 直接绘制单个 [ImageVector] 的便捷重载。 */
@Composable
fun MeowIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
) {
    LocalMeowThemeSuite.current.feedback.Icon(
        painter = rememberVectorPainter(imageVector),
        contentDescription = contentDescription,
        modifier = modifier,
        tint = tint,
    )
}

@Composable
@InternalMeowUiApi
internal fun resolvePreferenceLeading(
    icon: MeowIconSpec?,
    leading: (@Composable () -> Unit)?,
): (@Composable () -> Unit)? {
    if (leading != null) return leading
    val source = icon?.resolveCurrentOrNull() ?: return null
    return {
        LocalMeowThemeSuite.current.feedback.Icon(
            painter = source.rememberPainter(),
            contentDescription = null,
            modifier = Modifier,
            tint = Color.Unspecified,
        )
    }
}
