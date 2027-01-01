pluginManagement {
    includeBuild("build-logic")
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

val miuixMode = providers.gradleProperty("meowui.miuix.mode").getOrElse("source")
require(miuixMode == "source" || miuixMode == "maven") {
    """
    Unsupported meowui.miuix.mode = "$miuixMode".
    Expected "source" (dev composite build against third_party/miuix) or "maven" (stable binary dependencies).
    """.trimIndent()
}

val useMiuixGpr = providers.gradleProperty("meowui.miuix.gpr").map(String::toBoolean).getOrElse(false)
val gprUser = providers.gradleProperty("gpr.user").orElse(providers.environmentVariable("GITHUB_ACTOR"))
val gprKey = providers.gradleProperty("gpr.key").orElse(providers.environmentVariable("GITHUB_TOKEN"))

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
        if (miuixMode == "maven" && useMiuixGpr) {
            maven("https://maven.pkg.github.com/compose-miuix-ui/miuix") {
                credentials {
                    username = gprUser.orNull
                    password = gprKey.orNull
                }
                content {
                    includeGroup("top.yukonga.miuix.kmp")
                }
            }
        }
    }
}

// 不叫 MeowUI：miuix 以复合构建引入后，类型安全工程访问器对整个构建树生效，根项目与
// :meowui 只差大小写，会撞生成文件名（Windows 上不区分大小写）。
rootProject.name = "meowui-project"

if (miuixMode == "source") {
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
}

// 核心底座与可选按需能力扩展
include(":meowui-bom")
include(":meowui-core")
include(":meowui")
include(":meowui-color")
include(":meowui-blur")
include(":meowui-floating-bar")
include(":meowui-xposed")

// 全部主题套件统一归入 themes/ 文件夹以保持结构分级可读性；
// Gradle 工程名保持 meowui-*，使 Maven artifactId 与宿主 includeBuild 复合构建坐标直接对齐。
include(":themes:meowui-material")
project(":themes:meowui-material").projectDir = file("themes/material")
include(":themes:meowui-miuix")
project(":themes:meowui-miuix").projectDir = file("themes/miuix")
include(":themes:meowui-miuix-glass")
project(":themes:meowui-miuix-glass").projectDir = file("themes/miuix-glass")

include(":sample")
include(":sample-desktop")
