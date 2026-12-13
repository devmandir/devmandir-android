// Standalone build of the panchang-data module (JVM tests, see run_tests.sh).
// Inside the Android app build this file is ignored: the app's settings.gradle.kts does
// include(":panchang-data") and declares the Kotlin plugin version itself.
pluginManagement {
    repositories { gradlePluginPortal(); mavenCentral() }
    plugins { kotlin("jvm") version "2.1.20" }
}
dependencyResolutionManagement {
    repositories { mavenCentral() }
}
rootProject.name = "panchang-data"
