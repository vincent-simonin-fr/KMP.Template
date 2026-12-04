// Bibliothèque Kotlin Multiplatform avec UI Compose Multiplatform.
import org.gradle.api.artifacts.VersionCatalogsExtension

plugins {
    id("template.kmp.library")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
}

val libs = the<VersionCatalogsExtension>().named("libs")

kotlin {
    android {
        // Nécessaire aux ressources Compose (images, chaînes) côté Android
        androidResources {
            enable = true
        }
    }
    sourceSets {
        commonMain.dependencies {
            implementation(libs.findLibrary("compose-runtime").get())
            implementation(libs.findLibrary("compose-foundation").get())
            implementation(libs.findLibrary("compose-material3").get())
            implementation(libs.findLibrary("compose-ui").get())
            implementation(libs.findLibrary("compose-components-resources").get())
            implementation(libs.findLibrary("compose-uiToolingPreview").get())
        }
    }
}

// Outils d'aperçu d'Android Studio (@Preview) : sur le classpath d'exécution du module seulement, donc
// absents de l'app release (doc Compose Multiplatform « Previews », androidRuntimeClasspath).
dependencies {
    "androidRuntimeClasspath"(libs.findLibrary("compose-uiTooling").get())
}
