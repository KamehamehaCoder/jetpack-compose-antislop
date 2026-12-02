pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "ComposeAntislopCatalog"
include(":catalog")
if (providers.gradleProperty("verifyKitInstallation").orNull == "true") {
    include(":kit-smoke")
}
