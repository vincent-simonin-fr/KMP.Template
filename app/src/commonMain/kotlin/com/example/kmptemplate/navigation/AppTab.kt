package com.example.kmptemplate.navigation

import androidx.navigation3.runtime.NavKey
import com.example.kmptemplate.features.home.HomeRoute
import com.example.kmptemplate.features.library.LibraryRoute
import com.example.kmptemplate.features.live.LiveRoute
import com.example.kmptemplate.features.search.SearchRoute
import kmptemplate.core.ui.generated.resources.Res
import kmptemplate.core.ui.generated.resources.ic_home
import kmptemplate.core.ui.generated.resources.ic_library
import kmptemplate.core.ui.generated.resources.ic_live
import kmptemplate.core.ui.generated.resources.ic_search
import org.jetbrains.compose.resources.DrawableResource

// Onglets de la barre du bas, dans l'ordre d'affichage. Chaque onglet a sa propre pile, qui démarre sur root.
enum class AppTab(val label: String, val icon: DrawableResource, val root: NavKey) {
    HOME("Accueil", Res.drawable.ic_home, HomeRoute),
    LIVE("Direct", Res.drawable.ic_live, LiveRoute),
    SEARCH("Recherche", Res.drawable.ic_search, SearchRoute),
    LIBRARY("Bibliothèque", Res.drawable.ic_library, LibraryRoute)
}
