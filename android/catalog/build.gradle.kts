plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose)
}

android {
    namespace = "dev.composeantislop.catalog"
    compileSdk { version = release(37) { minorApiLevel = 1 } }

    defaultConfig {
        applicationId = "dev.composeantislop.catalog"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures { compose = true }

    flavorDimensions += "material3"
    productFlavors {
        create("expressive") { dimension = "material3" }
        create("baseline") {
            dimension = "material3"
            applicationIdSuffix = ".baseline"
        }
    }

    val starterKit = "../../skills/jetpack-compose-antislop/assets"
    sourceSets {
        getByName("expressive").kotlin.directories.add("$starterKit/designsystem")
        getByName("expressive").kotlin.directories.add("$starterKit/patterns")
        getByName("baseline").kotlin.directories.add("$starterKit/designsystem-m3-14")
    }
}

dependencies {
    "expressiveImplementation"(platform(libs.compose.expressive))
    "baselineImplementation"(platform(libs.compose.baseline))
    implementation(libs.material3)
    implementation(libs.activity.compose)

    "androidTestExpressiveImplementation"(platform(libs.compose.expressive))
    "androidTestBaselineImplementation"(platform(libs.compose.baseline))
    androidTestImplementation(libs.compose.test)
    androidTestImplementation(libs.test.runner)
    androidTestImplementation(libs.test.junit)
    androidTestImplementation(libs.test.espresso)
}
