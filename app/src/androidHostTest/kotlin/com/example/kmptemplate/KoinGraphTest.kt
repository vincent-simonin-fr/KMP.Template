package com.example.kmptemplate

import android.content.Context
import com.example.kmptemplate.di.appModules
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import kotlin.test.Test
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.module
import org.koin.test.verify.verify

// Chaque paramètre de constructeur déclaré avec viewModelOf / factoryOf / singleOf doit avoir une définition.
// Sans ce test, un oubli compile mais fait planter l'app au lancement (NoDefinitionFoundException).
class KoinGraphTest {

    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun everyDependencyIsDeclared() {
        module { includes(appModules(isDebug = false, appVersion = "1.0")) }.verify(
            extraTypes = listOf(
                Context::class, // fourni par Koin Android au lancement
                // verify() lit le constructeur de HttpClient, pas notre lambda : moteur et config sont créés par Ktor.
                HttpClientEngine::class,
                HttpClientConfig::class,
                Boolean::class // isDebug, passé aux modules en paramètre (SettingsViewModel)
            )
        )
    }
}
