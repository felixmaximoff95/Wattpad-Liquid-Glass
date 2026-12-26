plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "app.wattpadglass"
    compileSdk = 36

    defaultConfig {
        applicationId = "app.wattpadglass"
        minSdk = 29
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    // Só para compilar. O Vector fornece a API em tempo de execução.
    compileOnly("de.robv.android.xposed:api:82")
}
