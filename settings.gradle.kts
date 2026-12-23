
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

rootProject.name = "CraftsmansVillage-Farmer"

// Haupt-Mod aus dem Nachbarordner: wird bei jedem Build automatisch mitgebaut
includeBuild("../CraftsmansVillage") {
    dependencySubstitution {
        substitute(module("com.bettertrading:CraftsmansVillage")).using(project(":"))
    }
}
