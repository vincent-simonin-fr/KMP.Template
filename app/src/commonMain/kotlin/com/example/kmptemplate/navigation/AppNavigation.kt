package com.example.kmptemplate.navigation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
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
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import org.jetbrains.compose.resources.painterResource

// Toutes les routes de l'app. Sur iOS, pas de réflexion : chaque route doit être déclarée ici pour que les piles soient sauvegardées.
private val navConfig = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(HomeRoute::class, HomeRoute.serializer())
            subclass(LiveRoute::class, LiveRoute.serializer())
            subclass(SearchRoute::class, SearchRoute.serializer())
            subclass(LibraryRoute::class, LibraryRoute.serializer())
            subclass(SettingsRoute::class, SettingsRoute.serializer())
        }
    }
}

// Piles de navigation (une par onglet), barre du bas et correspondance route → écran. Seul app connaît toutes les features.
@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    var currentTab by rememberSaveable { mutableStateOf(AppTab.HOME) }
    val backStacks = AppTab.entries.associateWith { rememberNavBackStack(navConfig, it.root) }

    val homeStack = backStacks.getValue(AppTab.HOME)
    val entryProvider = entryProvider<NavKey> {
        // Les écrans exposent des callbacks ; app décide où va la navigation (ici : Réglages empilé sur Accueil).
        entry<HomeRoute> { HomeScreen(onOpenSettings = { homeStack.add(SettingsRoute) }) }
        entry<SettingsRoute> { SettingsScreen(onBack = { homeStack.removeLastOrNull() }) }
        entry<LiveRoute> { LiveScreen() }
        entry<SearchRoute> { SearchScreen() }
        entry<LibraryRoute> { LibraryScreen() }
    }

    // Décorateurs propres à chaque pile : changer d'onglet ne détruit ni l'état ni les ViewModels de l'onglet quitté.
    val entriesByTab = backStacks.mapValues { (_, backStack) ->
        rememberDecoratedNavEntries(
            backStack = backStack,
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(), // rememberSaveable par entrée
                // Un ViewModel par entrée, détruit quand elle quitte sa pile
                rememberViewModelStoreNavEntryDecorator()
            ),
            entryProvider = entryProvider
        )
    }

    // « Sortie par l'accueil » : la pile Accueil reste sous l'onglet courant, le retour y ramène avant de quitter l'app.
    val homeEntries = entriesByTab.getValue(AppTab.HOME)
    val entries = if (currentTab == AppTab.HOME) {
        homeEntries
    } else {
        homeEntries + entriesByTab.getValue(currentTab)
    }

    Scaffold(
        modifier = modifier,
        bottomBar = { AppBottomBar(currentTab, onTabSelect = { currentTab = it }) }
    ) { padding ->
        NavDisplay(
            entries = entries,
            modifier = Modifier.padding(padding).consumeWindowInsets(padding),
            onBack = {
                val backStack = backStacks.getValue(currentTab)
                if (backStack.size > 1) backStack.removeLastOrNull() else currentTab = AppTab.HOME
            }
        )
    }
}

// Barre du bas : un bouton par onglet.
@Composable
private fun AppBottomBar(currentTab: AppTab, onTabSelect: (AppTab) -> Unit) {
    NavigationBar {
        AppTab.entries.forEach { tab ->
            val selected = tab == currentTab
            NavigationBarItem(
                selected = selected,
                onClick = { onTabSelect(tab) },
                icon = {
                    Icon(
                        painterResource(if (selected) tab.selectedIcon else tab.icon),
                        contentDescription = null
                    )
                },
                label = { Text(tab.label) }
            )
        }
    }
}
