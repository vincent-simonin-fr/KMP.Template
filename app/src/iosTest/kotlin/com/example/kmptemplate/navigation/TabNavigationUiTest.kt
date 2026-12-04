package com.example.kmptemplate.navigation

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.example.kmptemplate.core.domain.SettingsRepository
import com.example.kmptemplate.core.testing.FakeSettingsRepository
import com.example.kmptemplate.features.home.di.homeModule
import com.example.kmptemplate.features.settings.di.settingsModule
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module

// Pile d'un seul onglet (racine Compose d'un onglet iOS) : Réglages s'empile sur Accueil, le retour y ramène.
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

    @Test
    fun settingsStacksOnHomeTabAndGoesBack() = runComposeUiTest {
        setContent { TabNavigation(AppTab.HOME) }
        onNodeWithContentDescription("Réglages").performClick()
        onNodeWithText("Thème").assertExists()
        onNodeWithContentDescription("Retour").performClick()
        onNodeWithText("Clicked 0 times").assertExists()
    }
}
