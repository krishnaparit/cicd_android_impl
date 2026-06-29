import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.google.services)
}

// 1. Load the local.properties file safely
val localProperties = Properties()
val localPropertiesFile = rootProject.file("local.properties")
if (localPropertiesFile.exists()) {
    localProperties.load(localPropertiesFile.inputStream())
}

// 2. Helper function to fetch keys or fallback to an empty string if missing
fun getSecret(key: String): String {
    // 1. Check local.properties (Local dev)
    // 2. Check System Environment (GitHub Actions)
    // 3. Fallback to empty string (prevents the literal "" error)
    return localProperties.getProperty(key) ?: System.getenv(key) ?: ""
}

android {
    namespace = "com.kplogics.cicdandroid"
    compileSdk = 37

    signingConfigs {
        create("release") {
            storeFile = file("keystore_release.jks")
            storePassword = getSecret("KEYSTORE_PASSWORD")
            keyAlias = getSecret("KEY_ALIAS")
            keyPassword = getSecret("KEY_PASSWORD")
        }
    }

    val gitRunNumber = System.getenv("GITHUB_RUN_NUMBER")

    defaultConfig {
        applicationId = "com.kplogics.cicdandroid"
        minSdk = 24
        targetSdk = 36
        versionCode = gitRunNumber?.toInt() ?: 1
        versionName = "1.0.${gitRunNumber ?: "0"}"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    implementation(libs.androidx.compose.material3)
    // Extended Material Icons (gives access to all icon styles/variants)
    implementation(libs.androidx.compose.material.icons.extended)

    // Import the Firebase BoM
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)

    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}