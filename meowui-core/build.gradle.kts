import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.maven.publish)
}

kotlin {
    // Android 目标只用于发布与消费；模块本身不含 Android UI。
    android {
        namespace = "io.github.lingqiqi5211.meowui.core"
        compileSdk {
            version =
                release(libs.versions.compileSdk.get().toInt()) {
                    minorApiLevel = libs.versions.compileSdkMinor.get().toInt()
                }
        }
        minSdk =
            libs.versions.minSdk
                .get()
                .toInt()

        compilerOptions {
            jvmTarget = JvmTarget.JVM_21
        }

        // commonTest 在 Android target 上以 host test 形式运行。
        withHostTest {}
    }

    jvm("desktop") {
        compilerOptions {
            jvmTarget = JvmTarget.JVM_21
        }
    }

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

mavenPublishing {
    publishToMavenCentral()
    signAllPublications()
}
