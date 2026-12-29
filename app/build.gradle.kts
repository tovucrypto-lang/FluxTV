plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.vutx.fluxtv"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.vutx.fluxtv"
        minSdk = 29
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:designsystem"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
}

/**
 * Zero-Network & Privacy CI Guardrail (TDD Section 7.1).
 * Fails the build if any forbidden permission leaks into the merged AndroidManifest.xml.
 */
tasks.register("verifyPrivacyManifest") {
    group = "verification"
    description = "Verifies that the merged AndroidManifest contains no network or recording permissions."
    dependsOn("processDebugMainManifest")

    val manifestFile = layout.buildDirectory.file("intermediates/merged_manifest/debug/processDebugMainManifest/AndroidManifest.xml")
    val forbidden = listOf(
        "android.permission.INTERNET",
        "android.permission.ACCESS_NETWORK_STATE",
        "android.permission.ACCESS_WIFI_STATE",
        "android.permission.RECORD_AUDIO",
        "com.google.android.gms.permission.AD_ID"
    )

    doLast {
        val file = manifestFile.get().asFile
        require(file.exists()) { "Merged manifest not found at ${file.absolutePath}" }
        val xml = file.readText()
        val violations = forbidden.filter { xml.contains(it) }
        if (violations.isNotEmpty()) {
            throw GradleException("PRIVACY GUARDRAIL FAILED — Forbidden permissions found: $violations")
        }
        logger.lifecycle("PASS: Zero-Network Privacy Guardrail verified (${file.name} is clean).")
    }
}
