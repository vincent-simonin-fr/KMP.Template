package com.example.kmptemplate.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator

// Recette officielle Navigation 3 « multiplestacks » (nav3-recipes), adaptée : onglets repérés par AppTab
// (enum sauvegardé par rememberSaveable) et piles créées avec navConfig (pas de réflexion sur iOS).
@Composable
fun rememberNavigationState(startTab: AppTab, tabs: List<AppTab>): NavigationState {
    val currentTab = rememberSaveable { mutableStateOf(startTab) }
    val backStacks = tabs.associateWith { rememberNavBackStack(navConfig, it.root) }
    return remember(startTab, tabs) { NavigationState(startTab, currentTab, backStacks) }
}

// Onglet courant et une pile par onglet.
class NavigationState(
    val startTab: AppTab,
    currentTab: MutableState<AppTab>,
    val backStacks: Map<AppTab, NavBackStack<NavKey>>
) {
    var currentTab: AppTab by currentTab

    // Chaque onglet atteignable a sa pile : une erreur d'appel échoue ici, pas au premier retour.
    init {
        require(startTab in backStacks) { "Pas de pile pour l'onglet de départ $startTab" }
        val current = this.currentTab
        require(current in backStacks) { "Pas de pile pour l'onglet courant $current" }
    }

    // « Sortie par l'accueil » : la pile de départ reste sous l'onglet courant, le retour y ramène avant de quitter l'app.
    val tabsInUse: List<AppTab>
        get() = if (currentTab == startTab) listOf(startTab) else listOf(startTab, currentTab)
}

// Entrées à afficher. Décorateurs propres à chaque pile : changer d'onglet ne détruit ni l'état
// ni les ViewModels de l'onglet quitté.
@Composable
fun NavigationState.toEntries(entryProvider: (NavKey) -> NavEntry<NavKey>): List<NavEntry<NavKey>> {
    val entriesByTab = backStacks.mapValues { (_, backStack) ->
        rememberDecoratedNavEntries(
            backStack = backStack,
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(), // rememberSaveable par entrée
                // Ajout à la recette : un ViewModel par entrée, détruit quand elle quitte sa pile
                rememberViewModelStoreNavEntryDecorator()
            ),
            entryProvider = entryProvider
        )
    }
    return tabsInUse.flatMap { entriesByTab.getValue(it) }
}
