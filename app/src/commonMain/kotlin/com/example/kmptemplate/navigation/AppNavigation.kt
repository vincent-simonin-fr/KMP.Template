package com.example.kmptemplate.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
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
import org.jetbrains.compose.resources.stringResource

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
        ContentUnderBottomBar(padding) { contentModifier ->
            NavDisplay(
                entries = state.toEntries(entryProvider),
                modifier = contentModifier,
                onBack = navigator::goBack
            )
        }
    }
}

// Barre du bas : capsule flottante (onglets) et bouton rond de recherche, au-dessus du contenu qui défile
// dessous. Sans flou (spec) : fond semi-transparent.
@Composable
private fun AppBottomBar(currentTab: AppTab, onTabSelect: (AppTab) -> Unit) {
    val background = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = BAR_ALPHA)
    Row(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            // Un seul groupe de choix exclusifs, comme la NavigationBar Material : TalkBack donne la position.
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.weight(1f).height(BarHeight),
            shape = CircleShape,
            color = background,
            shadowElevation = BarElevation
        ) {
            Row {
                AppTab.entries.filter { it != AppTab.SEARCH }.forEach { tab ->
                    val selected = tab == currentTab
                    ShortNavigationBarItem(
                        selected = selected,
                        onClick = { onTabSelect(tab) },
                        icon = { TabIcon(tab, selected, contentDescription = null) },
                        label = { Text(stringResource(tab.label)) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        val searchSelected = currentTab == AppTab.SEARCH
        val selectedBackground = MaterialTheme.colorScheme.secondaryContainer
        Surface(
            selected = searchSelected,
            onClick = { onTabSelect(AppTab.SEARCH) },
            modifier = Modifier.size(BarHeight).semantics { role = Role.Tab },
            shape = CircleShape,
            color = if (searchSelected) selectedBackground else background,
            shadowElevation = BarElevation
        ) {
            Box(contentAlignment = Alignment.Center) {
                val label = stringResource(AppTab.SEARCH.label)
                TabIcon(AppTab.SEARCH, searchSelected, contentDescription = label)
            }
        }
    }
}

@Composable
private fun TabIcon(tab: AppTab, selected: Boolean, contentDescription: String?) {
    Icon(painterResource(if (selected) tab.selectedIcon else tab.icon), contentDescription)
}

// Hauteur de la barre courte Material 3 (ShortNavigationBar).
private val BarHeight = 64.dp
private val BarElevation = 3.dp

// Fond presque opaque : le contenu qui défile dessous reste un peu visible à travers.
private const val BAR_ALPHA = 0.92f
