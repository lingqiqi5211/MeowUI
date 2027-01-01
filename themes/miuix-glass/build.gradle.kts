import io.github.lingqiqi5211.meowui.buildlogic.configureMeowKmpLibrary

plugins {
    id("meowui.kmp.library")
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.compose.multiplatform)
    id("meowui.publish")
}

configureMeowKmpLibrary(
    namespace = "io.github.lingqiqi5211.meowui.theme.miuix.glass",
    withAndroidHostTestResources = true,
)

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":themes:meowui-miuix"))
            api(project(":meowui-blur"))
            implementation(libs.miuix.ui)
            implementation(libs.miuix.preference)
            implementation(libs.miuix.icons.symbol)
            implementation(libs.miuix.blur)
            implementation(libs.miuix.glass)
        }
        getByName("androidHostTest").dependencies {
            implementation(kotlin("test"))
            implementation(libs.junit)
            implementation(libs.androidx.test.ext.junit)
            implementation(libs.compose.ui.test.junit4)
            implementation(libs.robolectric)
            implementation(libs.compose.ui.test.manifest)
            implementation(project(":themes:meowui-material"))
            implementation(project(":meowui-color"))
            implementation(project(":meowui-floating-bar"))
            implementation(libs.compose.material3)
            implementation(libs.compose.material.icons.extended)
            implementation(libs.androidx.navigationevent.compose)
        }
    }
}
