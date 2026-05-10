pluginManagement {
    repositories {
        maven {
            name = "Fabric"
            url = uri("https://maven.fabricmc.net/")
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

rootProject.name = "collective"
includeBuild("../meteor-client") {
    dependencySubstitution {
        substitute(module("meteordevelopment:meteor-client")).using(project(":"))
    }
}
