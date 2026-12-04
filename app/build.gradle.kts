plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.edenpractical.inventory"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.edenpractical.inventory"
        minSdk = 26
        targetSdk = 35
        versionCode = System.getenv("EDEN_INTERNAL_VERSION_CODE")?.toIntOrNull() ?: 1
        versionName = "0.1.0-dev"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    // Ordinary PR builds retain the default Android debug signing key.
    // Dedicated internal test builds may opt into a stable private key injected
    // by the CI runner. Never commit a keystore or passwords to this repository.
    val signingNames = listOf(
        "EDEN_INTERNAL_KEYSTORE_PATH",
        "EDEN_INTERNAL_KEYSTORE_PASSWORD",
        "EDEN_INTERNAL_KEY_ALIAS",
        "EDEN_INTERNAL_KEY_PASSWORD"
    )
    val suppliedNames = signingNames.filter { !System.getenv(it).isNullOrBlank() }
    require(suppliedNames.isEmpty() || suppliedNames.size == signingNames.size) {
        "Internal signing configuration must be complete; refusing partial signing setup"
    }
    if (suppliedNames.size == signingNames.size) {
        signingConfigs {
            create("internalTest") {
                storeFile = file(System.getenv("EDEN_INTERNAL_KEYSTORE_PATH"))
                storePassword = System.getenv("EDEN_INTERNAL_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("EDEN_INTERNAL_KEY_ALIAS")
                keyPassword = System.getenv("EDEN_INTERNAL_KEY_PASSWORD")
            }
        }
    }
    buildTypes {
        getByName("debug") {
            if (suppliedNames.size == signingNames.size) {
                signingConfig = signingConfigs.getByName("internalTest")
            }
        }
        getByName("release") { isMinifyEnabled = false }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    testOptions { unitTests.isReturnDefaultValues = true }
}
dependencies {
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test:core:1.6.1")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test:runner:1.6.2")
}
