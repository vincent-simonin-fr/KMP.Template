package com.example.kmptemplate.di

import com.example.kmptemplate.core.domain.FavoriteRepository
import com.example.kmptemplate.core.domain.SettingsRepository
import io.ktor.client.HttpClient
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertNotNull
import org.koin.core.context.stopKoin
import org.koin.mp.KoinPlatform

// Les modules iOS (actual : base, DataStore, moteur Ktor) se résolvent avec le point d'entrée appelé par Swift.
class KoinInitTest {
    @AfterTest
    fun tearDown() = stopKoin()

    @Test
    fun initKoinIosResolvesRepositories() {
        initKoinIos(isDebug = true, appVersion = "1.0")
        val koin = KoinPlatform.getKoin()
        assertNotNull(koin.getOrNull<SettingsRepository>())
        assertNotNull(koin.getOrNull<FavoriteRepository>())
        // Le client HTTP (networkModule(isDebug, appVersion)) se crée avec la configuration du lancement.
        assertNotNull(koin.getOrNull<HttpClient>())
    }
}
