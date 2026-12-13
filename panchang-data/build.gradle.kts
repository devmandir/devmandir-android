// Dev Mandir offline panchang data layer: plain Kotlin/JVM, no Android types, no third-party
// dependencies (a small JSON reader is included), so it drops into the Android app as
// include(":panchang-data") and is unit-tested on the JVM (sh run_tests.sh).
plugins {
    kotlin("jvm")
}

dependencies {
    testImplementation(kotlin("test"))
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}
kotlin {
    compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) }
}

tasks.test {
    useJUnitPlatform()
    maxHeapSize = "1g"
    // Real data folder; override with PANCHANG_DIR=/path/to/assets/panchang
    environment("PANCHANG_DIR", System.getenv("PANCHANG_DIR")
        ?: rootProject.file("app/src/main/assets/panchang").takeIf { it.isDirectory }?.path
        ?: "/mnt/project-files/kundli-engine/app_data/assets/panchang")
    testLogging { events("failed"); exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL }
}
