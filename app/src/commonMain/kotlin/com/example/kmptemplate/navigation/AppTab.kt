package com.example.kmptemplate.navigation

import androidx.navigation3.runtime.NavKey
import com.example.kmptemplate.features.home.HomeRoute
import com.example.kmptemplate.features.library.LibraryRoute
import com.example.kmptemplate.features.live.LiveRoute
import com.example.kmptemplate.features.search.SearchRoute
import kmptemplate.core.ui.generated.resources.Res
import kmptemplate.core.ui.generated.resources.ic_home
import kmptemplate.core.ui.generated.resources.ic_home_filled
import kmptemplate.core.ui.generated.resources.ic_library
import kmptemplate.core.ui.generated.resources.ic_library_filled
import kmptemplate.core.ui.generated.resources.ic_live
import kmptemplate.core.ui.generated.resources.ic_live_filled
import kmptemplate.core.ui.generated.resources.ic_search
import kmptemplate.core.ui.generated.resources.ic_search_filled
import org.jetbrains.compose.resources.DrawableResource

// Onglets de la barre du bas, dans l'ordre d'affichage. Chaque onglet a sa propre pile, qui démarre sur root.
// selectedIcon : version pleine affichée quand l'onglet est sélectionné (pour la loupe, sans version pleine : trait plus épais).
enum class AppTab(
    val label: String,
    val icon: DrawableResource,
    val selectedIcon: DrawableResource,
    val root: NavKey
) {
    HOME("Accueil", Res.drawable.ic_home, Res.drawable.ic_home_filled, HomeRoute),
    LIVE("Direct", Res.drawable.ic_live, Res.drawable.ic_live_filled, LiveRoute),
    SEARCH("Recherche", Res.drawable.ic_search, Res.drawable.ic_search_filled, SearchRoute),
    LIBRARY("Bibliothèque", Res.drawable.ic_library, Res.drawable.ic_library_filled, LibraryRoute)
}
