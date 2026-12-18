plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "br.com.drivercontrol"
    compileSdk = 36

    defaultConfig {
        applicationId = "br.com.drivercontrol"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "3.0-alpha1"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
