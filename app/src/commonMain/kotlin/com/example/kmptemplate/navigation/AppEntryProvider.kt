package com.example.kmptemplate.navigation

import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import com.example.kmptemplate.features.home.HomeRoute
import com.example.kmptemplate.features.home.ui.HomeScreen
import com.example.kmptemplate.features.library.LibraryRoute
import com.example.kmptemplate.features.library.ui.LibraryScreen
import com.example.kmptemplate.features.live.LiveRoute
import com.example.kmptemplate.features.live.ui.LiveScreen
import com.example.kmptemplate.features.music.MusicRoute
import com.example.kmptemplate.features.music.ui.MusicScreen
import com.example.kmptemplate.features.search.SearchRoute
import com.example.kmptemplate.features.search.ui.SearchScreen
import com.example.kmptemplate.features.settings.SettingsRoute
import com.example.kmptemplate.features.settings.ui.SettingsScreen

// Table route → écran, partagée par la barre Android (AppNavigation) et les onglets iOS (TabNavigation).
// Les écrans ne naviguent pas : app décide où va la navigation (barre du haut : topBarFor).
// Seul app connaît toutes les features. searchQuery : texte du champ de recherche, tenu par la barre du bas.
internal fun appEntryProvider(searchQuery: () -> String): (NavKey) -> NavEntry<NavKey> =
    entryProvider {
        entry<HomeRoute> { HomeScreen() }
        entry<SettingsRoute> { SettingsScreen() }
        entry<MusicRoute> { MusicScreen() }
        entry<LiveRoute> { LiveScreen() }
        entry<SearchRoute> { SearchScreen(query = searchQuery()) }
        entry<LibraryRoute> { LibraryScreen() }
    }
