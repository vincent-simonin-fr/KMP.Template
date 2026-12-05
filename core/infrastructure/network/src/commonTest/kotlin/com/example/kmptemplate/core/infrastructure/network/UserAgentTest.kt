package com.example.kmptemplate.core.infrastructure.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respondOk
import io.ktor.client.request.get
import io.ktor.http.HttpHeaders
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.runBlocking

// Le serveur doit pouvoir distinguer les versions de l'app (statistiques, blocage d'une version boguée).
class UserAgentTest {

    @Test
    fun userAgentCarriesAppVersion() = runBlocking {
        var userAgent: String? = null
        val client = HttpClient(
            MockEngine { request ->
                userAgent = request.headers[HttpHeaders.UserAgent]
                respondOk()
            }
        ) { installDefaults(appVersion = "2.3.0", logging = false) }

        client.get("https://example.com")

        assertEquals("KMPTemplate/2.3.0", userAgent)
    }
}
