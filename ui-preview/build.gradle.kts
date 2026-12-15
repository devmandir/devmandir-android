/*
 * Compiles the SAME UI sources as the Android app (app/src/main/kotlin/com/devmandir/app/ui) plus the
 * plain-Kotlin data layer (panchang-data) against Compose Multiplatform for desktop, and renders PNGs.
 *
 * Compose Multiplatform 1.5.12 is used on purpose: from 1.6 on, the desktop artifacts depend on
 * androidx.collection / androidx.lifecycle / androidx.annotation, which are only on Google Maven
 * (not reachable from this build machine). 1.5.12 resolves fully from Maven Central. The UI code uses
 * only APIs present in both this version and current Jetpack Compose (foundation/ui/runtime, no material3).
 */
plugins {
    kotlin("jvm") version "2.1.20"
    id("org.jetbrains.kotlin.plugin.compose") version "2.1.20"
}

val composeVersion = "1.5.12"

dependencies {
    implementation("org.jetbrains.compose.desktop:desktop-jvm-linux-x64:$composeVersion")
    implementation("org.jetbrains.compose.foundation:foundation-desktop:$composeVersion")
}

kotlin { jvmToolchain(21) }

sourceSets {
    main {
        kotlin.srcDirs(
            "src/main/kotlin",
            "../app/src/main/kotlin/com/devmandir/app/ui",
            "../panchang-data/src/main/kotlin",
        )
    }
}

tasks.register<JavaExec>("render") {
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("preview.RenderKt")
    maxHeapSize = "2g"
    systemProperty("java.awt.headless", "true")
    args = listOfNotNull(
        project.findProperty("fonts")?.toString() ?: "fonts",
        project.findProperty("data")?.toString() ?: "/mnt/project-files/kundli-engine/app_data/assets/panchang",
        project.findProperty("out")?.toString() ?: "/mnt/project-files/devmandir-android/screenshots",
        project.findProperty("images")?.toString() ?: "/mnt/project-files/devmandir-android/app/src/main/assets/ui",
    )
}

// Launcher icon + splash previews from the real vector drawables:  gradle -q brand -Pres=<app/src/main/res> -Pout=<dir>
tasks.register<JavaExec>("brand") {
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("preview.BrandPreview")
    systemProperty("java.awt.headless", "true")
    args = listOf(
        project.findProperty("res")?.toString() ?: "../app/src/main/res",
        project.findProperty("out")?.toString() ?: "/tmp/brand",
        project.findProperty("fonts")?.toString() ?: "fonts",
    )
}
