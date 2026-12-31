plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.meherai.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.meherai.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 26
        versionName = "1.13.0-full-glass"
    }

    buildFeatures { compose = true }


    // One fixed signing key for every build, so a new APK installs straight
    // over the previous one. This is a personal app key, kept in the repo on
    // purpose (see README) - it is not a secret for any store or account.
    signingConfigs {
        create("meher") {
            storeFile = file("meher-release.jks")
            storePassword = "meherai2027"
            keyAlias = "meher"
            keyPassword = "meherai2027"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("meher")
        }
        getByName("debug") {
            signingConfig = signingConfigs.getByName("meher")
        }
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2025.02.00")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.core:core-ktx:1.15.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    // Serves the app's assets over a https:// origin so the WebView's fetch()
    // can load Meher's 3D model (file:// fetch is blocked by Chromium).
    implementation("androidx.webkit:webkit:1.12.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    debugImplementation("androidx.compose.ui:ui-tooling")

    // Local-first chat history. No account or cloud database required.
    val roomVersion = "2.6.1"
    implementation("androidx.room:room-runtime:$roomVersion")
    implementation("androidx.room:room-ktx:$roomVersion")
    ksp("androidx.room:room-compiler:$roomVersion")
}
