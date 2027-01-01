import io.github.lingqiqi5211.meowui.buildlogic.configureMeowKmpLibrary

plugins {
    id("meowui.kmp.library")
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.compose.multiplatform)
    id("meowui.publish")
}

configureMeowKmpLibrary(
    namespace = "io.github.lingqiqi5211.meowui.color",
    withAndroidHostTestResources = true,
)

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":meowui"))
            implementation(libs.material.color.utilities)
        }
        getByName("androidHostTest").dependencies {
            implementation(kotlin("test"))
            implementation(libs.junit)
            implementation(libs.androidx.test.ext.junit)
            implementation(libs.compose.ui.test.junit4)
            implementation(libs.robolectric)
            implementation(libs.compose.ui.test.manifest)
        }
    }
}
