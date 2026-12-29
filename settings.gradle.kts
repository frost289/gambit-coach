pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    plugins {
        kotlin("multiplatform") version "2.1.0"
        id("com.android.application") version "8.7.3"
        id("org.jetbrains.compose") version "1.7.3"
        id("org.jetbrains.kotlin.plugin.compose") version "2.1.0"
        kotlin("jvm") version "2.1.0"
        kotlin("android") version "2.1.0"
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
include(":androidApp")
include(":desktopApp")
