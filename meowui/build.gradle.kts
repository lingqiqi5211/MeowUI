import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.maven.publish)
}

kotlin {
    // 两端共用 commonMain 组件，系统能力由各目标的平台实现提供。
    android {
        namespace = "io.github.lingqiqi5211.meowui"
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

        // 组件按 Robolectric 主机测试回归；宿主测试需要库自身资源与主题才能 inflate 测试 Activity。
        withHostTest {
            isIncludeAndroidResources = true
        }

        // 枚举常量名以 enum.name 持久化，必须继续随 AAR 下发。
        optimization {
            consumerKeepRules.file("src/androidMain/keepRules/rules.keep")
        }
    }

    jvm("desktop") {
        compilerOptions {
            jvmTarget = JvmTarget.JVM_21
        }
    }

    sourceSets {
        // 共享组件及其原生 Material / Miuix 实现使用同一依赖基线。
        // 仅把公开 API 签名实际暴露的类型声明为 api，Material / Miuix 等底层库保留为 implementation。
        commonMain.dependencies {
            api(project(":meowui-core"))

            api(libs.kotlinx.coroutines.core)
            api(libs.compose.runtime.cmp)
            api(libs.compose.ui.cmp)
            api(libs.compose.foundation.cmp)
            // 普通应用本地持久化：DataStore Preferences KMP（Android 与 desktop 共用同一份源码），
            // 可选适配器允许应用传入已有 DataStore，构造参数中的类型需要传递给消费者。
            api(libs.datastore.preferences.core)

            implementation(libs.compose.material3.cmp)
            // Material 图标是两端都有的 CMP 产物；Icons 独立停留在最后发布的 1.7.3。
            implementation(libs.compose.material.icons.extended.cmp)
            // 源码 Miuix 与 utilities 6 是唯一开发功能基线。
            implementation(libs.material.color.utilities)
            implementation(libs.miuix.ui)
            implementation(libs.miuix.preference)
            implementation(libs.miuix.icons.symbol)
            implementation(libs.miuix.blur)
            implementation(libs.miuix.glass)
            implementation(libs.miuix.nav)
            // MeowNavHost 直接使用返回事件 dispatcher 与它的 composition local。
            implementation(libs.androidx.navigationevent.compose)
        }

        getByName("androidMain") {
            dependencies {
                implementation(libs.androidx.core.ktx)
                implementation(libs.androidx.activity.compose)
                implementation(libs.androidx.lifecycle.runtime.compose)
                // CMP 的 Material3 映射到 androidx material3 1.5.0-alpha27，这里用普通依赖让
                // Gradle 冲突解析选取 MeowUI 现有 Android 版本；不 force、不降级。
                implementation(libs.compose.material3)
                // 共享层用 CMP 的 icons 1.7.3，Android 侧仍按要求解析到 androidx 1.7.8。
                implementation(libs.compose.material.icons.extended)
                implementation(libs.kotlinx.coroutines.android)
            }
        }

        getByName("desktopMain").dependencies {
            // Desktop 的返回键经 CMP 的 ui-backhandler 转成返回事件，Escape 才能真正关闭浮层。
            implementation(compose.desktop.currentOs)
            implementation(libs.jetbrains.compose.ui.backhandler)
        }

        getByName("androidHostTest").dependencies {
            implementation(kotlin("test"))
            implementation(libs.junit)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.androidx.test.ext.junit)
            implementation(libs.compose.ui.test.junit4)
            implementation(libs.robolectric)
            // 测试 Activity 只进入主机测试清单，不进入交付 AAR。
            implementation(libs.compose.ui.test.manifest)
        }

        // 持久化后端的真实文件测试在 desktop 目标上跑，不依赖 Android 运行时。
        getByName("desktopTest").dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}

mavenPublishing {
    publishToMavenCentral()
    signAllPublications()
}

// 主机测试一次加载一个 android-all jar，默认测试 JVM 堆存放不下；与拆分前的行为一致。
tasks.withType<Test>().configureEach {
    if (name == "testAndroidHostTest") {
        maxHeapSize = "2g"
    }
}
