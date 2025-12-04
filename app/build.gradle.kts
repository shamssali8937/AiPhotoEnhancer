plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.shm.aiphotoenhancer"

    // Kept your SDK configuration
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.shm.aiphotoenhancer"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // --- ADDED THIS BLOCK ---
    // Required to use 'binding.tvTitle', 'binding.ivSelected', etc.
    buildFeatures {
        viewBinding = true
    }
    // ------------------------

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
    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)

    // --- ADDED THESE DEPENDENCIES ---

    // 1. Networking (OkHttp) - Required for API Upload
    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    // 2. Image Loading (Coil) - Required for displaying images
    implementation("io.coil-kt:coil:2.6.0")

    // 3. Lifecycle & ViewModel - Required for 'viewModelScope' and 'by viewModels()'
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.7.0")
    implementation("androidx.activity:activity-ktx:1.8.2")

    implementation("com.squareup.okhttp3:okhttp:4.11.0")

    // --------------------------------

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}