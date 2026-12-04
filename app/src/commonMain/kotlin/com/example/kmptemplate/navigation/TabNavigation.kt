package com.example.kmptemplate.navigation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation3.ui.NavDisplay

// Pile d'un seul onglet, sans barre : chaque onglet de la barre native iOS affiche la sienne.
// La marge de sécurité (barre native comprise) arrive par le Scaffold ; marge unique en 13d.
@Composable
fun TabNavigation(tab: AppTab, modifier: Modifier = Modifier) {
    val state = rememberNavigationState(startTab = tab, tabs = listOf(tab))
    val navigator = remember(state) { Navigator(state) }
    val entryProvider = remember(navigator) { appEntryProvider(navigator) }

    Scaffold(modifier = modifier) { padding ->
        NavDisplay(
            entries = state.toEntries(entryProvider),
            modifier = Modifier.padding(padding).consumeWindowInsets(padding),
            onBack = navigator::goBack
        )
    }
}
