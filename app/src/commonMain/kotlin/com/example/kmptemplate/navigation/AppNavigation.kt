package com.example.kmptemplate.navigation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import com.example.kmptemplate.features.home.HomeRoute
import com.example.kmptemplate.features.library.LibraryRoute
import com.example.kmptemplate.features.live.LiveRoute
import com.example.kmptemplate.features.search.SearchRoute
import com.example.kmptemplate.features.settings.SettingsRoute
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import org.jetbrains.compose.resources.painterResource

// Toutes les routes de l'app. Sur iOS, pas de réflexion : chaque route doit être déclarée ici pour que les piles soient sauvegardées.
internal val navConfig = SavedStateConfiguration {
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

// Android : piles de navigation (une par onglet), barres du haut et du bas. Table route → écran : appEntryProvider.
@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val state = rememberNavigationState(startTab = AppTab.HOME, tabs = AppTab.entries)
    val navigator = remember(state) { Navigator(state) }

    val entryProvider = remember { appEntryProvider() }

    Scaffold(
        modifier = modifier,
        topBar = { AppTopBar(rememberTopBar(navigator)) },
        bottomBar = { AppBottomBar(state.currentTab, onTabSelect = navigator::selectTab) }
    ) { padding ->
        NavDisplay(
            entries = state.toEntries(entryProvider),
            modifier = Modifier.padding(padding).consumeWindowInsets(padding),
            onBack = navigator::goBack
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
