pluginManagement {
    repositories {
        // Resolve plugin marker artifacts from their canonical repository first.
        gradlePluginPortal()
        google()
        mavenCentral()
        maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { google(); maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }; mavenCentral() }
}
rootProject.name = "NOUS"
include(":app")
