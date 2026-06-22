plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val datadogSdkVersion: String =
    (project.findProperty("datadogSdkVersion") as String?) ?: "3.8.0"

android {
    namespace = "com.example.startuptime"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.startuptime"
        minSdk = 23
        targetSdk = 36
        versionCode = 1
        // Encode the SDK version under test into the versionName for easy identification.
        versionName = datadogSdkVersion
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
        // Non-debuggable build the macrobenchmark module measures against.
        create("benchmark") {
            initWith(getByName("release"))
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += listOf("release")
            isDebuggable = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.tracing:tracing-ktx:1.2.0")

    // Datadog SDK pulled from Maven Central — same module set the customer uses.
    implementation("com.datadoghq:dd-sdk-android-rum:$datadogSdkVersion")
    implementation("com.datadoghq:dd-sdk-android-logs:$datadogSdkVersion")
    implementation("com.datadoghq:dd-sdk-android-trace:$datadogSdkVersion")
    implementation("com.datadoghq:dd-sdk-android-okhttp:$datadogSdkVersion")

    implementation("com.squareup.okhttp3:okhttp:4.12.0")
}
