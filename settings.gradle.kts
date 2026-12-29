pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "gambit-coach"
include(":core-chess")
include(":core-engine")
include(":core-db")
include(":composeApp")
