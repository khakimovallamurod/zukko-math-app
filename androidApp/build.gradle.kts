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
        applicationId = "uz.zukko.app"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        // Play Market har yuklashda versionCode o'sishini talab qiladi: CI'da GitHub run raqami ishlatiladi.
        versionCode = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 1
        versionName = "0.1.0"
    }

    // Yuklash kaliti (upload key) faqat CI'da, GitHub Secrets'dan keladi; repoda kalit ham, parol ham yo'q.
    val keystorePath = System.getenv("ZUKKO_KEYSTORE_FILE")
    if (keystorePath != null) {
        signingConfigs {
            create("release") {
                storeFile = file(keystorePath)
                storePassword = System.getenv("ZUKKO_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("ZUKKO_KEY_ALIAS")
                keyPassword = System.getenv("ZUKKO_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.findByName("release")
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
