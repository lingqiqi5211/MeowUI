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

// 默认 group 与 version 由根目录 gradle.properties 的 GROUP / VERSION_NAME 提供；
// 应用了 meowui.publish 的库模块可在此基础上按模块名独立覆盖版本，并自动按是否依赖 Miuix 源码控制发布门禁。
allprojects {
    group = providers.gradleProperty("GROUP").get()
    if (version == "unspecified") {
        version = providers.gradleProperty("VERSION_NAME").get()
    }
}
