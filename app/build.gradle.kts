plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val firebaseApiKey = providers.gradleProperty("FIREBASE_API_KEY").orElse("")
val firebaseAppId = providers.gradleProperty("FIREBASE_APP_ID").orElse("")
val firebaseProjectId = providers.gradleProperty("FIREBASE_PROJECT_ID").orElse("")
val firebaseSenderId = providers.gradleProperty("FIREBASE_SENDER_ID").orElse("")

android {
    namespace = "id.sch.muhammadiyahketanggungan.simdik"
    compileSdk = 35

    defaultConfig {
        applicationId = "id.sch.muhammadiyahketanggungan.simdik"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        buildConfigField("String", "FIREBASE_API_KEY", "\"${firebaseApiKey.get()}\"")
        buildConfigField("String", "FIREBASE_APP_ID", "\"${firebaseAppId.get()}\"")
        buildConfigField("String", "FIREBASE_PROJECT_ID", "\"${firebaseProjectId.get()}\"")
        buildConfigField("String", "FIREBASE_SENDER_ID", "\"${firebaseSenderId.get()}\"")
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("com.google.firebase:firebase-bom:33.7.0")
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
