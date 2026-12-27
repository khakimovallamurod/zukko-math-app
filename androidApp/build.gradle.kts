plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "uz.matharena.app"
    compileSdk = libs.versions.android.compileSdk.get().toInt()
    // Compose 1.13 kutubxonalari 37.1 va undan yuqorisini talab qiladi.
    compileSdkMinor = libs.versions.android.compileSdkMinor.get().toInt()

    defaultConfig {
        applicationId = "uz.matharena.app"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "0.1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(projects.app)
    implementation(projects.core.database)
    implementation(libs.androidx.activity.compose)
    implementation(libs.koin.android)
}
