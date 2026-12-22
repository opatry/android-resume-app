pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Resume-App"

include(":app")
include(":design-system")
include(":profile")
include(":profile-ui")
include(":json-resume")
include(":work-project")
include(":work-project-ui")
include(":kravatar")
include(":utils")
