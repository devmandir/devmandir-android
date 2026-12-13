// Android glue for the panchang updater (built as part of the Dev Mandir app project).

plugins {
    id("com.android.library")
    kotlin("android")
}

android {
    namespace = "com.devmandir.app.data.update.android"
    compileSdk = 35
    defaultConfig { minSdk = 26 }      // java.nio.file / java.util.Base64 used by updater-core
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    api(project(":updater-core"))
    implementation("androidx.work:work-runtime-ktx:2.10.0")
}
