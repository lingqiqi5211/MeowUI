package io.github.lingqiqi5211.meowui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.lingqiqi5211.meowui.core.MeowUiStyle
import io.github.lingqiqi5211.meowui.theme.MeowAppearance
import io.github.lingqiqi5211.meowui.theme.MeowTheme
import io.github.lingqiqi5211.meowui.theme.MeowThemeMode
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * 分区的契约：content 这一趟声明的行，就是绘制出来的行。
 *
 * content 现在是普通构建器，每次组合都完整跑一趟，`if`、`for` 与空列表按普通 Kotlin 语义生效；
 * 行身份由 id 决定。两套风格都测，因为收集发生在风格分发之前，而形状计算与容器各自不同。
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [33], qualifiers = "w411dp-h891dp")
@GraphicsMode(GraphicsMode.Mode.LEGACY)
class MeowPreferenceSectionTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun materialSectionShowsOnlyTheRowsDeclaredNow() {
        assertRowsFollowTheDeclaration(MeowUiStyle.MaterialExpressive)
    }

    @Test
    fun miuixSectionShowsOnlyTheRowsDeclaredNow() {
        assertRowsFollowTheDeclaration(MeowUiStyle.Miuix)
    }

    @Test
    fun materialSectionCanGoEmptyAndComeBack() {
        assertRowsCanGoEmptyAndComeBack(MeowUiStyle.MaterialExpressive)
    }

    @Test
    fun miuixSectionCanGoEmptyAndComeBack() {
        assertRowsCanGoEmptyAndComeBack(MeowUiStyle.Miuix)
    }

    @Test
    fun hidingEveryRowEmptiesTheGroup() {
        var shown by mutableStateOf(true)
        section(MeowUiStyle.MaterialExpressive) {
            if (shown) {
                item(id = "only") {
                    Text(
                        text = "only",
                        modifier =
                            Modifier
                                .padding(16.dp)
                                .testTag("$SECTION.row.only"),
                    )
                }
            }
        }

        compose.onNodeWithTag("$SECTION.row.only").assertIsDisplayed()

        compose.runOnIdle { shown = false }
        compose.waitForIdle()

        compose.onAllNodesWithTag("$SECTION.row.only").assertCountEquals(0)
        compose.onAllNodesWithTag(SECTION).assertCountEquals(0)
    }

    @Test
    fun leafRecompositionKeepsTheOtherRows() {
        var value by mutableStateOf(0)
        compose.setContent {
            MeowTheme(config = TestFullMeowConfig, appearance = appearance(MeowUiStyle.MaterialExpressive)) {
                CompositionLocalProvider(leafValue provides value) {
                    MeowPreferenceSection(modifier = Modifier.testTag(SECTION)) {
                        item(id = "fixed") {
                            Text(
                                text = "fixed",
                                modifier = Modifier.testTag(FIXED_ROW).padding(8.dp),
                            )
                        }
                        item(id = "leaf") { ValueLeaf() }
                    }
                }
            }
        }

        compose.onNodeWithTag(FIXED_ROW).assertIsDisplayed()
        compose.onNodeWithText("leaf 0").assertIsDisplayed()

        // 只有叶子自己的重组作用域重跑，其它行的内容不跟着丢。
        compose.runOnIdle { value = 1 }
        compose.waitForIdle()

        compose.onNodeWithTag(FIXED_ROW).assertIsDisplayed()
        compose.onNodeWithText("leaf 1").assertIsDisplayed()
        compose.onAllNodesWithTag(FIXED_ROW).assertCountEquals(1)
        compose.onAllNodesWithTag(NESTED_ROW).assertCountEquals(1)
    }

    @Test
    fun rowsWithTheSameTitleButDifferentIdsCoexist() {
        section(MeowUiStyle.MaterialExpressive) {
            action(id = "first", title = "Reset", onClick = {})
            action(id = "second", title = "Reset", onClick = {})
        }

        compose.onAllNodesWithText("Reset").assertCountEquals(2)
    }

    @Test
    fun rememberStateStaysWithItsIdWhenRowsAreReordered() {
        var order by mutableStateOf(listOf("first", "second"))
        section(MeowUiStyle.MaterialExpressive) {
            order.forEach { id -> item(id = id, container = false) { CountingRow(id) } }
        }

        compose.onNodeWithTag("$COUNT_ROW.first").performClick()
        compose.onNodeWithTag("$COUNT_ROW.first").performClick()
        compose.onNodeWithTag("$COUNT_ROW.second").performClick()
        compose.onNodeWithTag("$COUNT_ROW.first").assertTextEquals("first 2")
        compose.onNodeWithTag("$COUNT_ROW.second").assertTextEquals("second 1")

        compose.runOnIdle { order = listOf("second", "first") }
        compose.waitForIdle()

        // 计数留在各自的 id 上；如果身份按位置算，两个计数会跟着位置对调。
        compose.onNodeWithTag("$COUNT_ROW.first").assertTextEquals("first 2")
        compose.onNodeWithTag("$COUNT_ROW.second").assertTextEquals("second 1")
    }

    @Test
    fun controlledValueFollowsTheCallerState() {
        var enabled by mutableStateOf(false)
        section(MeowUiStyle.MaterialExpressive) {
            switch(
                id = "enabled",
                title = "Enabled",
                checked = enabled,
                onCheckedChange = { enabled = it },
                modifier = Modifier.testTag(CONTROLLED_ROW),
            )
        }

        compose.onNodeWithTag(CONTROLLED_ROW).assertIsOff()

        compose.onNodeWithTag(CONTROLLED_ROW).performClick()
        compose.waitForIdle()
        compose.onNodeWithTag(CONTROLLED_ROW).assertIsOn()

        // 调用侧把状态改回去，行跟随，不保留内部旧值。
        compose.runOnIdle { enabled = false }
        compose.waitForIdle()
        compose.onNodeWithTag(CONTROLLED_ROW).assertIsOff()
    }

    @Test
    fun duplicateVisibleIdsAreRejected() {
        val scope = MeowPreferenceSectionScope()
        scope.item(id = "row") {}
        scope.item(id = "other") {}
        scope.item(id = "row") {}

        val error = assertThrows(IllegalArgumentException::class.java) { scope.build() }
        assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("row"))
    }

    /** 声明几行就画几行：换一批标题后旧行全部消失，两批共有的行只留一份。 */
    private fun assertRowsFollowTheDeclaration(style: MeowUiStyle) {
        var titles by mutableStateOf(listOf("first", "second"))
        section(style) {
            titles.forEach { title ->
                action(
                    id = title,
                    title = title,
                    modifier = Modifier.testTag("$SECTION.row.$title"),
                    onClick = {},
                )
            }
            action(
                id = "always",
                title = "always",
                modifier = Modifier.testTag("$SECTION.row.always"),
                onClick = {},
            )
        }

        compose.onNodeWithTag("$SECTION.row.first").assertIsDisplayed()
        compose.onNodeWithTag("$SECTION.row.second").assertIsDisplayed()

        compose.runOnIdle { titles = listOf("third", "fourth") }
        compose.waitForIdle()

        compose.onAllNodesWithTag("$SECTION.row.first").assertCountEquals(0)
        compose.onAllNodesWithTag("$SECTION.row.second").assertCountEquals(0)
        compose.onNodeWithTag("$SECTION.row.third").assertIsDisplayed()
        compose.onNodeWithTag("$SECTION.row.fourth").assertIsDisplayed()
        compose.onAllNodesWithTag("$SECTION.row.always").assertCountEquals(1)
    }

    /** 普通 `if` 让分组从 1 行到 0 行再回到 1 行，不需要额外的“这一趟重跑了”声明。 */
    private fun assertRowsCanGoEmptyAndComeBack(style: MeowUiStyle) {
        var shown by mutableStateOf(true)
        section(style) {
            if (shown) {
                action(
                    id = "row",
                    title = "row",
                    modifier = Modifier.testTag("$SECTION.row.only"),
                    onClick = {},
                )
            }
        }

        compose.onNodeWithTag("$SECTION.row.only").assertIsDisplayed()
        compose.onAllNodesWithTag(SECTION).assertCountEquals(1)

        compose.runOnIdle { shown = false }
        compose.waitForIdle()
        compose.onAllNodesWithTag("$SECTION.row.only").assertCountEquals(0)
        compose.onAllNodesWithTag(SECTION).assertCountEquals(0)

        compose.runOnIdle { shown = true }
        compose.waitForIdle()
        compose.onNodeWithTag("$SECTION.row.only").assertIsDisplayed()
        compose.onAllNodesWithTag(SECTION).assertCountEquals(1)
    }

    private fun section(
        style: MeowUiStyle,
        content: MeowPreferenceSectionScope.() -> Unit,
    ) {
        compose.setContent {
            MeowTheme(config = TestFullMeowConfig, appearance = appearance(style)) {
                MeowPreferenceSection(modifier = Modifier.testTag(SECTION), content = content)
            }
        }
    }

    /** Fixed light theme with no dynamic colour: what is under test is the row set. */
    private fun appearance(style: MeowUiStyle): MeowAppearance =
        MeowAppearance(
            style = style,
            themeMode = MeowThemeMode.Light,
            dynamicColor = false,
        )

    /** 每次点击只改自己 remember 里的计数，用来观察状态归属哪个 id。 */
    @Composable
    private fun CountingRow(id: String) {
        var clicks by remember { mutableIntStateOf(0) }
        Text(
            text = "$id $clicks",
            modifier =
                Modifier
                    .padding(16.dp)
                    .testTag("$COUNT_ROW.$id")
                    .clickable { clicks++ },
        )
    }

    @Composable
    private fun ValueLeaf() {
        val value = leafValue.current
        Text(
            text = "leaf $value",
            modifier = Modifier.testTag(NESTED_ROW).padding(8.dp),
        )
    }

    private companion object {
        const val SECTION = "meowui.preferenceSection"
    }
}

/** 分区里嵌着的叶子读的 CompositionLocal：它变了只重跑叶子自己的作用域。 */
private val leafValue = compositionLocalOf { 0 }

private const val FIXED_ROW = "meowui.preferenceSection.row.fixed"

private const val NESTED_ROW = "meowui.preferenceSection.row.nested"

private const val COUNT_ROW = "meowui.preferenceSection.row.count"

private const val CONTROLLED_ROW = "meowui.preferenceSection.row.controlled"
