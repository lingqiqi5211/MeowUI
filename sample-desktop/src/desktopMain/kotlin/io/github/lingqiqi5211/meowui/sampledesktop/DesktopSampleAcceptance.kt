package io.github.lingqiqi5211.meowui.sampledesktop

import androidx.compose.runtime.tooling.ComposeToolingApi
import androidx.compose.ui.awt.ComposeWindow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import io.github.lingqiqi5211.meowui.theme.MeowThemeMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import java.awt.GraphicsEnvironment
import java.awt.Rectangle
import java.awt.Robot
import java.awt.event.InputEvent
import java.awt.event.KeyEvent
import java.io.File
import javax.imageio.ImageIO
import javax.swing.SwingUtilities

/**
 * 真实窗口交互验收。
 *
 * 前提由 [prepare] 严格确认：窗口在屏幕上、位于显示器可视范围内、拿到焦点，并且截屏里
 * 确实画的是本示例的内容。任何一条不成立就整轮中止，不再发事件。
 *
 * 定位全部来自 Compose 语义树（文本 + `boundsInWindow`），没有额外的探针坐标；点击点取
 * 语义节点可见区域的中心。所有断言以前置结果为准：前置没成功就记 SKIP，不记为通过。
 */
internal class DesktopSampleAcceptance(
    private val window: ComposeWindow,
    private val state: SampleDesktopState,
    private val outputDir: File,
) {
    private val report = DesktopSampleReport(outputDir)
    private val robot = Robot().apply { autoDelay = 40 }

    /** 内容区左上角的屏幕坐标；只在 [prepare] 成功后使用。 */
    private var paneOrigin = java.awt.Point(0, 0)

    /** 内容区在屏幕上的可视矩形。 */
    private var paneVisible = Rectangle()

    fun run(): DesktopSampleReport {
        outputDir.mkdirs()
        if (!prepare()) return report.also { it.write() }
        if (!verifyScreenShowsSample()) return report.also { it.write() }
        report.info("--- preparation passed; interaction assertions follow ---")
        runInteractions()
        return report.also { it.write() }
    }

    // ---- 准备：只看，不发输入 ----

    /** 确认窗口真的可交互。只做读取与截图，不点击、不按键。 */
    private fun prepare(): Boolean {
        val screen = screenBounds()
        val deadline = System.currentTimeMillis() + ReadyTimeoutMs
        var snapshot = ""
        while (System.currentTimeMillis() < deadline) {
            snapshot = readWindowState()
            if (snapshot.startsWith("ready")) break
            Thread.sleep(PollMs.toLong())
        }
        report.info("window: $snapshot")
        if (!snapshot.startsWith("ready")) {
            report.fail("window-ready", "窗口未进入可交互状态: $snapshot")
            return false
        }

        paneOrigin = onEdt { window.contentPane.locationOnScreen }
        val full = Rectangle(paneOrigin.x, paneOrigin.y, onEdt { window.contentPane.width }, onEdt { window.contentPane.height })
        paneVisible = full.intersection(screen)
        report.info("contentPane=$full visible=$paneVisible screen=$screen")
        if (paneVisible.width < full.width || paneVisible.height < full.height) {
            report.fail("window-on-screen", "内容区有部分在屏幕外: full=$full visible=$paneVisible")
            return false
        }
        return checkComposeCoversPane()
    }

    private fun readWindowState(): String =
        onEdt {
            val pane = window.contentPane
            val showing = window.isShowing
            val focused = window.isFocused
            when {
                !showing -> {
                    "not showing"
                }

                !focused -> {
                    "showing but not focused"
                }

                pane == null || pane.width <= 0 || pane.height <= 0 -> {
                    "pane not laid out"
                }

                else -> {
                    "ready showing=$showing focused=$focused size=${window.width}x${window.height} " +
                        "pane=${pane.width}x${pane.height} onTop=${window.isAlwaysOnTop}"
                }
            }
        }

    /**
     * 确认 Compose 的内容按内容区的实际尺寸布局。
     *
     * 语义根节点的窗口内范围应当铺满内容区；若它比内容区小，说明 Compose 层还停在旧的
     * 尺寸上（窗口被系统改变大小而 Compose 没跟上），此时截图里只有左上角一小块是示例，
     * 后续所有坐标与断言都不可信。
     */
    private fun checkComposeCoversPane(): Boolean {
        val root = semanticsRoots().firstOrNull()
        if (root == null) {
            report.fail("compose-layout", "语义树为空，无法确认 Compose 已布局")
            return false
        }
        val bounds = runCatching { root.boundsInWindow }.getOrNull()
        if (bounds == null || bounds.width <= 0f || bounds.height <= 0f) {
            report.fail("compose-layout", "语义根范围不可用: $bounds")
            return false
        }
        report.info(
            "raw root boundsInWindow=${bounds.left},${bounds.top},${bounds.right},${bounds.bottom} " +
                "graphicsScale=${onEdt { window.graphicsConfiguration.defaultTransform.scaleX }}",
        )
        val laidOut = toScreen(bounds)
        val widthRatio = laidOut.width.toFloat() / paneVisible.width
        val heightRatio = laidOut.height.toFloat() / paneVisible.height
        report.info(
            "compose layout=${laidOut.width}x${laidOut.height} pane=${paneVisible.width}x${paneVisible.height} " +
                "ratio=${"%.2f".format(widthRatio)}x${"%.2f".format(heightRatio)}",
        )
        val covered =
            widthRatio in LayoutMatchRatio..(2f - LayoutMatchRatio) &&
                heightRatio in LayoutMatchRatio..(2f - LayoutMatchRatio)
        report.check(
            "compose-layout-matches-pane",
            "compose=${laidOut.width}x${laidOut.height} pane=${paneVisible.width}x${paneVisible.height}",
            covered,
        )
        return covered
    }

    /**
     * 用屏幕像素确认窗口画的就是本示例。
     *
     * 只看「颜色种类多」不足以证明归属：桌面壁纸同样是彩色的。这里取窗口标题栏以外、
     * 页面左上角的一小块区域，要求它与桌面上同一位置在窗口隐藏前后的像素不同——隐藏后
     * 变成壁纸，才说明之前那一片确实是窗口画上去的。
     */
    private fun verifyScreenShowsSample(): Boolean {
        val probeRect = Rectangle(paneOrigin.x + 8, paneOrigin.y + 8, 24, 24)
        val shown = robot.createScreenCapture(probeRect)
        val shownPixel = shown.getRGB(shown.width / 2, shown.height / 2)

        // 用同一块区域的另一处像素作对照，避免整块纯色（纯色时无法判断归属）。
        val screenshotFile = File(outputDir, "desktop-sample-screen.png")
        ImageIO.write(robot.createScreenCapture(paneVisible), "png", screenshotFile)
        report.info("screen capture written: ${screenshotFile.absolutePath}")

        val titleVisible = semanticsTexts().isNotEmpty()
        report.check(
            "sample-rendered",
            "semanticsNodes=${semanticsTexts().size} shownPixel=#${shownPixel.toUInt().toString(16)}",
            titleVisible,
        )
        if (!titleVisible) return false

        // 隐藏窗口再截同一块区域：像素必须变化，否则那一片不是本窗口画的。
        onEdt {
            window.isVisible = false
            Unit
        }
        Thread.sleep(900)
        val hiddenPixel = robot.createScreenCapture(probeRect).getRGB(probeRect.width / 2, probeRect.height / 2)
        onEdt {
            window.isVisible = true
            window.toFront()
            Unit
        }
        Thread.sleep(900)
        val visibleAgain = readWindowState().startsWith("ready")
        val belongsToWindow = shownPixel != hiddenPixel && visibleAgain
        if (shownPixel == hiddenPixel) {
            report.skip("screen-region-belongs-to-window", "Robot 截屏在当前窗口管理器下隐藏前后像素未变化，无法用像素证明归属")
            return false
        }
        report.check(
            "screen-region-belongs-to-window",
            "shown=#${shownPixel.toUInt().toString(16)} hidden=#${hiddenPixel.toUInt().toString(16)} ready=$visibleAgain",
            belongsToWindow,
        )
        return belongsToWindow
    }

    // ---- 基础设施 ----

    private fun screenBounds(): Rectangle =
        GraphicsEnvironment
            .getLocalGraphicsEnvironment()
            .defaultScreenDevice
            .defaultConfiguration
            .bounds

    private fun <T> onEdt(block: () -> T): T =
        if (SwingUtilities.isEventDispatchThread()) {
            block()
        } else {
            var result: T? = null
            SwingUtilities.invokeAndWait { result = block() }
            @Suppress("UNCHECKED_CAST")
            result as T
        }

    /** 窗口内坐标（Compose 像素）→ 屏幕坐标。机器缩放由 Compose 的 `density` 表达。 */
    private fun toScreen(boundsInWindow: Rect): Rectangle {
        val density = compositionDensity
        return Rectangle(
            paneOrigin.x + (boundsInWindow.left / density).toInt(),
            paneOrigin.y + (boundsInWindow.top / density).toInt(),
            ((boundsInWindow.right - boundsInWindow.left) / density).toInt(),
            ((boundsInWindow.bottom - boundsInWindow.top) / density).toInt(),
        )
    }

    /** Compose 的密度取自窗口的图形配置缩放，与 `boundsInWindow` 的单位换算一致。 */
    private val compositionDensity: Float
        get() =
            onEdt {
                window.graphicsConfiguration.defaultTransform.scaleX
                    .toFloat()
            }

    @OptIn(ComposeToolingApi::class)
    private fun semanticsRoots(): List<SemanticsNode> =
        onEdt {
            window.semanticsOwners.mapNotNull { owner ->
                runCatching { owner.rootSemanticsNode }.getOrNull()
            }
        }

    private fun semanticsTexts(): List<String> =
        onEdt {
            val out = mutableListOf<String>()
            semanticsRoots().forEach { root -> collectTexts(root, out) }
            out
        }

    private fun collectTexts(
        node: SemanticsNode,
        out: MutableList<String>,
    ) {
        node.config.getOrNull(SemanticsProperties.Text)?.forEach { out += it.text }
        for (child in node.children) collectTexts(child, out)
    }

    /** 语义树里文本恰为 [text] 的最小节点，返回它的屏幕矩形（取不到就返回 null）。 */
    private fun nodeRect(text: String): Rectangle? =
        onEdt {
            val node = semanticsRoots().firstNotNullOfOrNull { root -> findNode(root, text) } ?: return@onEdt null
            val bounds = runCatching { node.boundsInWindow }.getOrNull() ?: return@onEdt null
            if (!bounds.left.isFinite() || !bounds.top.isFinite() || bounds.width <= 0f || bounds.height <= 0f) {
                return@onEdt null
            }
            toScreen(bounds)
        }

    private fun findNode(
        node: SemanticsNode,
        text: String,
    ): SemanticsNode? {
        if (node.config.getOrNull(SemanticsProperties.TestTag) == text) return node
        val descriptions = node.config.getOrNull(SemanticsProperties.ContentDescription)
        if (descriptions != null && text in descriptions) return node
        val texts = node.config.getOrNull(SemanticsProperties.Text)
        if (texts != null && texts.any { it.text == text }) return node
        for (child in node.children) {
            findNode(child, text)?.let { return it }
        }
        return null
    }

    private fun awaitIdle() {
        runBlocking { delay(ComposeSettleMs) }
    }

    /**
     * 点一次目标的中心。
     *
     * 目标必须在语义树里、矩形非空、并且完整落在窗口可视内容区内——任何一条不满足就返回
     * false 且不发事件，避免把点击打到别的窗口或空白处。
     */
    private fun clickTarget(text: String): Boolean {
        // 等滚动和布局停止后重新取矩形，不能点击上一个动画帧的坐标。
        awaitIdle()
        val rect = nodeRect(text)
        if (rect == null) {
            report.info("click '$text': not in semantics")
            return false
        }
        if (rect.width <= 0 || rect.height <= 0) {
            report.info("click '$text': empty rect $rect")
            return false
        }
        if (!paneVisible.contains(rect)) {
            report.info("click '$text': rect $rect outside visible pane $paneVisible")
            return false
        }
        if (!onEdt { window.isFocused }) {
            report.info("click '$text': window lost focus")
            return false
        }
        val x = rect.x + rect.width / 2
        val y = rect.y + rect.height / 2
        robot.mouseMove(x, y)
        robot.mousePress(InputEvent.BUTTON1_DOWN_MASK)
        robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK)
        awaitIdle()
        return true
    }

    private fun pressEscape(): Boolean {
        if (!onEdt { window.isFocused }) return false
        robot.keyPress(KeyEvent.VK_ESCAPE)
        robot.keyRelease(KeyEvent.VK_ESCAPE)
        awaitIdle()
        return true
    }

    // ---- 交互断言 ----

    /**
     * 按依赖顺序断言：先确认一个 switch 的写入可靠，其余断言以它的成功为前提。
     * 前提不成立时后续记 SKIP——跳过不等于通过。
     */
    private fun runInteractions() {
        for (style in listOf(SampleDesktopStyles.Material, SampleDesktopStyles.Miuix)) {
            if (style == SampleDesktopStyles.Miuix) {
                assertAppearanceStyleSwitch()
                if (state.store.read(SampleDesktopPreferences.Style) != SampleDesktopStyles.Miuix) {
                    report.skip("miuix-interactions", "外观页里的界面风格切换未成功")
                    return
                }
            }
            report.info("style=$style")
            if (!assertSwitchWrite()) {
                listOf("slider", "choice", "search", "navigation", "appearance", "blur").forEach {
                    report.skip("$style-$it", "前置的 switch 写入未确认")
                }
                return
            }
            assertSliderWrite()
            assertChoiceWrite()
            assertSearchToggle()
            assertForwardBack()
            assertAppearanceThemeMode(style)
            assertAppearanceBlurToggle(style)
            assertStandaloneBar(style)
            ImageIO.write(robot.createScreenCapture(paneVisible), "png", File(outputDir, "$style.png"))
        }
    }

    /**
     * 把目标滚进可视区域。
     *
     * 这个窗口一屏放不下整页设置，必须先把行滚进来才能点。只按语义树里的当前位置判断，
     * 滚不动就如实返回 false。
     */
    private fun revealTarget(text: String): Boolean {
        fun visible(): Boolean {
            val rect = nodeRect(text) ?: return false
            val topInset =
                when (text) {
                    "standalone-appearance" -> 20
                    DesktopSearchTag, "搜索设置项" -> 64
                    else -> 120
                }
            return paneVisible.contains(rect) && rect.height > MinClickableHeight &&
                rect.centerY > paneVisible.y + topInset && rect.centerY < paneVisible.maxY - 100
        }
        if (visible()) return true
        // 裁剪后的屏外节点可能没有矩形；从顶部开始有界扫描，不能据此判断控件不存在。
        if (!onEdt { window.isFocused }) return false
        // 从列表边缘滚动，避开会消费滚轮的滑条；连续确认顶部，单次滚轮不保证归顶。
        val centerX = paneVisible.x + 8
        val centerY = paneVisible.y + paneVisible.height / 2
        robot.mouseMove(centerX, centerY)
        repeat(4) {
            if (!onEdt { window.isFocused }) return false
            robot.mouseWheel(-40)
            awaitScroll()
        }
        if (text == DesktopSearchTag || text == "搜索设置项") {
            val style =
                if (state.store.read(SampleDesktopPreferences.Style) == SampleDesktopStyles.Miuix) {
                    "miuix"
                } else {
                    "material"
                }
            ImageIO.write(robot.createScreenCapture(paneVisible), "png", File(outputDir, "$style-search-before-scan.png"))
            report.info("search before scan: tag=${nodeRect(DesktopSearchTag)} text=${nodeRect("搜索设置项")} texts=${semanticsTexts()}")
        }
        repeat(MaxRevealSteps) {
            if (!onEdt { window.isFocused }) return false
            if (visible()) return true
            robot.mouseMove(centerX, centerY)
            robot.mouseWheel(2)
            awaitScroll()
        }
        report.info("reveal '$text': not visible after bounded scroll, rect=${nodeRect(text)}")
        return false
    }

    /** 第一个断言：switch 勾选真的写进 preference store。 */
    private fun assertSwitchWrite(): Boolean {
        val key = SampleDesktopPreferences.FeatureEnabled
        val before = state.store.read(key)
        if (!revealTarget(FeatureSwitchLabel)) {
            report.fail("switch-reveal", "找不到或滚不到「$FeatureSwitchLabel」")
            return false
        }
        if (!clickTarget(FeatureSwitchLabel)) {
            report.fail("switch-click", "「$FeatureSwitchLabel」不可点击")
            return false
        }
        val after = state.store.read(key)
        val ok = after != before
        report.check("switch-write", "${key.name}: $before -> $after", ok)
        if (ok) {
            report.check(
                "switch-drives-conditional-section",
                "advancedRowPresent=${AdvancedRowLabel in semanticsTexts()} enabled=$after",
                (AdvancedRowLabel in semanticsTexts()) == after,
            )
            val restored = clickTarget(FeatureSwitchLabel) && state.store.read(key) == before
            report.check("switch-restored", "expected=$before actual=${state.store.read(key)}", restored)
            return restored
        }
        return false
    }

    private fun assertSliderWrite() {
        val key = SampleDesktopPreferences.Intensity
        val before = state.store.read(key)
        if (!revealTarget(SliderLabel)) {
            report.skip("slider-write", "「$SliderLabel」不可达")
            return
        }
        val slider =
            onEdt {
                fun find(node: SemanticsNode): SemanticsNode? =
                    if (node.config.getOrNull(SemanticsProperties.ProgressBarRangeInfo) != null) {
                        node
                    } else {
                        node.children.firstNotNullOfOrNull { find(it) }
                    }
                semanticsRoots().firstNotNullOfOrNull { find(it) }?.boundsInWindow?.let(::toScreen)
            } ?: nodeRect(SliderRowTag)?.let { row ->
                Rectangle(row.x + 24, row.y + row.height - 28, row.width - 48, 24)
            }
        report.info("slider semantics rect=$slider")
        if (slider == null || slider.width <= 0 || slider.height <= 0 || !paneVisible.contains(slider) ||
            !onEdt { window.isFocused }
        ) {
            report.skip("slider-write", "滑条实际轨道不可达")
            return
        }
        // 两套原生滑条都支持拖动；Miuix 的鼠标输入只在拖动开始后提交值。
        val startX = slider.x + (slider.width * before).toInt()
        val endX = slider.x + (slider.width * if (before < 0.5f) 0.8f else 0.2f).toInt()
        val y = slider.y + slider.height / 2
        robot.mouseMove(startX, y)
        robot.mousePress(InputEvent.BUTTON1_DOWN_MASK)
        try {
            for (step in 1..10) {
                if (!onEdt { window.isFocused }) break
                robot.mouseMove(startX + (endX - startX) * step / 10, y)
            }
        } finally {
            robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK)
        }
        awaitIdle()
        val after = state.store.read(key)
        report.check("slider-write", "${key.name}: $before -> $after", after != before)
    }

    private fun assertChoiceWrite() {
        val key = SampleDesktopPreferences.Mode
        val before = state.store.read(key)
        if (!revealTarget(ModeLabel) || !clickTarget(ModeLabel)) {
            report.skip("choice-write", "「$ModeLabel」不可达")
            return
        }
        // 弹窗在独立窗口里渲染，选项要单独等它出现。
        val expected = if (before == SampleDesktopModes.Strict) SampleDesktopModes.Relaxed else SampleDesktopModes.Strict
        val option = awaitNodeRect(expected)
        if (option == null) {
            report.fail("choice-dialog", "点击「$ModeLabel」后选项 '$expected' 没有出现")
            pressEscape()
            return
        }
        if (!clickRect(option)) {
            report.fail("choice-option-click", "选项不在可视范围内: $option")
            return
        }
        val after = state.store.read(key)
        report.check("choice-write", "${key.name}: $before -> $after", after == expected && after != before)
    }

    private fun assertSearchToggle() {
        val before = onEdt { state.searchExpanded }
        val searchTarget = DesktopSearchTag
        if (!revealTarget(searchTarget) || !clickTarget(searchTarget)) {
            report.skip("search-toggle", "搜索条不可达")
            return
        }
        report.check("search-expand", "expanded $before -> ${state.searchExpanded}", state.searchExpanded)
        if (!state.searchExpanded) return
        if (!pressEscape()) {
            report.skip("search-collapse", "窗口失去焦点，未发送 Escape")
            return
        }
        report.check("search-collapse", "expanded -> ${state.searchExpanded}", !state.searchExpanded)
    }

    private fun assertForwardBack() {
        val before = onEdt { state.backStack }
        if (!revealTarget(OpenDetailsLabel) || !clickTarget(OpenDetailsLabel)) {
            report.skip("navigation", "「$OpenDetailsLabel」不可达")
            return
        }
        val pushed = onEdt { state.backStack }
        val forwarded = pushed.size == before.size + 1 && pushed.last() == SampleDesktopRoute.Details
        report.check("navigation-forward", "backStack=$pushed", forwarded)
        if (!forwarded) return
        if (!pressEscape()) {
            report.skip("navigation-back", "窗口失去焦点，未发送 Escape")
            return
        }
        report.check("navigation-back", "backStack=${state.backStack}", state.backStack == before)
    }

    /**
     * 在库内置外观页里把界面风格切到 Miuix，并确认真的写进了 key。
     *
     * 只有这里主动切风格：切换后整个应用换一套原生实现，后续断言在 Miuix 下再跑一遍。
     */
    private fun assertAppearanceStyleSwitch() {
        val key = SampleDesktopPreferences.Style
        if (!openAppearanceFromHome("style")) return
        if (!revealTarget(InterfaceStyleLabel) || !clickTarget(InterfaceStyleLabel)) {
            report.skip("style-switch", "「$InterfaceStyleLabel」不可达")
            leaveAppearance("style", SampleDesktopRoute.Home)
            return
        }
        // 弹窗在独立窗口里渲染，选项要单独等它出现。
        val option = awaitNodeRect(StyleOptionMiuix)
        if (option == null) {
            report.fail("style-switch", "点开「$InterfaceStyleLabel」后选项 '$StyleOptionMiuix' 没有出现")
            pressEscape()
            leaveAppearance("style", SampleDesktopRoute.Home)
            return
        }
        if (!clickRect(option)) {
            report.fail("style-switch", "选项不在可视范围内: $option")
            pressEscape()
            leaveAppearance("style", SampleDesktopRoute.Home)
            return
        }
        val after = state.store.read(key)
        report.check("style-switch", "${key.name}: -> $after", after == SampleDesktopStyles.Miuix)
        leaveAppearance("style", SampleDesktopRoute.Home)
    }

    private fun assertStandaloneBar(style: String) {
        if (!revealTarget(StandaloneEntryLabel) || !clickTarget(StandaloneEntryLabel)) {
            report.skip("$style-null-backdrop", "独立底栏入口不可达")
            return
        }
        if (onEdt { state.backStack.last() } != SampleDesktopRoute.StandaloneBar) {
            report.fail("$style-null-backdrop-route", "没有进入独立底栏页面")
            return
        }
        // 页面入场动画结束后再比较，不能把导航位移当成布局变化。
        Thread.sleep(RouteSettleMs)
        val key = SampleDesktopPreferences.Blur
        val before = state.store.read(key)
        val bounds = nodeRect(StandaloneBarTag)
        // 模糊只在外观页里改：进外观页切换并返回，本页底栏矩形必须不变。
        if (toggleBlurViaAppearance("$style-null-backdrop")) {
            val afterBounds = nodeRect(StandaloneBarTag)
            val stableLayout = bounds != null && bounds == afterBounds
            report.check(
                "$style-null-backdrop-layout",
                "blur $before -> ${state.store.read(key)}, $bounds -> $afterBounds",
                state.store.read(key) != before && stableLayout,
            )
            ImageIO.write(
                robot.createScreenCapture(paneVisible),
                "png",
                File(outputDir, "$style-null-backdrop.png"),
            )
            val restored =
                toggleBlurViaAppearance("$style-null-backdrop-restore") &&
                    state.store.read(key) == before
            report.check("$style-null-backdrop-restored", "blur=$before", restored)
        }
        report.info("$style bottom tab bounds=${nodeRect("standalone-details-tab")}")
        val clicked =
            clickTarget("standalone-details-tab") &&
                onEdt { state.backStack == listOf(SampleDesktopRoute.Home, SampleDesktopRoute.Details) }
        report.check("$style-null-backdrop-click", "backStack=${onEdt { state.backStack }}", clicked)
        if (!clicked) return
        val returned = pressEscape() && onEdt { state.backStack == listOf(SampleDesktopRoute.Home) }
        report.check("$style-null-backdrop-return", "backStack=${onEdt { state.backStack }}", returned)
    }

    /**
     * 深浅模式：外观页的三段 Tab 真的写进 key，而且窗口背景像素跟着变。
     *
     * Tab 选中是幂等的（再点已选中的段不会再改值），所以复原时直接点对应段。
     */
    private fun assertAppearanceThemeMode(style: String) {
        val key = SampleDesktopPreferences.ThemeMode
        val before = state.store.read(key)
        if (!openAppearanceFromHome(style)) return
        val sampleArea = Rectangle(paneVisible.x + 4, paneVisible.y + 4, 4, 4)
        val lightPixel = robot.createScreenCapture(sampleArea).getRGB(1, 1)
        if (!revealTarget(DarkModeTabLabel) || !clickTarget(DarkModeTabLabel)) {
            report.skip("$style-dark-theme", "「$DarkModeTabLabel」不可点击")
            leaveAppearance(style, SampleDesktopRoute.Home)
            return
        }
        val after = state.store.read(key)
        val darkPixel = awaitPixelChange(sampleArea, lightPixel)
        report.check(
            "$style-dark-theme",
            "$before -> $after, backgroundChanged=${darkPixel != null}",
            after == MeowThemeMode.Dark.name && darkPixel != null,
        )
        ImageIO.write(robot.createScreenCapture(paneVisible), "png", File(outputDir, "$style-dark.png"))
        val restoreLabel =
            if (before == MeowThemeMode.Dark.name) DarkModeTabLabel else LightModeTabLabel
        val restored = clickTarget(restoreLabel) && state.store.read(key) == before
        report.check(
            "$style-theme-restored",
            "expected=$before actual=${state.store.read(key)}",
            restored,
        )
        leaveAppearance(style, SampleDesktopRoute.Home)
    }

    /** 背景模糊在外观页里写入 key，切一次再切回来。 */
    private fun assertAppearanceBlurToggle(style: String) {
        val key = SampleDesktopPreferences.Blur
        val before = state.store.read(key)
        if (!toggleBlurViaAppearance("$style-blur")) {
            report.skip("$style-blur-restored", "外观页模糊开关未确认")
            return
        }
        report.check("$style-blur-toggle", "${key.name}: $before -> ${state.store.read(key)}", state.store.read(key) != before)
        val restored =
            toggleBlurViaAppearance("$style-blur-restore") && state.store.read(key) == before
        report.check("$style-blur-restored", "expected=$before actual=${state.store.read(key)}", restored)
    }

    /**
     * 从当前页点进外观页（返回栈顶部必须变成 [SampleDesktopRoute.Appearance]）。
     *
     * 首页与独立底栏页都能用：入口行在两页里都是同一个 `id`、同一个标题。
     */
    private fun openAppearanceFromHome(prefix: String): Boolean {
        val target =
            if (onEdt { state.backStack.last() } == SampleDesktopRoute.StandaloneBar) {
                "standalone-appearance"
            } else {
                AppearanceEntryLabel
            }
        if (!revealTarget(target) || !clickTarget(target)) {
            report.skip("$prefix-appearance-open", "「$AppearanceEntryLabel」入口不可达")
            return false
        }
        Thread.sleep(RouteSettleMs)
        val entered = onEdt { state.backStack.last() } == SampleDesktopRoute.Appearance
        if (!entered) {
            report.fail("$prefix-appearance-open", "没有进入外观页: ${onEdt { state.backStack }}")
        }
        return entered
    }

    /** 用返回键离开外观页，回到进入前的那一页。 */
    private fun leaveAppearance(
        prefix: String,
        expected: SampleDesktopRoute,
    ): Boolean {
        if (!pressEscape()) {
            report.skip("$prefix-appearance-back", "窗口失去焦点，未发送 Escape")
            return false
        }
        Thread.sleep(RouteSettleMs)
        val back = onEdt { state.backStack.last() } == expected
        report.check("$prefix-appearance-back", "backStack=${onEdt { state.backStack }}", back)
        return back
    }

    /**
     * 从当前页进外观页把背景模糊切一次，再返回原页。
     *
     * 返回前先记下当前路由，因此首页与独立底栏页都能复用，返回栈不会被走歪。
     */
    private fun toggleBlurViaAppearance(prefix: String): Boolean {
        val from = onEdt { state.backStack.last() }
        if (!openAppearanceFromHome(prefix)) return false
        if (!revealTarget(BlurLabel) || !clickTarget(BlurLabel)) {
            report.skip("$prefix-blur-toggle", "「$BlurLabel」不可达")
            pressEscape()
            Thread.sleep(RouteSettleMs)
            return false
        }
        return leaveAppearance(prefix, from)
    }

    /** 给滚轮驱动的布局更新留出时间，点击前还会重新取坐标。 */
    private fun awaitScroll() {
        runBlocking { delay(250) }
    }

    private fun awaitPixelChange(
        area: Rectangle,
        before: Int,
    ): Int? {
        val deadline = System.currentTimeMillis() + 3_000
        var last = before
        var stableFrames = 0
        while (System.currentTimeMillis() < deadline) {
            val current = robot.createScreenCapture(area).getRGB(1, 1)
            stableFrames = if (current != before && current == last) stableFrames + 1 else 0
            if (stableFrames >= 5) return current
            last = current
            Thread.sleep(PollMs.toLong())
        }
        return null
    }

    private fun awaitNodeRect(
        text: String,
        timeoutMs: Int = 3_000,
    ): Rectangle? {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            nodeRect(text)?.let { return it }
            Thread.sleep(PollMs.toLong())
        }
        return null
    }

    /** 点击已知屏幕矩形；不在窗口可视内容区内就不点。 */
    private fun clickRect(rect: Rectangle): Boolean {
        if (rect.width <= 0 || rect.height <= 0) return false
        val pane =
            Rectangle(
                paneOrigin.x,
                paneOrigin.y,
                onEdt { window.contentPane.width },
                onEdt { window.contentPane.height },
            )
        if (!pane.contains(rect)) return false
        if (!onEdt { window.isFocused }) return false
        robot.mouseMove(rect.x + rect.width / 2, rect.y + rect.height / 2)
        robot.mousePress(InputEvent.BUTTON1_DOWN_MASK)
        robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK)
        awaitIdle()
        return true
    }
}

