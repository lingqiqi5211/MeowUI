package io.github.lingqiqi5211.meowui.blur

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import io.github.lingqiqi5211.meowui.spi.InternalMeowUiApi
import io.github.lingqiqi5211.meowui.spi.MeowBackdropHandle
import io.github.lingqiqi5211.meowui.spi.MeowBlurExtension
import io.github.lingqiqi5211.meowui.theme.MeowBlur
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.BlendColorEntry
import top.yukonga.miuix.kmp.blur.BlurColors
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.blur.textureBlur

@Stable
@InternalMeowUiApi
open class MiuixBackdropHandle(
    val backdrop: Backdrop,
) : MeowBackdropHandle

@Stable
@InternalMeowUiApi
class MiuixLayerBackdropHandle(
    val layerBackdrop: LayerBackdrop,
) : MiuixBackdropHandle(layerBackdrop)

@InternalMeowUiApi
fun MeowBackdropHandle?.asMiuixBackdrop(): Backdrop? =
    (this as? MiuixBackdropHandle)?.backdrop

@InternalMeowUiApi
fun MeowBackdropHandle?.asMiuixLayerBackdrop(): LayerBackdrop? =
    (this as? MiuixLayerBackdropHandle)?.layerBackdrop

/**
 * Mirrors scaffold draw order (body -> topBar -> bottomBar) while excluding popup hosts and scrims,
 * allowing Miuix Glass dialogs, menus, and bottom sheets to sample the full page without self-sampling.
 */
@Stable
@InternalMeowUiApi
class GlassPageBackdrop(
    val body: LayerBackdrop,
    val topBar: LayerBackdrop,
    val bottomBar: LayerBackdrop,
) : Backdrop {
    override val isCoordinatesDependent: Boolean = true
    override val offsetResidualX: Float get() = body.offsetResidualX
    override val offsetResidualY: Float get() = body.offsetResidualY

    override fun DrawScope.drawBackdrop(
        density: Density,
        coordinates: LayoutCoordinates?,
        layerBlock: (GraphicsLayerScope.() -> Unit)?,
        downscaleFactor: Float,
    ) {
        with(body) { drawBackdrop(density, coordinates, layerBlock, downscaleFactor) }
        with(topBar) { drawBackdrop(density, coordinates, layerBlock, downscaleFactor) }
        with(bottomBar) { drawBackdrop(density, coordinates, layerBlock, downscaleFactor) }
    }
}

/** 创建基于 `miuix-blur` 的实时背景模糊扩展实例。 */
fun MeowBlurExtension(): MeowBlurExtension = DefaultMeowBlurExtension

private object DefaultMeowBlurExtension : MeowBlurExtension {
    override val isSupported: Boolean
        get() = MeowBlur.isSupported

    @Composable
    override fun rememberBackdrop(backgroundColor: Color): MeowBackdropHandle? {
        if (!isSupported) return null
        val layer = rememberLayerBackdrop(backgroundColor = backgroundColor)
        return remember(layer) { MiuixLayerBackdropHandle(layer) }
    }

    @Composable
    override fun rememberPageOverlayBackdrop(
        body: MeowBackdropHandle,
        topBar: MeowBackdropHandle,
        bottomBar: MeowBackdropHandle,
    ): MeowBackdropHandle? {
        val bodyLayer = body.asMiuixLayerBackdrop() ?: return body
        val topBarLayer = topBar.asMiuixLayerBackdrop() ?: return body
        val bottomBarLayer = bottomBar.asMiuixLayerBackdrop() ?: return body
        return remember(bodyLayer, topBarLayer, bottomBarLayer) {
            MiuixBackdropHandle(
                GlassPageBackdrop(
                    body = bodyLayer,
                    topBar = topBarLayer,
                    bottomBar = bottomBarLayer,
                ),
            )
        }
    }

    override fun captureBackdrop(
        modifier: Modifier,
        handle: MeowBackdropHandle,
    ): Modifier {
        val layer = handle.asMiuixLayerBackdrop() ?: return modifier
        return modifier.layerBackdrop(layer)
    }

    override fun drawFrostedSurface(
        modifier: Modifier,
        handle: MeowBackdropHandle,
        shape: Shape,
        blurRadius: Dp,
        surfaceColor: Color,
        surfaceAlpha: Float,
    ): Modifier {
        if (!isSupported) return modifier
        val backdrop = handle.asMiuixBackdrop() ?: return modifier
        val blurColors =
            if (surfaceAlpha > 0f && surfaceColor != Color.Unspecified) {
                BlurColors(
                    blendColors = listOf(BlendColorEntry(color = surfaceColor.copy(alpha = surfaceAlpha))),
                )
            } else {
                BlurColors()
            }
        return modifier.textureBlur(
            backdrop = backdrop,
            shape = shape,
            blurRadius = blurRadius.value,
            colors = blurColors,
        )
    }
}
