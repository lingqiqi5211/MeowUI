plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.compose.compiler)
    id("meowui.publish")
}

kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21
    }
}

android {
    namespace = "io.github.lingqiqi5211.meowui.xposed"
    compileSdk = libs.versions.compileSdk.get().toInt()
    compileSdkMinor = libs.versions.compileSdkMinor.get().toInt()

    defaultConfig {
        minSdk = libs.versions.minSdk.get().toInt()
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    api(project(":meowui"))
    api(libs.androidx.activity.compose)

    compileOnly(libs.libxposed.api)
    implementation(libs.libxposed.service)

    testImplementation(libs.junit)
    testImplementation(project(":meowui-color"))
    testImplementation(project(":meowui-blur"))
    testImplementation(project(":themes:meowui-material"))
    testImplementation(project(":themes:meowui-miuix"))
    testImplementation(project(":themes:meowui-miuix-glass"))
}
