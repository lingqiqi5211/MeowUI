pluginManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

// 不叫 MeowUI：miuix 以复合构建引入后，类型安全工程访问器对整个构建树生效，根项目与
// :meowui 只差大小写，会撞生成文件名（Windows 上不区分大小写）。
rootProject.name = "meowui-project"

/**
 * Miuix 依赖来源由 gradle.properties 的 meowui.miuix.mode 显式选择，不再按 gradle.parent
 * 或 buildType 隐式切换：
 * - source：third_party/miuix 固定快照提交 8972f941 以复合构建参与编译，配色使用
 *   material-color-utilities 6。RC 阶段仅支持此源码接入路径。
 */
val miuixMode = providers.gradleProperty("meowui.miuix.mode").getOrElse("source")
require(miuixMode == "source") {
    """
    Unsupported meowui.miuix.mode = "$miuixMode".

        MeowUI 0.2 只支持 meowui.miuix.mode=source（gradle.properties 默认值）。
        RC 阶段仅支持源码级接入，并使用最新 Miuix 快照。
    """.trimIndent()
}

val miuixDir = file("third_party/miuix")
require(miuixDir.resolve("settings.gradle.kts").isFile) {
    """
    miuix submodule is not checked out at ${miuixDir.absolutePath}

        git submodule update --init --recursive

    (from this repository's root, or clone with `git clone --recurse-submodules`.)
    """.trimIndent()
}
// Miuix 源码构建需要自己的 SDK 定位；仅同步 sdk.dir，保留其他本地属性。
val hostLocalProperties = file("local.properties")
if (hostLocalProperties.isFile) {
    val hostProperties = java.util.Properties()
    hostLocalProperties.inputStream().use(hostProperties::load)
    val sdkDir = hostProperties.getProperty("sdk.dir")
    val submoduleLocalProperties = miuixDir.resolve("local.properties")
    val submoduleProperties = java.util.Properties()
    if (submoduleLocalProperties.isFile) {
        submoduleLocalProperties.inputStream().use(submoduleProperties::load)
    }
    if (sdkDir != null && sdkDir != submoduleProperties.getProperty("sdk.dir")) {
        submoduleProperties.setProperty("sdk.dir", sdkDir)
        submoduleLocalProperties.outputStream().use { out ->
            submoduleProperties.store(out, "SDK synced from MeowUI/local.properties")
        }
    }
}
includeBuild(miuixDir)

include(":meowui-core")
include(":meowui")
include(":meowui-xposed")
include(":sample")
include(":sample-desktop")
