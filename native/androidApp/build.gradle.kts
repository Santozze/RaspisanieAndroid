plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "ru.sanya.raspisanie"
    compileSdk = 36

    defaultConfig {
        applicationId = "ru.sanya.raspisanie"
        versionName = "3.0.0-preview"
        minSdk = 26
        targetSdk = 36
        versionCode = 30000
        versionName = "3.0.0-dev"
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
    }
}

dependencies {
    implementation(project(":shared"))
    implementation(libs.androidx.activity.compose)
}
