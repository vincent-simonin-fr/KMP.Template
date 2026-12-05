// Analyse statique + style (ktlint) + règles Compose, lancée par `./gradlew detekt` et par `check`.
// Appliqué par template.kmp.library (tous les modules KMP) et par androidApp : aucun module n'y échappe.
import org.gradle.api.artifacts.VersionCatalogsExtension

plugins {
    id("dev.detekt")
}

val libs = the<VersionCatalogsExtension>().named("libs")

detekt {
    // Par défaut Detekt ne lit que src/main et src/test : on lui donne tous les source sets.
    source.setFrom("src")
    config.setFrom(rootProject.file("config/detekt/detekt.yml"))
    buildUponDefaultConfig = true // detekt.yml ne contient que les écarts aux règles par défaut
}

dependencies {
    "detektPlugins"(libs.findLibrary("detekt-rules-ktlint").get())
    "detektPlugins"(libs.findLibrary("compose-rules-detekt").get())
}
