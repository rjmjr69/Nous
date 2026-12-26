plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.aetherai.app"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.aetherai.app"
        minSdk = 26
        targetSdk = 37
        versionCode = 396
        versionName = "1.10.342"
        ndk {
            abiFilters += listOf("arm64-v8a")
            // Host-only emulator test override; release and ordinary debug builds stay ARM64-only.
            if (providers.gradleProperty("nousHostEmulator").orNull == "true") {
                abiFilters += listOf("x86_64")
            }
        }
    }

    flavorDimensions += "localRuntime"
    productFlavors {
        create("full") {
            dimension = "localRuntime"
        }
        create("lite") {
            dimension = "localRuntime"
            applicationIdSuffix = ".lite"
            versionNameSuffix = "-lite"
        }
    }
    signingConfigs {
        create("nousDevelopment") {
            storeType = "PKCS12"
            val devStorePath = System.getenv("NOUS_DEV_KEYSTORE_PATH")
            if (!devStorePath.isNullOrBlank()) {
                storeFile = file(devStorePath)
                storePassword = System.getenv("NOUS_DEV_SIGNING_STORE_PASSWORD").orEmpty()
                keyAlias = System.getenv("NOUS_DEV_SIGNING_KEY_ALIAS").orEmpty()
                keyPassword = System.getenv("NOUS_DEV_SIGNING_KEY_PASSWORD").orEmpty()
            }
        }
        create("release") {
            val storePath = System.getenv("AETHER_KEYSTORE_PATH")
            if (!storePath.isNullOrBlank()) {
                storeFile = file(storePath)
                storePassword = System.getenv("AETHER_STORE_PASSWORD").orEmpty()
                keyAlias = System.getenv("AETHER_KEY_ALIAS").orEmpty()
                keyPassword = System.getenv("AETHER_KEY_PASSWORD").orEmpty()
            }
        }
    }
    buildTypes {
        getByName("debug") {
            // Debug/test APKs must coexist with the owner-tested Build380 installation.
            // The release application IDs remain unchanged; only debug variants are isolated.
            applicationIdSuffix = ".test"
            versionNameSuffix = "-test"
            // Build debug/test APKs within the same size discipline as release builds.
            // Keep debuggable=true (the Android debug default); CI must retain R8 mappings.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            val devStorePath = System.getenv("NOUS_DEV_KEYSTORE_PATH")
            val releaseStorePath = System.getenv("AETHER_KEYSTORE_PATH")
            if (!devStorePath.isNullOrBlank()) {
                signingConfig = signingConfigs.getByName("nousDevelopment")
            } else if (!releaseStorePath.isNullOrBlank()) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
        getByName("release") {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            val storePath = System.getenv("AETHER_KEYSTORE_PATH")
            if (!storePath.isNullOrBlank()) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }
    // Unsigned tests and lint must remain runnable without a release keystore.
    // Enforce credentials only when Gradle actually executes signed release APK packaging.
    tasks.configureEach {
        if (name == "packageFullRelease" || name == "packageLiteRelease") {
            doFirst {
                val required = mapOf(
                    "AETHER_KEYSTORE_PATH" to System.getenv("AETHER_KEYSTORE_PATH"),
                    "AETHER_STORE_PASSWORD" to System.getenv("AETHER_STORE_PASSWORD"),
                    "AETHER_KEY_ALIAS" to System.getenv("AETHER_KEY_ALIAS"),
                    "AETHER_KEY_PASSWORD" to System.getenv("AETHER_KEY_PASSWORD")
                )
                val missing = required.filterValues { it.isNullOrBlank() }.keys
                if (missing.isNotEmpty()) {
                    throw GradleException(
                        "Signed release packaging requires: " + missing.joinToString(", ")
                    )
                }
                val path = required.getValue("AETHER_KEYSTORE_PATH")!!
                if (!file(path).isFile) {
                    throw GradleException("AETHER_KEYSTORE_PATH does not point to an existing keystore file.")
                }
            }
        }
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
        unitTests.all {
            // Robolectric downloads the instrumented Android SDK jar at test runtime.
            // Use Google's Maven Central mirror to avoid central's observed HTTP 429s in CI.
            it.systemProperty("robolectric.dependency.repo.url", "https://maven-central.storage-download.googleapis.com/maven2/")
            it.systemProperty("robolectric.dependency.repo.id", "google-maven-central")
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
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.core:core:1.19.1")
    implementation("androidx.browser:browser:1.10.0")
    implementation("androidx.appfunctions:appfunctions:1.0.0")
    // Keep the Android Guava artifact at the patched version required by OSV GHSA-xxph-c9ww-hj94.
    implementation("com.google.guava:guava:33.8.0-android")
    ksp("androidx.appfunctions:appfunctions-compiler:1.0.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.11.1")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.1")
    implementation("com.squareup.okhttp3:okhttp:5.5.1")
    testImplementation("com.squareup.okhttp3:mockwebserver3:5.5.1")
    testImplementation("com.squareup.okhttp3:okhttp-tls:5.5.1")
    implementation("io.ktor:ktor-client-okhttp:3.6.2")
    implementation("io.modelcontextprotocol:kotlin-sdk-client:0.16.0")
    // Android-managed Gemini Nano inference; no user API key or bundled model weights.
    implementation("com.google.mlkit:genai-prompt:1.0.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0")
    implementation("androidx.work:work-runtime-ktx:2.12.0")
    implementation("androidx.datastore:datastore-core:1.3.0")
    implementation("com.google.crypto.tink:tink-android:1.24.0")
    add("fullImplementation", "com.google.ai.edge.litertlm:litertlm-android:0.20.1")
    testImplementation("junit:junit:4.13.2")
    testImplementation("androidx.appfunctions:appfunctions-testing:1.0.0")
    testImplementation("org.robolectric:robolectric:4.18.1")
    testImplementation(platform("androidx.compose:compose-bom:2024.12.01"))
    testImplementation("androidx.compose.ui:ui-test-junit4")
    testImplementation("androidx.compose.ui:ui-test")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
    // 20260719 is the first patched JSON-java release for CVE-2026-59171 / GHSA-ghc9-756g-vrcv.
    testImplementation("org.json:json:20261213")
    debugImplementation("androidx.compose.ui:ui-tooling")
}

tasks.configureEach {
    if (name == "assembleDebug") {
        doLast {
            val outDir = layout.buildDirectory.dir("outputs/apk/debug").get().asFile
            val built = outDir.listFiles()?.firstOrNull { it.name.endsWith("-debug.apk") }
            if (built != null && built.name != "app-debug.apk") {
                built.copyTo(File(outDir, "app-debug.apk"), overwrite = true)
            }
        }
    }
    if (name == "assembleRelease") {
        doLast {
            val outDir = layout.buildDirectory.dir("outputs/apk/release").get().asFile
            val built = outDir.listFiles()?.firstOrNull { it.name.endsWith("-release.apk") }
            if (built != null && built.name != "app-release.apk") {
                built.copyTo(File(outDir, "app-release.apk"), overwrite = true)
            }
        }
    }
}


base.archivesName.set("NOUS-v${android.defaultConfig.versionName}")

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}