import java.io.File
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    // AGP 9 has built-in Kotlin: no org.jetbrains.kotlin.android here.
    // These two plugins plug into that compiler, and their version (the
    // `kotlin` entry in the catalog) also pins the Kotlin toolchain version.
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

// Release signing lives OUTSIDE the repo (docs/beta.md): the keystore and its
// password are in ~/.judo-cards/, read from here. A fresh clone without that
// file builds an unsigned release — fine, only the maintainer publishes.
val releaseKeystore = Properties().apply {
    val f = File(System.getProperty("user.home"), ".judo-cards/keystore.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}
val hasReleaseKeystore = releaseKeystore.getProperty("storeFile") != null

android {
    namespace = "dev.judocards.app"
    compileSdk = 37

    defaultConfig {
        applicationId = "dev.judocards.app"
        minSdk = 26
        targetSdk = 37
        versionCode = 3
        versionName = "0.3.0"
    }

    signingConfigs {
        // Beta uses a dedicated keystore (docs/beta.md). It is NOT the debug
        // key, so beta installs do NOT stack on the alpha debug builds:
        // users uninstall the alpha first, which wipes progress.
        create("release") {
            if (hasReleaseKeystore) {
                storeFile = File(releaseKeystore.getProperty("storeFile"))
                storePassword = releaseKeystore.getProperty("storePassword")
                keyAlias = releaseKeystore.getProperty("keyAlias")
                keyPassword = releaseKeystore.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            if (hasReleaseKeystore) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    buildFeatures {
        compose = true
        // UpdateChecker compares BuildConfig.VERSION_NAME with the newest
        // GitHub release tag.
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)

    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons.core)
    implementation(libs.compose.ui.tooling.preview)
    debugImplementation(libs.compose.ui.tooling)

    implementation(libs.kotlinx.serialization.json)

    testImplementation(libs.junit)
}