import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.compose.multiplatform)
}

kotlin {
    jvm("desktop") {
        compilerOptions {
            jvmTarget = JvmTarget.JVM_21
        }
    }

    sourceSets {
        getByName("desktopMain").dependencies {
            implementation(project(":meowui"))
            implementation(project(":meowui-color"))
            implementation(project(":meowui-blur"))
            implementation(project(":meowui-floating-bar"))
            implementation(project(":themes:meowui-material"))
            implementation(project(":themes:meowui-miuix"))
            implementation(project(":themes:meowui-miuix-glass"))
            // 桌面包提供 Window/application 与 Skiko 渲染；meowui 只是 implementation 依赖它。
            implementation(compose.desktop.currentOs)
            // Escape 经 ui-backhandler 转成返回事件，MeowNavHost 的返回与搜索收起都依赖它。
            implementation(libs.jetbrains.compose.ui.backhandler)
            implementation(libs.compose.material.icons.extended.cmp)
        }
    }
}

compose.desktop {
    application {
        mainClass = "io.github.lingqiqi5211.meowui.sampledesktop.MainKt"
    }
}

/**
 * 在真实窗口里跑示例的自动交互验收：Robot 发鼠标/键盘事件，断言设置值、页面栈与搜索
 * 状态，并把窗口截图写进输出目录。
 *
 * 普通 `run` 任务不受影响；只有显式调用本任务才打开验收开关。需要有可见桌面会话。
 */
tasks.register<JavaExec>("runAutomation") {
    group = "verification"
    description = "Run the desktop sample automation pass in a real window."
    dependsOn("desktopMainClasses")
    mainClass.set("io.github.lingqiqi5211.meowui.sampledesktop.MainKt")
    classpath =
        files(
            layout.buildDirectory.dir("classes/kotlin/desktop/main"),
            configurations.getByName("desktopRuntimeClasspath"),
        )
    systemProperty("meowui.desktopSample.automation", "true")
    providers.gradleProperty("meowui.desktopSample.outputDir").orNull?.let {
        systemProperty("meowui.desktopSample.outputDir", it)
    }
}
