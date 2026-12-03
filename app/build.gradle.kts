
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.gallerypro5.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.gallerypro5.app"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    implementation("androidx.recyclerview:recyclerview:1.3.2")
}
