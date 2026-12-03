package com.example.kmptemplate.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import kotlin.test.Test

// Compose UI test (doc « Testing Compose Multiplatform UI ») : iOS seulement, car commonTest de app
// tourne aussi en test local Android, où ces tests ne tournent pas.
@OptIn(ExperimentalTestApi::class)
class NavigationStateUiTest {

    private class CounterViewModel : ViewModel() {
        var count by mutableIntStateOf(0)
    }

    // Chaque racine d'onglet : un compteur rememberSaveable et un compteur dans un ViewModel.
    @Composable
    private fun TabRoot(tab: AppTab, counter: CounterViewModel = viewModel { CounterViewModel() }) {
        var saved by rememberSaveable { mutableIntStateOf(0) }
        Column {
            Button(onClick = { saved++ }) {
                Text("${tab.name} saveable : $saved")
            }
            Button(onClick = { counter.count++ }) {
                Text("${tab.name} viewmodel : ${counter.count}")
            }
        }
    }

    @Composable
    private fun Harness() {
        val state = rememberNavigationState(startTab = AppTab.HOME, tabs = AppTab.entries)
        val navigator = remember(state) { Navigator(state) }
        Column {
            AppTab.entries.forEach { tab ->
                Button(onClick = { navigator.selectTab(tab) }) { Text("Onglet ${tab.name}") }
            }
            NavDisplay(
                entries = state.toEntries { key ->
                    NavEntry(key) { TabRoot(AppTab.entries.first { it.root == key }) }
                },
                onBack = navigator::goBack
            )
        }
    }

    @Test
    fun tabStateSurvivesTabSwitch() = runComposeUiTest {
        setContent { Harness() }
        onNodeWithText("Onglet LIVE").performClick()
        onNodeWithText("LIVE saveable : 0").performClick()
        onNodeWithText("LIVE viewmodel : 0").performClick()
        onNodeWithText("Onglet LIBRARY").performClick()
        onNodeWithText("LIBRARY saveable : 0").assertExists()
        // Un ViewModel par entrée, pas partagé entre onglets
        onNodeWithText("LIBRARY viewmodel : 0").assertExists()
        onNodeWithText("Onglet LIVE").performClick()
        onNodeWithText("LIVE saveable : 1").assertExists()
        onNodeWithText("LIVE viewmodel : 1").assertExists()
    }
}
