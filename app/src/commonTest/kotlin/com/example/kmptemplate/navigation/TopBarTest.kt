package com.example.kmptemplate.navigation

import androidx.compose.runtime.mutableStateOf
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.example.kmptemplate.features.home.HomeRoute
import com.example.kmptemplate.features.library.LibraryRoute
import com.example.kmptemplate.features.live.LiveRoute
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

    @Test
    fun homeRootShowsSettingsOnly() {
        val bar = assertNotNull(topBarFor(HomeRoute, navigator))
        assertNull(bar.title)
        assertNull(bar.onBack)
        assertNotNull(bar.onOpenSettings)
    }

    @Test
    fun openSettingsPushesSettings() {
        topBarFor(HomeRoute, navigator)!!.onOpenSettings!!()
        assertEquals(listOf(HomeRoute, SettingsRoute), homeStack())
    }

    @Test
    fun settingsShowsTitleAndBack() {
        navigator.navigate(SettingsRoute)
        val bar = assertNotNull(topBarFor(SettingsRoute, navigator))
        assertEquals("Réglages", bar.title)
        assertNull(bar.onOpenSettings)

        bar.onBack!!()
        assertEquals(listOf<NavKey>(HomeRoute), homeStack())
    }

    @Test
    fun otherRootsHaveNoBar() {
        listOf(LiveRoute, SearchRoute, LibraryRoute).forEach {
            assertNull(topBarFor(it, navigator), "$it")
        }
    }
}
