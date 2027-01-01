package io.github.lingqiqi5211.meowui.spi

import androidx.compose.ui.graphics.vector.ImageVector

/**
 * 库内公共组件自身需要的少量图标，由各主题套件以原生字形提供。
 *
 * 这里不是通用图标库：业务图标由调用侧直接传入 [ImageVector]，套件私有组件使用的图标留在套件内部。
 */
interface MeowIconCatalog {
    /** 取色器选中标记。 */
    val confirm: ImageVector

    /** `MeowTip` 四种状态的默认图标。 */
    val info: ImageVector
    val success: ImageVector
    val warning: ImageVector
    val error: ImageVector
}
