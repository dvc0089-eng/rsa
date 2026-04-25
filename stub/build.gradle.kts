plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.ktfmt)
}

android {
    namespace = "org.matrix.stub"
    compileSdk = 36
    buildToolsVersion = "36.0.0"
    defaultConfig { minSdk = 29 }

    buildTypes { release { isMinifyEnabled = false } }

    // Compile the Tencent SOTER ISoterService.aidl + parcelable declarations
    // into stub classes that the app module can call against. The actual
    // Parcelable implementations live in stub/src/main/java/com/tencent/soter/soterserver/.
    buildFeatures { aidl = true }

    lint { abortOnError = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}

dependencies { compileOnly(libs.annotation) }
