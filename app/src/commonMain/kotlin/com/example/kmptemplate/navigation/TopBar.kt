package com.example.kmptemplate.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavKey
import com.example.kmptemplate.features.home.HomeRoute
import com.example.kmptemplate.features.settings.SettingsRoute
import kmptemplate.app.generated.resources.Res
import kmptemplate.app.generated.resources.back
import kmptemplate.app.generated.resources.settings
import org.jetbrains.compose.resources.stringResource

// Barre du haut d'un écran, décrite une seule fois : Android la dessine en Material, iOS en barre native.
// Publique : Swift la lit. Un bouton n'apparaît que s'il est présent ; son libellé sert à l'accessibilité.
data class TopBar(val title: String?, val back: BarButton?, val settings: BarButton?)

// Bouton de la barre du haut : libellé (déjà traduit) et action, jamais l'un sans l'autre.
data class BarButton(val label: String, val onClick: () -> Unit)

// Barre de l'écran du haut de la pile courante, recalculée seulement quand cet écran (ou un libellé) change.
@Composable
internal fun rememberTopBar(navigator: Navigator): TopBar? {
    val top = navigator.state.backStacks.getValue(navigator.state.currentTab).last()
    val back = stringResource(Res.string.back)
    val settings = stringResource(Res.string.settings)
    return remember(top, navigator, back, settings) { topBarFor(top, navigator, back, settings) }
}

// Barre de l'écran key, à côté de la table route → écran ; null : pas de barre.
// Libellés reçus déjà lus (stringResource) : la fonction reste testable sans Compose.
internal fun topBarFor(key: NavKey, navigator: Navigator, back: String, settings: String): TopBar? =
    when (key) {
        HomeRoute -> TopBar(
            title = null,
            back = null,
            settings = BarButton(settings) { navigator.navigate(SettingsRoute) }
        )

        SettingsRoute -> TopBar(
            title = settings,
            back = BarButton(back, navigator::goBack),
            settings = null
        )

        // Écran empilé sans barre propre : retour seul, sinon aucun retour visible. Racine d'onglet : pas de barre.
        else -> if (navigator.state.backStacks.getValue(navigator.state.currentTab).size > 1) {
            TopBar(title = null, back = BarButton(back, navigator::goBack), settings = null)
        } else {
            null
        }
    }
