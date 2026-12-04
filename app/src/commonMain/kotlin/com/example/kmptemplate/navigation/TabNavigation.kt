package com.example.kmptemplate.navigation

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
// La marge de sécurité (barres natives comprises) arrive par le Scaffold ; le bas est transmis aux écrans.
// searchQuery : texte du champ de recherche natif (onglet Recherche).
@Composable
fun TabNavigation(
    tab: AppTab,
    onTopBarChange: (TopBar?) -> Unit,
    modifier: Modifier = Modifier,
    searchQuery: () -> String = { "" }
) {
    val state = rememberNavigationState(startTab = tab, tabs = listOf(tab))
    val navigator = remember(state) { Navigator(state) }
    val currentSearchQuery by rememberUpdatedState(searchQuery)
    val entryProvider = remember { appEntryProvider { currentSearchQuery() } }

    // Doc Compose « Side-effects » : rememberUpdatedState garde le dernier rappel sans relancer l'effet.
    val topBar = rememberTopBar(navigator)
    val currentOnTopBarChange by rememberUpdatedState(onTopBarChange)
    LaunchedEffect(topBar) { currentOnTopBarChange(topBar) }

    Scaffold(modifier = modifier) { padding ->
        ContentUnderBottomBar(padding) { contentModifier ->
            NavDisplay(
                entries = state.toEntries(entryProvider),
                modifier = contentModifier,
                onBack = navigator::goBack
            )
        }
    }
}
