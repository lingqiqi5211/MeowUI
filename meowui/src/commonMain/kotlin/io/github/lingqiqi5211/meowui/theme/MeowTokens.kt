package io.github.lingqiqi5211.meowui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.lingqiqi5211.meowui.platform.MeowSystemBarAppearanceEffect
import io.github.lingqiqi5211.meowui.spi.InternalMeowUiApi

@Immutable
data class MeowColorScheme(
    val primary: Color,
    val onPrimary: Color,
    val background: Color,
    val onBackground: Color,
    val surface: Color,
    val onSurface: Color,
    val surfaceVariant: Color,
    val onSurfaceVariant: Color,
    val outline: Color,
    val divider: Color,
    val error: Color,
    val onError: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val tertiaryContainer: Color,
    val onTertiaryContainer: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,
    /** 比 [surfaceVariant] 再高一档的中性底，用于卡片里再分一层的小色块。 */
    val surfaceContainerHighest: Color,
    val onSurfaceContainerHighest: Color,
    /** 一整页的底色 —— MeowScaffold 与 MeowNavHost 给页面刷的就是它。 */
    val page: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
)

@Immutable
@InternalMeowUiApi
data class MeowStatusColors(
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
)

private val DarkStatusColors =
    MeowStatusColors(
        successContainer = Color(0xFF1E3B2A),
        onSuccessContainer = Color(0xFF8FD9A8),
        warningContainer = Color(0xFF3B2F14),
        onWarningContainer = Color(0xFFF0C069),
    )

private val LightStatusColors =
    MeowStatusColors(
        successContainer = Color(0xFFDCF0E2),
        onSuccessContainer = Color(0xFF1B5E38),
        warningContainer = Color(0xFFFBEBD2),
        onWarningContainer = Color(0xFF7A4E07),
    )

/** 语义状态色，按深浅色给出，与种子色及主题套件无关。 */
@InternalMeowUiApi
fun meowStatusColors(darkTheme: Boolean): MeowStatusColors =
    if (darkTheme) DarkStatusColors else LightStatusColors

@Immutable
data class MeowTypography(
    val pageTitle: TextStyle,
    val sectionTitle: TextStyle,
    val title: TextStyle,
    val summary: TextStyle,
    val value: TextStyle,
    val button: TextStyle,
)

@Immutable
data class MeowShapes(
    val section: Shape,
    val item: Shape,
    val dialog: Shape,
)

@Immutable
data class MeowDimensions(
    val pageHorizontalPadding: Dp = 16.dp,
    val pageVerticalPadding: Dp = 12.dp,
    val sectionSpacing: Dp = 18.dp,
    val itemHorizontalPadding: Dp = 18.dp,
    val itemVerticalPadding: Dp = 14.dp,
)

@InternalMeowUiApi
val LocalMeowColors =
    compositionLocalOf<MeowColorScheme> {
        error("MeowTheme is missing")
    }

@InternalMeowUiApi
val LocalMeowTypography =
    staticCompositionLocalOf<MeowTypography> {
        error("MeowTheme is missing")
    }

@InternalMeowUiApi
val LocalMeowShapes =
    staticCompositionLocalOf<MeowShapes> {
        error("MeowTheme is missing")
    }

@InternalMeowUiApi
val LocalMeowDimensions = staticCompositionLocalOf { MeowDimensions() }

/** 当前主题是否为深色，供库内组件做深浅色差异化。 */
@InternalMeowUiApi
val LocalMeowDarkTheme = compositionLocalOf { false }

/** 悬浮控件是否启用背景模糊，由统一外观入口写入。 */
@InternalMeowUiApi
val LocalMeowBlurEnabled = staticCompositionLocalOf { false }

/** 默认的主导航切页过渡方式，由 [MeowTheme] 从 [MeowAppearance.navigationTransition] 注入。 */
@InternalMeowUiApi
val LocalMeowNavigationTransition = compositionLocalOf { MeowNavigationTransition.Slide }

/** 跨主题统一的内容前景色，供 [io.github.lingqiqi5211.meowui.component.MeowText] 及自定义槽位读取。 */
val LocalMeowContentColor = compositionLocalOf { Color.Unspecified }

/** 跨主题统一的默认文本样式，供 [io.github.lingqiqi5211.meowui.component.MeowText] 读取。 */
val LocalMeowTextStyle = compositionLocalOf { TextStyle.Default }

/** 由具体主题套件在 [io.github.lingqiqi5211.meowui.spi.MeowThemeSuite.ProvideTheme] 内调用以注入统一 token。 */
@Composable
@InternalMeowUiApi
fun ProvideMeowTokens(
    colors: MeowColorScheme,
    typography: MeowTypography,
    shapes: MeowShapes,
    dimensions: MeowDimensions,
    content: @Composable () -> Unit,
) {
    MeowSystemBarAppearanceEffect(
        darkTheme = LocalMeowDarkTheme.current,
        backgroundColor = colors.page,
    )
    CompositionLocalProvider(
        LocalMeowColors provides colors,
        LocalMeowTypography provides typography,
        LocalMeowShapes provides shapes,
        LocalMeowDimensions provides dimensions,
        LocalMeowContentColor provides colors.onSurface,
        LocalMeowTextStyle provides typography.summary.copy(color = Color.Unspecified),
        content = content,
    )
}
