pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "rostro"
include(":app")
include(":core:designsystem")
include(":core:camera")
include(":core:ml")
include(":core:data")
include(":core:recognition")
include(":feature:hub")
include(":feature:recognize")
include(":feature:enroll")
include(":feature:people")
include(":feature:history")
