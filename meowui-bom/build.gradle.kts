plugins {
    `java-platform`
    id("meowui.publish")
}

dependencies {
    constraints {
        api(project(":meowui-core"))
        api(project(":meowui"))
        api(project(":meowui-color"))
        api(project(":meowui-blur"))
        api(project(":meowui-floating-bar"))
        api(project(":meowui-xposed"))
        api(project(":themes:meowui-material"))
        api(project(":themes:meowui-miuix"))
        api(project(":themes:meowui-miuix-glass"))
    }
}
