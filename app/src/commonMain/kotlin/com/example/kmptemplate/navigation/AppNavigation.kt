package com.example.kmptemplate.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import com.example.kmptemplate.features.home.HomeRoute
import com.example.kmptemplate.features.library.LibraryRoute
import com.example.kmptemplate.features.live.LiveRoute
import com.example.kmptemplate.features.music.MusicRoute
import com.example.kmptemplate.features.search.SearchRoute
import com.example.kmptemplate.features.settings.SettingsRoute
import kmptemplate.app.generated.resources.Res as AppRes
import kmptemplate.app.generated.resources.search_hint
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

// Toutes les routes de l'app. Sur iOS, pas de réflexion : chaque route doit être déclarée ici pour que les piles soient sauvegardées.
internal val navConfig = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(HomeRoute::class, HomeRoute.serializer())
            subclass(MusicRoute::class, MusicRoute.serializer())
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

    // Champ de recherche : dessiné par la barre du bas, lu par l'écran Recherche.
    val searchField = rememberTextFieldState()
    val entryProvider = remember { appEntryProvider { searchField.text.toString() } }
    // Onglet d'où l'on est venu à la recherche : le bouton rond y ramène.
    var previousTab by rememberSaveable { mutableStateOf(AppTab.HOME) }

    Scaffold(
        modifier = modifier,
        topBar = { AppTopBar(rememberTopBar(navigator)) },
        bottomBar = {
            AppBottomBar(
                currentTab = state.currentTab,
                previousTab = previousTab,
                searchField = searchField,
                onTabSelect = { tab ->
                    if (state.currentTab != AppTab.SEARCH) previousTab = state.currentTab
                    navigator.selectTab(tab)
                }
            )
        }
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

// Barre du bas, au-dessus du contenu qui défile dessous et du clavier. Sans flou (spec) : fond semi-transparent.
// Deux formes, comme la barre native iOS : onglets, ou recherche quand l'onglet Recherche est ouvert.
@Composable
private fun AppBottomBar(
    currentTab: AppTab,
    previousTab: AppTab,
    searchField: TextFieldState,
    onTabSelect: (AppTab) -> Unit
) {
    AnimatedContent(
        targetState = currentTab == AppTab.SEARCH,
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) { searching ->
        Row(
            // Un seul groupe de choix exclusifs, comme la NavigationBar Material : TalkBack donne la position.
            Modifier.selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (searching) {
                SearchBar(previousTab, searchField, onTabSelect)
            } else {
                TabsBar(currentTab, onTabSelect)
            }
        }
    }
}

// Capsule flottante (onglets) et bouton rond de recherche.
@Composable
private fun RowScope.TabsBar(currentTab: AppTab, onTabSelect: (AppTab) -> Unit) {
    Surface(
        modifier = Modifier.weight(1f).height(BarHeight),
        shape = CircleShape,
        color = barBackground(),
        shadowElevation = BarElevation
    ) {
        TabsLayout(Modifier.padding(TabInset)) {
            AppTab.entries.filter { it != AppTab.SEARCH }.forEach { tab ->
                TabItem(tab, selected = tab == currentTab, onClick = { onTabSelect(tab) })
            }
        }
    }
    RoundTabButton(AppTab.SEARCH, onClick = { onTabSelect(AppTab.SEARCH) })
}

// Chaque onglet prend la largeur de son libellé, plus une part égale de la place restante. En parts
// égales, « Bibliothèque » serait coupé ; avec la place restante mise entre les onglets, le fond de
// l'onglet sélectionné serrerait son libellé. Doc Compose « Custom layouts », « Intrinsic measurements ».
@Composable
private fun TabsLayout(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Layout(content, modifier) { measurables, constraints ->
        val natural = measurables.map { it.maxIntrinsicWidth(constraints.maxHeight) }
        // Libellés trop larges (grande police, petit écran) : parts égales, libellés coupés (TabItem).
        val fits = natural.sum() <= constraints.maxWidth
        val extra = (constraints.maxWidth - natural.sum()) / measurables.size
        val placeables = measurables.mapIndexed { index, measurable ->
            val width =
                if (fits) natural[index] + extra else constraints.maxWidth / measurables.size
            measurable.measure(Constraints.fixed(width, constraints.maxHeight))
        }
        layout(constraints.maxWidth, constraints.maxHeight) {
            var x = 0
            placeables.forEach { placeable ->
                placeable.placeRelative(x, 0)
                x += placeable.width
            }
        }
    }
}

// Onglet de la capsule. Fait main plutôt que ShortNavigationBarItem : le fond de l'onglet sélectionné
// couvre l'icône et le libellé (comme la barre native iOS), pas l'icône seule.
@Composable
private fun TabItem(tab: AppTab, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        selected = selected,
        onClick = onClick,
        modifier = Modifier.fillMaxHeight().semantics { role = Role.Tab },
        shape = CircleShape,
        color = if (selected) colors.secondaryContainer else Color.Transparent,
        contentColor = if (selected) colors.onSecondaryContainer else colors.onSurfaceVariant
    ) {
        Column(
            Modifier.padding(horizontal = TabPadding),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TabIcon(
                tab,
                selected,
                contentDescription = null,
                modifier = Modifier.size(TabIconSize)
            )
            Text(
                stringResource(tab.label),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

// Recherche ouverte : bouton rond de l'onglet précédent (y ramène) et champ de saisie en pilule.
@Composable
private fun RowScope.SearchBar(
    previousTab: AppTab,
    searchField: TextFieldState,
    onTabSelect: (AppTab) -> Unit
) {
    RoundTabButton(previousTab, onClick = { onTabSelect(previousTab) })
    Surface(
        modifier = Modifier.weight(1f).height(BarHeight),
        shape = CircleShape,
        color = barBackground(),
        shadowElevation = BarElevation
    ) {
        TextField(
            state = searchField,
            placeholder = { Text(stringResource(AppRes.string.search_hint)) },
            leadingIcon = { TabIcon(AppTab.SEARCH, selected = true, contentDescription = null) },
            lineLimits = TextFieldLineLimits.SingleLine,
            // Fond et trait retirés : la pilule (Surface) dessine déjà le champ.
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            )
        )
    }
}

// Bouton rond d'un onglet, hors capsule : recherche, ou onglet précédent quand la recherche est ouverte.
@Composable
private fun RoundTabButton(tab: AppTab, onClick: () -> Unit) {
    Surface(
        selected = false,
        onClick = onClick,
        modifier = Modifier.size(BarHeight).semantics { role = Role.Tab },
        shape = CircleShape,
        color = barBackground(),
        shadowElevation = BarElevation
    ) {
        Box(contentAlignment = Alignment.Center) {
            TabIcon(tab, selected = false, contentDescription = stringResource(tab.label))
        }
    }
}

@Composable
private fun barBackground(): Color =
    MaterialTheme.colorScheme.surfaceContainer.copy(alpha = BAR_ALPHA)

@Composable
private fun TabIcon(
    tab: AppTab,
    selected: Boolean,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    val icon = if (selected) tab.selectedIcon else tab.icon
    Icon(painterResource(icon), contentDescription, modifier)
}

// Un peu moins que la barre courte Material 3 (64 dp) : proche de la barre native iOS, réglé sur capture.
private val BarHeight = 62.dp
private val BarElevation = 3.dp

// Onglets de la capsule : icône un peu plus grande que les 24 dp Material et libellé plus petit
// (labelSmall), réglés à l'œil sur capture avec le développeur.
private val TabIconSize = 28.dp

// Écart entre le bord de la capsule et le fond de l'onglet sélectionné.
private val TabInset = 4.dp

// Marge de chaque côté du libellé. Petite exprès : à 12 dp, « Bibliothèque » était coupé sur un écran
// de 393 dp ; à 6 dp, il tient encore à 360 dp (vérifié sur capture).
private val TabPadding = 6.dp

// Fond presque opaque : le contenu qui défile dessous reste un peu visible à travers.
private const val BAR_ALPHA = 0.92f
