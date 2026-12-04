package com.example.kmptemplate.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavKey
import com.example.kmptemplate.features.home.HomeRoute
import com.example.kmptemplate.features.settings.SettingsRoute

// Barre du haut d'un écran, décrite une seule fois : Android la dessine en Material, iOS en barre native.
// Publique : Swift la lit. Un bouton n'apparaît que si son action est présente.
data class TopBar(val title: String?, val onBack: (() -> Unit)?, val onOpenSettings: (() -> Unit)?)

// Barre de l'écran du haut de la pile courante, recalculée seulement quand cet écran change.
@Composable
internal fun rememberTopBar(navigator: Navigator): TopBar? {
    val top = navigator.state.backStacks.getValue(navigator.state.currentTab).last()
    return remember(top, navigator) { topBarFor(top, navigator) }
}

// Barre de l'écran key, à côté de la table route → écran ; null : pas de barre.
internal fun topBarFor(key: NavKey, navigator: Navigator): TopBar? = when (key) {
    HomeRoute -> TopBar(
        title = null,
        onBack = null,
        onOpenSettings = { navigator.navigate(SettingsRoute) }
    )

    SettingsRoute -> TopBar(title = "Réglages", onBack = navigator::goBack, onOpenSettings = null)

    else -> null
}
