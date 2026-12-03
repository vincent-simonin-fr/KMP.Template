package com.example.appmobiletemplate.features.settings.ui

import androidx.lifecycle.ViewModel
import com.example.appmobiletemplate.core.common.uncaughtExceptionHandler
import com.example.appmobiletemplate.core.domain.SettingsRepository
import com.example.appmobiletemplate.core.domain.ThemeMode
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.viewmodel.orbitContainer

class SettingsViewModel(private val settings: SettingsRepository) :
    ViewModel(),
    OrbitContainerHost<SettingsState, SettingsState, Nothing> {

    override val container = orbitContainer<SettingsState, Nothing>(
        SettingsState(),
        buildSettings = { exceptionHandler = uncaughtExceptionHandler }
    ) {
        settings.themeMode.collect { reduce { state.copy(themeMode = it) } }
    }

    // Pas de reduce : DataStore réémet la nouvelle valeur, l'écran (et le thème de l'app) suivent.
    fun onThemeSelected(mode: ThemeMode) = intent { settings.setThemeMode(mode) }
}
