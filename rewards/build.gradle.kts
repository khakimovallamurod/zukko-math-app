plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
}

// Mukofot qoidalari (streak, kunlik topshiriq, nishonlar): sof domen, UI yo'q.
kotlin {
    android {
        namespace = "uz.matharena.rewards"
        // Compose 1.13 kutubxonalari 37.1 va undan yuqorisini talab qiladi (release yig'ishda tekshiriladi).
        compileSdk {
            version = release(libs.versions.android.compileSdk.get().toInt()) {
                minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
            }
        }
        minSdk = libs.versions.android.minSdk.get().toInt()
    }
    jvm()

    sourceSets {
        commonMain.dependencies {
            api(projects.core)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
