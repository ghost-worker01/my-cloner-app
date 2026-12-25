plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
}

android {
    externalNativeBuild {
        ndkBuild {
            path = file("src/main/cpp/Android.mk")
        }
    }
    buildFeatures {
        aidl = true
    }
    namespace = "top.niunaijun.blackbox"
    compileSdk = 36

    defaultConfig {
        ndk {
            abiFilters += listOf("armeabi-v7a", "arm64-v8a")
        }
        minSdk = 26
        targetSdk = 35
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.annotation:annotation:1.8.0")
    implementation("androidx.core:core:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.github.tiann:FreeReflection:3.2.2")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation(project(":black-reflection"))
    annotationProcessor(project(":compiler"))
    implementation("com.google.android.material:material:1.12.0")
    implementation("com.moandjiezana.toml:toml4j:0.7.2")
}
