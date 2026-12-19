pluginManagement {
    // Resolve Gradle plugin markers from the canonical Plugin Portal first.
    // Keep Google's mirror and Maven Central as fallback repositories for plugin dependencies.
    repositories {
        gradlePluginPortal()
        google()
        maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }
        mavenCentral()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }
        mavenCentral()
    }
}
rootProject.name = "NOUS"
include(":app")
