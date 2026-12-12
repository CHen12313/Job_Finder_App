plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.example.job_finder_app"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.job_finder_app"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            // Django dev server on the host machine, tunnelled over adb — run `adb reverse tcp:8000 tcp:8000`
            // after each emulator boot. Not 10.0.2.2: Android 17 blocks private-network IPs without ACCESS_LOCAL_NETWORK.
            buildConfigField("String", "BASE_URL", "\"http://127.0.0.1:8000/\"")
            // Cloudflare's dummy Turnstile token. Only passes when the server uses a Turnstile *test* secret
            // (1x0000000000000000000000000000000AA). Production rejects it.
            buildConfigField("String", "TURNSTILE_TOKEN", "\"XXXX.DUMMY.TOKEN.XXXX\"")
        }
        release {
            // Production: AWS ALB terminates TLS and forwards to the Django container.
            // Use the apex host — the server 301/308-redirects www to it.
            buildConfigField("String", "BASE_URL", "\"https://job-finder.co/\"")
            // No real token yet: release login fails with 403 until the Turnstile WebView replaces this.
            buildConfigField("String", "TURNSTILE_TOKEN", "\"\"")
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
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

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.kotlinx.serialization)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging.interceptor)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.recyclerview)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.compose.material.icons.extended)
}