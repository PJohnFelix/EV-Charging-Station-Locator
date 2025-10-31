plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.evcsv2"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.evcsv2"
        minSdk = 24
        targetSdk = 35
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
        viewBinding = true
    }
}

dependencies {
    // AndroidX + Material
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.constraintlayout)
    implementation(libs.navigation.fragment)
    implementation(libs.navigation.ui)

    // ✅ OSMdroid dependency for OpenStreetMap
    implementation("org.osmdroid:osmdroid-android:6.1.20")

    // ✅ Volley dependency for HTTP requests (required for OpenRouteService API calls)
    implementation("com.android.volley:volley:1.2.1")

    // (Optional) Extra overlays / routing / KML support
    // implementation("com.github.MKergall:osmbonuspack:6.9.0")

    // Testing
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}
