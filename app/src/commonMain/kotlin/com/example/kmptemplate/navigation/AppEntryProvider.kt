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
import com.example.kmptemplate.features.search.SearchRoute
import com.example.kmptemplate.features.search.ui.SearchScreen
import com.example.kmptemplate.features.settings.SettingsRoute
import com.example.kmptemplate.features.settings.ui.SettingsScreen

// Table route → écran, partagée par la barre Android (AppNavigation) et les onglets iOS (TabNavigation).
// Les écrans exposent des callbacks ; app décide où va la navigation. Seul app connaît toutes les features.
internal fun appEntryProvider(navigator: Navigator): (NavKey) -> NavEntry<NavKey> = entryProvider {
    entry<HomeRoute> { HomeScreen(onOpenSettings = { navigator.navigate(SettingsRoute) }) }
    entry<SettingsRoute> { SettingsScreen(onBack = navigator::goBack) }
    entry<LiveRoute> { LiveScreen() }
    entry<SearchRoute> { SearchScreen() }
    entry<LibraryRoute> { LibraryScreen() }
}
