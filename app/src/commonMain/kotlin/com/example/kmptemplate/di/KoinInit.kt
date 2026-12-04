package com.example.kmptemplate.di

import com.example.kmptemplate.core.infrastructure.database.di.databaseModule
import com.example.kmptemplate.core.infrastructure.datastore.dataStoreModule
import com.example.kmptemplate.core.infrastructure.network.networkModule
import com.example.kmptemplate.core.infrastructure.repository.repositoryModule
import com.example.kmptemplate.features.home.di.homeModule
import com.example.kmptemplate.features.library.di.libraryModule
import com.example.kmptemplate.features.live.di.liveModule
import com.example.kmptemplate.features.settings.di.settingsModule
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

// Tous les modules Koin de l'app (core puis features). Vérifiés par KoinGraphTest.
internal fun appModules(isDebug: Boolean) = listOf(
    networkModule(isDebug),
    databaseModule,
    dataStoreModule,
    repositoryModule,
    homeModule,
    liveModule,
    libraryModule,
    settingsModule
)

// Modèle Koin KMP (doc « Starting Koin ») : démarré une seule fois au lancement par chaque plateforme,
// avant tout écran ; config ajoute ce qui est propre à la plateforme (androidContext, logger).
// isDebug : build de debug, passé aux modules qui en dépendent (logs HTTP).
fun initKoin(isDebug: Boolean, config: KoinAppDeclaration? = null) {
    startKoin {
        config?.invoke(this)
        modules(appModules(isDebug))
    }
}
