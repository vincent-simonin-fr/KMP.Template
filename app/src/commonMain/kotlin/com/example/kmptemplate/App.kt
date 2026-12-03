package com.example.kmptemplate

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.kmptemplate.core.domain.SettingsRepository
import com.example.kmptemplate.core.domain.ThemeMode
import com.example.kmptemplate.core.ui.theme.AppTheme
import com.example.kmptemplate.navigation.AppNavigation
import org.koin.compose.koinInject

// Racine de l'application : thème et navigation. Koin est déjà démarré par la plateforme (initKoin).
@Composable
fun App() {
    // shortcut: SYSTEM le temps de lire le fichier (quelques ms), d'où un éventuel flash clair -> sombre au lancement ; à revoir avec un splash screen.
    val themeMode by koinInject<SettingsRepository>().themeMode.collectAsState(
        initial = ThemeMode.SYSTEM
    )
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    SystemBarsStyle(darkTheme = dark)
    AppTheme(darkTheme = dark) {
        AppNavigation()
    }
}
