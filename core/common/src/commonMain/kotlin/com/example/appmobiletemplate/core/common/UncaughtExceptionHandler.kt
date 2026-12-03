package com.example.appmobiletemplate.core.common

import kotlinx.coroutines.CoroutineExceptionHandler

// Filet des ViewModels Orbit (exceptionHandler) : une exception non prévue dans un intent est journalisée
// au lieu de faire planter l'app ; l'écran garde son état. Équivalent d'AppDomain.UnhandledException, par container.
// shortcut: println seulement, à envoyer à Sentry à l'étape 11
val uncaughtExceptionHandler = CoroutineExceptionHandler { _, e ->
    println("Exception non gérée : ${e.stackTraceToString()}")
}
