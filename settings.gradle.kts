pluginManagement {
    repositories {
        gradlePluginPortal()
        maven("https://maven.fabricmc.net/")
        maven("https://maven.neoforged.net/releases/")
        maven("https://maven.kikugie.dev/releases")
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.10.1"
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

stonecutter {
    create(rootProject) {
        // Node `versions/<name>-<loader>` builds Minecraft <version> with build.<loader>.gradle
        fun node(name: String, loader: String, version: String = name) =
            version("$name-$loader", version).buildscript("build.$loader.gradle")

        for (v in listOf("1.21.1", "1.21.3", "1.21.4", "1.21.5", "1.21.6", "1.21.7", "1.21.8",
                "1.21.9", "1.21.10", "1.21.11", "26.2", "26.3")) node(v, "neoforge")
        node("26.1", "neoforge", "26.1.2")
        for (l in listOf("neoforge", "fabric")) node("26.4", l, "26.4.1")
        for (v in listOf("1.20.1", "1.21.1", "1.21.4", "1.21.5", "1.21.11", "26.3")) node(v, "fabric")
        node("1.20.1", "forge")
        vcsVersion = "26.3-neoforge"
    }
}

rootProject.name = "shapescraft"
