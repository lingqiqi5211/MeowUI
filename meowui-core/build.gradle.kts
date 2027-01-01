import io.github.lingqiqi5211.meowui.buildlogic.configureMeowKmpLibrary

plugins {
    id("meowui.kmp.library")
    id("meowui.publish")
}

configureMeowKmpLibrary(namespace = "io.github.lingqiqi5211.meowui.core")

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(libs.kotlinx.coroutines.core)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
