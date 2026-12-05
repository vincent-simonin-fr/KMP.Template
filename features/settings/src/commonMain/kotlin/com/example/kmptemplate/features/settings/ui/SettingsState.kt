package com.example.kmptemplate.features.settings.ui

import com.example.kmptemplate.core.domain.ThemeMode

// canSendTestError : bouton « Envoyer une erreur de test » affiché (build de debug).
data class SettingsState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val canSendTestError: Boolean = false
)
