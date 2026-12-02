import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

// Module d'assemblage (composition root) : App(), navigation, Koin ; exporté vers iOS sous forme du framework "ComposeApp".
// Cibles, SDK et dépendances Compose : voir build-logic (template.kmp.compose).
plugins {
    id("template.kmp.compose")
}

kotlin {
    targets.withType<KotlinNativeTarget>().configureEach {
        binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }
    android {
        withDeviceTestBuilder {
            sourceSetTreeName = "test"
        }.configure {
            instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }
    }
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.common)
            implementation(projects.core.domain)
            implementation(projects.core.infrastructure.network)
            implementation(projects.core.infrastructure.database)
            implementation(projects.core.infrastructure.datastore)
            implementation(projects.core.infrastructure.repository)
            implementation(projects.core.ui.designsystem)
            implementation(projects.features.home)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
        }
        commonTest.dependencies {
            implementation(projects.core.testing)
        }
        getByName("androidDeviceTest").dependencies {
            implementation(libs.androidx.testRunner)
        }
    }
}
