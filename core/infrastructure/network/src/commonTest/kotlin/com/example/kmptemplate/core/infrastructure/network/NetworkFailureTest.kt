package com.example.kmptemplate.core.infrastructure.network

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.get
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking
import kotlinx.io.IOException

// Ce que la vraie configuration (installDefaults) lève pour un serveur en erreur ou une réponse illisible
// est attendu : l'écran propose « Réessayer » sans signaler un bug. Le reste est un bug.
class NetworkFailureTest {

    private fun failureOf(status: HttpStatusCode, body: String): Throwable = runBlocking {
        val client = HttpClient(
            MockEngine {
                respond(body, status, headersOf(HttpHeaders.ContentType, "application/json"))
            }
        ) { installDefaults(appVersion = "1.0", logging = false) }
        runCatching { client.get("https://example.com").body<List<String>>() }.exceptionOrNull()
            ?: error("aucune erreur")
    }

    @Test
    fun serverErrorIsExpected() {
        assertTrue(failureOf(HttpStatusCode.InternalServerError, "[]").isExpectedNetworkFailure())
    }

    @Test
    fun unreadableJsonIsExpected() {
        val failure = failureOf(HttpStatusCode.OK, "<html>portail Wi-Fi</html>")
        assertTrue(failure.isExpectedNetworkFailure())
    }

    @Test
    fun noNetworkIsExpected() {
        assertTrue(IOException("hors ligne").isExpectedNetworkFailure())
    }

    @Test
    fun bugIsNotExpected() {
        assertFalse(IllegalStateException("bug").isExpectedNetworkFailure())
    }
}
