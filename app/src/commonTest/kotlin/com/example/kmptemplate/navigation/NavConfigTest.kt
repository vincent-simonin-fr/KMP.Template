package com.example.kmptemplate.navigation

import androidx.navigation3.runtime.NavKey
import com.example.kmptemplate.features.settings.SettingsRoute
import kotlin.test.Test
import kotlin.test.assertNotNull

// Une route absente de navConfig compile et s'affiche, mais la pile ne peut plus être sauvegardée
// (rotation, app tuée en arrière-plan). Nouvelle route hors onglet : l'ajouter aussi à la liste ci-dessous.
class NavConfigTest {

    @Test
    fun everyRouteCanBeSaved() {
        val routes = AppTab.entries.map { it.root } + SettingsRoute
        routes.forEach { route ->
            assertNotNull(
                navConfig.serializersModule.getPolymorphic(NavKey::class, route),
                "$route absente de navConfig"
            )
        }
    }
}
