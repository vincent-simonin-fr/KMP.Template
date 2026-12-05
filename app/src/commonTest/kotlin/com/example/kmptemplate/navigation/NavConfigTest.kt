package com.example.kmptemplate.navigation

import androidx.navigation3.runtime.NavKey
import com.example.kmptemplate.features.settings.SettingsRoute
import kotlin.test.Test
import kotlin.test.assertNotNull

// Une route absente de navConfig compile et s'affiche, mais la pile ne peut plus être sauvegardée
// (rotation, app tuée en arrière-plan). Une route absente d'appEntryProvider compile aussi, mais Navigation 3
// lève « Unknown screen » au premier affichage. Nouvelle route hors onglet : l'ajouter à la liste ci-dessous.
class NavConfigTest {
    private val routes: List<NavKey> = AppTab.entries.map { it.root } + SettingsRoute

    @Test
    fun everyRouteCanBeSaved() {
        routes.forEach { route ->
            assertNotNull(
                navConfig.serializersModule.getPolymorphic(NavKey::class, route),
                "$route absente de navConfig"
            )
        }
    }

    // Construire l'entrée suffit : l'écran lui-même n'est composé qu'à l'affichage.
    @Test
    fun everyRouteHasAScreen() {
        val provider = appEntryProvider(searchQuery = { "" })
        routes.forEach { route -> provider(route) }
    }
}
