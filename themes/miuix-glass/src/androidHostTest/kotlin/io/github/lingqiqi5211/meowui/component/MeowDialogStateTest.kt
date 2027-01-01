package io.github.lingqiqi5211.meowui.component

import android.graphics.Canvas
import android.os.Looper
import android.view.View.MeasureSpec
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.AnnotatedString
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.lingqiqi5211.meowui.core.MeowUiStyle
import io.github.lingqiqi5211.meowui.theme.MeowAppearance
import io.github.lingqiqi5211.meowui.theme.MeowTheme
import io.github.lingqiqi5211.meowui.theme.MeowThemeMode
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowDialog
import java.time.Duration

@RunWith(AndroidJUnit4::class)
@Config(sdk = [33], qualifiers = "w411dp-h891dp")
@GraphicsMode(GraphicsMode.Mode.LEGACY)
class MeowDialogStateTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun materialHiddenDialogsSkipValidationAndOptionReads() {
        assertHiddenWork(MeowUiStyle.MaterialExpressive)
    }

    @Test
    fun miuixHiddenDialogsSkipValidationAndOptionReads() {
        assertHiddenWork(MeowUiStyle.Miuix)
    }

    @Test
    fun materialInputPreservesDraftAndObservesValidationRules() {
        assertInputLifecycle(MeowUiStyle.MaterialExpressive)
    }

    @Test
    fun miuixInputPreservesDraftAndObservesValidationRules() {
        assertInputLifecycle(MeowUiStyle.Miuix)
    }

    @Test
    fun miuixAlertKeepsResultDuringExitAndIgnoresClosingActions() {
        var result by mutableStateOf<String?>("Saved")
        var confirmations = 0
        var cancellations = 0
        setPage {
            MeowTheme(config = TestFullMeowConfig, appearance = appearance(MeowUiStyle.Miuix)) {
                MeowAlertDialog(
                    show = result != null,
                    title = "Result",
                    message = result.orEmpty(),
                    onConfirm = { confirmations++ },
                    onDismissRequest = { cancellations++ },
                    confirmModifier = Modifier.testTag("confirm"),
                    cancelModifier = Modifier.testTag("cancel"),
                )
            }
        }
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        compose.runOnIdle { result = null }
        compose.mainClock.advanceTimeBy(32)
        compose.onNodeWithText("Saved").assertExists()
        compose.onNodeWithTag("confirm").performClick()
        compose.onNodeWithTag("cancel").performClick()
        compose.runOnIdle {
            assertEquals(0, confirmations)
            assertEquals(0, cancellations)
        }
        compose.mainClock.advanceTimeBy(500)
        compose.onNodeWithText("Saved").assertDoesNotExist()
        compose.mainClock.autoAdvance = true
        compose.runOnIdle { result = "New result" }
        compose.onNodeWithText("New result").assertExists()
    }

    @Test
    fun miuixInputKeepsDraftAndErrorDuringExitWithoutValidation() {
        var show by mutableStateOf(true)
        var initialValue by mutableStateOf("initial")
        var rejected by mutableStateOf(true)
        var validations = 0
        setPage {
            MeowTheme(config = TestFullMeowConfig, appearance = appearance(MeowUiStyle.Miuix)) {
                MeowTextInputDialog(
                    show = show,
                    title = "Input",
                    initialValue = initialValue,
                    validator = {
                        validations++
                        if (rejected) "Rejected" else null
                    },
                    onConfirm = {},
                    onDismissRequest = {},
                    fieldModifier = Modifier.testTag("field"),
                    confirmModifier = Modifier.testTag("confirm"),
                )
            }
        }
        compose.onNodeWithTag("field").performTextReplacement("draft")
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        val countBeforeClose =
            compose.runOnIdle {
                show = false
                initialValue = "reopened"
                rejected = false
                validations
            }
        compose.mainClock.advanceTimeBy(32)
        compose.onNodeWithTag("field").assertTextEquals("draft")
        compose.onNodeWithText("Rejected").assertExists()
        compose.onNodeWithTag("confirm").assertIsNotEnabled()
        compose.runOnIdle { assertEquals(countBeforeClose, validations) }
        compose.mainClock.advanceTimeBy(500)
        compose.mainClock.autoAdvance = true
        compose.runOnIdle { show = true }
        compose.onNodeWithTag("field").assertTextEquals("reopened")
        compose.onNodeWithTag("confirm").assertIsEnabled()
        compose.onNodeWithText("Rejected").assertDoesNotExist()
    }

    @Test
    fun materialPopupSubmitsEachSelectionOnceIncludingNull() {
        assertPopupSubmission(MeowUiStyle.MaterialExpressive)
    }

    @Test
    fun miuixPopupSubmitsEachSelectionOnceIncludingNull() {
        assertPopupSubmission(MeowUiStyle.Miuix)
    }

    @Test
    fun materialGroupedPopupStaysOpenAndRejectsDisabledOptions() {
        assertGroupedPopup(MeowUiStyle.MaterialExpressive)
    }

    @Test
    fun miuixGroupedPopupStaysOpenAndRejectsDisabledOptions() {
        assertGroupedPopup(MeowUiStyle.Miuix)
    }

    private fun assertGroupedPopup(style: MeowUiStyle) {
        var selected by mutableStateOf("Alpha")
        val submissions = mutableListOf<String>()
        setPage {
            MeowTheme(config = TestFullMeowConfig, appearance = appearance(style)) {
                MeowPopupPreference(
                    title = "Grouped choice",
                    value = selected,
                    options = emptyList(),
                    groups = listOf(listOf("Alpha", "Beta"), listOf("Disabled", "Gamma")),
                    optionEnabled = { it != "Disabled" },
                    collapseOnSelection = false,
                    onValueChange = {
                        submissions += it
                        selected = it
                    },
                    modifier = Modifier.testTag("popup"),
                )
            }
        }
        compose.onNodeWithTag("popup").performClick()
        compose.onNodeWithText("Disabled").assertIsNotEnabled().performTouchInput { click() }
        compose.runOnIdle { assertEquals(emptyList<String>(), submissions) }
        compose.onNodeWithText("Beta").performClick()
        compose.onNodeWithText("Gamma").assertExists().performClick()
        compose.onNodeWithText("Disabled").assertExists()
        compose.runOnIdle { assertEquals(listOf("Beta", "Gamma"), submissions) }
    }

    private fun assertPopupSubmission(style: MeowUiStyle) {
        var selected by mutableStateOf<String?>("Alpha")
        val submissions = mutableListOf<String?>()
        setPage {
            MeowTheme(config = TestFullMeowConfig, appearance = appearance(style)) {
                MeowPopupPreference(
                    title = "Choice",
                    value = selected,
                    options = listOf("Alpha", "Beta", null),
                    optionLabel = { it ?: "None" },
                    onValueChange = {
                        submissions += it
                        selected = it
                    },
                    modifier = Modifier.testTag("popup"),
                )
            }
        }
        compose.onNodeWithTag("popup").performClick()
        compose.onNodeWithText("Beta").performClick()
        compose.runOnIdle { assertEquals(listOf("Beta"), submissions) }
        compose.onNodeWithTag("popup").performClick()
        compose.onNodeWithText("None").performClick()
        compose.runOnIdle { assertEquals(listOf("Beta", null), submissions) }
    }

    private fun assertHiddenWork(style: MeowUiStyle) {
        var title by mutableStateOf("Initial")
        var validations = 0
        var optionReads = 0
        val options =
            object : AbstractList<Int>() {
                override val size: Int = 100

                override fun get(index: Int): Int {
                    optionReads++
                    return index
                }
            }
        setPage {
            MeowTheme(config = TestFullMeowConfig, appearance = appearance(style)) {
                MeowTextInputDialog(
                    show = false,
                    title = title,
                    initialValue = "value",
                    onConfirm = {},
                    onDismissRequest = {},
                    validator = {
                        validations++
                        null
                    },
                )
                MeowSingleChoiceDialog(
                    show = false,
                    title = title,
                    selected = 99,
                    options = options,
                    onSelected = {},
                    onDismissRequest = {},
                )
            }
        }
        compose.runOnIdle { title = "Updated" }
        compose.runOnIdle {
            assertEquals(0, validations)
            assertEquals(0, optionReads)
        }
    }

    private fun assertInputLifecycle(style: MeowUiStyle) {
        var show by mutableStateOf(false)
        var initialValue by mutableStateOf("initial")
        var rejected by mutableStateOf(false)
        var submitted: String? = null
        var validations = 0
        setPage {
            MeowTheme(config = TestFullMeowConfig, appearance = appearance(style)) {
                val validator: (String) -> String? =
                    remember {
                        {
                            validations++
                            if (rejected) "Rejected" else null
                        }
                    }
                MeowTextInputDialog(
                    show = show,
                    title = "Input",
                    initialValue = initialValue,
                    validator = validator,
                    onConfirm = {
                        submitted = it
                        show = false
                    },
                    onDismissRequest = { show = false },
                    fieldModifier = Modifier.testTag("field"),
                    confirmModifier = Modifier.testTag("confirm"),
                )
            }
        }
        compose.mainClock.autoAdvance = style != MeowUiStyle.MaterialExpressive
        compose.runOnIdle { show = true }
        settleDialogWindow()
        compose.onNodeWithTag("field").performTextReplacement("draft")
        compose.runOnIdle {
            initialValue = "external"
            rejected = true
        }
        settleDialogWindow()
        assertDraft("draft")
        compose.onNodeWithText("Rejected").assertExists()
        compose.onNodeWithTag("confirm").assertIsNotEnabled()
        compose.runOnIdle { rejected = false }
        settleDialogWindow()
        compose.onNodeWithTag("confirm").assertIsEnabled().performClick()
        settleDialogWindow()
        val validationsAfterClose = compose.runOnIdle {
            assertEquals("draft", submitted)
            validations
        }
        compose.runOnIdle {
            initialValue = "reopened"
            rejected = true
        }
        settleDialogWindow()
        compose.runOnIdle {
            assertEquals(validationsAfterClose, validations)
            show = true
        }
        settleDialogWindow()
        assertDraft("reopened")
        compose.onNodeWithTag("confirm").assertIsNotEnabled()
    }

    private fun assertDraft(value: String) {
        compose.onNodeWithTag("field").assert(
            SemanticsMatcher.expectValue(SemanticsProperties.EditableText, AnnotatedString(value)),
        )
    }

    private fun settleDialogWindow() {
        if (compose.mainClock.autoAdvance) {
            compose.waitForIdle()
            return
        }
        // Robolectric does not draw the Material dialog's separate window on each Compose frame.
        repeat(2) {
            compose.runOnUiThread { Snapshot.sendApplyNotifications() }
            compose.mainClock.advanceTimeBy(320)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(48))
            compose.runOnUiThread {
                val decor = ShadowDialog.getLatestDialog()?.window?.decorView ?: return@runOnUiThread
                if (!decor.isAttachedToWindow) return@runOnUiThread
                val metrics = decor.resources.displayMetrics
                decor.forceLayout()
                decor.measure(
                    MeasureSpec.makeMeasureSpec(metrics.widthPixels, MeasureSpec.AT_MOST),
                    MeasureSpec.makeMeasureSpec(metrics.heightPixels, MeasureSpec.AT_MOST),
                )
                decor.layout(0, 0, decor.measuredWidth, decor.measuredHeight)
                decor.draw(Canvas())
            }
        }
    }

    // Keep an activity layout behind dialogs that attach their own Android window.
    private fun setPage(content: @Composable () -> Unit) {
        compose.setContent { Box(Modifier.fillMaxSize()) { content() } }
    }

    private fun appearance(style: MeowUiStyle) =
        MeowAppearance(
            style = style,
            themeMode = MeowThemeMode.Light,
            dynamicColor = false,
        )
}
