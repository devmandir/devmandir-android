// Dev Mandir Android app (13 Dec 2026).
// Modules: app (Compose UI + Android glue), panchang-data (offline data layer, plain Kotlin, unit-tested),
// updater-core / updater-android (weekly data auto-update; copied from kundli-engine/update_system/android).
pluginManagement {
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { google(); mavenCentral() }
}
rootProject.name = "DevMandir"
include(":app", ":panchang-data", ":updater-core", ":updater-android")
