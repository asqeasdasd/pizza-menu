
pluginManagement {
    repositories {
        maven {
            // RetroFuturaGradle
            name = "GTNH Maven"
            url = uri("https://nexus.gtnewhorizons.com/repository/public/")
            mavenContent {
                includeGroup("com.gtnewhorizons")
                includeGroupByRegex("com\\.gtnewhorizons\\..+")
            }
        }
        gradlePluginPortal()
        mavenCentral()
        mavenLocal()
    }
}

plugins {
    id("com.gtnewhorizons.gtnhsettingsconvention") version("2.0.33")
}

rootProject.name = "pizza-menu"

// Keep GTNHGradle's tag-based versions. This repository starts without any release tags.
val hasReleaseTag = if (file(".git").exists()) {
    providers.exec {
        commandLine("git", "describe", "--tags", "--abbrev=0", "--match", "[0-9]*.[0-9]*.[0-9]*")
        isIgnoreExitValue = true
    }.result.get().exitValue == 0
} else {
    false
}
if (!hasReleaseTag && !providers.environmentVariable("VERSION").isPresent) {
    val developmentVersion = providers.gradleProperty("untaggedModVersion").get() + "-snapshot"
    gradle.lifecycle.beforeProject {
        extensions.extraProperties.set("gtnh.modules.gitVersion", false)
        extensions.extraProperties.set("modVersion", developmentVersion)
    }
}
