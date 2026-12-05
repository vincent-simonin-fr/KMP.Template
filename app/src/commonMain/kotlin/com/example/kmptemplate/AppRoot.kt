package com.example.kmptemplate

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.kmptemplate.core.domain.SettingsRepository
import com.example.kmptemplate.core.domain.ThemeMode
import com.example.kmptemplate.core.ui.theme.AppTheme
import org.koin.compose.koinInject

// Racine commune à chaque arbre Compose (l'app Android, chaque onglet iOS) : réglage de thème,
// apparence de la plateforme et AppTheme. Koin est déjà démarré par la plateforme (initKoin).
@Composable
fun AppRoot(content: @Composable () -> Unit) {
    // shortcut: contenu au thème du téléphone le temps de lire le fichier (quelques ms), d'où un éventuel flash clair -> sombre ; caché au lancement à froid par le splash animé, à revoir s'il se voit ailleurs.
    val themeMode by koinInject<SettingsRepository>().themeMode.collectAsState(initial = null)
    val dark = when (themeMode) {
        null, ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    // Pas avant la lecture : sur iOS, chaque onglet a sa racine et l'apparence vaut pour toute la fenêtre ;
    // appliquer « Système » en attendant ferait clignoter toute l'app à l'ouverture d'un onglet.
    themeMode?.let { PlatformAppearance(themeMode = it, darkTheme = dark) }
    AppTheme(darkTheme = dark, content = content)
}
