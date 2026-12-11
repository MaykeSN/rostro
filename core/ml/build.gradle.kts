plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "app.rostro.core.ml"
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
    api(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.core.ktx)
    implementation(libs.mediapipe.tasks.vision)
    implementation(libs.onnxruntime.android)
}
