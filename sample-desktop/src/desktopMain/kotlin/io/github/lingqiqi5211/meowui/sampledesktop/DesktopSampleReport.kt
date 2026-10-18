package io.github.lingqiqi5211.meowui.sampledesktop

import java.io.File
import java.text.SimpleDateFormat
import java.util.Date

/**
 * 自动验收报告。
 *
 * 三种结果分开记：`pass` 只给真正观察到的事实，`fail` 是观察到与预期不符，`skip` 是前置
 * 条件不成立、没有做断言。跳过不计入失败，也不写成通过——缺少前置的断言不能算证据。
 */
internal class DesktopSampleReport(
    private val outputDir: File,
) {
    private val lines = mutableListOf<String>()

    var failed = 0
        private set

    var skipped = 0
        private set

    var passed = 0
        private set

    private val startedAt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(Date())

    fun info(message: String) {
        lines += "INFO  $message"
    }

    fun pass(
        name: String,
        detail: String,
    ) {
        passed++
        lines += "PASS  $name — $detail"
    }

    fun fail(
        name: String,
        detail: String,
    ) {
        failed++
        lines += "FAIL  $name — $detail"
    }

    fun skip(
        name: String,
        reason: String,
    ) {
        skipped++
        lines += "SKIP  $name — $reason"
    }

    fun check(
        name: String,
        detail: String,
        condition: Boolean,
    ) {
        if (condition) pass(name, detail) else fail(name, detail)
    }

    val succeeded: Boolean
        get() = passed > 0 && failed == 0 && skipped == 0

    /** 收尾；失败或跳过必要检查均不能作为验收通过。 */
    fun write(): File {
        outputDir.mkdirs()
        val file = File(outputDir, "desktop-sample-report.txt")
        val body =
            buildString {
                appendLine("MeowUI desktop sample acceptance — started $startedAt")
                lines.forEach(::appendLine)
                appendLine("SUMMARY pass=$passed fail=$failed skip=$skipped")
                appendLine("RESULT ${if (succeeded) "PASS" else "INCOMPLETE"} (failures=$failed, skipped=$skipped)")
            }
        file.writeText(body)
        print(body)
        return file
    }
}
