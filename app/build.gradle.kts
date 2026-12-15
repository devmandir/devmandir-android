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
        // CI sets the run number, so every new build installs over the one before it.
        versionCode = (System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 1)
        versionName = "0.1.0"
        // Panchang data update server. Placeholder until the domain exists: then no update check runs
        // and the app uses only the data inside the APK.
        buildConfigField("String", "PANCHANG_DATA_URL", "\"https://data.example.com/panchang/\"")
        buildConfigField("String", "PANCHANG_DATA_KEY", "\"\"")   // base64 public key from publish.py keygen; "" = unsigned
        // Test hooks (intent extras that preset the city/theme and open one page): debug and e2e builds only.
        buildConfigField("boolean", "TEST_HOOKS", "false")
    }

    // One fixed debug key (app/debug.keystore) for every build, so a new debug APK installs over the
    // previous one. Debug builds only; the Play Store build needs the owner's own release key.
    signingConfigs {
        getByName("debug") {
            storeFile = file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("debug")
            buildConfigField("boolean", "TEST_HOOKS", "true")
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // Signing: add a signingConfig with the owner's keystore before publishing.
        }
        // For Ami's phone until the owner's release key exists: not debuggable (Compose runs much faster
        // than in a debug build), no shrinking (nothing to break), and the same fixed key as debug, so it
        // installs as an update over the debug APK and later phone APKs install over it.
        create("phone") {
            initWith(getByName("release"))
            isMinifyEnabled = false
            isShrinkResources = false
            isDebuggable = false
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += listOf("release")
        }
        // The phone build plus test hooks, for the emulator tests: not debuggable, so it starts and runs
        // about as fast as the APK on the phone (a debug build is several times slower on the emulator).
        create("e2e") {
            initWith(getByName("phone"))
            buildConfigField("boolean", "TEST_HOOKS", "true")
            matchingFallbacks += listOf("release")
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
    // Installs the Compose libraries' baseline profiles on the phone, so screens are compiled ahead of time.
    implementation("androidx.profileinstaller:profileinstaller:1.4.1")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.core:core-splashscreen:1.0.1")
}
