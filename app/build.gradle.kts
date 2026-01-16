plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}


android {
    namespace = "com.example.myapplication"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.myapplication"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1"
        // Если понадобятся native .so — позже добавим packagingOptions
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    composeOptions {
        // Compose compiler plugin (подбираем совместимую версию с Kotlin 1.9.20)
        kotlinCompilerExtensionVersion = "1.5.5"
    }

    // Рекомендуется включить для ускорения сборок
    packagingOptions {
        // позже при добавлении native-lib можно будет уточнить правила
    }
}

kotlin {
    jvmToolchain(17)
}

dependencies {

    // JUnit для локальных тестов
    testImplementation("junit:junit:4.13.2")

    // Для Android-инструментированных тестов
    androidTestImplementation ("androidx.test.ext:junit:1.1.5")
    androidTestImplementation ("androidx.test.espresso:espresso-core:3.5.1")
    // BOM для Compose (согласованные версии Compose)
    implementation(platform("androidx.compose:compose-bom:2025.08.00"))

    // Core / lifecycle / activity
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.1")
    implementation("androidx.activity:activity-compose:1.8.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.6.1")

    // Compose UI (версии управляются BOM)
    implementation("androidx.compose.ui:ui:1.9.3")
    implementation("androidx.compose.material3:material3:1.1.1")
    implementation("androidx.compose.ui:ui-tooling-preview:1.9.3")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.4")
    debugImplementation("androidx.compose.ui:ui-tooling:1.9.3")

    // CameraX (PreviewView + ImageAnalysis)
    val cameraxVersion = "1.4.0-alpha04"
    implementation ("androidx.camera:camera-core:${cameraxVersion}")
    implementation("androidx.camera:camera-camera2:${cameraxVersion}")
    implementation("androidx.camera:camera-lifecycle:${cameraxVersion}")
    implementation("androidx.camera:camera-view:${cameraxVersion}")


    // Networking (Retrofit example)
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.11.0")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

    // Logging (optional, но полезно)
    implementation("com.jakewharton.timber:timber:5.0.1")

    implementation ("com.airbnb.android:lottie-compose:6.6.6")


    implementation("androidx.compose.foundation:foundation:1.9.3")

    implementation("org.tensorflow:tensorflow-lite-task-vision:0.4.4")
    implementation("org.tensorflow:tensorflow-lite-support:0.4.4")
    implementation("org.tensorflow:tensorflow-lite-api:2.16.1")

//    implementation("org.tensorflow:tensorflow-lite-gpu-delegate-plugin:0.4.4")
    implementation("org.tensorflow:tensorflow-lite-gpu-api:2.16.1")
    implementation("org.tensorflow:tensorflow-lite-gpu:2.16.1")
//    implementation("org.tensorflow:tensorflow-lite-select-tf-ops:2.16.1")
    implementation ("androidx.media3:media3-exoplayer:1.3.1")
    implementation ("androidx.media3:media3-ui:1.3.1")


}
