import io.github.lingqiqi5211.meowui.buildlogic.configureMeowKmpLibrary

plugins {
    id("meowui.kmp.library")
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.compose.multiplatform)
    id("meowui.publish")
}

configureMeowKmpLibrary(
    namespace = "io.github.lingqiqi5211.meowui.theme.material",
    withAndroidHostTestResources = true,
)

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":meowui"))
            implementation(libs.compose.material3.cmp)
            implementation(libs.compose.material.icons.extended.cmp)
            implementation(libs.androidx.navigationevent.compose)
        }
        getByName("androidMain").dependencies {
            implementation(libs.androidx.core.ktx)
            implementation(libs.compose.material3)
            implementation(libs.compose.material.icons.extended)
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
