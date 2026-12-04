package com.example.kmptemplate.navigation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.navigation3.ui.NavDisplay

// Pile d'un seul onglet, sans barre : chaque onglet de la barre native iOS affiche la sienne.
// La barre du haut est transmise à Swift (onTopBarChange), qui la dessine en natif.
// La marge de sécurité (barres natives comprises) arrive par le Scaffold ; marge unique en 13d.
@Composable
fun TabNavigation(tab: AppTab, onTopBarChange: (TopBar?) -> Unit, modifier: Modifier = Modifier) {
    val state = rememberNavigationState(startTab = tab, tabs = listOf(tab))
    val navigator = remember(state) { Navigator(state) }
    val entryProvider = remember { appEntryProvider() }

    // Doc Compose « Side-effects » : rememberUpdatedState garde le dernier rappel sans relancer l'effet.
    val topBar = rememberTopBar(navigator)
    val currentOnTopBarChange by rememberUpdatedState(onTopBarChange)
    LaunchedEffect(topBar) { currentOnTopBarChange(topBar) }

    Scaffold(modifier = modifier) { padding ->
        NavDisplay(
            entries = state.toEntries(entryProvider),
            modifier = Modifier.padding(padding).consumeWindowInsets(padding),
            onBack = navigator::goBack
        )
    }
}
