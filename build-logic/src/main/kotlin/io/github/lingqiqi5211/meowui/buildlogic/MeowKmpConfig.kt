package io.github.lingqiqi5211.meowui.buildlogic

import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

internal val Project.meowLibs: VersionCatalog
    get() = extensions.getByType<VersionCatalogsExtension>().named("libs")

/**
 * 统一配置 MeowUI 的 KMP（Android + Desktop JVM）库模块基线：
 * - compileSdk 37.2 / minSdk 26 / JVM 21 字节码目标
 * - 可选开启 Robolectric 主机测试（含 Android 资源与 2GB 测试堆）与消费者 R8 keep 规则
 */
fun Project.configureMeowKmpLibrary(
    namespace: String,
    withAndroidHostTestResources: Boolean = false,
    withHostTest: Boolean = true,
    keepRulesPath: String? = null,
) {
    val libs = meowLibs
    val compileSdkVal = libs.findVersion("compileSdk").get().requiredVersion.toInt()
    val compileSdkMinorVal = libs.findVersion("compileSdkMinor").get().requiredVersion.toInt()
    val minSdkVal = libs.findVersion("minSdk").get().requiredVersion.toInt()

    extensions.configure<KotlinMultiplatformExtension> {
        if (project.path != ":meowui-core") {
            compilerOptions {
                optIn.add("io.github.lingqiqi5211.meowui.spi.InternalMeowUiApi")
            }
        }
        extensions.configure<KotlinMultiplatformAndroidLibraryTarget>("android") {
            this.namespace = namespace
            compileSdk {
                version =
                    release(compileSdkVal) {
                        minorApiLevel = compileSdkMinorVal
                    }
            }
            minSdk = minSdkVal
            compilerOptions {
                jvmTarget.set(JvmTarget.JVM_21)
            }
            if (withHostTest) {
                withHostTest {
                    isIncludeAndroidResources = withAndroidHostTestResources
                }
            }
            if (keepRulesPath != null) {
                optimization {
                    consumerKeepRules.file(keepRulesPath)
                }
            }
        }

        jvm("desktop") {
            compilerOptions {
                jvmTarget.set(JvmTarget.JVM_21)
            }
        }
    }

    if (withAndroidHostTestResources) {
        tasks.withType<Test>().configureEach {
            if (name == "testAndroidHostTest") {
                maxHeapSize = "2g"
            }
        }
    }
}
