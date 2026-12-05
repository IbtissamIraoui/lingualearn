plugins {
    alias(libs.plugins.android.application)
    id("com.google.gms.google-services")
    alias(libs.plugins.google.firebase.crashlytics)
}

android {
    namespace = "com.example.lingualearn"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.lingualearn"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        // Configurable via gradle.properties / -Pollama.baseUrl=https://... (jamais en dur dans le code)
        val ollamaBaseUrl = (project.findProperty("ollama.baseUrl") as String?)
            ?: "http://72.62.190.80:11434/"
        val ollamaModel = (project.findProperty("ollama.model") as String?) ?: "llama3.2:1b"
        buildConfigField("String", "OLLAMA_BASE_URL", "\"$ollamaBaseUrl\"")
        buildConfigField("String", "OLLAMA_MODEL", "\"$ollamaModel\"")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        viewBinding = true
        buildConfig = true
    }
}

// Configure Java toolchain to ensure a proper JDK is used for building.
// JDK 17+ is required for AGP 8.0+ and Android 14+ development.
java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)

    // Retrofit
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation(libs.firebase.crashlytics)

    // CameraX
    val cameraVersion = "1.3.4"
    implementation("androidx.camera:camera-core:$cameraVersion")
    implementation("androidx.camera:camera-camera2:$cameraVersion")
    implementation("androidx.camera:camera-lifecycle:$cameraVersion")
    implementation("androidx.camera:camera-view:$cameraVersion")

    // ML Kit
    implementation("com.google.mlkit:text-recognition:16.0.0")

    // Room
    val roomVersion = "2.6.1"
    implementation("androidx.room:room-runtime:$roomVersion")
    annotationProcessor("androidx.room:room-compiler:$roomVersion")

    // Lifecycle (ViewModel & LiveData)
    val lifecycleVersion = "2.6.2"
    implementation("androidx.lifecycle:lifecycle-viewmodel:$lifecycleVersion")
    implementation("androidx.lifecycle:lifecycle-livedata:$lifecycleVersion")

    // Firebase
    implementation(platform("com.google.firebase:firebase-bom:32.7.1"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore")

    // Animations Lottie
    implementation("com.airbnb.android:lottie:6.3.0")

    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}
