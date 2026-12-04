package com.example.kmptemplate

import android.os.Build
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.kmptemplate.core.domain.ThemeMode

// Doc Android « Edge-to-edge › System bar icons » : enableEdgeToEdge suit le thème du téléphone ;
// pour suivre celui de l'app, on règle isAppearanceLight*Bars. SideEffect : publie l'état Compose
// vers un objet hors de Compose après chaque recomposition réussie.
@Composable
@Suppress("UnusedParameter") // themeMode : utile à iOS seulement
internal actual fun PlatformAppearance(themeMode: ThemeMode, darkTheme: Boolean) {
    val window = LocalActivity.current?.window
    val view = LocalView.current
    if (window == null || view.isInEditMode) return // aperçu : pas de fenêtre
    SideEffect {
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !darkTheme
            // Avant l'API 29, enableEdgeToEdge peint le fond de la barre de navigation d'après le
            // téléphone : ses icônes le suivent aussi, sinon elles deviennent illisibles.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }
}
