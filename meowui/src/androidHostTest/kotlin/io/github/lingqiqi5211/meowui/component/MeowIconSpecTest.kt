package io.github.lingqiqi5211.meowui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.core.MeowUiStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class MeowIconSpecTest {
    private val matIcon = testVector("material")
    private val miuixIcon = testVector("miuix")
    private val glassIcon = testVector("glass")

    @Test
    fun optionalResolutionReturnsNullWhenCurrentThemeOmitted() {
        val materialOnly = meowIcon(material = matIcon)
        assertEquals(matIcon.asMeowIconSource(), materialOnly.resolveOrNull(MeowUiStyle.MaterialExpressive))
        assertNull(materialOnly.resolveOrNull(MeowUiStyle.Miuix, isGlass = false))
        assertNull(materialOnly.resolveOrNull(MeowUiStyle.Miuix, isGlass = true))

        val miuixOnly = meowIcon(miuix = miuixIcon)
        assertNull(miuixOnly.resolveOrNull(MeowUiStyle.MaterialExpressive))
        assertEquals(miuixIcon.asMeowIconSource(), miuixOnly.resolveOrNull(MeowUiStyle.Miuix, isGlass = false))
        assertEquals(miuixIcon.asMeowIconSource(), miuixOnly.resolveOrNull(MeowUiStyle.Miuix, isGlass = true))
    }

    @Test
    fun requiredResolutionFallsBackToSingleProvidedSideAsSame() {
        val materialOnly = meowIcon(material = matIcon)
        assertEquals(matIcon.asMeowIconSource(), materialOnly.resolveRequired(MeowUiStyle.MaterialExpressive))
        assertEquals(matIcon.asMeowIconSource(), materialOnly.resolveRequired(MeowUiStyle.Miuix, isGlass = false))
        assertEquals(matIcon.asMeowIconSource(), materialOnly.resolveRequired(MeowUiStyle.Miuix, isGlass = true))

        val miuixOnly = meowIcon(miuix = miuixIcon)
        assertEquals(miuixIcon.asMeowIconSource(), miuixOnly.resolveRequired(MeowUiStyle.MaterialExpressive))
        assertEquals(miuixIcon.asMeowIconSource(), miuixOnly.resolveRequired(MeowUiStyle.Miuix, isGlass = false))

        assertThrows(IllegalStateException::class.java) {
            MeowIconSpec().resolveRequired(MeowUiStyle.MaterialExpressive)
        }
    }

    @Test
    fun miuixGlassDefaultsToMiuixAndSupportsExplicitOverrideOrHide() {
        val overridden = meowIcon(material = matIcon, miuix = miuixIcon, miuixGlass = glassIcon)
        assertEquals(matIcon.asMeowIconSource(), overridden.resolveOrNull(MeowUiStyle.MaterialExpressive))
        assertEquals(miuixIcon.asMeowIconSource(), overridden.resolveOrNull(MeowUiStyle.Miuix, isGlass = false))
        assertEquals(glassIcon.asMeowIconSource(), overridden.resolveOrNull(MeowUiStyle.Miuix, isGlass = true))

        val glassHidden = meowIcon(material = matIcon, miuix = miuixIcon, miuixGlass = null)
        assertEquals(miuixIcon.asMeowIconSource(), glassHidden.resolveOrNull(MeowUiStyle.Miuix, isGlass = false))
        assertNull(glassHidden.resolveOrNull(MeowUiStyle.Miuix, isGlass = true))
        // 必填槽位下 Glass 缺省时优先回退到同家族经典 Miuix，再回退 Material。
        assertEquals(miuixIcon.asMeowIconSource(), glassHidden.resolveRequired(MeowUiStyle.Miuix, isGlass = true))
    }

    @Test
    fun sameAndConvenienceFactoriesMatchExpectedSlots() {
        val shared = MeowIconSpec.same(matIcon)
        assertEquals(matIcon.asMeowIconSource(), shared.resolveOrNull(MeowUiStyle.MaterialExpressive))
        assertEquals(matIcon.asMeowIconSource(), shared.resolveOrNull(MeowUiStyle.Miuix, isGlass = false))
        assertEquals(matIcon.asMeowIconSource(), shared.resolveOrNull(MeowUiStyle.Miuix, isGlass = true))

        val matOnly = MeowIconSpec.materialOnly(matIcon)
        assertEquals(matIcon.asMeowIconSource(), matOnly.material)
        assertNull(matOnly.miuix)
        assertNull(matOnly.miuixGlass)

        val miuixOnly = MeowIconSpec.miuixOnly(miuixIcon)
        assertNull(miuixOnly.material)
        assertEquals(miuixIcon.asMeowIconSource(), miuixOnly.miuix)
        assertEquals(miuixIcon.asMeowIconSource(), miuixOnly.miuixGlass)
    }

    @Test
    fun nullableImageVectorKeepsWorkingInOptionalSlots() {
        val present: ImageVector? = matIcon
        val absent: ImageVector? = null
        assertEquals(MeowIconSpec.same(matIcon), MeowMenuItem("Item", present).icon)
        assertNull(MeowMenuItem(text = "Item", icon = absent).icon)
    }

    /** 只用于保证 0.2.0-rc01 的可空与按位置传参写法继续通过编译。 */
    @Suppress("unused")
    @Composable
    private fun LegacyImageVectorCalls(icon: ImageVector?) {
        MeowTip("Message", Modifier, "Title", MeowTipStyle.Info, icon)
        MeowTip(message = "Message", icon = icon)
        MeowTip(icon = icon) {}
        MeowEmptyState("Title", Modifier, "Message", icon)
        MeowEmptyState(title = "Title", icon = icon)
    }

    private fun testVector(name: String): ImageVector =
        ImageVector
            .Builder(
                name = name,
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            ).path(fill = SolidColor(Color.Black)) {
                moveTo(2f, 2f)
                lineTo(22f, 2f)
                lineTo(22f, 22f)
                close()
            }.build()
}
