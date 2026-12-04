package com.example.kmptemplate.navigation

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import com.example.kmptemplate.SearchQuery
import com.example.kmptemplate.core.domain.SettingsRepository
import com.example.kmptemplate.core.testing.FakeSettingsRepository
import com.example.kmptemplate.features.home.di.homeModule
import com.example.kmptemplate.features.settings.di.settingsModule
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module

// Pile d'un seul onglet (racine Compose d'un onglet iOS) : la barre de l'écran du haut est transmise à
// Swift ; Réglages s'empile sur Accueil, le retour y ramène.
// Fakes plutôt que initKoinIos() : un second DataStore réel sur le même fichier échouerait (voir KoinInitTest).
@OptIn(ExperimentalTestApi::class)
class TabNavigationUiTest {
    @BeforeTest
    fun setUp() {
        startKoin {
            modules(
                homeModule,
                settingsModule,
                module { single<SettingsRepository> { FakeSettingsRepository() } }
            )
        }
    }

    @AfterTest
    fun tearDown() = stopKoin()

    // La barre est dessinée par Swift : le test joue son rôle en appelant les actions reçues.
    @Test
    fun reportsTopBarOfTopScreen() = runComposeUiTest {
        val bars = mutableListOf<TopBar?>()
        setContent { TabNavigation(AppTab.HOME, onTopBarChange = { bars += it }) }
        onNodeWithText("Clicked 0 times").assertExists()
        assertNotNull(bars.last()?.settings, "Accueil : engrenage")

        runOnUiThread { bars.last()!!.settings!!.onClick() }
        onNodeWithText("Thème").assertExists()
        assertEquals("Réglages", bars.last()?.title)

        runOnUiThread { bars.last()!!.back!!.onClick() }
        onNodeWithText("Clicked 0 times").assertExists()
        assertNotNull(bars.last()?.settings, "retour à Accueil : engrenage")
    }

    // Le champ de recherche est natif (Swift) : le test joue son rôle en écrivant dans SearchQuery.
    @Test
    fun searchScreenShowsNativeFieldText() = runComposeUiTest {
        val query = SearchQuery()
        setContent {
            TabNavigation(AppTab.SEARCH, onTopBarChange = {}, searchQuery = { query.text })
        }
        onNodeWithText("Tapez le nom d'une station").assertExists()

        runOnUiThread { query.text = "fip" }
        onNodeWithText("Aucun résultat pour « fip »").assertExists()
    }
}
