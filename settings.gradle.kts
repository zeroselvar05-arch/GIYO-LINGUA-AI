pluginManagement {
    repositories {
        google()
        // Google-hosted Maven Central mirror as a fallback for transient Maven Central rate limits.
        maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        // Keep Maven Central as a fallback while avoiding repeated 429 responses from its primary endpoint.
        maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }
        mavenCentral()
    }
}
rootProject.name = "GIYO-LINGUA-AI"
include(":app")
