plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "app.rostro.core.recognition"
    compileSdk {
        version = release(37)
    }
    defaultConfig {
        minSdk = 29
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    api(project(":core:data"))
    api(project(":core:ml"))
    testImplementation(libs.junit)
}
