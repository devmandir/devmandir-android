plugins {
    id("com.android.application")
    kotlin("android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.devmandir.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.devmandir.app"      // placeholder package name; change before the Play Store
        minSdk = 26                              // Android 8.0+ (updater uses java.nio.file); covers ~97% of Indian phones
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
        // Panchang data update server. Placeholder until the domain exists: then no update check runs
        // and the app uses only the data inside the APK.
        buildConfigField("String", "PANCHANG_DATA_URL", "\"https://data.example.com/panchang/\"")
        buildConfigField("String", "PANCHANG_DATA_KEY", "\"\"")   // base64 public key from publish.py keygen; "" = unsigned
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // Signing: add a signingConfig with the owner's keystore before publishing.
        }
    }
    buildFeatures { compose = true; buildConfig = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    // assets/panchang: ~75 MB of JSON, stored compressed in the APK (about 20 MB).
    packaging { resources.excludes += "/META-INF/{AL2.0,LGPL2.1}" }
}

dependencies {
    implementation(project(":panchang-data"))
    implementation(project(":updater-android"))

    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.ui:ui")
    // Virtual mandir (Aaj Ke Darshan) screen uses material3 + rounded icons
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.ui:ui-tooling-preview")
    debugImplementation("androidx.compose.ui:ui-tooling")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.core:core-splashscreen:1.0.1")
}
