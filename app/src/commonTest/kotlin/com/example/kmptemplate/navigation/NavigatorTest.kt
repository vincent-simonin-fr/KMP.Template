package com.example.kmptemplate.navigation

import androidx.compose.runtime.mutableStateOf
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.example.kmptemplate.features.home.HomeRoute
import com.example.kmptemplate.features.live.LiveRoute
import com.example.kmptemplate.features.settings.SettingsRoute
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

// Règles de navigation (recette Navigation 3 « multiple back stacks ») : sans Compose, sur l'état seul.
class NavigatorTest {
    private fun state() = NavigationState(
        startTab = AppTab.HOME,
        currentTab = mutableStateOf(AppTab.HOME),
        backStacks = AppTab.entries.associateWith { NavBackStack(it.root) }
    )

    private fun Navigator.stack(tab: AppTab): List<NavKey> = state.backStacks.getValue(tab).toList()

    @Test
    fun navigatePushesOnCurrentTab() {
        val navigator = Navigator(state()).apply { navigate(SettingsRoute) }
        assertEquals(listOf(HomeRoute, SettingsRoute), navigator.stack(AppTab.HOME))
    }

    @Test
    fun goBackPopsWithinTab() {
        val navigator = Navigator(state()).apply {
            navigate(SettingsRoute)
            goBack()
        }
        assertEquals(listOf<NavKey>(HomeRoute), navigator.stack(AppTab.HOME))
    }

    @Test
    fun goBackAtTabRootReturnsToStartTab() {
        val navigator = Navigator(state()).apply {
            selectTab(AppTab.LIVE)
            goBack()
        }
        assertEquals(AppTab.HOME, navigator.state.currentTab)
    }

    @Test
    fun otherTabKeepsStartTabEntriesBelow() {
        val state = state().apply { currentTab = AppTab.LIVE }
        assertEquals(listOf(AppTab.HOME, AppTab.LIVE), state.tabsInUse)
    }

    @Test
    fun startTabAloneIsInUse() {
        assertEquals(listOf(AppTab.HOME), state().tabsInUse)
    }

    @Test
    fun goBackAtStartRootKeepsRoot() {
        // NavDisplay laisse alors le système quitter l'app ; la pile ne doit jamais se vider.
        val navigator = Navigator(state()).apply { goBack() }
        assertEquals(listOf<NavKey>(HomeRoute), navigator.stack(AppTab.HOME))
        assertEquals(AppTab.HOME, navigator.state.currentTab)
    }

    @Test
    fun navigateOnOtherTabLeavesStartTabUntouched() {
        val navigator = Navigator(state()).apply {
            selectTab(AppTab.LIVE)
            navigate(SettingsRoute)
        }
        assertEquals(listOf(LiveRoute, SettingsRoute), navigator.stack(AppTab.LIVE))
        assertEquals(listOf<NavKey>(HomeRoute), navigator.stack(AppTab.HOME))
    }

    @Test
    fun switchingTabsKeepsEachStack() {
        val navigator = Navigator(state()).apply {
            navigate(SettingsRoute)
            selectTab(AppTab.LIVE)
            selectTab(AppTab.HOME)
        }
        assertEquals(listOf(HomeRoute, SettingsRoute), navigator.stack(AppTab.HOME))
    }

    @Test
    fun startTabMustHaveAStack() {
        assertFailsWith<IllegalArgumentException> {
            NavigationState(
                startTab = AppTab.HOME,
                currentTab = mutableStateOf(AppTab.HOME),
                backStacks = mapOf(AppTab.LIVE to NavBackStack(LiveRoute))
            )
        }
    }
}
