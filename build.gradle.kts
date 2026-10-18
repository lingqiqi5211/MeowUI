import org.gradle.api.publish.maven.tasks.AbstractPublishToMaven

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.android.kotlin.multiplatform.library) apply false
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.compose.multiplatform) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.maven.publish) apply false
}

// group 与 version 由根目录 gradle.properties 的 GROUP / VERSION_NAME 提供，
// vanniktech maven-publish 插件会读取同一份值作为发布坐标。
allprojects {
    group = property("GROUP") as String
    version = property("VERSION_NAME") as String
}

// 当前未配置需认证的 Miuix GitHub Packages 快照仓库；阻止 UI 及其 Xposed 入口的 Maven 发布。
// POM 生成与常规构建仍可用于检查，独立 core 不受此限制。
subprojects {
    if (path in setOf(":meowui", ":meowui-xposed") &&
        providers.gradleProperty("meowui.miuix.mode").getOrElse("source") == "source"
    ) {
        tasks.withType<AbstractPublishToMaven>().configureEach {
            doFirst {
                throw GradleException(
                    "MeowUI source mode cannot be published: authenticated Miuix SNAPSHOT repository consumption is not configured. " +
                        "Use the source composite build; generated POMs are for inspection only.",
                )
            }
        }
    }
}
