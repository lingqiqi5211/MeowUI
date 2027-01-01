package io.github.lingqiqi5211.meowui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import io.github.lingqiqi5211.meowui.spi.InternalMeowUiApi
import io.github.lingqiqi5211.meowui.spi.LocalMeowThemeSuite

/**
 * 顶栏动作项模型。
 */
sealed interface MeowTopBarAction {
    val enabled: Boolean
    val modifier: Modifier

    data class Icon(
        val icon: ImageVector,
        val contentDescription: String,
        override val modifier: Modifier = Modifier,
        override val enabled: Boolean = true,
        val onClick: () -> Unit,
    ) : MeowTopBarAction

    data class Text(
        val text: String,
        override val modifier: Modifier = Modifier,
        override val enabled: Boolean = true,
        val onClick: () -> Unit,
    ) : MeowTopBarAction

    data class Menu(
        val icon: ImageVector,
        val contentDescription: String,
        val items: List<MeowMenuItem> = emptyList(),
        override val modifier: Modifier = Modifier,
        override val enabled: Boolean = true,
        val groups: List<List<MeowMenuItem>> = emptyList(),
        val collapseOnSelection: Boolean = true,
        val cascade: MeowMenuCascade = MeowMenuCascade.Drill,
    ) : MeowTopBarAction
}

/** 子菜单在 Material 分支的展开形态；Miuix 分支始终走原生级联弹窗。 */
enum class MeowMenuCascade {
    Drill,
    Sink,
}

@InternalMeowUiApi
val MeowTopBarAction.Menu.resolvedGroups: List<List<MeowMenuItem>>
    get() =
        groups.filter { it.isNotEmpty() }.ifEmpty {
            if (items.isEmpty()) emptyList() else listOf(items)
        }

data class MeowMenuItem(
    val text: String,
    val icon: ImageVector? = null,
    val summary: String? = null,
    val enabled: Boolean = true,
    val selected: Boolean? = null,
    val onClick: () -> Unit = {},
    val children: List<MeowMenuItem> = emptyList(),
)

/** 锚定在调用处的弹出菜单，样式与 [MeowTopBarAction.Menu] 一致。 */
@Composable
fun MeowAnchoredMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    items: List<MeowMenuItem> = emptyList(),
    groups: List<List<MeowMenuItem>> = emptyList(),
    cascade: MeowMenuCascade = MeowMenuCascade.Drill,
    collapseOnSelection: Boolean = true,
) {
    val resolvedGroups =
        groups.filter { it.isNotEmpty() }.ifEmpty {
            if (items.isEmpty()) emptyList() else listOf(items)
        }
    if (resolvedGroups.isEmpty()) return
    LocalMeowThemeSuite.current.layout.AnchoredMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        groups = resolvedGroups,
        cascade = cascade,
        collapseOnSelection = collapseOnSelection,
    )
}

@Composable
fun MeowTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String = "",
    onBackClick: (() -> Unit)? = null,
    navigationModifier: Modifier = Modifier,
    navigationIcon: (@Composable () -> Unit)? = null,
    actionItems: List<MeowTopBarAction> = emptyList(),
    backContentDescription: String = "Back",
) {
    val normalizedSubtitle = subtitle.replace('\n', ' ').trim()
    LocalMeowThemeSuite.current.layout.TopBar(
        title = title,
        modifier = modifier,
        subtitle = normalizedSubtitle,
        onBackClick = onBackClick,
        navigationModifier = navigationModifier,
        navigationIcon = navigationIcon,
        actionItems = actionItems,
        backContentDescription = backContentDescription,
    )
}
