import com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING
import java.util.Properties

// Suivi des erreurs (Sentry). Le plugin Sentry ajoute le SDK au code commun et, pour iOS, Sentry Cocoa
// par Swift Package Manager.
plugins {
    id("template.kmp.library")
    alias(libs.plugins.sentryKmp)
    alias(libs.plugins.buildkonfig)
}

// DSN : local.properties (sentry.dsn) sur un poste, variable d'environnement SENTRY_DSN en CI.
// Vide : Sentry reste désactivé (copies du template, CI sans secret).
val localProperties = Properties().apply {
    rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
}
val sentryDsn = providers.environmentVariable("SENTRY_DSN").orNull
    ?: localProperties.getProperty("sentry.dsn", "")

buildkonfig {
    packageName = "com.example.kmptemplate.core.infrastructure.monitoring"
    defaultConfigs {
        buildConfigField(STRING, "SENTRY_DSN", sentryDsn)
    }
}
