package com.example.appmobiletemplate

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.appmobiletemplate.core.domain.SettingsRepository
import com.example.appmobiletemplate.core.domain.ThemeMode
import com.example.appmobiletemplate.core.infrastructure.database.di.databaseModule
import com.example.appmobiletemplate.core.infrastructure.datastore.dataStoreModule
import com.example.appmobiletemplate.core.infrastructure.network.networkModule
import com.example.appmobiletemplate.core.infrastructure.repository.repositoryModule
import com.example.appmobiletemplate.features.home.di.homeModule
import com.example.appmobiletemplate.features.library.di.libraryModule
import com.example.appmobiletemplate.features.live.di.liveModule
import com.example.appmobiletemplate.features.settings.di.settingsModule
import com.example.appmobiletemplate.navigation.AppNavigation
import org.koin.compose.KoinApplication
import org.koin.compose.koinInject
import org.koin.dsl.koinConfiguration

// Tous les modules Koin de l'app (core puis features). Vérifiés par KoinGraphTest.
internal val appModules = listOf(
    networkModule,
    databaseModule,
    dataStoreModule,
    repositoryModule,
    homeModule,
    liveModule,
    libraryModule,
    settingsModule
)

// Racine de l'application : conteneur Koin (modules core et features), thème et navigation.
@Composable
fun App() {
    KoinApplication(
        configuration = koinConfiguration { modules(appModules) }
    ) {
        // shortcut: SYSTEM le temps de lire le fichier (quelques ms), d'où un éventuel flash clair -> sombre au lancement ; à revoir avec un splash screen.
        val themeMode by koinInject<SettingsRepository>().themeMode.collectAsState(
            initial = ThemeMode.SYSTEM
        )
        val dark = when (themeMode) {
            ThemeMode.SYSTEM -> isSystemInDarkTheme()
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
        }
        MaterialTheme(colorScheme = if (dark) darkColorScheme() else lightColorScheme()) {
            AppNavigation()
        }
    }
}
