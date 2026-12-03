rootProject.name = "AppMobileTemplate"

// Accès typé aux modules : projects.core.domain au lieu de project(":core:domain")
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    // Convention plugins (template.kmp.library, template.kmp.compose)
    includeBuild("build-logic")
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

include(":androidApp")
include(":app")

include(":core:common")
include(":core:domain")
include(":core:infrastructure:network")
include(":core:infrastructure:database")
include(":core:infrastructure:datastore")
include(":core:infrastructure:repository")
include(":core:ui:designsystem")
include(":core:testing")

include(":features:home")
include(":features:live")
include(":features:search")
include(":features:library")
include(":features:settings")
