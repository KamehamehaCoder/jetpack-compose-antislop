plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose)
}

android {
    namespace = "dev.composeantislop.kitsmoke"
    compileSdk { version = release(37) { minorApiLevel = 1 } }
    defaultConfig {
        minSdk = 26
        targetSdk = 36
    }
    buildFeatures { compose = true }

    flavorDimensions += "material3"
    productFlavors {
        create("expressive") { dimension = "material3" }
        create("baseline") { dimension = "material3" }
    }
    sourceSets {
        getByName("expressive").kotlin.directories.add("installed-kit/expressive")
        getByName("baseline").kotlin.directories.add("installed-kit/baseline")
    }
}

dependencies {
    "expressiveImplementation"(platform(libs.compose.expressive))
    "baselineImplementation"(platform(libs.compose.baseline))
    implementation(libs.material3)
    implementation(libs.activity.compose)
}
