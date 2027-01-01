import io.github.lingqiqi5211.meowui.buildlogic.configureMeowKmpLibrary

plugins {
    id("meowui.kmp.library")
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.compose.multiplatform)
    id("meowui.publish")
}

configureMeowKmpLibrary(
    namespace = "io.github.lingqiqi5211.meowui",
    withAndroidHostTestResources = true,
    keepRulesPath = "src/androidMain/keepRules/rules.keep",
)

kotlin {
    sourceSets {
        // 核心 UI 契约底座：零 material3、零 miuix、零 material-color-utilities 依赖。
        // 具体主题套件（themes/*）与可选增强能力（color / blur / floating-bar）均按需向本模块注册。
        commonMain.dependencies {
            api(project(":meowui-core"))

            api(libs.kotlinx.coroutines.core)
            api(libs.compose.runtime.cmp)
            api(libs.compose.ui.cmp)
            api(libs.compose.foundation.cmp)
            api(libs.datastore.preferences.core)

            implementation(libs.androidx.navigationevent.compose)
        }

        getByName("androidMain").dependencies {
            implementation(libs.androidx.core.ktx)
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.lifecycle.runtime.compose)
            implementation(libs.kotlinx.coroutines.android)
        }

        getByName("desktopMain").dependencies {
            implementation(libs.jetbrains.compose.ui.backhandler)
        }

        getByName("androidHostTest").dependencies {
            implementation(kotlin("test"))
            implementation(libs.junit)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.androidx.test.ext.junit)
            implementation(libs.compose.ui.test.junit4)
            implementation(libs.robolectric)
            implementation(libs.compose.ui.test.manifest)
        }

        getByName("desktopTest").dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
