package com.example.kmptemplate

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.kmptemplate.core.domain.SettingsRepository
import com.example.kmptemplate.core.domain.ThemeMode
import com.example.kmptemplate.core.infrastructure.database.di.databaseModule
import com.example.kmptemplate.core.infrastructure.datastore.dataStoreModule
import com.example.kmptemplate.core.infrastructure.network.networkModule
import com.example.kmptemplate.core.infrastructure.repository.repositoryModule
import com.example.kmptemplate.features.home.di.homeModule
import com.example.kmptemplate.features.library.di.libraryModule
import com.example.kmptemplate.features.live.di.liveModule
import com.example.kmptemplate.features.settings.di.settingsModule
import com.example.kmptemplate.navigation.AppNavigation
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
