package com.example.kmptemplate.core.common

import com.example.kmptemplate.core.infrastructure.monitoring.captureError
import kotlinx.coroutines.CoroutineExceptionHandler

// Filet des ViewModels Orbit (exceptionHandler) : une exception non prévue dans un intent est envoyée à Sentry
// au lieu de faire planter l'app ; l'écran garde son état. Équivalent d'AppDomain.UnhandledException, par container.
val uncaughtExceptionHandler = CoroutineExceptionHandler { _, e ->
    // Console aussi : sans DSN (copie du template, CI), Sentry est éteint et l'erreur disparaîtrait sans trace.
    e.printStackTrace()
    captureError(e)
}
