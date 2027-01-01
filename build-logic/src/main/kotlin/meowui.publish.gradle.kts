import com.vanniktech.maven.publish.MavenPublishBaseExtension
import org.gradle.api.GradleException
import org.gradle.api.publish.maven.tasks.AbstractPublishToMaven

plugins {
    id("com.vanniktech.maven.publish")
}

// 默认共享 VERSION_NAME，同时支持按模块名独立覆盖（例如 VERSION_MEOWUI_MIUIX_GLASS=0.2.1），
// 实现单套件/单扩展热修独立发版而不牵连其余稳定模块。
val moduleVersionKey = "VERSION_" + project.name.uppercase().replace('-', '_')
group = providers.gradleProperty("GROUP").get()
version =
    providers
        .gradleProperty(moduleVersionKey)
        .orElse(providers.gradleProperty("VERSION_NAME"))
        .get()

extensions.configure<MavenPublishBaseExtension> {
    publishToMavenCentral()
    if (providers.gradleProperty("signingInMemoryKey").isPresent ||
        providers.gradleProperty("signing.keyId").isPresent
    ) {
        signAllPublications()
    }
}

// 仅真正依赖 Miuix 源码子模块的模块在 source 模式下拦截远端/本地 Maven 发布；
// 零 Miuix 依赖的稳定线模块（core / meowui / color / floating-bar / material / xposed）随时可发。
val miuixBoundPaths =
    setOf(
        ":meowui-blur",
        ":themes:meowui-miuix",
        ":themes:meowui-miuix-glass",
    )

if (project.path in miuixBoundPaths &&
    providers.gradleProperty("meowui.miuix.mode").getOrElse("source") == "source"
) {
    tasks.withType<AbstractPublishToMaven>().configureEach {
        doFirst {
            throw GradleException(
                "Module ${project.path} depends on Miuix in source mode and cannot be published to Maven. " +
                    "Switch to meowui.miuix.mode=maven on the stable branch before publishing Miuix-bound modules.",
            )
        }
    }
}
