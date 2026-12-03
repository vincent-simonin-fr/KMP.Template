package com.example.appmobiletemplate.navigation

import androidx.navigation3.runtime.NavKey
import appmobiletemplate.core.ui.designsystem.generated.resources.Res
import appmobiletemplate.core.ui.designsystem.generated.resources.ic_home
import appmobiletemplate.core.ui.designsystem.generated.resources.ic_library
import appmobiletemplate.core.ui.designsystem.generated.resources.ic_live
import appmobiletemplate.core.ui.designsystem.generated.resources.ic_search
import com.example.appmobiletemplate.features.home.HomeRoute
import com.example.appmobiletemplate.features.library.LibraryRoute
import com.example.appmobiletemplate.features.live.LiveRoute
import com.example.appmobiletemplate.features.search.SearchRoute
import org.jetbrains.compose.resources.DrawableResource

// Onglets de la barre du bas, dans l'ordre d'affichage. Chaque onglet a sa propre pile, qui démarre sur root.
enum class AppTab(val label: String, val icon: DrawableResource, val root: NavKey) {
    HOME("Accueil", Res.drawable.ic_home, HomeRoute),
    LIVE("Direct", Res.drawable.ic_live, LiveRoute),
    SEARCH("Recherche", Res.drawable.ic_search, SearchRoute),
    LIBRARY("Bibliothèque", Res.drawable.ic_library, LibraryRoute),
}
