plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("com.google.gms.google-services")
}

android {
    namespace = "com.example.votingapp"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.votingapp"
        minSdk = 23
        targetSdk = 34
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
    viewBinding {
        enable = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.firebase.database.ktx)
    implementation(libs.firebase.firestore.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    implementation("com.google.firebase:firebase-auth-ktx:22.0.0")
    implementation("com.google.firebase:firebase-database-ktx:20.3.1")
    implementation("com.google.firebase:firebase-storage-ktx:20.2.1")
    implementation("androidx.biometric:biometric:1.2.0-alpha05")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.2")
    implementation("androidx.constraintlayout:constraintlayout:2.1.5")

    // Firebase Authentication
    implementation("com.google.firebase:firebase-auth:21.0.0")

    // Firebase Cloud Messaging
    implementation("com.google.firebase:firebase-messaging:23.0.0")

    // Optional: If using Firebase Realtime Database
    implementation("com.google.firebase:firebase-database:20.0.5")

    // Optional: Firebase UI for authentication (if needed)
    implementation("com.firebaseui:firebase-ui-auth:7.2.0")

    // Kotlin Extensions for Firebase
    implementation("com.google.firebase:firebase-analytics-ktx:21.0.0")

    // Google services plugin (necessary for Firebase)
    implementation("com.google.firebase:firebase-core:21.0.0")
    implementation("androidx.core:core-splashscreen:1.0.0")
}
