pluginManagement {
    plugins {
        kotlin("jvm") version "1.6.10"
        id("org.jetbrains.dokka") version "1.5.30"
        id("org.jetbrains.kotlin.android") version "1.6.21"
        id("com.android.application") version "7.3.1"
    }
    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}
rootProject.name = "NfcSandbox"
include(":app")
include(":protos")
