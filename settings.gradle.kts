pluginManagement {
    repositories {
        gradlePluginPortal()
    }
}

plugins {
    // Auto-provisions the JDK 25 toolchain if it is not installed
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "AquariusSentry"

// One source tree (src/main/java), two builds:
//   aquarius -> AquariusSentry-<version>.jar        for AquariusProxy (java.1.21.4)
//   zenith   -> AquariusSentry-Zenith-<version>.jar for stock ZenithProxy (java.1.21.4)
include("aquarius", "zenith")
