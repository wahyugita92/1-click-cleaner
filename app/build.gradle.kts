plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.gitz.oneclickcleaner"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.gitz.oneclickcleaner"
        minSdk = 27
        targetSdk = 28
        versionCode = 1
        versionName = "0.1.0"
    }
}
