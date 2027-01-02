package io.github.lingqiqi5211.meowui.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.platform.MeowBoundedCache
import io.github.lingqiqi5211.meowui.theme.miuix.currentSymbolWeight
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.symbol.toImageVector

private data class SymbolVectorCacheKey(
    val symbol: VariableSymbol,
    val weightBits: Int,
    val sizeDpBits: Int,
)

private val symbolVectorCache = MeowBoundedCache<ImageVector>(256)

@Immutable
internal data class MiuixSymbolIconSource(
    val symbol: VariableSymbol,
    val weight: Float? = null,
    val defaultSize: Dp = 24.dp,
) : MeowIconSource {
    @Composable
    override fun rememberPainter(): Painter {
        val resolvedWeight = weight ?: currentSymbolWeight() ?: symbol.defaultWeight
        return rememberSymbolPainter(
            symbol = symbol,
            weight = resolvedWeight,
            defaultSize = defaultSize,
        )
    }

    @Composable
    override fun rememberImageVector(): ImageVector {
        val resolvedWeight = weight ?: currentSymbolWeight() ?: symbol.defaultWeight
        return remember(symbol, resolvedWeight, defaultSize) {
            val key =
                SymbolVectorCacheKey(
                    symbol = symbol,
                    weightBits = resolvedWeight.toBits(),
                    sizeDpBits = defaultSize.value.toBits(),
                )
            symbolVectorCache.get(key)
                ?: symbol.toImageVector(weight = resolvedWeight, defaultSize = defaultSize).also {
                    symbolVectorCache.put(key, it)
                }
        }
    }
}

/**
 * 将 Miuix [VariableSymbol] 包装为 [MeowIconSource]。
 *
 * [weight] 为 `null` 时跟随 `MiuixSuite` / `MiuixGlassSuite` 的全局 `symbolWeight`（未配置则取符号自身 `defaultWeight`）。
 */
fun VariableSymbol.asMeowIconSource(
    weight: Float? = null,
    defaultSize: Dp = 24.dp,
): MeowIconSource = MiuixSymbolIconSource(symbol = this, weight = weight, defaultSize = defaultSize)

/**
 * 组合 Material [ImageVector] 与 Miuix [VariableSymbol] 为跨风格 [MeowIconSpec]。
 *
 * - [material] 留空时：可选位在 Material 下隐藏且不占位；必填位自动回退到 Miuix 符号。
 * - [miuixWeight] / [miuixGlassWeight] 留空时跟随 Miuix 套件默认字重；[miuixGlass] 默认复用 [miuix]。
 */
fun meowIcon(
    material: ImageVector? = null,
    miuix: VariableSymbol,
    miuixWeight: Float? = null,
    miuixGlass: VariableSymbol? = miuix,
    miuixGlassWeight: Float? = miuixWeight,
): MeowIconSpec =
    MeowIconSpec(
        material = material?.let(MeowIconSource::Vector),
        miuix = MiuixSymbolIconSource(symbol = miuix, weight = miuixWeight),
        miuixGlass = miuixGlass?.let { MiuixSymbolIconSource(symbol = it, weight = miuixGlassWeight) },
    )

/**
 * 仅为 Miuix Glass 提供 [VariableSymbol]（经典 Miuix 槽位留空，例如在 `selectedIcon` 中只替换 Glass 图标）。
 *
 * 不与 [meowIcon] 同名：否则省略参数名时会优先匹配到这里，导致经典 Miuix 的图标被静默丢弃。
 */
fun meowGlassIcon(
    material: ImageVector? = null,
    miuixGlass: VariableSymbol,
    miuixGlassWeight: Float? = null,
): MeowIconSpec =
    MeowIconSpec(
        material = material?.let(MeowIconSource::Vector),
        miuix = null,
        miuixGlass = MiuixSymbolIconSource(symbol = miuixGlass, weight = miuixGlassWeight),
    )
