package com.example.kmptemplate.core.infrastructure.monitoring

import io.sentry.kotlin.multiplatform.Sentry

// À appeler le plus tôt possible : Application.onCreate (Android), init de l'App SwiftUI (iOS).
// Sans DSN, Sentry n'est pas démarré et captureError ne fait rien.
// isDebug : build debug (Android : application débogable ; iOS : configuration Debug de Xcode).
// release : identifiant@version+build (ex. com.example.kmptemplate@1.0+1), lu par chaque lanceur.
fun initializeSentry(isDebug: Boolean, release: String) {
    if (BuildKonfig.SENTRY_DSN.isEmpty()) return
    Sentry.init { options ->
        options.dsn = BuildKonfig.SENTRY_DSN
        options.release = release
        options.environment = if (isDebug) "debug" else "production"
        options.sendDefaultPii = false // ni adresse IP ni identifiant utilisateur (RGPD)
        // Tracing : chaque trace en debug pour la voir tout de suite, 10 % en release pour limiter le quota.
        options.tracesSampleRate =
            if (isDebug) DEBUG_TRACES_SAMPLE_RATE else RELEASE_TRACES_SAMPLE_RATE
        options.logs.enabled = true // Sentry.logger envoie des logs structurés
        // Pas de Session Replay : non pris en charge pour une UI Compose Multiplatform.
    }
}

// Envoie à Sentry une erreur attrapée par l'app.
// Garde isEnabled : sur iOS, captureException construit l'événement (pile symbolisée, ~1 s) même Sentry éteint.
fun captureError(error: Throwable) {
    if (Sentry.isEnabled()) Sentry.captureException(error)
}

private const val DEBUG_TRACES_SAMPLE_RATE = 1.0
private const val RELEASE_TRACES_SAMPLE_RATE = 0.1