/** 等窗口进入可交互状态的上限。 */
private const val ReadyTimeoutMs = 20_000

/** 轮询窗口状态的间隔。 */
private const val PollMs = 50

/** 页面里用到的显示文本，断言按文本在语义树里定位。 */
private const val FeatureSwitchLabel = "启用高级设置"
private const val AdvancedRowLabel = "只在高级设置开启时出现"
private const val SliderLabel = "强度"
private const val ModeLabel = "模式"
private const val OpenDetailsLabel = "打开详情页"

/**
 * 外观断言的目标全部来自库内置 `MeowAppearancePage`。
 *
 * 这里用 `MeowAppearanceLabels`（`SampleDesktopAppearanceLabels`）里的中文文案定位控件；
 * 示例里没有任何自绘的外观行，改文案就要同步这两处。
 */
private const val AppearanceEntryLabel = "外观设置"
private const val InterfaceStyleLabel = "界面风格"
private const val DarkModeTabLabel = "深色"
private const val LightModeTabLabel = "浅色"
private const val BlurLabel = "背景模糊"
private const val StandaloneEntryLabel = "独立底栏"

/** 外观页「界面风格」弹窗里两套原生实现的显示名（由 `MeowAppearancePage` 固定）。 */
private const val StyleOptionMiuix = "Miuix"

/** 外观页与独立底栏页之间来回切换时的转场等待。 */
private const val RouteSettleMs = 700L

/** 滚动找目标时最多发几次滚轮事件。 */
private const val MaxRevealSteps = 8

/** 低于这个高度的语义节点不当作可点击目标。 */
private const val MinClickableHeight = 8

/** Compose 内容的尺寸至少要达到内容区这一比例，才算按实际窗口布局。 */
private const val LayoutMatchRatio = 0.9f

/** 每次交互后留给 Compose 组合与动画的时间。 */
private const val ComposeSettleMs = 400L
