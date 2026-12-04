package com.example.kmptemplate.navigation

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasAnyAncestor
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

// Navigation Android (barre du bas) : Réglages s'ouvre depuis la barre du haut et le retour ramène à l'Accueil.
// Compose UI test commun : tourne sur simulateur iOS (voir 13b) ; fakes comme TabNavigationUiTest.
@OptIn(ExperimentalTestApi::class)
class AppNavigationUiTest {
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
    fun settingsOpensFromTopBarAndGoesBack() = runComposeUiTest {
        setContent { AppNavigation() }
        onNodeWithContentDescription("Réglages").performClick()
        onNodeWithText("Réglages").assertExists()
        onNodeWithText("Thème").assertExists()
        onNodeWithContentDescription("Retour").performClick()
        onNodeWithText("Clicked 0 times").assertExists()
    }

    // Recherche quitte la capsule : bouton rond à part, sans libellé visible.
    @Test
    fun searchOpensFromRoundButton() = runComposeUiTest {
        setContent { AppNavigation() }
        onNodeWithContentDescription("Recherche").performClick()
        onNodeWithText("Rechercher une station").assertExists()
    }

    // Accessibilité : onglets de la capsule et bouton rond annoncés comme un seul groupe de choix exclusifs
    // (comme la NavigationBar Material), pour que TalkBack donne la position (« onglet 2 sur 4 »).
    @Test
    fun bottomBarIsOneSelectableGroup() = runComposeUiTest {
        setContent { AppNavigation() }
        val inGroup =
            hasAnyAncestor(SemanticsMatcher.keyIsDefined(SemanticsProperties.SelectableGroup))
        onNodeWithText("Direct").assert(inGroup)
        onNodeWithContentDescription("Recherche").assert(inGroup)
    }
}
