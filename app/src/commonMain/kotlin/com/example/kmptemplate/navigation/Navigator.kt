package com.example.kmptemplate.navigation

import androidx.navigation3.runtime.NavKey

// Événements de navigation (recette « multiplestacks ») : modifie NavigationState, que NavDisplay affiche.
class Navigator(val state: NavigationState) {

    fun selectTab(tab: AppTab) {
        state.currentTab = tab
    }

    // Empile la route sur la pile de l'onglet courant.
    fun navigate(route: NavKey) {
        state.backStacks.getValue(state.currentTab).add(route)
    }

    // À la racine d'un autre onglet : retour à l'onglet de départ. Sinon : dépile, sans jamais vider la pile.
    fun goBack() {
        val backStack = state.backStacks.getValue(state.currentTab)
        if (backStack.size > 1) {
            backStack.removeLastOrNull()
        } else if (state.currentTab != state.startTab) {
            state.currentTab = state.startTab
        }
    }
}
