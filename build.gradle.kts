plugins {
    // this is necessary to avoid the plugins to be loaded multiple times
    // in each subproject's classloader
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidMultiplatformLibrary) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.kotlinSerialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.androidxRoom3) apply false
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.sentryKmp) apply false
    alias(libs.plugins.sentryAndroid) apply false
    alias(libs.plugins.buildkonfig) apply false
    idea
}

// Android Studio n'indexe pas le cache SwiftPM de Sentry Cocoa (3,5 Go, déjà ignoré par Git).
idea {
    module {
        excludeDirs.add(file(".swiftpm-locks/default/swiftPMCheckout"))
    }
}

// Active le hook versionné .githooks/pre-commit (Detekt avant chaque commit) en pointant git vers .githooks.
// Lancé par chaque build Android (androidApp:preBuild) ; à la main : git config core.hooksPath .githooks
tasks.register<Exec>("installGitHooks") {
    description = "Configure git pour utiliser les hooks de .githooks (core.hooksPath)."
    commandLine("git", "config", "core.hooksPath", ".githooks")
    isIgnoreExitValue = true // copie du template sans dépôt git : ne pas bloquer le build
}
