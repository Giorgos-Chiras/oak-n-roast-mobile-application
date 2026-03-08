pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    plugins {
        id("com.android.application") version "8.7.0" apply false
        id("org.jetbrains.kotlin.android") version "2.0.20" apply false
        id("org.jetbrains.kotlin.plugin.compose") version "2.0.20" apply false
        id("org.springframework.boot") version "3.3.5"
        id("io.spring.dependency-management") version "1.1.6"
        kotlin("jvm") version "2.0.20"
        kotlin("plugin.spring") version "2.0.20"
        kotlin("plugin.jpa") version "2.0.20" apply false
        id("com.google.gms.google-services") version "4.4.4" apply false

    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}


rootProject.name = "oak-n-roast-mobile-application"
include("backend")
include("app")

