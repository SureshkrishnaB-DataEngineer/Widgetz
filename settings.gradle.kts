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

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Widgetz"

include(
    ":app",
    ":core:model",
    ":core:designsystem",
    ":core:database",
    ":core:datastore",
    ":core:network",
    ":core:permissions",
    ":core:restore",
    ":core:data",
    ":core:glass",
    ":feature:onboarding",
    ":feature:home",
    ":feature:widgets",
    ":feature:icons",
    ":feature:wallpapers",
    ":feature:studio",
    ":feature:launcher",
    ":feature:navbar",
    ":feature:ai",
    ":feature:community",
)
