package com.example.kmptemplate.features.settings.ui

import androidx.lifecycle.ViewModel
import com.example.kmptemplate.core.common.appContainer
import com.example.kmptemplate.core.domain.SettingsRepository
import com.example.kmptemplate.core.domain.ThemeMode
import org.orbitmvi.orbit.OrbitContainerHost

// canSendTestError : build de debug seulement (settingsModule(isDebug)). En release, un utilisateur enverrait
// une erreur dans l'environnement production à chaque appui (quota, alertes).
class SettingsViewModel(private val settings: SettingsRepository, canSendTestError: Boolean) :
    ViewModel(),
    OrbitContainerHost<SettingsState, SettingsState, Nothing> {

    override val container = appContainer<SettingsState, Nothing>(
        SettingsState(canSendTestError = canSendTestError)
    ) {
        settings.themeMode.collect { reduce { state.copy(themeMode = it) } }
    }

    // Pas de reduce : DataStore réémet la nouvelle valeur, l'écran (et le thème de l'app) suivent.
    fun onThemeSelected(mode: ThemeMode) = intent { settings.setThemeMode(mode) }

    // Vérifie la chaîne exceptionHandler → Sentry : l'erreur est envoyée, l'app ne plante pas.
    fun sendTestError() = intent { error("Erreur de test Sentry") }
}
