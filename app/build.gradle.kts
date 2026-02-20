import org.gradle.api.internal.changedetection.changes.DefaultTaskExecutionMode.incremental

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("kotlin-kapt") // Required for Hilt
    id("com.google.dagger.hilt.android") // ✅ correct
}


android {
    namespace = "com.wingspan.kidsapp"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.wingspan.kidsapp"
        minSdk = 24
        targetSdk = 36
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
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
    // REQUIRED for Kotlin 1.9.x
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }
}

dependencies {
    implementation("io.coil-kt:coil-compose:2.4.0")
    implementation("androidx.compose.material:material-icons-extended:1.6.0")

    // Retrofit
    implementation(libs.retrofit.v290)
    implementation(libs.converter.gson.v290)

// OkHttp
    implementation (libs.okhttp.v4110)
    implementation (libs.logging.interceptor)

// Coroutines (for Retrofit suspend functions)


    // Hilt
    implementation(libs.hilt.android.v248)
    kapt(libs.hilt.compiler)

// Hilt + Compose Navigation
    implementation(libs.androidx.hilt.navigation.compose)

    //  Hilt + Jetpack
    implementation (libs.androidx.hilt.navigation.compose)
    implementation(libs.androidx.core.ktx)

    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}