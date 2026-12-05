package com.example.kmptemplate.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.example.kmptemplate.core.domain.FavoriteRepository
import com.example.kmptemplate.core.domain.SettingsRepository
import com.example.kmptemplate.core.testing.FakeFavoriteRepository
import com.example.kmptemplate.core.testing.FakeSettingsRepository
import com.example.kmptemplate.features.home.di.homeModule
import com.example.kmptemplate.features.library.di.libraryModule
import com.example.kmptemplate.features.settings.di.settingsModule
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertTrue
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
                settingsModule(isDebug = false),
                libraryModule,
                module {
                    single<SettingsRepository> { FakeSettingsRepository() }
                    single<FavoriteRepository> { FakeFavoriteRepository() }
                }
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
        // Engrenage seulement sur Accueil : son retour prouve qu'on est revenu.
        onNodeWithContentDescription("Réglages").assertDoesNotExist()
        onNodeWithContentDescription("Retour").performClick()
        onNodeWithContentDescription("Réglages").assertExists()
    }

    // Recherche quitte la capsule : bouton rond à part, sans libellé visible.
    @Test
    fun searchOpensFromRoundButton() = runComposeUiTest {
        setContent { AppNavigation() }
        onNodeWithContentDescription("Recherche").performClick()
        onNodeWithText("Rechercher une station").assertExists()
    }

    // Recherche ouverte : la capsule laisse la place à un bouton rond (onglet précédent) et au champ de saisie.
    @Test
    fun searchTurnsBarIntoBackButtonAndField() = runComposeUiTest {
        setContent { AppNavigation() }
        onNodeWithText("Bibliothèque").performClick()
        onNodeWithContentDescription("Recherche").performClick()
        onNodeWithText("Directs").assertDoesNotExist()
        onNodeWithContentDescription("Bibliothèque").performClick()
        onNodeWithText("Directs").assertExists()
        onNodeWithText("Bibliothèque").assertIsSelected()
    }

    // Le champ est dans la barre (app), l'écran Recherche reçoit le texte tapé.
    @Test
    fun typedTextReachesSearchScreen() = runComposeUiTest {
        setContent { AppNavigation() }
        onNodeWithContentDescription("Recherche").performClick()
        onNodeWithText("Tapez le nom d'une station").assertExists()
        onNode(hasSetTextAction()).performTextInput("fip")
        onNodeWithText("Aucun résultat pour « fip »").assertExists()
    }

    // Accessibilité : onglets de la capsule et bouton rond annoncés comme un seul groupe de choix exclusifs
    // (comme la NavigationBar Material), pour que TalkBack donne la position (« onglet 2 sur 4 »).
    @Test
    fun bottomBarIsOneSelectableGroup() = runComposeUiTest {
        setContent { AppNavigation() }
        val inGroup =
            hasAnyAncestor(SemanticsMatcher.keyIsDefined(SemanticsProperties.SelectableGroup))
        onNodeWithText("Directs").assert(inGroup)
        onNodeWithContentDescription("Recherche").assert(inGroup)
    }

    // Grande police sur un petit écran : le dernier onglet reste dans la capsule, avant le bouton rond,
    // au lieu d'être poussé hors de la barre (libellé coupé par des points de suspension).
    @Test
    fun lastTabStaysInBarWithLargeFont() = runComposeUiTest {
        setContent {
            val largeFont = Density(LocalDensity.current.density, fontScale = 2f)
            CompositionLocalProvider(LocalDensity provides largeFont) {
                Box(Modifier.width(360.dp)) { AppNavigation() }
            }
        }
        val library = onNodeWithText("Bibliothèque").getBoundsInRoot()
        val search = onNodeWithContentDescription("Recherche").getBoundsInRoot()
        // Bornes rognées : un onglet poussé hors de la capsule a une largeur nulle.
        assertTrue(library.right > library.left, "Bibliothèque invisible : $library")
        assertTrue(
            library.right <= search.left,
            "Bibliothèque ($library) déborde sur Recherche ($search)"
        )
    }
}
