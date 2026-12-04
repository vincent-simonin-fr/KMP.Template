package com.example.kmptemplate.navigation

import androidx.navigation3.runtime.NavKey
import com.example.kmptemplate.features.home.HomeRoute
import com.example.kmptemplate.features.library.LibraryRoute
import com.example.kmptemplate.features.live.LiveRoute
import com.example.kmptemplate.features.music.MusicRoute
import com.example.kmptemplate.features.search.SearchRoute
import kmptemplate.app.generated.resources.Res as AppRes
import kmptemplate.app.generated.resources.tab_home
import kmptemplate.app.generated.resources.tab_library
import kmptemplate.app.generated.resources.tab_live
import kmptemplate.app.generated.resources.tab_music
import kmptemplate.app.generated.resources.tab_search
import kmptemplate.core.ui.generated.resources.Res
import kmptemplate.core.ui.generated.resources.ic_home
import kmptemplate.core.ui.generated.resources.ic_home_filled
import kmptemplate.core.ui.generated.resources.ic_library
import kmptemplate.core.ui.generated.resources.ic_library_filled
import kmptemplate.core.ui.generated.resources.ic_live
import kmptemplate.core.ui.generated.resources.ic_live_filled
import kmptemplate.core.ui.generated.resources.ic_music
import kmptemplate.core.ui.generated.resources.ic_music_filled
import kmptemplate.core.ui.generated.resources.ic_search
import kmptemplate.core.ui.generated.resources.ic_search_filled
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

// Onglets de la barre du bas, dans l'ordre d'affichage. Chaque onglet a sa propre pile, qui démarre sur root.
// selectedIcon : version pleine affichée quand l'onglet est sélectionné (sans version pleine pour la loupe, la note et les ondes : trait plus épais).
enum class AppTab(
    val label: StringResource,
    val icon: DrawableResource,
    val selectedIcon: DrawableResource,
    val root: NavKey
) {
    HOME(
        AppRes.string.tab_home,
        Res.drawable.ic_home,
        Res.drawable.ic_home_filled,
        HomeRoute
    ),
    MUSIC(
        AppRes.string.tab_music,
        Res.drawable.ic_music,
        Res.drawable.ic_music_filled,
        MusicRoute
    ),
    LIVE(
        AppRes.string.tab_live,
        Res.drawable.ic_live,
        Res.drawable.ic_live_filled,
        LiveRoute
    ),
    SEARCH(
        AppRes.string.tab_search,
        Res.drawable.ic_search,
        Res.drawable.ic_search_filled,
        SearchRoute
    ),
    LIBRARY(
        AppRes.string.tab_library,
        Res.drawable.ic_library,
        Res.drawable.ic_library_filled,
        LibraryRoute
    )
}
