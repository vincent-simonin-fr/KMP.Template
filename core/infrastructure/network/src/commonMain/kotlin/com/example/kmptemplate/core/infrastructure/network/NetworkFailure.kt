package com.example.kmptemplate.core.infrastructure.network

import io.ktor.client.plugins.ResponseException
import io.ktor.serialization.ContentConvertException
import kotlinx.io.IOException

// Échec attendu d'un appel réseau, une seule règle pour toutes les features : réseau absent, délai dépassé ou
// réponse vide (IOException), HTTP 4xx / 5xx (ResponseException, via expectSuccess), JSON illisible
// (ContentConvertException). L'écran propose « Réessayer » ; toute autre erreur est un bug, à relancer (Sentry).
fun Throwable.isExpectedNetworkFailure(): Boolean =
    this is IOException || this is ResponseException || this is ContentConvertException
