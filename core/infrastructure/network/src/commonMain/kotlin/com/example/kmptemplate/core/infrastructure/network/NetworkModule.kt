package com.example.kmptemplate.core.infrastructure.network

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.UserAgent
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.logging.SIMPLE
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.dsl.module

// HttpClient unique, partagé par toutes les features. Aucun endpoint métier ici : chaque feature a son API.
// Logs HTTP seulement en debug : en release, ils exposeraient URL et en-têtes dans la console du téléphone.
// isDebug : build de debug, fourni au lancement par chaque plateforme (initKoin).
fun networkModule(isDebug: Boolean) = module {
    single { HttpClient { installDefaults(logging = isDebug) } }
}

// Configuration commune, réutilisée telle quelle par les tests (avec un MockEngine) : on teste la vraie config.
fun HttpClientConfig<*>.installDefaults(logging: Boolean) {
    // Une réponse 4xx / 5xx lève une exception au lieu d'être lue comme des données.
    expectSuccess = true
    install(ContentNegotiation) {
        // ignoreUnknownKeys : les DTO ne déclarent que les champs utilisés
        json(Json { ignoreUnknownKeys = true })
    }
    // Même délai sur les deux plateformes (sinon ~10 s sur Android, 60 s sur iOS).
    install(HttpTimeout) {
        requestTimeoutMillis = REQUEST_TIMEOUT_MILLIS
    }
    install(UserAgent) {
        agent = "KMPTemplate/1.0"
    }
    if (logging) {
        install(Logging) {
            logger = Logger.SIMPLE
            level = LogLevel.INFO
        }
    }
}

private const val REQUEST_TIMEOUT_MILLIS = 15_000L
