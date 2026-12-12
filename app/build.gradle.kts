plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)

    // Tema 4. Room
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
}

android {
    namespace = "edu.geadaadrian.appdummy"
    compileSdk = 37

    defaultConfig {
        applicationId = "edu.geadaadrian.appdummy"
        minSdk = 30
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

room {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compiler)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.runtime)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // Iconos de Material Design
    implementation(libs.iconos.material)

    // Coil
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    // Activity Compose
    implementation(libs.androidx.activity.compose)

    // ViewModel y Lifecycle
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.0")

    // Corrutinas
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.11.0")

    // Navigation Compose y Serialization
    implementation("androidx.navigation:navigation-compose:2.9.8")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.11.0")

    // Room
    implementation("androidx.room:room-runtime:2.8.4")
    implementation("androidx.room:room-ktx:2.8.4")
    ksp("androidx.room:room-compiler:2.8.4")

    // Testing de Room
    testImplementation("androidx.room:room-testing:2.8.4")
    androidTestImplementation("androidx.room:room-testing:2.8.4")

    // Retrofit — cliente HTTP con soporte nativo a corrutinas
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)

    // OkHttp — cliente HTTP subyacente + interceptor de logs para desarrollo
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging.interceptor)

    // Gson — deserialización de JSON a objetos Kotlin/Java (ya añadido en T4)
    implementation(libs.gson)

    // CameraX
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)     // implementación sobre Camera2
    implementation(libs.androidx.camera.lifecycle)   // vinculación con el Lifecycle
    implementation(libs.androidx.camera.view)        // PreviewView
    implementation(libs.androidx.camera.video)       // VideoCapture (sección 9)

    // Media3 — reproducción de vídeo
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.ui)          // PlayerView

}