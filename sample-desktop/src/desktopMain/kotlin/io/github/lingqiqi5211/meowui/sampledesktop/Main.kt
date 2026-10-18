package io.github.lingqiqi5211.meowui.sampledesktop

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.awt.GraphicsEnvironment
import java.io.File
import kotlin.system.exitProcess

/** 期望的窗口尺寸上限（dp）。 */
private val PreferredWindowSize = DpSize(1100.dp, 720.dp)

/** AWT 可用区域已经使用逻辑坐标，与 Compose 窗口 dp 对应，不再除以屏幕缩放。 */
private fun defaultWindowSize(): DpSize {
    val screen = GraphicsEnvironment.getLocalGraphicsEnvironment().maximumWindowBounds
    return DpSize(
        width = minOf(PreferredWindowSize.width.value, screen.width * 0.92f).dp,
        height = minOf(PreferredWindowSize.height.value, screen.height * 0.92f).dp,
    )
}

/** 打开自动验收模式的系统属性；只有显式传入才改变行为，正常启动不受影响。 */
private const val AutomationProperty = "meowui.desktopSample.automation"

/** 自动验收输出目录，截图与报告都写在这里。 */
private const val OutputDirProperty = "meowui.desktopSample.outputDir"

/**
 * 示例入口：一个普通窗口。
 *
 * 正常启动保持窗口；显式启用验收时才发送输入、保存报告并退出。
 */
fun main() {
    val automation = System.getProperty(AutomationProperty) == "true"
    val outputDir =
        System
            .getProperty(OutputDirProperty)
            ?.let(::File)
            ?: File(System.getProperty("java.io.tmpdir"), "meowui-desktop-sample")

    application {
        val state = remember { SampleDesktopState() }
        val windowState = rememberWindowState(size = defaultWindowSize())
        Window(
            onCloseRequest = ::exitApplication,
            state = windowState,
            title = "MeowUI Desktop Sample",
        ) {
            if (automation) {
                // 验收模式需要窗口在前台，否则 Robot 的点击会落到别的窗口上。
                window.isAlwaysOnTop = true
            }
            SampleDesktopApp(state = state)
            if (automation) {
                LaunchedEffect(Unit) {
                    val report =
                        withContext(Dispatchers.IO) {
                            runCatching {
                                DesktopSampleAcceptance(window, state, outputDir).run()
                            }.getOrElse { cause ->
                                DesktopSampleReport(outputDir).apply {
                                    fail("harness", "自动验收抛出异常: $cause")
                                    cause.printStackTrace()
                                    write()
                                }
                            }
                        }
                    exitProcess(if (report.succeeded) 0 else 1)
                }
            }
        }
    }
}
