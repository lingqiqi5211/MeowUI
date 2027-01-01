package io.github.lingqiqi5211.meowui.theme.material

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.ui.graphics.vector.ImageVector
import io.github.lingqiqi5211.meowui.spi.MeowIconCatalog

internal object MaterialIconCatalog : MeowIconCatalog {
    override val confirm: ImageVector get() = Icons.Rounded.Check
    override val info: ImageVector get() = Icons.Rounded.Info
    override val success: ImageVector get() = Icons.Rounded.CheckCircle
    override val warning: ImageVector get() = Icons.Rounded.WarningAmber
    override val error: ImageVector get() = Icons.Rounded.ErrorOutline
}
