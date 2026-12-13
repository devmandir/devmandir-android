plugins {
    kotlin("jvm")
    application
}

// No third-party dependencies on purpose: the module drops into the app without clashing with anything
// (Android ships its own org.json, so even that is avoided; MiniJson.kt does the little parsing needed).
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

application { mainClass.set("com.devmandir.app.data.update.UpdaterCliKt") }

tasks.test {
    useJUnitPlatform()
    testLogging { events("passed", "failed"); showStandardStreams = false }
}
