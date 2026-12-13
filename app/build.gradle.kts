import java.util.Properties
import java.io.File

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

val signingProps = Properties()
val localSigningFile = File("C:/Users/educa/.adm-signing/signing.properties")
if (localSigningFile.exists()) {
    localSigningFile.inputStream().use { signingProps.load(it) }
}

val envStoreFile = System.getenv("ADM_KEYSTORE_PATH") ?: signingProps.getProperty("storeFile")
val envStorePass = System.getenv("ADM_KEYSTORE_PASS") ?: signingProps.getProperty("storePassword")
val envKeyAlias = System.getenv("ADM_KEY_ALIAS") ?: signingProps.getProperty("keyAlias")
val envKeyPass = System.getenv("ADM_KEY_PASS") ?: signingProps.getProperty("keyPassword")

android {
    namespace = "com.admlabs.adm"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.admlabs.adm"
        minSdk = 26
        targetSdk = 35
        versionCode = 5
        versionName = "1.1.0"

        buildConfigField("String", "GITHUB_REPO", "\"Lucasmoney/adm-app\"")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    signingConfigs {
        create("admRelease") {
            if (!envStoreFile.isNullOrBlank() && File(envStoreFile).exists()) {
                storeFile = File(envStoreFile)
                storePassword = envStorePass
                keyAlias = envKeyAlias
                keyPassword = envKeyPass
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            val customCfg = signingConfigs.getByName("admRelease")
            signingConfig = if (customCfg.storeFile != null) customCfg else signingConfigs.getByName("debug")
        }
        debug {
            val customCfg = signingConfigs.getByName("admRelease")
            if (customCfg.storeFile != null) {
                signingConfig = customCfg
            }
            isDebuggable = true
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2025.02.00")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.activity:activity-compose:1.10.0")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.navigation:navigation-compose:2.8.9")

    // Room (SQLite offline-first)
    val roomVersion = "2.6.1"
    implementation("androidx.room:room-runtime:$roomVersion")
    implementation("androidx.room:room-ktx:$roomVersion")
    ksp("androidx.room:room-compiler:$roomVersion")

    // DataStore & WorkManager
    implementation("androidx.datastore:datastore-preferences:1.1.3")
    implementation("androidx.work:work-runtime-ktx:2.10.0")

    // Media3 (local focus audio player)
    implementation("androidx.media3:media3-exoplayer:1.5.0")

    // HTTP client for Cloud AI & GitHub Releases Auto-Updater
    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")

    // Unit tests
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
