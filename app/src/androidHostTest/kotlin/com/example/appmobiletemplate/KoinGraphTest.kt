package com.example.appmobiletemplate

import android.content.Context
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.module
import org.koin.test.verify.verify
import kotlin.test.Test

// Chaque paramètre de constructeur déclaré avec viewModelOf / factoryOf / singleOf doit avoir une définition.
// Sans ce test, un oubli compile mais fait planter l'app au lancement (NoDefinitionFoundException).
class KoinGraphTest {

    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun everyDependencyIsDeclared() {
        module { includes(appModules) }.verify(
            extraTypes = listOf(
                Context::class, // fourni par Koin Android au lancement
                // verify() lit le constructeur de HttpClient, pas notre lambda : moteur et config sont créés par Ktor.
                HttpClientEngine::class,
                HttpClientConfig::class,
            ),
        )
    }
}
