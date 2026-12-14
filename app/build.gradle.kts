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
            // Debug currently points at production.
            buildConfigField("String", "BASE_URL", "\"https://prospexjobs.com/\"")
            buildConfigField("String", "TURNSTILE_SITE_KEY", "\"0x4AAAAAAFFoOdPR1BEz5QtK\"")
            // To use the local Django dev server instead, swap in these two lines:
            // Django dev server on the host machine, tunnelled over adb — run `adb reverse tcp:8000 tcp:8000`
            // after each emulator boot. Not 10.0.2.2: Android 17 blocks private-network IPs without ACCESS_LOCAL_NETWORK.
            // buildConfigField("String", "BASE_URL", "\"http://127.0.0.1:8000/\"")
            // Cloudflare's always-pass Turnstile test site key. Its tokens only pass when the server uses a
            // Turnstile *test* secret (1x0000000000000000000000000000000AA). (Turnstile setup written with AI.)
            // buildConfigField("String", "TURNSTILE_SITE_KEY", "\"1x00000000000000000000AA\"")
        }
        release {
            // Production: AWS ALB terminates TLS and forwards to the Django container.
            // Use the apex host — the server 301-redirects www to it.
            buildConfigField("String", "BASE_URL", "\"https://prospexjobs.com/\"")
            // Production Turnstile site key, the same one the web frontend uses. (Turnstile setup written with AI.)
            buildConfigField("String", "TURNSTILE_SITE_KEY", "\"0x4AAAAAAFFoOdPR1BEz5QtK\"")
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
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.kotlinx.serialization)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging.interceptor)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.recyclerview)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}