package com.example.kmptemplate.navigation

import androidx.compose.runtime.mutableStateOf
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.example.kmptemplate.features.home.HomeRoute
import com.example.kmptemplate.features.library.LibraryRoute
import com.example.kmptemplate.features.live.LiveRoute
import com.example.kmptemplate.features.music.MusicRoute
import com.example.kmptemplate.features.search.SearchRoute
import com.example.kmptemplate.features.settings.SettingsRoute
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

// Barre du haut de chaque route, décrite une fois pour Android (Material) et iOS (barre native).
class TopBarTest {
    private val navigator = Navigator(
        NavigationState(
            startTab = AppTab.HOME,
            currentTab = mutableStateOf(AppTab.HOME),
            backStacks = AppTab.entries.associateWith { NavBackStack(it.root) }
        )
    )

    private fun homeStack(): List<NavKey> =
        navigator.state.backStacks.getValue(AppTab.HOME).toList()

    // Libellés déjà lus dans strings.xml par rememberTopBar : ici, des valeurs fixes.
    private fun barOf(key: NavKey): TopBar? =
        topBarFor(key, navigator, back = "Retour", settings = "Réglages")

    @Test
    fun homeRootShowsSettingsOnly() {
        val bar = assertNotNull(barOf(HomeRoute))
        assertNull(bar.title)
        assertNull(bar.back)
        assertEquals("Réglages", bar.settings?.label)
    }

    @Test
    fun openSettingsPushesSettings() {
        barOf(HomeRoute)!!.settings!!.onClick()
        assertEquals(listOf(HomeRoute, SettingsRoute), homeStack())
    }

    @Test
    fun settingsShowsTitleAndBack() {
        navigator.navigate(SettingsRoute)
        val bar = assertNotNull(barOf(SettingsRoute))
        assertEquals("Réglages", bar.title)
        assertNull(bar.settings)
        assertEquals("Retour", bar.back?.label)

        bar.back!!.onClick()
        assertEquals(listOf<NavKey>(HomeRoute), homeStack())
    }

    @Test
    fun otherRootsHaveNoBar() {
        listOf(MusicRoute, LiveRoute, SearchRoute, LibraryRoute).forEach {
            assertNull(barOf(it), "$it")
        }
    }

    // Écran empilé que topBarFor ne décrit pas (futur détail d'une station) : bouton retour par défaut,
    // sinon il ne resterait que le geste depuis le bord sur iOS, et rien de visible sur Android.
    @Test
    fun pushedScreenWithoutOwnBarGetsBack() {
        navigator.navigate(DetailRoute)
        val bar = assertNotNull(barOf(DetailRoute))
        assertNull(bar.title)
        assertNull(bar.settings)

        bar.back!!.onClick()
        assertEquals(listOf<NavKey>(HomeRoute), homeStack())
    }

    private data object DetailRoute : NavKey
}
